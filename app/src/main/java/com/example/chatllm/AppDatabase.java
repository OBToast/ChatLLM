package com.example.chatllm;

import androidx.room.Database;
import androidx.room.RoomDatabase;

//The database that stores user accounts and their messages
@Database(entities = {UserAccount.class, MessageClass.class}, version = 1)
public abstract class AppDatabase extends RoomDatabase {
    public abstract AccountDao accountDao();
    public abstract MessageDao messageDao();
}

