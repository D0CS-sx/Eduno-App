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
        String prompt = buildPrompt(selectedNotes, totalMarks, teacherName, studentName);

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
                    return formatResponse(result);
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
     * Builds a clean and instructional prompt for generating a professional test.
     */
    private String buildPrompt(List<String> selectedNotes, int totalMarks, String teacherName, String studentName) {
        StringBuilder sb = new StringBuilder();
        sb.append("You are an educational test creator.\n");
        sb.append("Generate a structured, professional test based on the following notes:\n\n");
        for (String note : selectedNotes) {
            sb.append("• ").append(note).append("\n");
        }

        sb.append("\n--- TEST REQUIREMENTS ---\n");
        sb.append("- Total Marks: ").append(totalMarks).append("\n");
        sb.append("- Include both short and long questions with mark allocations.\n");
        sb.append("- Use a clear layout:\n");
        sb.append("  Section A: Short Questions\n");
        sb.append("  Section B: Long/Structured Questions\n");
        sb.append("- Show marks in brackets at the end of each question.\n");
        sb.append("- Do not include any unnecessary formatting or markdown symbols.\n");
        sb.append("- Format like a real test paper, example:\n");
        sb.append("\nExample Format:\n");
        sb.append("--------------------------------------------------\n");
        sb.append("Test: [Topic Name]\nTeacher: ").append(teacherName).append("\nStudent: ").append(studentName).append("\n\n");
        sb.append("Section A: Short Questions\n1. Question text (2 marks)\n\n");
        sb.append("Section B: Long Questions\n4. Question text (10 marks)\n--------------------------------------------------\n");
        sb.append("\nNow, generate the final test.\n");

        return sb.toString();
    }

    /**
     * Formats the AI response for clean display and extraction.
     */
    private String formatResponse(String response) {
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
            // Response might not be JSON — ignore and continue
        }

        // --- Clean formatting ---
        String cleaned = response
                .replaceAll("(?i)\\{?\\s*\"?reply\"?\\s*:?\\s*\"?", "")
                .replaceAll("}+$", "")
                .replaceAll("```[a-zA-Z]*", "")
                .replaceAll("```", "")
                .replaceAll("\\\\n", "\n");

        // Remove Markdown bold/italics
        cleaned = cleaned
                .replaceAll("\\*\\*(.*?)\\*\\*", "$1")
                .replaceAll("\\*(.*?)\\*", "$1");

        // Remove markdown headers (#)
        cleaned = cleaned.replaceAll("(?m)^#+\\s*", "");

        // Clean extra placeholders
        cleaned = cleaned.replace("[Teacher]", "")
                .replace("[Name]", "")
                .replace("Teacher: Teacher", "")
                .replace("Student: Name", "");

        // Normalize question numbering
        cleaned = cleaned.replaceAll("(?m)^\\s*(\\d+)\\)\\s*", "$1. ");
        cleaned = cleaned.replaceAll("(?m)^\\s*(Q\\d+)\\s*[:.-]?\\s*", "$1. ");

        // Ensure marks at end e.g. "(2 marks)"
        cleaned = cleaned.replaceAll("(?m)^\\(?(\\d+)\\s*marks?\\)?\\s*(.*)", "$2 ($1 marks)");

        // Remove duplicated blank lines and tidy spacing
        cleaned = cleaned.replaceAll("[ \\t]+", " ").replaceAll("\\n{3,}", "\n\n").trim();

        // Add neat header/footer for a test-like structure
        if (!cleaned.startsWith("Test:")) {
            cleaned = "--------------------------------------------------\n"
                    + "Generated Test Paper\n"
                    + "--------------------------------------------------\n\n"
                    + cleaned
                    + "\n\n--------------------------------------------------\nEnd of Test\n--------------------------------------------------";
        }

        return cleaned;
    }
}

