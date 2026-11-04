package com.example.furniture.activity;

import android.content.Intent;
import android.os.CountDownTimer;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;

import com.example.furniture.BaseActivity;
import com.example.furniture.R;
import com.example.furniture.api.ApiClient;
import com.example.furniture.models.VerifyOtpRequest;
import com.example.furniture.models.VerifyOtpResponse;

import org.json.JSONObject;

import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class VerificationScreen extends BaseActivity {

    private EditText etOtp1, etOtp2, etOtp3, etOtp4, etOtp5, etOtp6;
    private TextView tvResendTimer;
    private Button btnVerify;
    private CountDownTimer countDownTimer;
    private boolean isVerifying = false;

    @Override
    protected int getLayoutResourceId() {
        return R.layout.activity_verification_screen;
    }

    @Override
    protected void init() {
        TextView tvSubtitleCode = findViewById(R.id.tv_subtitle_code);
        tvResendTimer = findViewById(R.id.tv_resend_timer);
        etOtp1 = findViewById(R.id.et_otp_1);
        etOtp2 = findViewById(R.id.et_otp_2);
        etOtp3 = findViewById(R.id.et_otp_3);
        etOtp4 = findViewById(R.id.et_otp_4);
        etOtp5 = findViewById(R.id.et_otp_5);
        etOtp6 = findViewById(R.id.et_otp_6);
        btnVerify = findViewById(R.id.btn_verify);

        String phone = getIntent().getStringExtra("phone");
        if (tvSubtitleCode != null && phone != null && !phone.isEmpty()) {
            tvSubtitleCode.setText("Code has been send to " + phone);
        }

        setupOtpInputFocus();
        startResendTimer();

        if (btnVerify != null) {
            btnVerify.setOnClickListener(v -> {
                String code = getOtpCode();
                if (code.length() < 6) {
                    Toast.makeText(this, "Please enter full 6-digit verification code", Toast.LENGTH_SHORT).show();
                    return;
                }
                verifyOtpApi(code);
            });
        }
    }

    private void setupOtpInputFocus() {
        EditText[] otpFields = new EditText[]{etOtp1, etOtp2, etOtp3, etOtp4, etOtp5, etOtp6};
        for (int i = 0; i < otpFields.length; i++) {
            final int index = i;
            if (otpFields[i] != null) {
                otpFields[i].addTextChangedListener(new TextWatcher() {
                    @Override
                    public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

                    @Override
                    public void onTextChanged(CharSequence s, int start, int before, int count) {
                        if (s.length() == 1 && index < otpFields.length - 1) {
                            otpFields[index + 1].requestFocus();
                        }
                    }

                    @Override
                    public void afterTextChanged(Editable s) {}
                });
            }
        }
    }

    private String getOtpCode() {
        StringBuilder sb = new StringBuilder();
        if (etOtp1 != null) sb.append(etOtp1.getText().toString().trim());
        if (etOtp2 != null) sb.append(etOtp2.getText().toString().trim());
        if (etOtp3 != null) sb.append(etOtp3.getText().toString().trim());
        if (etOtp4 != null) sb.append(etOtp4.getText().toString().trim());
        if (etOtp5 != null) sb.append(etOtp5.getText().toString().trim());
        if (etOtp6 != null) sb.append(etOtp6.getText().toString().trim());
        return sb.toString();
    }

    private void verifyOtpApi(String otp) {
        if (isVerifying) return;
        isVerifying = true;

        String email = getIntent().getStringExtra("phone");
        if (email == null || email.isEmpty()) {
            email = "eman@gmail.com";
        }
        final String finalEmail = email;

        VerifyOtpRequest request = new VerifyOtpRequest(finalEmail, otp);
        if (btnVerify != null) btnVerify.setEnabled(false);
        Toast.makeText(this, "Verifying OTP...", Toast.LENGTH_SHORT).show();

        ApiClient.getAuthApi().verifyOtp(request).enqueue(new Callback<VerifyOtpResponse>() {
            @Override
            public void onResponse(@NonNull Call<VerifyOtpResponse> call, @NonNull Response<VerifyOtpResponse> response) {
                if (isFinishing()) return;
                isVerifying = false;
                if (btnVerify != null) btnVerify.setEnabled(true);

                if (response.isSuccessful() && response.body() != null) {
                    VerifyOtpResponse res = response.body();
                    String msg = res.getMessage() != null ? res.getMessage() : "Xác thực OTP thành công";
                    Toast.makeText(VerificationScreen.this, msg, Toast.LENGTH_LONG).show();

                    Intent intent = new Intent(VerificationScreen.this, NewPasswordScreen.class);
                    intent.putExtra("email", finalEmail);
                    intent.putExtra("otp", otp);
                    intent.putExtra("resetToken", res.getResetToken());
                    startActivity(intent);
                } else {
                    String errorMsg = "Mã xác thực không hợp lệ hoặc đã hết hạn";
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
                    Toast.makeText(VerificationScreen.this, errorMsg, Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<VerifyOtpResponse> call, @NonNull Throwable t) {
                if (isFinishing()) return;
                isVerifying = false;
                if (btnVerify != null) btnVerify.setEnabled(true);
                Toast.makeText(VerificationScreen.this, "Không thể kết nối đến máy chủ", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void startResendTimer() {
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }
        countDownTimer = new CountDownTimer(120000, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                long minutes = (millisUntilFinished / 1000) / 60;
                long seconds = (millisUntilFinished / 1000) % 60;
                if (tvResendTimer != null) {
                    tvResendTimer.setText(String.format(Locale.getDefault(), "Resend Code In %02d:%02d", minutes, seconds));
                }
            }

            @Override
            public void onFinish() {
                if (tvResendTimer != null) {
                    tvResendTimer.setText("Resend Code");
                    tvResendTimer.setClickable(true);
                    tvResendTimer.setOnClickListener(v -> {
                        Toast.makeText(VerificationScreen.this, "Resending code...", Toast.LENGTH_SHORT).show();
                        startResendTimer();
                    });
                }
            }
        }.start();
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

    @Override
    protected void onDestroy() {
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }
        super.onDestroy();
    }
}
