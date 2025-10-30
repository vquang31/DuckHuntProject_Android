package com.example.duckhuntproject.Network;

import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;
import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;

public class ApiClient {
    // Lưu ý: nếu chạy trên Android emulator dùng localhost của máy dev thì dùng 10.0.2.2
    // Nếu test trên device thật, đổi thành http://<IP_MAY_DEV>:5000/api/
    private static final String BASE_URL = "http://10.0.2.2:5000/api/";
    private static Retrofit retrofit;

    public static Retrofit getClient() {
        if (retrofit == null) {
            HttpLoggingInterceptor logging = new HttpLoggingInterceptor();
            logging.setLevel(HttpLoggingInterceptor.Level.BODY);
            OkHttpClient client = new OkHttpClient.Builder()
                    .addInterceptor(logging)
                    .build();

            retrofit = new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .client(client)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
        }
        return retrofit;
    }

    // Tiện ích trả ApiService trực tiếp
    public static ApiService getApiService() {
        return getClient().create(ApiService.class);
    }
}
