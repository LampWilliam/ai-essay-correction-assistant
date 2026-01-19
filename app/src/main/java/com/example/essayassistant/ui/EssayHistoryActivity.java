package com.example.essayassistant.ui;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.essayassistant.R;
import com.example.essayassistant.db.AppDatabase;
import com.example.essayassistant.model.EssayRecord;

import com.google.android.material.tabs.TabLayout;

import java.util.List;

public class EssayHistoryActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private EssayHistoryAdapter adapter;
    private TabLayout tabLayout;
    
    // 当前筛选类型：0=语文, 1=英语
    private int currentFilterType = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_essay_history);

        // 设置 Toolbar
        androidx.appcompat.widget.Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }

        recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        
        tabLayout = findViewById(R.id.tabLayout);
        tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                currentFilterType = tab.getPosition(); // 0 或 1
                loadData();
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {}

            @Override
            public void onTabReselected(TabLayout.Tab tab) {}
        });

        loadData();
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }

    private void loadData() {
        new Thread(() -> {
            List<EssayRecord> list =
                    AppDatabase.getInstance(this)
                            .essayDao()
                            .getByTypeOrderByTimeDesc(currentFilterType);

            runOnUiThread(() -> {
                if (adapter == null) {
                    adapter = new EssayHistoryAdapter(
                            this,
                            list,
                            record -> {
                                Intent intent = new Intent(
                                        this,
                                        ResultActivity.class
                                );
                                intent.putExtra("raw_text", record.resultJson);
                                startActivity(intent);
                            }
                    );
                    recyclerView.setAdapter(adapter);
                } else {
                    // 如果 Adapter 已存在，更新数据（需确保 Adapter 有 updateData 方法或重新设置）
                    // 简单起见，这里重新 new 一个 Adapter
                    adapter = new EssayHistoryAdapter(
                            this,
                            list,
                            record -> {
                                Intent intent = new Intent(
                                        this,
                                        ResultActivity.class
                                );
                                intent.putExtra("raw_text", record.resultJson);
                                startActivity(intent);
                            }
                    );
                    recyclerView.setAdapter(adapter);
                }
            });
        }).start();
    }
}
