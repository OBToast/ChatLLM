package com.example.chatllm;

import androidx.room.Entity;
import androidx.room.PrimaryKey;
@Entity
public class MessageClass {
    @PrimaryKey(autoGenerate = true)
    public int id;
    private String body;
    private String sender;
    private long timestamp;
    public MessageClass(String body, String sender, long timestamp) {
        this.body = body;
        this.sender = sender;
        this.timestamp = timestamp;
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