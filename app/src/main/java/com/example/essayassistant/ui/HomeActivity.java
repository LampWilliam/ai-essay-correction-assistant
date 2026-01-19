package com.example.essayassistant.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.example.essayassistant.R;

public class HomeActivity extends AppCompatActivity {

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        // 退出登录
        findViewById(R.id.ivLogout).setOnClickListener(v -> {
            // 返回登录页
            Intent intent = new Intent(this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish();
        });

        // 卡片点击事件
        // 语文批改
        findViewById(R.id.cardChinese).setOnClickListener(v -> {
            Intent intent = new Intent(this, EssayInputActivity.class);
            intent.putExtra("essay_type", 0); // 0=语文
            startActivity(intent);
        });

        // 英语批改
        findViewById(R.id.cardEnglish).setOnClickListener(v -> {
            Intent intent = new Intent(this, EssayInputActivity.class);
            intent.putExtra("essay_type", 1); // 1=英语
            startActivity(intent);
        });

        // 历史记录
        findViewById(R.id.cardHistory).setOnClickListener(v -> {
            startActivity(new Intent(this, EssayHistoryActivity.class));
        });
    }
}