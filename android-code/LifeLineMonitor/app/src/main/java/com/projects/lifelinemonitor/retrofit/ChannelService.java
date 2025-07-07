package com.projects.lifelinemonitor.retrofit;

import com.projects.lifelinemonitor.models.ChannelSnapshot;
import com.projects.lifelinemonitor.models.FieldValue;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;

public interface ChannelService {

    /* Whole snapshot */
    @GET("api/channel/get_fields.php")
    Call<ChannelSnapshot> getChannelSnapshot(
            @Query("id")    String uuid,
            @Query("os")    Integer osFlag // pass 1 for timestamps, null for plain
    );

    /* Single field */
    @GET("api/channel/get_fields.php")
    Call<FieldValue> getSingleField(
            @Query("id")    String uuid,
            @Query("field") String fieldName,
            @Query("os")    Integer osFlag // 1 for timestamps
    );
}
