package com.example.solo_leveling.api;

import com.example.solo_leveling.models.GeminiRequest;
import com.example.solo_leveling.models.GeminiResponse;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.POST;
import retrofit2.http.Query;

public interface GeminiAPI {
    // endpoint for Generative Language generateContent (path may change; check docs)
    @POST("v1beta/models/gemini-1.5-flash:generateContent")
    Call<GeminiResponse> generate(
            @Query("key") String apiKey,
            @Body GeminiRequest request
    );
}
