package com.example.chatllm;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.LinearLayoutManager;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.room.Room;

import java.util.List;
import java.util.concurrent.TimeUnit;

import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.*;
import retrofit2.converter.gson.GsonConverterFactory;




public class HomeFragment extends Fragment {

    // 10.0.2.2 is the Android emulator alias for the host machine's localhost
    private static final String BASE_URL = "http://10.0.2.2:11434/";
    //private static final String BASE_URL = "http://192.168.4.67:11434/";
    //    private static final String MODEL = "llama2";
    private static final String MODEL = "llama3.1:8b";

    private EditText etPrompt;

    //No longer needed old UI elements
    private TextView tvPromptLabel, tvResponse;
    private Button btnSend;
    private ProgressBar progressBar;
    private OllamaApiService apiService;


    //The recycler and its adapter
    private RecyclerView recyclerView;

    private MessageAdapter messageAdapter;

    //The database
    private AppDatabase db;
    //The list of user's messages
    private List<MessageClass> messages;

    //The user's username
    private String username;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        //Inflate the view
        View view = inflater.inflate(R.layout.fragment_home, container, false);

        //Get the ui elements
        etPrompt      = view.findViewById(R.id.et_prompt);
        btnSend       = view.findViewById(R.id.btn_send);
        progressBar   = view.findViewById(R.id.progress_bar);

        //tvPromptLabel = view.findViewById(R.id.tv_prompt_label);
        //tvResponse    = view.findViewById(R.id.tv_response);

        HttpLoggingInterceptor logging = new HttpLoggingInterceptor();
        logging.setLevel(HttpLoggingInterceptor.Level.BODY);

        OkHttpClient client = new OkHttpClient.Builder()
                .addInterceptor(logging)
                .connectTimeout(60, TimeUnit.SECONDS)
                .readTimeout(120, TimeUnit.SECONDS)   // Ollama can be slow on first run
                .writeTimeout(30, TimeUnit.SECONDS)
                .build();

        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(BASE_URL)
                .client(client)
                .addConverterFactory(GsonConverterFactory.create())
                .build();

        apiService = retrofit.create(OllamaApiService.class);

        //Get the user's username, if its invalid (which should be impossible by all means, send the toast message)
        SharedPreferences sharedPreferences = requireContext().getSharedPreferences("session", Context.MODE_PRIVATE);
        username = sharedPreferences.getString("current_user","invalid");
        if (username.equals("invalid"))
        {
            Toast.makeText(getContext(), "NO USER SELECTED", Toast.LENGTH_SHORT).show();
        }

        //Get the database and list of messages
        db = Room.databaseBuilder(getContext(), AppDatabase.class, "event-database").allowMainThreadQueries().build();
        messages = db.messageDao().getMessages(username);

        //Get the recycler and its adapter

        recyclerView = view.findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        messageAdapter = new MessageAdapter(messages);
        recyclerView.setAdapter(messageAdapter);

        //Set the onclick listener for the send button
        btnSend.setOnClickListener(v -> sendToOllama());

        view.findViewById(R.id.btn_back).setOnClickListener(v ->
                requireActivity().getSupportFragmentManager().popBackStack());

        return view;
    }

    private void sendToOllama() {
        String prompt = etPrompt.getText().toString().trim();

        if (prompt.isEmpty()) {
            Toast.makeText(getContext(), "Please enter a prompt", Toast.LENGTH_SHORT).show();
            return;
        }

        //Insert the new message into the database, logging the message, the sender's name, and who the conversation belongs to
        long timestamp = 0;
        db.messageDao().insertMessage(new MessageClass(prompt, username, timestamp,username));
        messages = db.messageDao().getMessages(username);
        messageAdapter.updateList(messages);

        // tvPromptLabel.setText("Prompt sent:\n" + prompt);
        //tvResponse.setText("Waiting for Ollama (" + MODEL + ")...");
        Toast.makeText(getContext(),"Waiting for Ollama",Toast.LENGTH_SHORT).show();
        progressBar.setVisibility(View.VISIBLE);
        btnSend.setEnabled(false);

        OllamaRequest request = new OllamaRequest(MODEL, prompt);

        apiService.generate(request).enqueue(new Callback<OllamaResponse>() {
            @Override
            public void onResponse(@NonNull Call<OllamaResponse> call,
                                   @NonNull Response<OllamaResponse> response) {

                progressBar.setVisibility(View.GONE);
                btnSend.setEnabled(true);

                if (response.isSuccessful() && response.body() != null) {
                    //tvResponse.setText("\uD83E\uDD99 Ollama (" + MODEL + ") says:\n\n"
                    //        + response.body().getResponseText());

                    String responseText = response.body().getResponseText();

                    db.messageDao().insertMessage(
                            new MessageClass(responseText, "Ollama", System.currentTimeMillis(),username)
                    );

                    messages = db.messageDao().getMessages(username);
                    messageAdapter.updateList(messages);


                } else {
                    String errorMsg = "Error " + response.code() + ": " + response.message();
                    try {
                        if (response.errorBody() != null) {
                            errorMsg += "\n" + response.errorBody().string();
                        }
                    } catch (Exception e) { /* ignore */ }
                    Toast.makeText(getContext(),errorMsg,Toast.LENGTH_SHORT).show();
                    //tvResponse.setText(errorMsg);
                }
            }

            @Override
            public void onFailure(@NonNull Call<OllamaResponse> call, @NonNull Throwable t) {
                progressBar.setVisibility(View.GONE);
                btnSend.setEnabled(true);

                String message = t.getMessage() != null ? t.getMessage() : "Unknown error";

                if (message.contains("Failed to connect") || message.contains("Connection refused")) {

                    Toast.makeText(getContext(), "\"\\u274C Could not connect to Ollama.\\n\\n\"\n" +
                            "                            + \"Make sure Ollama is running on your computer:\\n\"\n" +
                            "                            + \"  1. Install Ollama: https://ollama.com\\n\"\n" +
                            "                            + \"  2. Run: ollama run \" + MODEL + \"\\n\"\n" +
                            "                            + \"  3. Ollama should be listening on port 11434\\n\\n\"\n" +
                            "                            + \"Error: \" + message", Toast.LENGTH_SHORT).show();

                    /*tvResponse.setText("\u274C Could not connect to Ollama.\n\n"
                            + "Make sure Ollama is running on your computer:\n"
                            + "  1. Install Ollama: https://ollama.com\n"
                            + "  2. Run: ollama run " + MODEL + "\n"
                            + "  3. Ollama should be listening on port 11434\n\n"
                            + "Error: " + message);
                            */

                } else {
                    Toast.makeText(getContext(), "Network error", Toast.LENGTH_SHORT).show();
                    //tvResponse.setText("Network error:\n" + message);
                }
            }
        });
    }
}
