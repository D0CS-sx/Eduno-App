package com.eduno.network;

import com.eduno.model.Challenge;
import com.eduno.model.Note;

import java.util.List;

import okhttp3.RequestBody;
import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.POST;

public interface OpenAIService {

    @POST("v1/chat/completions")
    Call<ResponseBody> generateChallenge(@Body RequestBody body);

}
