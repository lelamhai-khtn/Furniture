package com.example.furniture.models;

import com.google.gson.annotations.SerializedName;

public class CancelOrderResponse {
    @SerializedName("message")
    private String message;

    @SerializedName("orderId")
    private int orderId;

    @SerializedName("orderStatus")
    private String orderStatus;

    public String getMessage() {
        return message;
    }

    public int getOrderId() {
        return orderId;
    }

    public String getOrderStatus() {
        return orderStatus;
    }
}
