package com.example.furniture.models;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class OrderDetailResponse {
    @SerializedName("orderId")
    private int orderId;

    @SerializedName("orderStatus")
    private String orderStatus;

    @SerializedName("totalAmount")
    private double totalAmount;

    @SerializedName("shippingAddress")
    private String shippingAddress;

    @SerializedName("deliveryDate")
    private String deliveryDate;

    @SerializedName("deliveryTimeSlot")
    private String deliveryTimeSlot;

    @SerializedName("createdAt")
    private String createdAt;

    @SerializedName("payment")
    private PaymentInfo payment;

    @SerializedName("items")
    private List<OrderItemModel> items;

    public int getOrderId() { return orderId; }
    public String getOrderStatus() { return orderStatus; }
    public double getTotalAmount() { return totalAmount; }
    public String getShippingAddress() { return shippingAddress; }
    public String getDeliveryDate() { return deliveryDate; }
    public String getDeliveryTimeSlot() { return deliveryTimeSlot; }
    public String getCreatedAt() { return createdAt; }
    public PaymentInfo getPayment() { return payment; }
    public List<OrderItemModel> getItems() { return items; }

    public static class PaymentInfo {
        @SerializedName("paymentId")
        private int paymentId;

        @SerializedName("paymentGateway")
        private String paymentGateway;

        @SerializedName("paymentStatus")
        private String paymentStatus;

        public int getPaymentId() { return paymentId; }
        public String getPaymentGateway() { return paymentGateway; }
        public String getPaymentStatus() { return paymentStatus; }
    }
}
