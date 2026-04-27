package com.example.chatllm;

import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.recyclerview.widget.RecyclerView;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

public class MessageAdapter extends RecyclerView.Adapter<MessageAdapter.MessageViewHolder> {

    //Create a list of messages events
    private List<MessageClass> messageList;

    //Constructor for the adapter
    public MessageAdapter(List<MessageClass> messageList) {
        this.messageList = messageList;
    }

    @Override
    public void onBindViewHolder(@NonNull MessageAdapter.MessageViewHolder holder, int position) {
        //Get the current message
        MessageClass message = messageList.get(position);

        //Get the layout parameters for the body text and timestamp, so we can move them left and right based on who sent them
        ConstraintLayout.LayoutParams bodyLayoutParams = (ConstraintLayout.LayoutParams) holder.body.getLayoutParams();
        ConstraintLayout.LayoutParams timeStampLayoutParams = (ConstraintLayout.LayoutParams) holder.timestamp.getLayoutParams();

        //Get the contents of the message
        String sender = message.getSender();
        String body = message.getBody();
        long timestamp = message.getTimestamp();
        holder.body.setText(body);

        //If it was sent by the AI
        if ("Ollama".equals(sender))
        {
            //Send the message on the left side of the screen, and hide the username field
            holder.aiUsername.setText(sender);
            holder.username.setText("");
            holder.body.setGravity(Gravity.LEFT);
            holder.timestamp.setGravity(Gravity.LEFT);
            bodyLayoutParams.horizontalBias = 0.0f;
            timeStampLayoutParams.horizontalBias = 0.0f;
        }
        //If the message was sent by the human
        else
        {
            //Hide the AI's username, and show the message on the right
            holder.aiUsername.setText("");
            holder.username.setText(sender);
            holder.body.setGravity(Gravity.RIGHT);
            holder.timestamp.setGravity(Gravity.RIGHT);
            bodyLayoutParams.horizontalBias = 1.0f;
            timeStampLayoutParams.horizontalBias = 1.0f;
        }

        //Display the timestamp formatted as such
        holder.timestamp.setText(new SimpleDateFormat("dd/MM/yyyy HH:mm").format(new Date(timestamp)));
    }

    @Override
    public int getItemCount() {
        return messageList.size();
    }

    @NonNull
    @Override
    public MessageAdapter.MessageViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.message_layout, parent, false);
        return new MessageViewHolder(view);
    }
    public class MessageViewHolder extends RecyclerView.ViewHolder{
        //Create the fields for the UI elements
        TextView body, username, aiUsername, timestamp;
        public MessageViewHolder(@NonNull View itemView) {
            super(itemView);
            //Assign fields to the UI elements
            body = itemView.findViewById(R.id.MessageTextView);
            username = itemView.findViewById(R.id.UsernameTextView);
            aiUsername = itemView.findViewById(R.id.AITextView);
            timestamp = itemView.findViewById(R.id.TimestampTextView);
        }
    }
    public void updateList(List<MessageClass> newList){
        //Update the stored list with the new provided list
        messageList = newList;
        notifyDataSetChanged();
    }
}
