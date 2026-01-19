package com.example.essayassistant.model;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "users")
public class User {

    @PrimaryKey(autoGenerate = true)
    public long id;

    @ColumnInfo(name = "username")
    public String username;

    @ColumnInfo(name = "password")
    public String password; // 实际项目中应存储 Hash，这里演示用明文

    public User(String username, String password) {
        this.username = username;
        this.password = password;
    }
}