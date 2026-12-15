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
import com.example.furniture.adapters.OrderAdapter;
import com.example.furniture.models.OrderModel;

import java.util.ArrayList;
import java.util.List;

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
            statusTab = getArguments().getString(ARG_STATUS, "Shipping");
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

        boolean isShippingTab = "Shipping".equals(statusTab);

        rvOrders.setLayoutManager(new LinearLayoutManager(getContext()));
        orderAdapter = new OrderAdapter(orderList, isShippingTab, order -> {
            Intent intent = new Intent(requireContext(), OrderStatus.class);
            intent.putExtra("orderId", order.getOrderId());
            intent.putExtra("totalAmount", order.getTotalAmount());
            intent.putExtra("createdAt", order.getCreatedAt());
            startActivity(intent);
        }, (order, position) -> {
            // Handle cancel order
            if (position >= 0 && position < orderList.size()) {
                orderList.remove(position);
                orderAdapter.notifyItemRemoved(position);
                Toast.makeText(getContext(), "Cancelled order #ORD-" + order.getOrderId(), Toast.LENGTH_SHORT).show();
                checkEmptyState();
            }
        });
        rvOrders.setAdapter(orderAdapter);

        loadOrders();
    }

    private void loadOrders() {
        orderList.clear();
        if ("Shipping".equals(statusTab)) {
            orderList.add(new OrderModel(1001, "Shipping", 1250.00, "15/12/2026", "Luxury Sofa x1, Wooden Coffee Table x1"));
            orderList.add(new OrderModel(1002, "Shipping", 450.50, "14/12/2026", "Modern Nightstand x2"));
        } else if ("Completed".equals(statusTab)) {
            orderList.add(new OrderModel(982, "Completed", 3200.00, "10/12/2026", "Master Bed x1"));
            orderList.add(new OrderModel(975, "Completed", 890.00, "05/12/2026", "Mini Wardrobe x1"));
        } else if ("Cancelled".equals(statusTab)) {
            orderList.add(new OrderModel(950, "Cancelled", 210.00, "01/12/2026", "Relax Lounge Chair x1"));
        }

        checkEmptyState();
        orderAdapter.notifyDataSetChanged();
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
