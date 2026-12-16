package com.example.furniture.fragments.checkout;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.furniture.R;
import com.example.furniture.activity.CheckoutScreen;
import com.google.android.material.textfield.TextInputLayout;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class DeliveryScheduleFragment extends Fragment {
    private EditText etDeliveryDate;
    private AutoCompleteTextView tvDeliveryTimeSlot;

    public DeliveryScheduleFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_delivery_schedule, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        etDeliveryDate = view.findViewById(R.id.et_delivery_date);
        TextInputLayout tilDeliveryDate = view.findViewById(R.id.til_delivery_date);
        tvDeliveryTimeSlot = view.findViewById(R.id.tv_delivery_timeslot);
        Button btnNext = view.findViewById(R.id.btn_next_delivery);

        String today = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Calendar.getInstance().getTime());
        String defaultTimeSlot = "Buổi chiều (14:00 – 17:00)";

        if (getActivity() instanceof CheckoutScreen) {
            CheckoutScreen activity = (CheckoutScreen) getActivity();
            if (activity.getDeliveryDate() != null && !activity.getDeliveryDate().trim().isEmpty()) {
                today = activity.getDeliveryDate();
            } else {
                activity.setDeliveryDate(today);
            }

            if (activity.getDeliveryTimeSlot() != null && !activity.getDeliveryTimeSlot().trim().isEmpty()) {
                defaultTimeSlot = activity.getDeliveryTimeSlot();
            } else {
                activity.setDeliveryTimeSlot(defaultTimeSlot);
            }
        }

        final String finalToday = today;
        final String finalDefaultTimeSlot = defaultTimeSlot;

        if (etDeliveryDate != null) {
            etDeliveryDate.setText(finalToday);
        }

        View.OnClickListener showDatePicker = v -> {
            Calendar calendar = Calendar.getInstance();
            try {
                if (etDeliveryDate != null && etDeliveryDate.getText() != null) {
                    String[] parts = etDeliveryDate.getText().toString().trim().split("-");
                    if (parts.length == 3) {
                        calendar.set(Integer.parseInt(parts[0]), Integer.parseInt(parts[1]) - 1, Integer.parseInt(parts[2]));
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }

            View dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_date_picker, null);
            DatePicker datePicker = dialogView.findViewById(R.id.datePicker);

            final AlertDialog[] dialogHolder = new AlertDialog[1];
            final boolean[] isInitialized = {false};

            datePicker.init(
                    calendar.get(Calendar.YEAR),
                    calendar.get(Calendar.MONTH),
                    calendar.get(Calendar.DAY_OF_MONTH),
                    (view1, year, monthOfYear, dayOfMonth) -> {
                        if (!isInitialized[0]) {
                            return;
                        }
                        Calendar selectedCal = Calendar.getInstance();
                        selectedCal.set(year, monthOfYear, dayOfMonth);
                        String dateStr = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(selectedCal.getTime());
                        if (etDeliveryDate != null) {
                            etDeliveryDate.setText(dateStr);
                        }
                        if (getActivity() instanceof CheckoutScreen) {
                            ((CheckoutScreen) getActivity()).setDeliveryDate(dateStr);
                        }
                        if (dialogHolder[0] != null) {
                            dialogHolder[0].dismiss();
                        }
                    }
            );
            isInitialized[0] = true;

            dialogHolder[0] = new AlertDialog.Builder(requireContext())
                    .setView(dialogView)
                    .setTitle("Select Delivery Date")
                    .create();

            dialogHolder[0].show();
        };

        if (etDeliveryDate != null) {
            etDeliveryDate.setOnClickListener(showDatePicker);
            etDeliveryDate.setFocusable(false);
            etDeliveryDate.setFocusableInTouchMode(false);
            etDeliveryDate.setClickable(true);
        }

        if (tilDeliveryDate != null) {
            tilDeliveryDate.setEndIconOnClickListener(showDatePicker);
            tilDeliveryDate.setOnClickListener(showDatePicker);
        }

        if (tvDeliveryTimeSlot != null) {
            tvDeliveryTimeSlot.setText(finalDefaultTimeSlot, false);
            tvDeliveryTimeSlot.setOnItemClickListener((parent, view12, position, id) -> {
                String selectedSlot = parent.getItemAtPosition(position).toString();
                if (getActivity() instanceof CheckoutScreen) {
                    ((CheckoutScreen) getActivity()).setDeliveryTimeSlot(selectedSlot);
                }
            });
        }

        if (btnNext != null) {
            btnNext.setOnClickListener(v -> {
                if (getActivity() instanceof CheckoutScreen) {
                    CheckoutScreen activity = (CheckoutScreen) getActivity();
                    String date = etDeliveryDate != null ? etDeliveryDate.getText().toString().trim() : finalToday;
                    String timeSlot = tvDeliveryTimeSlot != null ? tvDeliveryTimeSlot.getText().toString().trim() : finalDefaultTimeSlot;
                    activity.setDeliveryDate(date);
                    activity.setDeliveryTimeSlot(timeSlot);
                    activity.goToStep(3);
                }
            });
        }
    }
}
