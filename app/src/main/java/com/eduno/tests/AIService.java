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
        String prompt = buildPrompt(selectedNotes, totalMarks);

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

    public String generateChallengeContent(List<String> selectedNotes, int questionCount) {
        String prompt = buildChallengePrompt(selectedNotes, questionCount);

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
                    return formatChallengeResponse(result);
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

    private String buildChallengePrompt(List<String> selectedNotes, int questionCount) {
        StringBuilder sb = new StringBuilder();
        sb.append("You are an educational challenge creator.\n");
        sb.append("Generate a multiple-choice quiz based on the following notes:\n\n");
        for (String note : selectedNotes) {
            sb.append("• ").append(note).append("\n");
        }

        sb.append("\n--- QUIZ REQUIREMENTS ---\n");
        sb.append("- Generate exactly ").append(questionCount).append(" multiple-choice questions.\n");
        sb.append("- Each question must have exactly 4 options (A, B, C, D).\n");
        sb.append("- Indicate the correct answer for each question using the format 'Answer: [letter]'.\n");
        sb.append("- Do not include any extra text or explanations outside of the questions.\n");
        sb.append("- Ensure the response contains only the questions and answers, following the format strictly.\n");
        sb.append("\nExample Format:\n");
        sb.append("1. What is the capital of France?\n");
        sb.append("A) Berlin\n");
        sb.append("B) Madrid\n");
        sb.append("C) Paris\n");
        sb.append("D) Rome\n");
        sb.append("Answer: C\n\n");
        sb.append("2. Which planet is known as the Red Planet?\n");
        sb.append("A) Venus\n");
        sb.append("B) Mars\n");
        sb.append("C) Jupiter\n");
        sb.append("D) Saturn\n");
        sb.append("Answer: B\n");
        sb.append("\nNow, generate the final quiz.\n");

        return sb.toString();
    }


    private String buildPrompt(List<String> selectedNotes, int totalMarks) {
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
        sb.append("Test: [Topic Name]\n\n");
        sb.append("Section A: Short Questions\n1. Question text (2 marks)\n\n");
        sb.append("Section B: Long Questions\n4. Question text (10 marks)\n--------------------------------------------------\n");
        sb.append("\nNow, generate the final test.\n");

        return sb.toString();
    }

    private String formatChallengeResponse(String response) {
        try {
            JSONObject jsonObject = new JSONObject(response);
            if (jsonObject.has("reply")) {
                return jsonObject.getString("reply").trim();
            }
            if (jsonObject.has("choices")) {
                JSONArray choices = jsonObject.getJSONArray("choices");
                if (choices.length() > 0) {
                    JSONObject choice = choices.getJSONObject(0);
                    if (choice.has("message")) {
                        return choice.getJSONObject("message").optString("content", "").trim();
                    } else if (choice.has("text")) {
                        return choice.optString("text", "").trim();
                    }
                }
            }
        } catch (Exception e) {
            Log.e("AIService", "Error parsing challenge response JSON", e);
        }
        return response.trim();
    }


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
            // Not JSON — ignore
        }

        // --- Safe text cleanup ---
        String cleaned = response
                .replaceAll("(?i)\\{?\\s*\\\"?reply\\\"?\\s*:?\\s*\\\"?", "")
                .replaceAll("\\}+\\s*$", "")
                .replaceAll("```[a-zA-Z]*", "")
                .replaceAll("```", "")
                .replaceAll("\\\\n", "\n");

        // Remove bold/italic Markdown
        cleaned = cleaned
                .replaceAll("\\*\\*(.*?)\\*\\*", "$1")
                .replaceAll("\\*(.*?)\\*", "$1");

        // Remove markdown headers
        cleaned = cleaned.replaceAll("(?m)^#+\\s*", "");

        // Remove placeholders
        cleaned = cleaned.replace("[Teacher]", "")
                .replace("[Name]", "")
                .replace("Teacher: Teacher", "")
                .replace("Student: Name", "");

        // Normalize numbering and marks
        cleaned = cleaned.replaceAll("(?m)^\\s*(\\d+)\\)\\s*", "$1. ");
        cleaned = cleaned.replaceAll("(?m)^\\s*(Q\\d+)\\s*[:.-]?\\s*", "$1. ");
        cleaned = cleaned.replaceAll("(?m)^\\(?(\\d+)\\s*marks?\\)?\\s*(.*)", "$2 ($1 marks)");

        // Clean up whitespace
        cleaned = cleaned.replaceAll("[ \\t]+", " ")
                .replaceAll("\\n{3,}", "\n\n")
                .trim();

        // Add neat header/footer and section separators
        cleaned = cleaned
                .replaceAll("(?m)^Section A: Short Questions", "Section A: Short Questions\n--------------------------------------------------")
                .replaceAll("(?m)^Section B: Long Questions", "Section B: Long Questions\n--------------------------------------------------")
                .replaceAll("(?m)\\n(\\d+\\.)", "\n\n$1"); // extra spacing between questions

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
