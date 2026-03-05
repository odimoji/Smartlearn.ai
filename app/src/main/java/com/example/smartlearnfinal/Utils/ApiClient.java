package com.example.smartlearnfinal.Utils;

import java.util.concurrent.TimeUnit;
import okhttp3.OkHttpClient;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class ApiClient {
    private static Retrofit retrofit;

    public static Retrofit getRetrofitInstance() {
        if (retrofit == null) {
            OkHttpClient client = new OkHttpClient.Builder()
                    .connectTimeout(60, TimeUnit.SECONDS)  // Connection timeout
                    .readTimeout(60, TimeUnit.SECONDS)     // Read timeout
                    .writeTimeout(60, TimeUnit.SECONDS)    // Write timeout
                    .retryOnConnectionFailure(true)        // Enable retry on failure
                    .build();

            retrofit = new Retrofit.Builder()
                    .baseUrl("https://api.openai.com/") // Base URL
                    .addConverterFactory(GsonConverterFactory.create())
                    .client(client)  // Attach custom OkHttpClient
                    .build();
        }
        return retrofit;
    }
}
