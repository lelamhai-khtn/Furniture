package com.example.furniture.models;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class ActiveOrdersResponse {
    @SerializedName("count")
    private int count;

    @SerializedName("orders")
    private List<ActiveOrderModel> orders;

    public int getCount() {
        return count;
    }

    public List<ActiveOrderModel> getOrders() {
        return orders;
    }
}
