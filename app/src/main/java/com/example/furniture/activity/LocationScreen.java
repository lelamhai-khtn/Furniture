package com.example.furniture.activity;

import android.content.Intent;
import android.net.Uri;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;

import com.example.furniture.BaseActivity;
import com.example.furniture.R;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;

public class LocationScreen extends BaseActivity implements OnMapReadyCallback {
    private GoogleMap mMap;

    @Override
    protected int getLayoutResourceId() {
        return R.layout.activity_location_screen;
    }

    @Override
    protected void init() {
        View btnBack = findViewById(R.id.btn_back);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        View btnFacebook = findViewById(R.id.btn_facebook);
        if (btnFacebook != null) {
            btnFacebook.setOnClickListener(v -> {
                Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse("https://www.facebook.com/lelamhai/"));
                startActivity(intent);
            });
        }

        View btnGmail = findViewById(R.id.btn_gmail);
        if (btnGmail != null) {
            btnGmail.setOnClickListener(v -> {
                Intent intent = new Intent(Intent.ACTION_SENDTO);
                intent.setData(Uri.parse("mailto:lelamhai@gmail.com"));
                intent.putExtra(Intent.EXTRA_SUBJECT, "Contact Store Furniture");
                try {
                    startActivity(intent);
                } catch (Exception e) {
                    Toast.makeText(this, "No email app found", Toast.LENGTH_SHORT).show();
                }
            });
        }

        View btnTiktok = findViewById(R.id.btn_tiktok);
        if (btnTiktok != null) {
            btnTiktok.setOnClickListener(v -> {
                Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse("https://www.tiktok.com/@fastsquirrelcoffee"));
                startActivity(intent);
            });
        }

        TextView tvPhone = findViewById(R.id.tv_phone);
        if (tvPhone != null) {
            tvPhone.setOnClickListener(v -> {
                String phoneNumber = tvPhone.getText().toString();
                Intent intent = new Intent(Intent.ACTION_DIAL);
                intent.setData(Uri.parse("tel:" + phoneNumber));
                startActivity(intent);
            });
        }

        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager()
                .findFragmentById(R.id.map);
        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        }
    }

    @Override
    protected void setTitle() {
        TextView tvTitle = findViewById(R.id.tv_title_header);
        if (tvTitle != null) {
            tvTitle.setText("Store Location");
        }
    }

    @Override
    protected void data() {

    }

    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {
        mMap = googleMap;
        LatLng location = new LatLng(10.8480542987386, 106.78664738973153);
        mMap.addMarker(new MarkerOptions().position(location).title("Store Location"));
        mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(location, 15f));
    }
}
