package com.example.furniture.models;

import com.google.gson.annotations.SerializedName;

public class VerifyOtpResponse {
    @SerializedName(value = "message", alternate = {"Message"})
    private String message;

    @SerializedName(value = "resetToken", alternate = {"ResetToken", "token", "Token"})
    private String resetToken;

    public String getMessage() {
        return message;
    }

    public String getResetToken() {
        return resetToken;
    }
}
