package com.example.furniture.activity;

import android.content.Intent;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.annotation.NonNull;

import com.example.furniture.BaseActivity;
import com.example.furniture.R;
import com.example.furniture.api.ApiClient;
import com.example.furniture.models.ForgotPasswordRequest;
import com.example.furniture.models.ForgotPasswordResponse;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ForgotPasswordScreen extends BaseActivity {
    private EditText etPhone;

    @Override
    protected int getLayoutResourceId() {
        return R.layout.activity_forgot_password_screen;
    }

    @Override
    protected void init() {
        etPhone = findViewById(R.id.et_phone);
        Button btnContinue = findViewById(R.id.btn_continue);

        if (btnContinue != null) {
            btnContinue.setOnClickListener(v -> {
                String emailStr = etPhone != null ? etPhone.getText().toString().trim() : "";
                if (emailStr.isEmpty()) {
                    Toast.makeText(this, "Please enter your email", Toast.LENGTH_SHORT).show();
                    return;
                }

                ForgotPasswordRequest request = new ForgotPasswordRequest(emailStr);
                btnContinue.setEnabled(false);
                Toast.makeText(this, "Sending OTP...", Toast.LENGTH_SHORT).show();

                ApiClient.getAuthApi().forgotPassword(request).enqueue(new Callback<ForgotPasswordResponse>() {
                    @Override
                    public void onResponse(@NonNull Call<ForgotPasswordResponse> call, @NonNull Response<ForgotPasswordResponse> response) {
                        if (isFinishing()) return;
                        btnContinue.setEnabled(true);

                        if (response.isSuccessful() && response.body() != null) {
                            ForgotPasswordResponse res = response.body();
                            String msg = res.getMessage() != null ? res.getMessage() : "Mã xác thực OTP đã được gửi đến email của bạn";
                            Toast.makeText(ForgotPasswordScreen.this, msg, Toast.LENGTH_LONG).show();

                            Intent intent = new Intent(ForgotPasswordScreen.this, VerificationScreen.class);
                            intent.putExtra("phone", emailStr);
                            startActivity(intent);
                        } else {
                            Toast.makeText(ForgotPasswordScreen.this, "Gửi OTP thất bại (" + response.code() + ")", Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(@NonNull Call<ForgotPasswordResponse> call, @NonNull Throwable t) {
                        if (isFinishing()) return;
                        btnContinue.setEnabled(true);
                        Toast.makeText(ForgotPasswordScreen.this, "Không thể kết nối đến máy chủ", Toast.LENGTH_SHORT).show();
                    }
                });
            });
        }
    }

    @Override
    protected void setTitle() {
        ImageButton btnBack = findViewById(R.id.btn_back);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }
    }

    @Override
    protected void data() {

    }
}
