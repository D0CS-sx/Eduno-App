package com.eduno.repository;

import androidx.annotation.NonNull;

import com.eduno.model.Challenge;
import com.eduno.model.Note;
import com.eduno.network.OpenAIService;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.util.List;

import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.RequestBody;
import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;
import timber.log.Timber;

public class OpenAIRepository {

    private static final String OPENAI_API_KEY = "YOUR_API_KEY";
    private static final String OPENAI_BASE_URL = "https://api.openai.com/";

    private final OpenAIService openAIService;

    public interface ChallengeCallback {
        void onChallengeLoaded(Challenge challenge);
        void onError(String message);
    }

    public OpenAIRepository() {
        OkHttpClient.Builder httpClient = new OkHttpClient.Builder();
        httpClient.addInterceptor(chain -> {
            okhttp3.Request original = chain.request();
            okhttp3.Request request = original.newBuilder()
                    .header("Authorization", "Bearer " + OPENAI_API_KEY)
                    .method(original.method(), original.body())
                    .build();
            return chain.proceed(request);
        });

        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(OPENAI_BASE_URL)
                .addConverterFactory(GsonConverterFactory.create())
                .client(httpClient.build())
                .build();

        openAIService = retrofit.create(OpenAIService.class);
    }

    public void generateChallenge(List<Note> notes, ChallengeCallback callback) {
        String prompt = buildPrompt(notes);
        RequestBody body = createRequestBody(prompt);

        openAIService.generateChallenge(body).enqueue(new Callback<ResponseBody>() {
            @Override
            public void onResponse(@NonNull Call<ResponseBody> call, @NonNull Response<ResponseBody> response) {
                if (response.isSuccessful() && response.body() != null) {
                    try {
                        String responseString = response.body().string();
                        Challenge challenge = parseChallengeFromResponse(responseString);
                        callback.onChallengeLoaded(challenge);
                    } catch (IOException | JSONException e) {
                        Timber.e(e, "Failed to parse challenge response");
                        callback.onError("Failed to parse challenge response");
                    }
                } else {
                    String errorBody = "Unknown error";
                    if (response.errorBody() != null) {
                        try {
                            errorBody = response.errorBody().string();
                        } catch (IOException e) {
                            Timber.e(e, "Failed to read error body");
                        }
                    }
                    Timber.e("Failed to generate challenge. Code: %d, Body: %s", response.code(), errorBody);
                    callback.onError("Failed to generate challenge: " + response.message());
                }
            }

            @Override
            public void onFailure(@NonNull Call<ResponseBody> call, @NonNull Throwable t) {
                Timber.e(t, "Failed to generate challenge");
                callback.onError(t.getMessage());
            }
        });
    }

    private String buildPrompt(List<Note> notes) {
        StringBuilder notesContent = new StringBuilder();
        for (Note note : notes) {
            notesContent.append(note.getContent()).append("\n\n");
        }

        return "Create a Duolingo-style challenge from the following notes. " +
                "The challenge should be a question and a short answer. " +
                "Format the response as: Question|Answer\n\n" +
                "Notes:\n" + notesContent;
    }

    private RequestBody createRequestBody(String prompt) {
        MediaType JSON = MediaType.get("application/json; charset=utf-8");
        JSONObject jsonObject = new JSONObject();
        try {
            jsonObject.put("model", "gpt-3.5-turbo");
            JSONArray messages = new JSONArray();
            JSONObject message = new JSONObject();
            message.put("role", "user");
            message.put("content", prompt);
            messages.put(message);
            jsonObject.put("messages", messages);
        } catch (JSONException e) {
            Timber.e(e, "Failed to create request body");
        }
        return RequestBody.create(jsonObject.toString(), JSON);
    }

    private Challenge parseChallengeFromResponse(String response) throws JSONException {
        JSONObject jsonObject = new JSONObject(response);
        JSONArray choices = jsonObject.getJSONArray("choices");
        JSONObject firstChoice = choices.getJSONObject(0);
        JSONObject message = firstChoice.getJSONObject("message");
        String content = message.getString("content");

        String[] parts = content.split("\\|");
        if (parts.length == 2) {
            return new Challenge(parts[0].trim(), parts[1].trim());
        } else {
            throw new JSONException("Invalid challenge format in response");
        }
    }
}