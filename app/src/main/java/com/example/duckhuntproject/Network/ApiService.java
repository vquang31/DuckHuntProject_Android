package com.example.duckhuntproject.Network;

import com.example.duckhuntproject.models.AuthRequest;
import com.example.duckhuntproject.models.ScoreRecord;
import com.example.duckhuntproject.models.UserResponse;
import com.example.duckhuntproject.models.HistoryPlay;
import com.example.duckhuntproject.models.HistoryResponse;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.Path;
import retrofit2.http.Header;

public interface ApiService {
    @POST("auth/login")
    Call<UserResponse> login(@Body AuthRequest body);

    @POST("auth/register")
    Call<HistoryResponse> register(@Body Object body); // tùy chỉnh nếu cần

    @GET("auth/me")
    Call<UserResponse> getProfile(@Header("Authorization") String bearer);

    // History endpoints
    @POST("history")
    Call<HistoryResponse> saveHistory(@Body HistoryPlay historyPlay);

    @GET("history/{username}")
    Call<List<HistoryPlay>> getHistoryByUsername(@Path("username") String username);


    @GET("scoreboard/{mode}")
    Call<List<ScoreRecord>> getScoreBoard(@Path("mode") String mode);


    @GET("history/{username}")
    Call<List<HistoryPlay>> getUserHistory(@Path("username") String username);
    @GET("history/me")
    Call<List<HistoryPlay>> getMyHistory(@Header("Authorization") String token);
}
