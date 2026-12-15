package com.example.furniture.adapters;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;

import com.example.furniture.fragments.order.OrderTabFragment;

public class OrderPagerAdapter extends FragmentStateAdapter {

    public OrderPagerAdapter(@NonNull FragmentActivity fragmentActivity) {
        super(fragmentActivity);
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        switch (position) {
            case 0:
                return OrderTabFragment.newInstance("Shipping");
            case 1:
                return OrderTabFragment.newInstance("Completed");
            case 2:
                return OrderTabFragment.newInstance("Cancelled");
            default:
                return OrderTabFragment.newInstance("Shipping");
        }
    }

    @Override
    public int getItemCount() {
        return 3;
    }
}
