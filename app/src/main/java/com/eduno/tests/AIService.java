package com.eduno.tests;

import android.util.Log;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.IOException;
import java.util.List;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class AIService {

    private static final String BACKEND_URL = "https://eduno-app.onrender.com/openai";
    private static final MediaType JSON = MediaType.parse("application/json; charset=utf-8");
    private final OkHttpClient client = new OkHttpClient();

    /**
     * Sends a prompt to the backend and returns the formatted response.
     */
    public String getAIResponse(String prompt, String subject, String testType, String duration, List<String> topics) {
        try {
            JSONObject json = new JSONObject();
            json.put("prompt", buildPrompt(prompt, subject, testType, duration, topics));

            RequestBody body = RequestBody.create(json.toString(), JSON);
            Request request = new Request.Builder().url(BACKEND_URL).post(body).build();

            try (Response response = client.newCall(request).execute()) {
                if (!response.isSuccessful()) throw new IOException("Unexpected code " + response);

                String responseBody = response.body().string();
                Log.d("AIService", "Raw Response: " + responseBody);

                return formatResponse(responseBody);
            }
        } catch (Exception e) {
            Log.e("AIService", "Error: ", e);
            return "An error occurred while communicating with the AI service.";
        }
    }

    /**
     * Builds the test prompt.
     */
    private String buildPrompt(String prompt, String subject, String testType, String duration, List<String> topics) {
        StringBuilder topicList = new StringBuilder();
        for (String topic : topics) {
            topicList.append("- ").append(topic).append("\n");
        }

        return "You are to generate a test paper based on the following details:\n\n"
                + "Student name: _______\n"
                + "Student Number: _______\n"
                + "Date: _____________\n"
                + "Subject: " + subject + "\n"
                + "Test Duration: " + duration + "\n"
                + "Teacher: _____________\n\n"
                + "Test Type: " + testType + "\n"
                + "Topics to include:\n" + topicList
                + "\nInstructions: " + prompt + "\n\n"
                + "Make sure the questions are numbered clearly and formatted neatly.";
    }

    /**
     * Cleans and formats the AI response to remove extra characters or code block markers.
     */
    private String formatResponse(String response) {
        if (response == null) return "";

        String cleaned = response
                // Remove { "reply": or similar JSON fragments safely
                .replaceAll("(?i)\\{?\\s*\\\"?reply\\\"?\\s*:?\\s*\\\"?", "")
                // Remove stray closing braces at the end
                .replaceAll("\\}+\\s*$", "")
                // Remove code block markers
                .replaceAll("```[a-zA-Z]*", "")
                .replaceAll("```", "")
                // Convert escaped \n to real newlines
                .replaceAll("\\\\n", "\n");

        cleaned = cleaned.trim();

        // Try to unwrap JSON arrays or objects if present
        try {
            if (cleaned.startsWith("[")) {
                JSONArray jsonArray = new JSONArray(cleaned);
                StringBuilder builder = new StringBuilder();
                for (int i = 0; i < jsonArray.length(); i++) {
                    builder.append(jsonArray.getString(i)).append("\n\n");
                }
                cleaned = builder.toString();
            } else if (cleaned.startsWith("{")) {
                JSONObject jsonObject = new JSONObject(cleaned);
                cleaned = jsonObject.optString("reply", cleaned);
            }
        } catch (Exception e) {
            Log.w("AIService", "Response not JSON, returning plain text.");
        }

        return cleaned.trim();
    }
}
