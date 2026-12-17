package com.example.furniture.api;

import com.example.furniture.models.ActiveOrdersResponse;
import com.example.furniture.models.CancelOrderResponse;
import com.example.furniture.models.CreateOrderRequest;
import com.example.furniture.models.CreateOrderResponse;
import com.example.furniture.models.OrderDetailResponse;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.Path;

public interface OrderApi {
    @POST("api/orders")
    Call<CreateOrderResponse> createOrder(@Body CreateOrderRequest request);

    @GET("api/orders/active")
    Call<ActiveOrdersResponse> getActiveOrders();

    @GET("api/orders/delivered")
    Call<ActiveOrdersResponse> getDeliveredOrders();

    @GET("api/orders/cancelled")
    Call<ActiveOrdersResponse> getCancelledOrders();

    @DELETE("api/orders/{id}")
    Call<CancelOrderResponse> cancelOrder(@Path("id") int orderId);

    @GET("api/orders/{id}")
    Call<OrderDetailResponse> getOrderDetail(@Path("id") int orderId);
}
