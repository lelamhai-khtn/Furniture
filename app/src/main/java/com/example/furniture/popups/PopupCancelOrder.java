package com.example.furniture.popups;

import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.furniture.R;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;

public class PopupCancelOrder extends BottomSheetDialogFragment {
    private final int orderId;
    private final OnConfirmListener listener;

    public interface OnConfirmListener {
        void onConfirm();
    }

    public PopupCancelOrder(int orderId, OnConfirmListener listener) {
        this.orderId = orderId;
        this.listener = listener;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.popup_avatar_confirm, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        View bottomSheet = (View) view.getParent();
        if (bottomSheet != null) {
            bottomSheet.setBackgroundTintList(ColorStateList.valueOf(Color.WHITE));
        }

        TextView tvTitle = view.findViewById(R.id.tv_title);
        TextView tvMessage = view.findViewById(R.id.tv_message);
        ImageButton btnClose = view.findViewById(R.id.btn_close);
        Button btnYes = view.findViewById(R.id.btn_yes);
        Button btnNo = view.findViewById(R.id.btn_no);

        if (tvTitle != null) {
            tvTitle.setText("Cancel Order");
        }
        if (tvMessage != null) {
            tvMessage.setText("Are you sure you want to cancel order #ORD-" + orderId + "?");
        }
        if (btnYes != null) {
            btnYes.setText("Yes");
        }
        if (btnNo != null) {
            btnNo.setText("No");
        }

        if (btnClose != null) {
            btnClose.setOnClickListener(v -> dismiss());
        }

        if (btnNo != null) {
            btnNo.setOnClickListener(v -> dismiss());
        }

        if (btnYes != null) {
            btnYes.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onConfirm();
                }
                dismiss();
            });
        }
    }
}
