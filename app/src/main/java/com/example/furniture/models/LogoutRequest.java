package com.example.furniture.models;

import com.google.gson.annotations.SerializedName;

public class LogoutRequest {
    @SerializedName("token")
    private String token;

    @SerializedName("accessToken")
    private String accessToken;

    public LogoutRequest(String token) {
        this.token = token;
        this.accessToken = token;
    }

    public String getToken() {
        return token;
    }

    public String getAccessToken() {
        return accessToken;
    }
}
