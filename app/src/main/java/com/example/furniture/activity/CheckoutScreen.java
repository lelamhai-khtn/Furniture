package com.example.furniture.activity;

import android.graphics.Typeface;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;

import com.example.furniture.BaseActivity;
import com.example.furniture.R;
import com.example.furniture.api.ApiClient;
import com.example.furniture.models.UserProfileResponse;
import com.example.furniture.fragments.checkout.AddressFragment;
import com.example.furniture.fragments.checkout.CheckoutFragment;
import com.example.furniture.fragments.checkout.DeliveryScheduleFragment;
import com.example.furniture.fragments.checkout.ReceiverFragment;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CheckoutScreen extends BaseActivity {
    private int currentStep = 0;
    private TextView tvStepAddress;
    private TextView tvStepReceiver;
    private TextView tvStepDelivery;
    private TextView tvStepCheckout;
    private TextView dividerAddressReceiver;
    private TextView dividerReceiverDelivery;
    private TextView dividerDeliveryCheckout;
    private String selectedAddress = "";
    private UserProfileResponse userProfile;
    private String receiverFullName = "";
    private String receiverPhone = "";
    private String receiverAddress = "";
    private String receiverGender = "";
    private double deliveryFee = 15.0;
    private String deliveryDate = "";
    private String deliveryTimeSlot = "";

    @Override
    protected int getLayoutResourceId() {
        return R.layout.activity_checkout_screen;
    }

    @Override
    protected void init() {
        tvStepAddress = findViewById(R.id.tv_step_address);
        tvStepReceiver = findViewById(R.id.tv_step_receiver);
        tvStepDelivery = findViewById(R.id.tv_step_delivery);
        tvStepCheckout = findViewById(R.id.tv_step_checkout);
        dividerAddressReceiver = findViewById(R.id.divider_address_receiver);
        dividerReceiverDelivery = findViewById(R.id.divider_receiver_delivery);
        dividerDeliveryCheckout = findViewById(R.id.divider_delivery_checkout);

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                handleBackNavigation();
            }
        });
    }

    @Override
    protected void setTitle() {
        TextView tvTitle = findViewById(R.id.tv_title_header);
        if (tvTitle != null) {
            tvTitle.setText("Checkout");
        }
        ImageButton btnBack = findViewById(R.id.btn_back);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> handleBackNavigation());
        }
    }

    @Override
    protected void data() {
        ApiClient.getUserApi().getUserProfile().enqueue(new Callback<UserProfileResponse>() {
            @Override
            public void onResponse(@NonNull Call<UserProfileResponse> call, @NonNull Response<UserProfileResponse> response) {
                if (isFinishing()) {
                    return;
                }
                if (response.isSuccessful() && response.body() != null) {
                    userProfile = response.body();
                    if (userProfile.getAddress() != null && !userProfile.getAddress().trim().isEmpty()) {
                        selectedAddress = userProfile.getAddress();
                    }
                }
                goToStep(0);
            }

            @Override
            public void onFailure(@NonNull Call<UserProfileResponse> call, @NonNull Throwable t) {
                if (isFinishing()) {
                    return;
                }
                goToStep(0);
            }
        });
    }

    public void setUserProfile(UserProfileResponse userProfile) {
        this.userProfile = userProfile;
    }

    public UserProfileResponse getUserProfile() {
        return userProfile;
    }

    public void setSelectedAddress(String address) {
        this.selectedAddress = address;
    }

    public String getSelectedAddress() {
        return selectedAddress;
    }

    public void setReceiverInfo(String fullName, String phone, String gender, String address) {
        this.receiverFullName = fullName;
        this.receiverPhone = phone;
        this.receiverGender = gender;
        this.receiverAddress = address;
        if (address != null && !address.trim().isEmpty()) {
            this.selectedAddress = address;
        }
    }

    public String getReceiverFullName() {
        return receiverFullName;
    }

    public String getReceiverPhone() {
        return receiverPhone;
    }

    public String getReceiverAddress() {
        return receiverAddress;
    }

    public String getReceiverGender() {
        return receiverGender;
    }

    public void setDeliveryFee(double deliveryFee) {
        this.deliveryFee = deliveryFee;
    }

    public double getDeliveryFee() {
        return deliveryFee;
    }

    public void setDeliveryDate(String deliveryDate) {
        this.deliveryDate = deliveryDate;
    }

    public String getDeliveryDate() {
        return deliveryDate;
    }

    public void setDeliveryTimeSlot(String deliveryTimeSlot) {
        this.deliveryTimeSlot = deliveryTimeSlot;
    }

    public String getDeliveryTimeSlot() {
        return deliveryTimeSlot;
    }

    public void goToStep(int step) {
        this.currentStep = step;
        Fragment fragment;
        switch (step) {
            case 1:
                fragment = new ReceiverFragment();
                break;
            case 2:
                fragment = new DeliveryScheduleFragment();
                break;
            case 3:
                fragment = new CheckoutFragment();
                break;
            case 0:
            default:
                fragment = new AddressFragment();
                break;
        }

        FragmentTransaction transaction = getSupportFragmentManager().beginTransaction();
        transaction.replace(R.id.fragment_container, fragment);
        transaction.commit();

        updateStepIndicators();
    }

    private void updateStepIndicators() {
        int primaryColor = ContextCompat.getColor(this, R.color.Primary100);
        int neutralColor = ContextCompat.getColor(this, R.color.Neutral60);

        // Address (Step 0)
        if (tvStepAddress != null) {
            tvStepAddress.setTextColor(currentStep >= 0 ? primaryColor : neutralColor);
            tvStepAddress.setTypeface(null, currentStep == 0 ? Typeface.BOLD : Typeface.NORMAL);
        }

        // Divider 0-1
        if (dividerAddressReceiver != null) {
            dividerAddressReceiver.setTextColor(currentStep >= 1 ? primaryColor : neutralColor);
        }

        // Receiver (Step 1)
        if (tvStepReceiver != null) {
            tvStepReceiver.setTextColor(currentStep >= 1 ? primaryColor : neutralColor);
            tvStepReceiver.setTypeface(null, currentStep == 1 ? Typeface.BOLD : Typeface.NORMAL);
        }

        // Divider 1-2
        if (dividerReceiverDelivery != null) {
            dividerReceiverDelivery.setTextColor(currentStep >= 2 ? primaryColor : neutralColor);
        }

        // Delivery (Step 2)
        if (tvStepDelivery != null) {
            tvStepDelivery.setTextColor(currentStep >= 2 ? primaryColor : neutralColor);
            tvStepDelivery.setTypeface(null, currentStep == 2 ? Typeface.BOLD : Typeface.NORMAL);
        }

        // Divider 2-3
        if (dividerDeliveryCheckout != null) {
            dividerDeliveryCheckout.setTextColor(currentStep >= 3 ? primaryColor : neutralColor);
        }

        // Checkout (Step 3)
        if (tvStepCheckout != null) {
            tvStepCheckout.setTextColor(currentStep >= 3 ? primaryColor : neutralColor);
            tvStepCheckout.setTypeface(null, currentStep == 3 ? Typeface.BOLD : Typeface.NORMAL);
        }
    }

    private void handleBackNavigation() {
        if (currentStep > 0) {
            goToStep(currentStep - 1);
        } else {
            finish();
        }
    }
}
