package com.example.essayassistant.ui;

import android.Manifest;
import android.app.ProgressDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.provider.MediaStore;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.example.essayassistant.R;
import com.example.essayassistant.db.AppDatabase;
import com.example.essayassistant.model.CorrectionResult;
import com.example.essayassistant.model.EssayRecord;
import com.example.essayassistant.network.EssayApiService;
import com.example.essayassistant.network.NetworkClient;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.mlkit.vision.common.InputImage;
import com.google.mlkit.vision.text.TextRecognition;
import com.google.mlkit.vision.text.TextRecognizer;
import com.google.mlkit.vision.text.chinese.ChineseTextRecognizerOptions;

import java.net.SocketTimeoutException;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class EssayInputActivity extends AppCompatActivity {

    private EditText etEssayInput;
    private EditText etEssayTitle;
    private Spinner spinnerGrade;
    private Button btnSubmit;
    private Button btnCamera;
    private RadioButton rbChinese;
    private RadioButton rbEnglish;
    
    // 默认作文类型：0=语文, 1=英语
    private int currentEssayType = 0;

    private final Gson gson = new Gson();

    // 注册“请求权限”的回调
    private final ActivityResultLauncher<String> requestPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
                if (isGranted) {
                    launchCamera();
                } else {
                    Toast.makeText(this, "需要相机权限才能拍照识别", Toast.LENGTH_SHORT).show();
                }
            });

    // 注册“拍照”的回调
    private final ActivityResultLauncher<Intent> takePictureLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    Bundle extras = result.getData().getExtras();
                    if (extras != null) {
                        Bitmap imageBitmap = (Bitmap) extras.get("data");
                        if (imageBitmap != null) {
                            recognizeText(imageBitmap);
                        }
                    }
                }
            });

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_essay_input);

        // 获取传递的作文类型
        currentEssayType = getIntent().getIntExtra("essay_type", 0);

        // 设置 Toolbar
        androidx.appcompat.widget.Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
            // 动态设置标题
            getSupportActionBar().setTitle(currentEssayType == 1 ? "英语作文批改" : "语文作文批改");
        }

        etEssayInput = findViewById(R.id.etEssayInput);
        etEssayTitle = findViewById(R.id.etEssayTitle);
        spinnerGrade = findViewById(R.id.spinnerGrade);
        btnSubmit = findViewById(R.id.btnSubmit);
        btnCamera = findViewById(R.id.btnCamera);
        rbChinese = findViewById(R.id.rbChinese);
        rbEnglish = findViewById(R.id.rbEnglish);
        
        // 隐藏 RadioGroup（因为现在由首页入口决定）
        findViewById(R.id.rgEssayType).setVisibility(android.view.View.GONE);

        btnCamera.setOnClickListener(v -> checkPermissionAndCamera());

        btnSubmit.setOnClickListener(v -> {
            String essayText = etEssayInput.getText().toString().trim();
            if (TextUtils.isEmpty(essayText)) {
                Toast.makeText(this, "请输入作文内容", Toast.LENGTH_SHORT).show();
                return;
            }
            // 获取额外信息
            String title = etEssayTitle.getText().toString().trim();
            String grade = spinnerGrade.getSelectedItem().toString();

            if (TextUtils.isEmpty(title)) {
                Toast.makeText(this, "请输入作文题目", Toast.LENGTH_SHORT).show();
                return;
            }

            // 使用传入的类型
            boolean isEnglish = (currentEssayType == 1);
            submitEssay(essayText, title, grade, isEnglish);
        });
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }

    /**
     * 检查权限并启动相机
     */
    private void checkPermissionAndCamera() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                == PackageManager.PERMISSION_GRANTED) {
            launchCamera();
        } else {
            requestPermissionLauncher.launch(Manifest.permission.CAMERA);
        }
    }

    /**
     * 启动系统相机
     */
    private void launchCamera() {
        Intent takePictureIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        if (takePictureIntent.resolveActivity(getPackageManager()) != null) {
            takePictureLauncher.launch(takePictureIntent);
        } else {
            Toast.makeText(this, "未找到相机应用", Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * 使用 ML Kit 识别图片中的文字 (中文)
     */
    private void recognizeText(Bitmap bitmap) {
        InputImage image = InputImage.fromBitmap(bitmap, 0);

        // 使用中文识别器
        TextRecognizer recognizer = TextRecognition.getClient(new ChineseTextRecognizerOptions.Builder().build());

        Toast.makeText(this, "正在识别...", Toast.LENGTH_SHORT).show();

        recognizer.process(image)
                .addOnSuccessListener(visionText -> {
                    String resultText = visionText.getText();
                    if (!TextUtils.isEmpty(resultText)) {
                        // 追加到输入框
                        String current = etEssayInput.getText().toString();
                        if (!TextUtils.isEmpty(current)) {
                            etEssayInput.setText(current + "\n" + resultText);
                        } else {
                            etEssayInput.setText(resultText);
                        }
                        etEssayInput.setSelection(etEssayInput.getText().length());
                    } else {
                        Toast.makeText(this, "未识别到文字", Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "识别失败：" + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    /**
     * 提交作文 -> 调用大模型
     */
    private void submitEssay(String essayText, String title, String grade, boolean isEnglish) {
        JsonObject root = new JsonObject();
        root.addProperty("model", "qwen-plus");

        JsonObject input = new JsonObject();
        input.addProperty("prompt", buildPrompt(essayText, title, grade, isEnglish));
        root.add("input", input);

        EssayApiService api = NetworkClient.getApiService();

        // 显示加载框
        ProgressDialog progressDialog = new ProgressDialog(this);
        progressDialog.setMessage("AI 正在认真批改中，请稍候...");
        progressDialog.setCancelable(false);
        progressDialog.show();

        api.generateText(root).enqueue(new Callback<JsonObject>() {

            @Override
            public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                if (progressDialog != null && progressDialog.isShowing()) {
                    progressDialog.dismiss();
                }
                if (!response.isSuccessful() || response.body() == null) {
                    Toast.makeText(EssayInputActivity.this,
                            "请求失败：" + response.code(),
                            Toast.LENGTH_SHORT).show();
                    return;
                }

                try {
                    JsonObject body = response.body();
                    JsonObject output = body.getAsJsonObject("output");
                    String text = output != null && output.has("text")
                            ? output.get("text").getAsString()
                            : "";

                    // 清洗 JSON（防止 ```json 包裹）
                    String cleaned = cleanJson(text);

                    // 尝试解析
                    CorrectionResult parsed = gson.fromJson(cleaned, CorrectionResult.class);

                    // === 写入数据库（子线程） ===
                    saveToDatabase(essayText, cleaned, title);

                    // 跳转结果页
                    Intent intent = new Intent(EssayInputActivity.this, ResultActivity.class);
                    intent.putExtra("parsed", parsed);
                    intent.putExtra("raw_text", cleaned);
                    startActivity(intent);

                } catch (Exception e) {
                    Toast.makeText(EssayInputActivity.this,
                            "解析失败：" + e.getMessage(),
                            Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<JsonObject> call, Throwable t) {
                if (progressDialog != null && progressDialog.isShowing()) {
                    progressDialog.dismiss();
                }
                if (t instanceof SocketTimeoutException) {
                    Toast.makeText(EssayInputActivity.this,
                            "AI 思考时间较长，请求超时，请重试",
                            Toast.LENGTH_LONG).show();
                } else {
                    Toast.makeText(EssayInputActivity.this,
                            "网络错误：" + t.getMessage(),
                            Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    /**
     * 写入 Room 数据库（必须子线程）
     */
    private void saveToDatabase(String essayText, String resultJson, String title) {
        new Thread(() -> {
            EssayRecord record = new EssayRecord(
                    essayText,
                    resultJson,
                    System.currentTimeMillis(),
                    currentEssayType,
                    title
            );
            AppDatabase.getInstance(this)
                    .essayDao()
                    .insert(record);
        }).start();
    }

    /**
     * 构造 Prompt
     */
    private String buildPrompt(String essayText, String title, String grade, boolean isEnglish) {
        String titlePart = TextUtils.isEmpty(title) ? "" : "题目：《" + title + "》\n";
        String gradePart = "学生年级：" + grade + "\n";
        String extraInfo = titlePart + gradePart;

        if (isEnglish) {
            return "You are an English essay correction teacher. " +
                    "Please evaluate the following essay strictly based on the student's grade level (" + grade + "). " +
                    "Return a JSON object (no extra text) with the following structure:\n"
                    + "{\n"
                    + "  \"语法错别字\": \"(Point out grammar and spelling errors...)\",\n"
                    + "  \"语句通顺度\": \"(Evaluate fluency and coherence...)\",\n"
                    + "  \"内容逻辑\": \"(Analyze content and logic...)\",\n"
                    + "  \"风格与词汇\": \"(Assess vocabulary richness and style...)\",\n"
                    + "  \"语法得分\": 0-100,\n"
                    + "  \"通顺得分\": 0-100,\n"
                    + "  \"逻辑得分\": 0-100,\n"
                    + "  \"文采得分\": 0-100,\n"
                    + "  \"综合评分与总评\": {\"分数\": 0-100, \"总评\": \"...\"},\n"
                    + "  \"改写示例\": \"(Provide a polished version of the essay)\",\n"
                    + "  \"完整原文反馈\": \"(Your specific comments in Chinese)\"\n"
                    + "}\n\n"
                    + extraInfo
                    + "Student Essay:\n" + essayText;
        } else {
            return "你是一名中文作文批改老师。请根据学生的年级（" + grade + "）进行针对性批改。" +
                    "请严格返回 JSON（不要任何额外文字）：\n"
                    + "{\n"
                    + "  \"语法错别字\": \"...\",\n"
                    + "  \"语句通顺度\": \"...\",\n"
                    + "  \"内容逻辑\": \"...\",\n"
                    + "  \"风格与词汇\": \"...\",\n"
                    + "  \"语法得分\": 0-100,\n"
                    + "  \"通顺得分\": 0-100,\n"
                    + "  \"逻辑得分\": 0-100,\n"
                    + "  \"文采得分\": 0-100,\n"
                    + "  \"综合评分与总评\": {\"分数\": 0-100, \"总评\": \"...\"},\n"
                    + "  \"改写示例\": \"...\",\n"
                    + "  \"完整原文反馈\": \"...\"\n"
                    + "}\n\n"
                    + extraInfo
                    + "学生作文如下：\n" + essayText;
        }
    }

    /**
     * 清洗模型输出中的 ```json 包裹
     */
    private String cleanJson(String text) {
        if (TextUtils.isEmpty(text)) return "";
        String s = text.replace("```json", "")
                .replace("```", "")
                .trim();
        int l = s.indexOf('{');
        int r = s.lastIndexOf('}');
        if (l >= 0 && r > l) {
            return s.substring(l, r + 1);
        }
        return s;
    }
}
