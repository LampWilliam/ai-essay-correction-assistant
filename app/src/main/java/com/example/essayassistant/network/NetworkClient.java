package com.example.essayassistant.network;

import com.example.essayassistant.BuildConfig;

import java.util.concurrent.TimeUnit;

import okhttp3.Interceptor;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

/**
 * NetworkClient
 * 作用：
 * 1. 统一创建 Retrofit
 * 2. 自动添加通义千问 API Key
 * 3. 对外只暴露 getApiService()
 */
public class NetworkClient {

    // ✅ 通义千问 DashScope 文本生成接口前缀
    private static final String BASE_URL =
            "https://dashscope.aliyuncs.com/api/v1/services/aigc/text-generation/";

    private static Retrofit retrofit;

    /**
     * 对外唯一入口：获取 EssayApiService
     */
    public static EssayApiService getApiService() {
        if (retrofit == null) {
            retrofit = buildRetrofit();
        }
        return retrofit.create(EssayApiService.class);
    }

    /**
     * 构建 Retrofit
     */
    private static Retrofit buildRetrofit() {
        OkHttpClient client = buildOkHttpClient();

        return new Retrofit.Builder()
                .baseUrl(BASE_URL) // ⚠️ 必须以 / 结尾
                .client(client)
                .addConverterFactory(GsonConverterFactory.create())
                .build();
    }

    /**
     * 构建 OkHttpClient（日志 + 鉴权）
     */
    private static OkHttpClient buildOkHttpClient() {

        // 日志拦截器（开发阶段非常重要）
        HttpLoggingInterceptor logging = new HttpLoggingInterceptor();
        logging.setLevel(BuildConfig.DEBUG
                ? HttpLoggingInterceptor.Level.BODY
                : HttpLoggingInterceptor.Level.NONE);

        // 鉴权拦截器：自动加 Authorization
        Interceptor authInterceptor = chain -> {
            Request original = chain.request();
            Request request = original.newBuilder()
                    .header("Authorization", "Bearer " + BuildConfig.DASHSCOPE_API_KEY)
                    .header("Content-Type", "application/json")
                    .build();
            return chain.proceed(request);
        };

        return new OkHttpClient.Builder()
                .addInterceptor(authInterceptor)
                .addInterceptor(logging)
                .connectTimeout(30, TimeUnit.SECONDS) // 连接超时 30s
                .readTimeout(120, TimeUnit.SECONDS)   // 读取超时 120s (大模型生成较慢)
                .writeTimeout(30, TimeUnit.SECONDS)   // 写入超时 30s
                .build();
    }
}
