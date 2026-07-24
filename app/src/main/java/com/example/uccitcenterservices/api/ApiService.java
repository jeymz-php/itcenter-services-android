package com.example.uccitcenterservices.api;

import com.example.uccitcenterservices.models.LoginResponse;
import com.example.uccitcenterservices.models.RegisterResponse;

import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.http.Field;
import retrofit2.http.FormUrlEncoded;
import retrofit2.http.Multipart;
import retrofit2.http.POST;
import retrofit2.http.Part;

public interface ApiService {

    @FormUrlEncoded
    @POST("login")
    Call<LoginResponse> login(
            @Field("campus") String campus,
            @Field("user_type") String userType,
            @Field("id_number") String idNumber,
            @Field("password") String password
    );

    @Multipart
    @POST("register")
    Call<RegisterResponse> register(
            @Part("id_number") RequestBody idNumber,
            @Part("first_name") RequestBody firstName,
            @Part("last_name") RequestBody lastName,
            @Part("email") RequestBody email,
            @Part("campus") RequestBody campus,
            @Part("user_type") RequestBody userType,
            @Part("password") RequestBody password,
            @Part("password_confirmation") RequestBody passwordConfirmation,
            @Part("terms") RequestBody terms,
            @Part MultipartBody.Part profilePicture // nullable — pass null if no photo picked
    );

    // We'll add register, dashboard, printing/photocopy/research, and
    // history here as we build each screen.
}