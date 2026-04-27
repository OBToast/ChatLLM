package com.example.chatllm;

import androidx.room.Entity;
import androidx.room.PrimaryKey;
//The class used to store messages. Messages have 5 fields, the id which is automatic, the body text of the message, who sent it (the AI or user),
// the timestamp of the message, and who the message belongs to (so conversation history works)
@Entity
public class MessageClass {
    @PrimaryKey(autoGenerate = true)
    public int id;
    private String body;
    private String sender;
    private long timestamp;

    public String username;
    public MessageClass(String body, String sender, long timestamp, String username) {
        this.body = body;
        this.sender = sender;
        this.timestamp = timestamp;
        this.username = username;
    }
    public String getBody() {
        return body;
    }

    public String getSender() {
        return sender;
    }

    public long getTimestamp() {
        return timestamp;
    }
}