package com.example.furniture.models;

import com.google.gson.annotations.SerializedName;

import java.util.List;

public class CreateOrderRequest {
    @SerializedName("cartIds")
    private List<Integer> cartIds;

    @SerializedName("shippingAddress")
    private String shippingAddress;

    @SerializedName("paymentGateway")
    private String paymentGateway;

    @SerializedName("deliveryDate")
    private String deliveryDate;

    @SerializedName("deliveryTimeSlot")
    private String deliveryTimeSlot;

    @SerializedName("fullName")
    private String fullName;

    @SerializedName("phone")
    private String phone;

    @SerializedName("gender")
    private String gender;

    public CreateOrderRequest(List<Integer> cartIds, String shippingAddress, String paymentGateway, String deliveryDate, String deliveryTimeSlot, String fullName, String phone, String gender) {
        this.cartIds = cartIds;
        this.shippingAddress = shippingAddress;
        this.paymentGateway = paymentGateway;
        this.deliveryDate = deliveryDate;
        this.deliveryTimeSlot = deliveryTimeSlot;
        this.fullName = fullName;
        this.phone = phone;
        this.gender = gender;
    }

    public List<Integer> getCartIds() {
        return cartIds;
    }

    public String getShippingAddress() {
        return shippingAddress;
    }

    public String getPaymentGateway() {
        return paymentGateway;
    }

    public String getDeliveryDate() {
        return deliveryDate;
    }

    public String getDeliveryTimeSlot() {
        return deliveryTimeSlot;
    }

    public String getFullName() {
        return fullName;
    }

    public String getPhone() {
        return phone;
    }

    public String getGender() {
        return gender;
    }
}
