package com.example.chatllm;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

@Dao
public interface MessageDao {

    @Insert
    void insertMessage(MessageClass message);

    @Query("SELECT * FROM MessageClass WHERE username = :username ORDER BY timestamp ASC")
    List<MessageClass> getMessages(String username);
}