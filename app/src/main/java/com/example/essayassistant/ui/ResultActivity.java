package com.example.essayassistant.ui;

import android.graphics.Color;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.example.essayassistant.R;
import com.example.essayassistant.model.CorrectionResult;
import com.github.mikephil.charting.charts.RadarChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.data.RadarData;
import com.github.mikephil.charting.data.RadarDataSet;
import com.github.mikephil.charting.data.RadarEntry;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;
import com.google.gson.Gson;

import io.noties.markwon.Markwon;

import java.util.ArrayList;

public class ResultActivity extends AppCompatActivity {

    // ===== 各分区 =====
    private TextView tvScore;
    private TextView tvScoreContent;
    private RadarChart radarChart; // 雷达图控件

    private TextView tvGrammar;
    private TextView tvFluency;
    private TextView tvLogic;
    private TextView tvStyle;
    private TextView tvRewrite;

    // ===== 原始 JSON（兜底 / 调试）=====
    private TextView tvRawJson;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_result);

        // 设置 Toolbar
        androidx.appcompat.widget.Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }

        bindViews();

        // ===== 取数据 =====
        CorrectionResult parsed =
                (CorrectionResult) getIntent().getSerializableExtra("parsed");
        String rawJson = getIntent().getStringExtra("raw_text");

        // 如果只有 JSON 字符串（比如从历史记录进来），则现场解析
        if (parsed == null && !TextUtils.isEmpty(rawJson)) {
            try {
                parsed = new Gson().fromJson(rawJson, CorrectionResult.class);
            } catch (Exception e) {
                e.printStackTrace(); // 仅记录，后续会按 null 处理
            }
        }

        if (parsed == null && TextUtils.isEmpty(rawJson)) {
            Toast.makeText(this, "没有可显示的结果", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // ===== 优先用结构化结果 =====
        if (parsed != null) {
            fillByParsed(parsed);
        }

        // ===== 原始 JSON 兜底展示 =====
        if (!TextUtils.isEmpty(rawJson)) {
            tvRawJson.setText(rawJson);
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }

    /**
     * 绑定 XML 中的控件（⚠️完全按你给的 XML）
     */
    private void bindViews() {
        tvScore = findViewById(R.id.tvScore);
        tvScoreContent = findViewById(R.id.tvScoreContent);
        radarChart = findViewById(R.id.radarChart);

        tvGrammar = findViewById(R.id.tvGrammar);
        tvFluency = findViewById(R.id.tvFluency);
        tvLogic = findViewById(R.id.tvLogic);
        tvStyle = findViewById(R.id.tvStyle);
        tvRewrite = findViewById(R.id.tvRewrite);

        tvRawJson = findViewById(R.id.tvRawJson);
    }

    /**
     * 用 CorrectionResult 填充 UI
     */
    private void fillByParsed(CorrectionResult result) {
        // 初始化 Markwon
        Markwon markwon = Markwon.create(this);

        // ===== 评分 =====
        tvScore.setText("综合评分：" + result.getTotalScore());
        
        // 使用 Markwon 渲染 Markdown
        markwon.setMarkdown(tvScoreContent, result.getScoreText());

        // ===== 填充雷达图 =====
        setupRadarChart(result);

        // ===== 各维度 =====
        tvGrammar.setText(nonNull(result.getGrammar()));
        tvFluency.setText(nonNull(result.getFluency()));
        tvLogic.setText(nonNull(result.getLogic()));
        tvStyle.setText(nonNull(result.getStyle()));
        
        // 改写示例也可能包含 Markdown
        markwon.setMarkdown(tvRewrite, nonNull(result.getRewrite()));
    }

    private String nonNull(String s) {
        return s == null ? "" : s;
    }

    /**
     * 配置并填充雷达图
     */
    private void setupRadarChart(CorrectionResult result) {
        if (radarChart == null) return;

        ArrayList<RadarEntry> entries = new ArrayList<>();
        entries.add(new RadarEntry(result.getGrammarScore()));
        entries.add(new RadarEntry(result.getFluencyScore()));
        entries.add(new RadarEntry(result.getLogicScore()));
        entries.add(new RadarEntry(result.getStyleScore()));
        entries.add(new RadarEntry(result.getTotalScore()));

        RadarDataSet dataSet = new RadarDataSet(entries, "能力维度");
        int blueColor = ContextCompat.getColor(this, R.color.blue_700);
        dataSet.setColor(blueColor);
        dataSet.setFillColor(blueColor);
        dataSet.setDrawFilled(true);
        dataSet.setFillAlpha(100);
        dataSet.setLineWidth(2f);
        dataSet.setDrawHighlightCircleEnabled(true);
        dataSet.setDrawValues(true);
        dataSet.setValueTextSize(12f);

        RadarData radarData = new RadarData(dataSet);
        radarChart.setData(radarData);

        // 配置坐标轴
        String[] labels = {"语法", "通顺", "逻辑", "文采", "综合"};
        XAxis xAxis = radarChart.getXAxis();
        xAxis.setValueFormatter(new IndexAxisValueFormatter(labels));
        xAxis.setTextSize(14f);
        xAxis.setTextColor(Color.DKGRAY);

        radarChart.getYAxis().setAxisMinimum(0f);
        radarChart.getYAxis().setAxisMaximum(100f);
        radarChart.getYAxis().setDrawLabels(false);

        radarChart.getDescription().setEnabled(false);
        radarChart.getLegend().setEnabled(false);
        radarChart.setWebLineWidth(1f);
        radarChart.setWebColor(Color.LTGRAY);
        radarChart.setWebLineWidthInner(1f);
        radarChart.setWebColorInner(Color.LTGRAY);
        radarChart.setWebAlpha(100);

        // 刷新
        radarChart.invalidate();
    }
}
