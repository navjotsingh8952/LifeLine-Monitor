package com.projects.lifelinemonitor.retrofit;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import com.projects.lifelinemonitor.models.ChannelSnapshot;

import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class RetrofitClient {
    private static Retrofit retrofit;
    private static final String BASE_URL = "https://projectmakerschn.in/";

    public static Retrofit getRetrofitInstance(String baseUrl) {
        return new Retrofit.Builder()
                .baseUrl(baseUrl)
                .addConverterFactory(GsonConverterFactory.create())
                .build();
    }

    public static ChannelService getChannelService() {
        if (retrofit == null) {

            TypeToken<ChannelSnapshot> snapshotToken = new TypeToken<>() {
            };

            Gson gson = new GsonBuilder()
                    .registerTypeAdapter(snapshotToken.getType(), new Gson().getAdapter(snapshotToken))
                    .create();

            retrofit = new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .addConverterFactory(GsonConverterFactory.create(gson))
                    .build();
        }

        return retrofit.create(ChannelService.class);
    }
}

