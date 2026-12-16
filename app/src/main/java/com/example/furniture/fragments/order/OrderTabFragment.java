package com.example.furniture.fragments.order;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.furniture.R;
import com.example.furniture.activity.OrderStatus;
import com.example.furniture.activity.TrackOrderScreen;
import com.example.furniture.adapters.OrderAdapter;
import com.example.furniture.api.ApiClient;
import com.example.furniture.models.ActiveOrderModel;
import com.example.furniture.models.ActiveOrdersResponse;
import com.example.furniture.models.CancelOrderResponse;
import com.example.furniture.models.OrderModel;
import com.example.furniture.popups.PopupCancelOrder;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class OrderTabFragment extends Fragment {
    private static final String ARG_STATUS = "order_status";
    private String statusTab;
    private RecyclerView rvOrders;
    private TextView tvEmpty;
    private OrderAdapter orderAdapter;
    private final List<OrderModel> orderList = new ArrayList<>();

    public static OrderTabFragment newInstance(String status) {
        OrderTabFragment fragment = new OrderTabFragment();
        Bundle args = new Bundle();
        args.putString(ARG_STATUS, status);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            statusTab = getArguments().getString(ARG_STATUS, "Orders");
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_order_tab, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        rvOrders = view.findViewById(R.id.rv_orders);
        tvEmpty = view.findViewById(R.id.tv_empty);

        boolean isOrdersTab = "Orders".equals(statusTab);

        rvOrders.setLayoutManager(new LinearLayoutManager(getContext()));
        orderAdapter = new OrderAdapter(orderList, isOrdersTab, order -> {
            if (isOrdersTab) {
                Intent intent = new Intent(requireContext(), TrackOrderScreen.class);
                intent.putExtra("orderId", order.getOrderId());
                startActivity(intent);
            } else {
                Intent intent = new Intent(requireContext(), OrderStatus.class);
                intent.putExtra("orderId", order.getOrderId());
                intent.putExtra("totalAmount", order.getTotalAmount());
                intent.putExtra("createdAt", order.getCreatedAt());
                startActivity(intent);
            }
        }, (order, position) -> {
            // Handle cancel order confirmation popup
            if (position >= 0 && position < orderList.size()) {
                PopupCancelOrder popup = new PopupCancelOrder(order.getOrderId(), () -> {
                    ApiClient.getOrderApi().cancelOrder(order.getOrderId()).enqueue(new Callback<CancelOrderResponse>() {
                        @Override
                        public void onResponse(@NonNull Call<CancelOrderResponse> call, @NonNull Response<CancelOrderResponse> response) {
                            if (!isAdded()) {
                                return;
                            }
                            if (response.isSuccessful() && response.body() != null) {
                                CancelOrderResponse res = response.body();
                                String msg = res.getMessage() != null ? res.getMessage() : "Hủy đơn hàng thành công";
                                Toast.makeText(getContext(), msg, Toast.LENGTH_SHORT).show();
                                orderList.remove(position);
                                orderAdapter.notifyItemRemoved(position);
                                checkEmptyState();
                            } else {
                                Toast.makeText(getContext(), "Hủy đơn hàng thất bại (" + response.code() + ")", Toast.LENGTH_SHORT).show();
                            }
                        }

                        @Override
                        public void onFailure(@NonNull Call<CancelOrderResponse> call, @NonNull Throwable t) {
                            if (!isAdded()) {
                                return;
                            }
                            Toast.makeText(getContext(), "Không thể kết nối đến máy chủ", Toast.LENGTH_SHORT).show();
                        }
                    });
                });
                popup.show(getParentFragmentManager(), "PopupCancelOrder");
            }
        });
        rvOrders.setAdapter(orderAdapter);
    }

    @Override
    public void onResume() {
        super.onResume();
        loadOrders();
    }

    private void loadOrders() {
        orderList.clear();
        if ("Orders".equals(statusTab)) {
            ApiClient.getOrderApi().getActiveOrders().enqueue(new Callback<ActiveOrdersResponse>() {
                @Override
                public void onResponse(@NonNull Call<ActiveOrdersResponse> call, @NonNull Response<ActiveOrdersResponse> response) {
                    if (!isAdded()) {
                        return;
                    }
                    if (response.isSuccessful() && response.body() != null) {
                        ActiveOrdersResponse res = response.body();
                        if (res.getOrders() != null) {
                            for (ActiveOrderModel order : res.getOrders()) {
                                if (order != null) {
                                    orderList.add(order.toOrderModel());
                                }
                            }
                        }
                    }
                    checkEmptyState();
                    if (orderAdapter != null) {
                        orderAdapter.notifyDataSetChanged();
                    }
                }

                @Override
                public void onFailure(@NonNull Call<ActiveOrdersResponse> call, @NonNull Throwable t) {
                    if (!isAdded()) {
                        return;
                    }
                    Toast.makeText(getContext(), "Không thể tải danh sách đơn hàng đang giao", Toast.LENGTH_SHORT).show();
                    checkEmptyState();
                    if (orderAdapter != null) {
                        orderAdapter.notifyDataSetChanged();
                    }
                }
            });
        } else if ("Completed".equals(statusTab)) {
            ApiClient.getOrderApi().getDeliveredOrders().enqueue(new Callback<ActiveOrdersResponse>() {
                @Override
                public void onResponse(@NonNull Call<ActiveOrdersResponse> call, @NonNull Response<ActiveOrdersResponse> response) {
                    if (!isAdded()) {
                        return;
                    }
                    if (response.isSuccessful() && response.body() != null) {
                        ActiveOrdersResponse res = response.body();
                        if (res.getOrders() != null) {
                            for (ActiveOrderModel order : res.getOrders()) {
                                if (order != null) {
                                    orderList.add(order.toOrderModel());
                                }
                            }
                        }
                    }
                    checkEmptyState();
                    if (orderAdapter != null) {
                        orderAdapter.notifyDataSetChanged();
                    }
                }

                @Override
                public void onFailure(@NonNull Call<ActiveOrdersResponse> call, @NonNull Throwable t) {
                    if (!isAdded()) {
                        return;
                    }
                    Toast.makeText(getContext(), "Không thể tải danh sách đơn hàng đã giao", Toast.LENGTH_SHORT).show();
                    checkEmptyState();
                    if (orderAdapter != null) {
                        orderAdapter.notifyDataSetChanged();
                    }
                }
            });
        } else if ("Cancelled".equals(statusTab)) {
            ApiClient.getOrderApi().getCancelledOrders().enqueue(new Callback<ActiveOrdersResponse>() {
                @Override
                public void onResponse(@NonNull Call<ActiveOrdersResponse> call, @NonNull Response<ActiveOrdersResponse> response) {
                    if (!isAdded()) {
                        return;
                    }
                    if (response.isSuccessful() && response.body() != null) {
                        ActiveOrdersResponse res = response.body();
                        if (res.getOrders() != null) {
                            for (ActiveOrderModel order : res.getOrders()) {
                                if (order != null) {
                                    orderList.add(order.toOrderModel());
                                }
                            }
                        }
                    }
                    checkEmptyState();
                    if (orderAdapter != null) {
                        orderAdapter.notifyDataSetChanged();
                    }
                }

                @Override
                public void onFailure(@NonNull Call<ActiveOrdersResponse> call, @NonNull Throwable t) {
                    if (!isAdded()) {
                        return;
                    }
                    Toast.makeText(getContext(), "Không thể tải danh sách đơn hàng đã hủy", Toast.LENGTH_SHORT).show();
                    checkEmptyState();
                    if (orderAdapter != null) {
                        orderAdapter.notifyDataSetChanged();
                    }
                }
            });
        }
    }

    private void checkEmptyState() {
        if (orderList.isEmpty()) {
            rvOrders.setVisibility(View.GONE);
            tvEmpty.setVisibility(View.VISIBLE);
        } else {
            rvOrders.setVisibility(View.VISIBLE);
            tvEmpty.setVisibility(View.GONE);
        }
    }
}
