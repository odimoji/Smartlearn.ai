package com.example.smartlearnfinal.Controller;

import com.example.smartlearnfinal.Model.OpenAIRequest;
import com.example.smartlearnfinal.Model.OpenAIResponse;
import com.example.smartlearnfinal.Utils.ApiClient;

import retrofit2.Call;
import retrofit2.Retrofit;
import retrofit2.http.Body;
import retrofit2.http.Headers;
import retrofit2.http.POST;

public interface OpenAIAPI {

    @Headers({
            "Content-Type: application/json",
            "Authorization: Bearer YOUR_OPENAI_API_KEY"
    })
    @POST("v1/chat/completions")
    Call<OpenAIResponse> getChatResponse(@Body OpenAIRequest request);

    /**
     * Static method to get an instance of OpenAIAPI with timeout handling.
     */
    static OpenAIAPI create() {
        Retrofit retrofit = ApiClient.getRetrofitInstance();
        return retrofit.create(OpenAIAPI.class);
    }
}
