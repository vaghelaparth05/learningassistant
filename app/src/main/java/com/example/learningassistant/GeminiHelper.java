package com.example.learningassistant;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

interface GeminiCallback {
    void onSuccess(String result);
    void onFailure(String error);
}

public class GeminiHelper {
    private static final String API_KEY = "AIzaSyDCZ7-RHOnNF-p_UJ9ijykDLOlsYitHhEY";
    private static final String URL = "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent";
    private final OkHttpClient client = new OkHttpClient();

    public void askGemini(String prompt, GeminiCallback callback) {
        try {
            JSONObject textPart = new JSONObject();
            textPart.put("text", prompt);

            JSONArray parts = new JSONArray();
            parts.put(textPart);

            JSONObject content = new JSONObject();
            content.put("parts", parts);

            JSONArray contents = new JSONArray();
            contents.put(content);

            JSONObject bodyJson = new JSONObject();
            bodyJson.put("contents", contents);

            RequestBody body = RequestBody.create(
                    bodyJson.toString(),
                    MediaType.parse("application/json")
            );

            Request request = new Request.Builder()
                    .url(URL)
                    .addHeader("x-goog-api-key", API_KEY)
                    .addHeader("Content-Type", "application/json")
                    .post(body)
                    .build();

            client.newCall(request).enqueue(new Callback() {
                @Override
                public void onFailure(Call call, IOException e) {
                    callback.onFailure("Failed to connect to the LLM API.");
                }

                @Override
                public void onResponse(Call call, Response response) throws IOException {
                    if (!response.isSuccessful()) {
                        callback.onFailure("LLM request failed. Code: " + response.code());
                        return;
                    }

                    String responseText = response.body().string();

                    try {
                        JSONObject json = new JSONObject(responseText);
                        JSONArray candidates = json.getJSONArray("candidates");
                        JSONObject first = candidates.getJSONObject(0);
                        JSONObject content = first.getJSONObject("content");
                        JSONArray parts = content.getJSONArray("parts");
                        String answer = parts.getJSONObject(0).getString("text");
                        callback.onSuccess(answer.trim());
                    } catch (Exception e) {
                        callback.onFailure("Could not read the LLM response.");
                    }
                }
            });

        } catch (Exception e) {
            callback.onFailure("Could not create the LLM request.");
        }
    }
}