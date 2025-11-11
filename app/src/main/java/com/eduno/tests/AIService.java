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
        sb.append("\nInclude clear, numbered questions with mark allocations.");
        return sb.toString();
    }


    private String formatResponse(String response) {
        try {
            JSONObject jsonObject = new JSONObject(response);
            if (jsonObject.has("choices")) {
                JSONArray choicesArray = jsonObject.getJSONArray("choices");
                if (choicesArray.length() > 0) {
                    JSONObject choice = choicesArray.getJSONObject(0);
                    if (choice.has("message")) {
                        JSONObject message = choice.getJSONObject("message");
                        if (message.has("content")) {
                            response = message.getString("content");
                        }
                    } else if (choice.has("text")) {
                        response = choice.getString("text");
                    }
                }
            }
        } catch (Exception e) {
            // Not JSON — ignore
        }

        String cleaned = response;

        // --- Remove unwanted tokens ---
        cleaned = cleaned
                .replaceAll("\\{?\"?reply\"?:?\\s*\"?", "")   // remove {reply": part
                .replaceAll("}+$", "")                       // remove trailing braces
                .replaceAll("```[a-zA-Z]*", "")              // remove code block markers
                .replaceAll("```", "")
                .replaceAll("\\\\n", "\n");                  // replace escaped newlines

        // --- Preserve bold but remove extra Markdown markers ---
        // Convert **bold** -> just bold markers for PDF rendering if needed
        cleaned = cleaned.replaceAll("\\*\\*(.*?)\\*\\*", "$1");

        // --- Remove single * around text but keep content ---
        cleaned = cleaned.replaceAll("\\*(.*?)\\*", "$1");

        // --- Remove headers (#) but keep text ---
        cleaned = cleaned.replaceAll("^#+\\s*", ""); // removes starting # from lines

        // --- Remove duplicated placeholders ---
        cleaned = cleaned
                .replace("[Teacher]", "")
                .replace("[Name]", "")
                .replace("Teacher: Teacher", "")
                .replace("Student: Name", "");

        // --- Move marks from start to end ---
        cleaned = cleaned.replaceAll("(?m)^\\*\\((\\d+ marks)\\)\\s*(.*)", "$2 ($1)");

        // --- Remove line-start numbers if needed ---
        cleaned = cleaned.replaceAll("(?m)^\\d+\\.\\s*", "");

        // --- Remove instructions at end ---
        int instrIndex = cleaned.lastIndexOf("Instructions");
        if (instrIndex > 0) {
            cleaned = cleaned.substring(0, instrIndex).trim();
        }

        // --- Remove double spaces and multiple newlines ---
        cleaned = cleaned
                .replaceAll("[ \\t]+", " ")
                .replaceAll("\\n{3,}", "\n\n")
                .trim();

        return cleaned;
    }

}
