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
    private static final MediaType JSON = MediaType.get("application/json; charset=utf-8");
    private final OkHttpClient client = new OkHttpClient();

    public String generateTestContent(List<String> selectedNotes, int totalMarks, String teacherName, String studentName) {
        String prompt = buildPrompt(selectedNotes, totalMarks, teacherName);

        try {
            JSONObject json = new JSONObject();
            json.put("prompt", prompt);

            RequestBody body = RequestBody.create(json.toString(), JSON);
            Request request = new Request.Builder()
                    .url(BACKEND_URL)
                    .post(body)
                    .build();

            try (Response response = client.newCall(request).execute()) {
                if (response.isSuccessful() && response.body() != null) {
                    String result = response.body().string();
                    return formatResponse(result, teacherName);
                } else {
                    return "Error: " + response.code() + " - " + response.message();
                }
            }
        } catch (IOException e) {
            Log.e("AIService", "Network error", e);
            return "⚠️ Network error while contacting backend.";
        } catch (Exception e) {
            Log.e("AIService", "Unexpected error", e);
            return "⚠️ Unexpected error: " + e.getMessage();
        }
    }

    /**
     * Builds a clear and structured prompt for generating a professional test.
     */
    private String buildPrompt(List<String> selectedNotes, int totalMarks, String teacherName) {
        StringBuilder sb = new StringBuilder();
        sb.append("You are an educational test creator.\n");
        sb.append("Generate a structured, professional test paper based on the following notes:\n\n");
        for (String note : selectedNotes) {
            sb.append("• ").append(note).append("\n");
        }

        sb.append("\n--- TEST REQUIREMENTS ---\n");
        sb.append("- Total Marks: ").append(totalMarks).append("\n");
        sb.append("- Include short and long questions with mark allocations.\n");
        sb.append("- Divide into Section A (Short Questions) and Section B (Long Questions).\n");
        sb.append("- Show marks in brackets at the end of each question.\n");
        sb.append("- Do not include any markdown, bold symbols, or JSON.\n");
        sb.append("- Format it like a real test paper.\n");
        sb.append("- The teacher’s name is ").append(teacherName == null || teacherName.isEmpty() ? "left blank" : teacherName).append(".\n");
        sb.append("\nNow, generate the final test.\n");

        return sb.toString();
    }

    /**
     * Cleans and formats the AI response for a clean test layout.
     */
    private String formatResponse(String response, String teacherName) {
        try {
            JSONObject jsonObject = new JSONObject(response);
            if (jsonObject.has("choices")) {
                JSONArray choices = jsonObject.getJSONArray("choices");
                if (choices.length() > 0) {
                    JSONObject choice = choices.getJSONObject(0);
                    if (choice.has("message")) {
                        response = choice.getJSONObject("message").optString("content", response);
                    } else if (choice.has("text")) {
                        response = choice.optString("text", response);
                    }
                }
            }
        } catch (Exception ignored) {
            // Response might not be JSON — ignore
        }

        // --- Clean formatting ---
        String cleaned = response
                .replaceAll("(?i)\\{?\\s*\"?reply\"?\\s*:?\\s*\"?", "")
                .replaceAll("}+$", "")
                .replaceAll("```[a-zA-Z]*", "")
                .replaceAll("```", "")
                .replaceAll("\\\\n", "\n");

        // Remove Markdown formatting
        cleaned = cleaned
                .replaceAll("\\*\\*(.*?)\\*\\*", "$1")
                .replaceAll("\\*(.*?)\\*", "$1")
                .replaceAll("(?m)^#+\\s*", "");

        // Clean up placeholders and duplicates
        cleaned = cleaned.replace("[Teacher]", "")
                .replace("[Name]", "")
                .replace("Teacher: Teacher", "")
                .replace("Student: Name", "");

        // Normalize question numbering (1., Q1:, etc.)
        cleaned = cleaned.replaceAll("(?m)^\\s*(\\d+)\\)\\s*", "$1. ");
        cleaned = cleaned.replaceAll("(?m)^\\s*(Q\\d+)[:.-]?\\s*", "$1. ");

        // Normalize marks
        cleaned = cleaned.replaceAll("(?m)^\\(?(\\d+)\\s*marks?\\)?\\s*(.*)", "$2 ($1 marks)");

        // Tidy up spacing and line breaks
        cleaned = cleaned.replaceAll("[ \\t]+", " ")
                .replaceAll("\\n{3,}", "\n\n")
                .trim();

        // --- Build final formatted test layout ---
        StringBuilder formatted = new StringBuilder();
        formatted.append("--------------------------------------------------\n");

        // Add teacher line — blank if not provided
        if (teacherName == null || teacherName.trim().isEmpty()) {
            formatted.append("Teacher: ________________________\n\n");
        } else {
            formatted.append("Teacher: ").append(teacherName).append("\n\n");
        }

        formatted.append(cleaned).append("\n\n");
        formatted.append("--------------------------------------------------\nEnd of Test\n--------------------------------------------------");

        return formatted.toString();
    }
}
