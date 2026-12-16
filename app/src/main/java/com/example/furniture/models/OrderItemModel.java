package com.example.furniture.models;

import com.google.gson.annotations.SerializedName;

public class OrderItemModel {
    @SerializedName("orderItemId")
    private int orderItemId;

    @SerializedName("productId")
    private int productId;

    @SerializedName("productName")
    private String productName;

    @SerializedName("quantity")
    private int quantity;

    @SerializedName("unitPrice")
    private double unitPrice;

    @SerializedName("color")
    private String color;

    @SerializedName("upholsteryMaterial")
    private String upholsteryMaterial;

    @SerializedName("itemTotal")
    private double itemTotal;

    public int getOrderItemId() { return orderItemId; }
    public int getProductId() { return productId; }
    public String getProductName() { return productName; }
    public int getQuantity() { return quantity; }
    public double getUnitPrice() { return unitPrice; }
    public String getColor() { return color; }
    public String getUpholsteryMaterial() { return upholsteryMaterial; }
    public double getItemTotal() { return itemTotal; }
}
