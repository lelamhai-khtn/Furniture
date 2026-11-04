package com.example.furniture.activity;

import android.content.Intent;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;

import com.example.furniture.BaseActivity;
import com.example.furniture.MainActivity;
import com.example.furniture.R;

import java.util.Locale;

public class OrderStatus extends BaseActivity {

    private TextView tvOrderId;
    private TextView tvTotalPaid;

    @Override
    protected int getLayoutResourceId() {
        return R.layout.activity_order_status;
    }

    @Override
    protected void init() {
        tvOrderId = findViewById(R.id.tv_order_id);
        tvTotalPaid = findViewById(R.id.tv_total_paid);
        Button btnTrackOrder = findViewById(R.id.btn_track_order);
        Button btnBackToHome = findViewById(R.id.btn_back_to_home);
        TextView tvContinueShopping = findViewById(R.id.tv_continue_shopping);

        // Get intent extras if passed
        int orderId = getIntent().getIntExtra("orderId", 9824715);
        double totalAmount = getIntent().getDoubleExtra("totalAmount", 6590.0);
        String createdAt = getIntent().getStringExtra("createdAt");

        if (tvOrderId != null) {
            tvOrderId.setText("#ORD-" + orderId);
        }
        if (tvTotalPaid != null) {
            tvTotalPaid.setText(String.format(Locale.US, "$%,.2f", totalAmount));
        }
        TextView tvOrderDate = findViewById(R.id.tv_order_date);
        if (tvOrderDate != null && createdAt != null && !createdAt.trim().isEmpty()) {
            tvOrderDate.setText(createdAt);
        }

        if (btnTrackOrder != null) {
            btnTrackOrder.setOnClickListener(v -> {
                Intent intent = new Intent(this, TrackOrderScreen.class);
                startActivity(intent);
            });
        }

        if (btnBackToHome != null) {
            btnBackToHome.setOnClickListener(v -> {
                Intent intent = new Intent(this, MainActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                startActivity(intent);
                finish();
            });
        }

        if (tvContinueShopping != null) {
            tvContinueShopping.setOnClickListener(v -> {
                Intent intent = new Intent(this, MainActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                startActivity(intent);
                finish();
            });
        }
    }

    @Override
    protected void setTitle() {
        TextView tvTitle = findViewById(R.id.tv_title_header);
        if (tvTitle != null) {
            tvTitle.setText("Order Status");
        }
        ImageButton btnBack = findViewById(R.id.btn_back);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }
    }

    @Override
    protected void data() {
        // Data loaded via Intent
    }
}
