package com.projects.lifelinemonitor.retrofit;

import com.projects.lifelinemonitor.models.ChannelSnapshot;
import com.projects.lifelinemonitor.models.FieldValue;
import com.projects.lifelinemonitor.models.ThresholdRequest;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.Query;

public interface ChannelService {

    /* Whole snapshot */
    @GET("api/channel/get_fields.php")
    Call<ChannelSnapshot> getChannelSnapshot(
            @Query("id")    String uuid,
            @Query("os")    Integer osFlag, // pass 1 for timestamps, null for plain
            @Query("limit")    Integer limit
    );

    /* Single field */
    @GET("api/channel/get_fields.php")
    Call<FieldValue> getSingleField(
            @Query("id")    String uuid,
            @Query("field") String fieldName,
            @Query("os")    Integer osFlag // 1 for timestamps
    );

    @POST("api/channel/set_fields.php")
    Call<Void> setThresholds(@Body ThresholdRequest request);
}
