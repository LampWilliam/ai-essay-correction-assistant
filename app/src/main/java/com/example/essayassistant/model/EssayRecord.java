package com.example.essayassistant.model;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "essay_records")
public class EssayRecord {

    @PrimaryKey(autoGenerate = true)
    public long id;

    @ColumnInfo(name = "essay_text")
    public String essayText;          // 学生原文

    @ColumnInfo(name = "result_json")
    public String resultJson;         // 模型返回的 JSON（字符串存）

    @ColumnInfo(name = "created_at")
    public long createdAt;            // 时间戳（System.currentTimeMillis）

    @ColumnInfo(name = "essay_type")
    public int essayType;             // 0=语文, 1=英语

    @ColumnInfo(name = "title")
    public String title;              // 作文题目

    public EssayRecord(String essayText, String resultJson, long createdAt, int essayType, String title) {
        this.essayText = essayText;
        this.resultJson = resultJson;
        this.createdAt = createdAt;
        this.essayType = essayType;
        this.title = title;
    }
}
