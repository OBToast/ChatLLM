package com.example.chatllm;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity
public class UserAccount {
    //A user account, stores username
    @NonNull
    @PrimaryKey
    public String username;
    public UserAccount(String username)
    {
        this.username = username;
    }
}
