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
import com.example.furniture.models.ResetPasswordRequest;
import com.example.furniture.models.ResetPasswordResponse;

import org.json.JSONObject;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class NewPasswordScreen extends BaseActivity {

    private EditText etNewPassword;
    private EditText etConfirmPassword;
    private Button btnContinue;

    @Override
    protected int getLayoutResourceId() {
        return R.layout.activity_new_password_screen;
    }

    @Override
    protected void init() {
        etNewPassword = findViewById(R.id.et_new_password);
        etConfirmPassword = findViewById(R.id.et_confirm_password);
        btnContinue = findViewById(R.id.btn_continue);

        if (btnContinue != null) {
            btnContinue.setOnClickListener(v -> {
                String pass1 = etNewPassword != null ? etNewPassword.getText().toString().trim() : "";
                String pass2 = etConfirmPassword != null ? etConfirmPassword.getText().toString().trim() : "";

                if (pass1.isEmpty()) {
                    Toast.makeText(this, "Please enter new password", Toast.LENGTH_SHORT).show();
                    return;
                }
                if (pass1.length() < 6) {
                    Toast.makeText(this, "Password must be at least 6 characters", Toast.LENGTH_SHORT).show();
                    return;
                }
                if (!pass1.equals(pass2)) {
                    Toast.makeText(this, "Passwords do not match", Toast.LENGTH_SHORT).show();
                    return;
                }

                String email = getIntent().getStringExtra("email");
                String resetToken = getIntent().getStringExtra("resetToken");

                if (email == null) email = "";
                if (resetToken == null) resetToken = "";

                ResetPasswordRequest request = new ResetPasswordRequest(email, resetToken, pass1);
                btnContinue.setEnabled(false);
                Toast.makeText(this, "Resetting password...", Toast.LENGTH_SHORT).show();

                ApiClient.getAuthApi().resetPassword(request).enqueue(new Callback<ResetPasswordResponse>() {
                    @Override
                    public void onResponse(@NonNull Call<ResetPasswordResponse> call, @NonNull Response<ResetPasswordResponse> response) {
                        if (isFinishing()) return;
                        if (btnContinue != null) btnContinue.setEnabled(true);

                        if (response.isSuccessful() && response.body() != null) {
                            ResetPasswordResponse res = response.body();
                            String msg = res.getMessage() != null ? res.getMessage() : "Đặt lại mật khẩu thành công. Vui lòng đăng nhập với mật khẩu mới.";
                            Toast.makeText(NewPasswordScreen.this, msg, Toast.LENGTH_LONG).show();

                            Intent intent = new Intent(NewPasswordScreen.this, SignInScreen.class);
                            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                            startActivity(intent);
                            finish();
                        } else {
                            String errorMsg = "Đặt lại mật khẩu thất bại";
                            try {
                                if (response.errorBody() != null) {
                                    String errorStr = response.errorBody().string();
                                    JSONObject jsonObject = new JSONObject(errorStr);
                                    if (jsonObject.has("message")) {
                                        errorMsg = jsonObject.getString("message");
                                    }
                                }
                            } catch (Exception e) {
                                e.printStackTrace();
                            }
                            Toast.makeText(NewPasswordScreen.this, errorMsg, Toast.LENGTH_LONG).show();
                        }
                    }

                    @Override
                    public void onFailure(@NonNull Call<ResetPasswordResponse> call, @NonNull Throwable t) {
                        if (isFinishing()) return;
                        if (btnContinue != null) btnContinue.setEnabled(true);
                        Toast.makeText(NewPasswordScreen.this, "Không thể kết nối đến máy chủ", Toast.LENGTH_SHORT).show();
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
