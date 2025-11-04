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

    // Use your teammate’s backend instead of OpenAI
    private static final String BACKEND_URL = "https://eduno-app.onrender.com/";
    private static final MediaType JSON = MediaType.get("application/json; charset=utf-8");
    private static final MediaType TEXT = MediaType.get("text/plain; charset=utf-8");

    private final OkHttpClient client = new OkHttpClient();

    public String generateTestContent(List<String> selectedNotes, int totalMarks, String teacherName, String studentName) {
        String prompt = buildPrompt(selectedNotes, totalMarks, teacherName, studentName);

        // Try sending as JSON first
        try {
            JSONObject json = new JSONObject();
            json.put("topics", new JSONArray(selectedNotes));
            json.put("totalMarks", totalMarks);
            json.put("teacherName", teacherName);
            json.put("studentName", studentName);

            RequestBody body = RequestBody.create(json.toString(), JSON);
            Request request = new Request.Builder()
                    .url(BACKEND_URL)
                    .post(body)
                    .build();

            try (Response response = client.newCall(request).execute()) {
                if (response.isSuccessful()) {
                    String result = response.body().string();
                    return formatResponse(result);
                } else {
                    Log.w("AIService", "JSON request failed, trying plain text...");
                }
            }
        } catch (Exception e) {
            Log.e("AIService", "JSON send failed: " + e.getMessage());
        }

        // If JSON failed, retry with plain text (fallback)
        try {
            RequestBody textBody = RequestBody.create(prompt, TEXT);
            Request request = new Request.Builder()
                    .url(BACKEND_URL)
                    .post(textBody)
                    .build();

            try (Response response = client.newCall(request).execute()) {
                if (response.isSuccessful()) {
                    String result = response.body().string();
                    return formatResponse(result);
                } else {
                    return "Error: " + response.code() + " - " + response.message();
                }
            }
        } catch (IOException e) {
            Log.e("AIService", "Network error", e);
            return "Error: Network issue while contacting backend.";
        } catch (Exception e) {
            Log.e("AIService", "Unexpected error", e);
            return "Error: " + e.getMessage();
        }
    }

    private String buildPrompt(List<String> selectedNotes, int totalMarks, String teacherName, String studentName) {
        StringBuilder sb = new StringBuilder();
        sb.append("Generate a test based on the following topics:\n\n");
        for (String note : selectedNotes) {
            sb.append("- ").append(note).append("\n");
        }
        sb.append("\nTotal Marks: ").append(totalMarks).append("\n");
        sb.append("Teacher: ").append(teacherName).append("\n");
        if (studentName != null && !studentName.isEmpty()) {
            sb.append("Student: ").append(studentName).append("\n");
        }
        sb.append("\nInclude clear, numbered questions with mark allocations.");
        return sb.toString();
    }

    // ✅ Improved formatter to extract only readable test content
    private String formatResponse(String response) {
        try {
            // Try parsing as JSON
            JSONObject json = new JSONObject(response);

            // Check OpenAI-style JSON: choices → message → content
            if (json.has("choices")) {
                JSONArray choices = json.getJSONArray("choices");
                if (choices.length() > 0) {
                    JSONObject firstChoice = choices.getJSONObject(0);
                    if (firstChoice.has("message")) {
                        JSONObject message = firstChoice.getJSONObject("message");
                        if (message.has("content")) {
                            return message.getString("content").trim();
                        }
                    } else if (firstChoice.has("text")) {
                        // Some backends use 'text' instead of 'message'
                        return firstChoice.getString("text").trim();
                    }
                }
            }

            // If backend returns content directly
            if (json.has("content")) {
                return json.getString("content").trim();
            }

            // Fallback to plain text if no known JSON structure
            return response.trim();

        } catch (Exception e) {
            // Not valid JSON — treat as plain text
            return response.trim();
        }
    }
}
