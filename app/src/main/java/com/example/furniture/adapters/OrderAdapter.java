package com.example.furniture.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.furniture.R;
import com.example.furniture.models.OrderModel;

import java.util.List;
import java.util.Locale;

public class OrderAdapter extends RecyclerView.Adapter<OrderAdapter.OrderViewHolder> {
    private List<OrderModel> orders;
    private final OnOrderClickListener listener;
    private final OnCancelOrderListener cancelListener;
    private final boolean isShippingTab;

    public interface OnOrderClickListener {
        void onOrderClick(OrderModel order);
    }

    public interface OnCancelOrderListener {
        void onCancelClick(OrderModel order, int position);
    }

    public OrderAdapter(List<OrderModel> orders, boolean isShippingTab, OnOrderClickListener listener, OnCancelOrderListener cancelListener) {
        this.orders = orders;
        this.isShippingTab = isShippingTab;
        this.listener = listener;
        this.cancelListener = cancelListener;
    }

    public void setOrders(List<OrderModel> orders) {
        this.orders = orders;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public OrderViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_order, parent, false);
        return new OrderViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull OrderViewHolder holder, int position) {
        OrderModel order = orders.get(position);
        if (order == null) return;

        holder.tvOrderId.setText("#ORD-" + order.getOrderId());
        
        String deliveryDate = order.getDeliveryDate() != null ? order.getDeliveryDate() : "";
        String deliveryTimeSlot = order.getDeliveryTimeSlot() != null ? order.getDeliveryTimeSlot() : "";

        if (holder.tvDeliveryDate != null) {
            holder.tvDeliveryDate.setText("Delivery Date: " + deliveryDate);
        }
        if (holder.tvDeliveryTimeSlot != null) {
            holder.tvDeliveryTimeSlot.setText("Time Slot: " + deliveryTimeSlot);
            holder.tvDeliveryTimeSlot.setVisibility(deliveryTimeSlot.isEmpty() ? View.GONE : View.VISIBLE);
        }

        holder.tvOrderItems.setText(order.getProductSummary() != null ? order.getProductSummary() : "Premium Furniture Product");
        holder.tvOrderTotal.setText(String.format(Locale.US, "$%,.2f", order.getTotalAmount()));

        if (isShippingTab) {
            holder.tvOrderStatus.setVisibility(View.GONE);
            holder.btnCancelOrder.setVisibility(View.VISIBLE);
            holder.btnCancelOrder.setOnClickListener(v -> {
                if (cancelListener != null) {
                    cancelListener.onCancelClick(order, holder.getAbsoluteAdapterPosition());
                }
            });
            holder.itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onOrderClick(order);
                }
            });
            holder.itemView.setClickable(true);
        } else {
            holder.tvOrderStatus.setVisibility(View.GONE);
            holder.btnCancelOrder.setVisibility(View.GONE);
            holder.itemView.setOnClickListener(null);
            holder.itemView.setClickable(false);
        }
    }

    @Override
    public int getItemCount() {
        return orders != null ? orders.size() : 0;
    }

    static class OrderViewHolder extends RecyclerView.ViewHolder {
        TextView tvOrderId;
        TextView tvOrderStatus;
        TextView btnCancelOrder;
        TextView tvDeliveryDate;
        TextView tvDeliveryTimeSlot;
        TextView tvOrderItems;
        TextView tvOrderTotal;

        public OrderViewHolder(@NonNull View itemView) {
            super(itemView);
            tvOrderId = itemView.findViewById(R.id.tv_order_id);
            tvOrderStatus = itemView.findViewById(R.id.tv_order_status);
            btnCancelOrder = itemView.findViewById(R.id.btn_cancel_order);
            tvDeliveryDate = itemView.findViewById(R.id.tv_delivery_date);
            tvDeliveryTimeSlot = itemView.findViewById(R.id.tv_delivery_timeslot);
            tvOrderItems = itemView.findViewById(R.id.tv_order_items);
            tvOrderTotal = itemView.findViewById(R.id.tv_order_total);
        }
    }
}
