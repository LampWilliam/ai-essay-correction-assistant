package com.example.essayassistant.network;

import com.google.gson.JsonObject;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.Headers;
import retrofit2.http.POST;

public interface EssayApiService {

    @Headers("Content-Type: application/json")
    @POST("generation") // baseUrl + generation
    Call<JsonObject> generateText(@Body JsonObject body);
}
