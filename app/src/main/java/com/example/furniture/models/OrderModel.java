package com.example.furniture.models;

import com.google.gson.annotations.SerializedName;

public class OrderModel {
    @SerializedName(value = "orderId", alternate = {"id", "Id", "OrderId"})
    private int orderId;

    @SerializedName(value = "orderStatus", alternate = {"status", "Status", "OrderStatus"})
    private String orderStatus;

    @SerializedName(value = "totalAmount", alternate = {"total", "Total", "amount", "Amount"})
    private double totalAmount;

    @SerializedName(value = "createdAt", alternate = {"date", "Date", "CreatedAt"})
    private String createdAt;

    @SerializedName(value = "productSummary", alternate = {"summary", "title", "productName"})
    private String productSummary;

    @SerializedName("deliveryDate")
    private String deliveryDate;

    @SerializedName("deliveryTimeSlot")
    private String deliveryTimeSlot;

    public OrderModel(int orderId, String orderStatus, double totalAmount, String createdAt, String productSummary, String deliveryDate, String deliveryTimeSlot) {
        this.orderId = orderId;
        this.orderStatus = orderStatus;
        this.totalAmount = totalAmount;
        this.createdAt = createdAt;
        this.productSummary = productSummary;
        this.deliveryDate = deliveryDate;
        this.deliveryTimeSlot = deliveryTimeSlot;
    }

    public int getOrderId() {
        return orderId;
    }

    public String getOrderStatus() {
        return orderStatus;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public String getProductSummary() {
        return productSummary;
    }

    public String getDeliveryDate() {
        return deliveryDate;
    }

    public String getDeliveryTimeSlot() {
        return deliveryTimeSlot;
    }
}
