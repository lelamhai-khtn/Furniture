package com.example.furniture.fragments.home;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.bumptech.glide.Glide;
import com.example.furniture.R;
import com.example.furniture.activity.FavoriteScreen;
import com.example.furniture.activity.LocationScreen;
import com.example.furniture.activity.NotificationScreen;
import com.example.furniture.activity.OrderScreen;
import com.example.furniture.activity.PersonalScreen;
import com.example.furniture.activity.SignInScreen;
import com.example.furniture.api.ApiClient;
import com.example.furniture.dialogs.DialogLoading;
import com.example.furniture.models.LogoutRequest;
import com.example.furniture.models.LogoutResponse;
import com.example.furniture.models.UserProfileResponse;
import com.example.furniture.utils.AuthSessionStore;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ProfileFragment extends Fragment {

    public ProfileFragment() {
        // Required empty public constructor
    }

    public static ProfileFragment newInstance() {
        return new ProfileFragment();
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_profile, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        TextView tvTitle = view.findViewById(R.id.tv_title_header);
        if (tvTitle != null) {
            tvTitle.setText("Profile");
        }

        loadUserProfile(view);

        LinearLayout layoutOrders = view.findViewById(R.id.layout_orders);
        LinearLayout layoutPersonal = view.findViewById(R.id.layout_personal_info);
        LinearLayout layoutFavorite = view.findViewById(R.id.layout_favorite);
        LinearLayout layoutNotifications = view.findViewById(R.id.layout_notifications);
        LinearLayout layoutStoreLocation = view.findViewById(R.id.layout_store_location);
        Button btnSignOut = view.findViewById(R.id.btnSignUp);

        if (layoutOrders != null) {
            layoutOrders.setOnClickListener(v -> {
                Intent intent = new Intent(getActivity(), OrderScreen.class);
                startActivity(intent);
            });
        }

        if (layoutPersonal != null) {
            layoutPersonal.setOnClickListener(v -> {
                Intent intent = new Intent(getActivity(), PersonalScreen.class);
                startActivity(intent);
            });
        }

        if (layoutFavorite != null) {
            layoutFavorite.setOnClickListener(v -> {
                Intent intent = new Intent(getActivity(), FavoriteScreen.class);
                startActivity(intent);
            });
        }

        if (layoutNotifications != null) {
            layoutNotifications.setOnClickListener(v -> {
                Intent intent = new Intent(getActivity(), NotificationScreen.class);
                startActivity(intent);
            });
        }

        if (layoutStoreLocation != null) {
            layoutStoreLocation.setOnClickListener(v -> {
                Intent intent = new Intent(getActivity(), LocationScreen.class);
                startActivity(intent);
            });
        }

        if (btnSignOut != null) {
            btnSignOut.setOnClickListener(v -> signOut());
        }
    }

    private void signOut() {
        AuthSessionStore sessionStore = new AuthSessionStore(requireContext());
        String token = null;
        if (sessionStore.get() != null) {
            token = sessionStore.get().getAccessToken();
        }

        DialogLoading loadingDialog = new DialogLoading(requireContext());
        loadingDialog.showLoading("Đang đăng xuất...");

        ApiClient.getAuthApi().logout(new LogoutRequest(token)).enqueue(new Callback<LogoutResponse>() {
            @Override
            public void onResponse(@NonNull Call<LogoutResponse> call, @NonNull Response<LogoutResponse> response) {
                if (!isAdded()) {
                    return;
                }
                loadingDialog.dismiss();
                sessionStore.clear();
                navigateToLogin();
            }

            @Override
            public void onFailure(@NonNull Call<LogoutResponse> call, @NonNull Throwable t) {
                if (!isAdded()) {
                    return;
                }
                loadingDialog.dismiss();
                sessionStore.clear();
                navigateToLogin();
            }
        });
    }

    private void navigateToLogin() {
        if (getActivity() == null) {
            return;
        }
        Intent intent = new Intent(getActivity(), SignInScreen.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        getActivity().finish();
    }

    private void loadUserProfile(View view) {
        ImageView ivAvatar = view.findViewById(R.id.iv_avatar);
        TextView tvEmail = view.findViewById(R.id.tvEmail);

        ApiClient.getUserApi().getUserProfile().enqueue(new Callback<UserProfileResponse>() {
            @Override
            public void onResponse(@NonNull Call<UserProfileResponse> call, @NonNull Response<UserProfileResponse> response) {
                if (!isAdded()) {
                    return;
                }
                if (response.isSuccessful() && response.body() != null) {
                    UserProfileResponse profile = response.body();
                    if (tvEmail != null && profile.getEmail() != null) {
                        tvEmail.setText(profile.getEmail());
                    }
                    if (ivAvatar != null && profile.getAvatar() != null && !profile.getAvatar().trim().isEmpty()) {
                        Glide.with(ProfileFragment.this)
                                .load(profile.getAvatar())
                                .placeholder(R.drawable.avatar)
                                .error(R.drawable.avatar)
                                .into(ivAvatar);
                    }
                }
            }

            @Override
            public void onFailure(@NonNull Call<UserProfileResponse> call, @NonNull Throwable t) {
                // Ignore
            }
        });
    }
}
