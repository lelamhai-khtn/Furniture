package com.example.furniture.models;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class ActiveOrderModel {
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

    @SerializedName("paymentGateway")
    private String paymentGateway;

    @SerializedName("paymentStatus")
    private String paymentStatus;

    @SerializedName("createdAt")
    private String createdAt;

    @SerializedName("itemCount")
    private int itemCount;

    @SerializedName("items")
    private List<OrderItemModel> items;

    public int getOrderId() { return orderId; }
    public String getOrderStatus() { return orderStatus; }
    public double getTotalAmount() { return totalAmount; }
    public String getShippingAddress() { return shippingAddress; }
    public String getDeliveryDate() { return deliveryDate; }
    public String getDeliveryTimeSlot() { return deliveryTimeSlot; }
    public String getPaymentGateway() { return paymentGateway; }
    public String getPaymentStatus() { return paymentStatus; }
    public String getCreatedAt() { return createdAt; }
    public int getItemCount() { return itemCount; }
    public List<OrderItemModel> getItems() { return items; }

    public String getProductSummary() {
        if (items == null || items.isEmpty()) {
            return "Order Item";
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < items.size(); i++) {
            OrderItemModel item = items.get(i);
            if (item != null) {
                sb.append(item.getProductName()).append(" x").append(item.getQuantity());
                if (i < items.size() - 1) {
                    sb.append(", ");
                }
            }
        }
        return sb.toString();
    }

    public OrderModel toOrderModel() {
        return new OrderModel(orderId, orderStatus, totalAmount, createdAt, getProductSummary(), deliveryDate, deliveryTimeSlot);
    }
}
