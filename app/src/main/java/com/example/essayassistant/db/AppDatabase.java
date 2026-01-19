package com.example.essayassistant.db;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import com.example.essayassistant.dao.EssayDao;
import com.example.essayassistant.dao.UserDao;
import com.example.essayassistant.model.EssayRecord;
import com.example.essayassistant.model.User;

@Database(
        entities = {EssayRecord.class, User.class},
        version = 4,
        exportSchema = false
)
public abstract class AppDatabase extends RoomDatabase {

    private static volatile AppDatabase INSTANCE;

    public abstract EssayDao essayDao();
    public abstract UserDao userDao();

    public static AppDatabase getInstance(Context context) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(
                                    context.getApplicationContext(),
                                    AppDatabase.class,
                                    "essay_db"
                            )
                            .fallbackToDestructiveMigration() // 简单粗暴升级，清除旧数据
                            .build();
                }
            }
        }
        return INSTANCE;
    }
}
