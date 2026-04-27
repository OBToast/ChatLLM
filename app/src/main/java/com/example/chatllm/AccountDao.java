package com.example.chatllm;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

@Dao
public interface AccountDao {
    @Insert
    void newAccount(UserAccount account);

    //Login query, check if the username is already taken
    @Query("SELECT 1 FROM UserAccount WHERE username = :username")
    boolean attemptLogin(String username);

}

