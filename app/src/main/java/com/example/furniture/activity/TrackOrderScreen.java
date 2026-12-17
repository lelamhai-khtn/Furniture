package com.example.furniture.activity;

import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;

import com.example.furniture.BaseActivity;
import com.example.furniture.R;
import com.example.furniture.api.ApiClient;
import com.example.furniture.models.OrderDetailResponse;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.LatLngBounds;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.gms.maps.model.PolylineOptions;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class TrackOrderScreen extends BaseActivity implements OnMapReadyCallback {

    private GoogleMap mMap;
    private final ExecutorService executorService = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private final LatLng initialStoreLatLng = new LatLng(10.848054, 106.786647);
    private LatLng initialCustomerLatLng = new LatLng(10.776530, 106.700980);

    @Override
    protected int getLayoutResourceId() {
        return R.layout.activity_track_order_screen;
    }

    @Override
    protected void init() {
        View btnBack = findViewById(R.id.btn_back);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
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
            tvTitle.setText("Track Order");
        }
    }

    @Override
    protected void data() {
        int orderId = getIntent().getIntExtra("orderId", -1);
        if (orderId != -1) {
            ApiClient.getOrderApi().getOrderDetail(orderId).enqueue(new Callback<OrderDetailResponse>() {
                @Override
                public void onResponse(@NonNull Call<OrderDetailResponse> call, @NonNull Response<OrderDetailResponse> response) {
                    if (isFinishing()) {
                        return;
                    }
                    if (response.isSuccessful() && response.body() != null) {
                        OrderDetailResponse detail = response.body();

                        // 1. Payment status
                        TextView tvPaymentStatus = findViewById(R.id.tv_payment_status);
                        if (tvPaymentStatus != null && detail.getPayment() != null) {
                            String pStatus = detail.getPayment().getPaymentStatus();
                            tvPaymentStatus.setText(pStatus != null ? pStatus : "Chưa thanh toán");
                        }

                        // 2. Timeline status
                        updateTimeline(detail.getOrderStatus());

                        // 3. Map routing to shippingAddress
                        String address = detail.getShippingAddress();
                        if (address != null && !address.trim().isEmpty()) {
                            geocodeAndRouteToAddress(address);
                        }
                    } else {
                        Toast.makeText(TrackOrderScreen.this, "Lỗi server: " + response.code(), Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onFailure(@NonNull Call<OrderDetailResponse> call, @NonNull Throwable t) {
                    if (isFinishing()) {
                        return;
                    }
                    Toast.makeText(TrackOrderScreen.this, "Lỗi kết nối: " + t.getMessage(), Toast.LENGTH_LONG).show();
                }
            });
        } else {
            Toast.makeText(this, "Không tìm thấy Order ID", Toast.LENGTH_SHORT).show();
        }
    }

    private void updateTimeline(String orderStatus) {
        if (orderStatus == null) orderStatus = "";
        String status = orderStatus.trim().toLowerCase();

        int activeLevel;
        if (status.contains("đã giao") || status.contains("delivered") || status.contains("completed")) {
            activeLevel = 4;
        } else if (status.contains("đang giao") || status.contains("shipping") || status.contains("in delivery")) {
            activeLevel = 3;
        } else if (status.contains("đang xử lý") || status.contains("processing")) {
            activeLevel = 2;
        } else if (status.contains("xác nhận từ shop") || status.contains("shop confirmed") || status.contains("confirmed")) {
            activeLevel = 1;
        } else {
            activeLevel = 0; // pending confirmation
        }

        View dotDelivered = findViewById(R.id.view_dot_delivered);
        View lineDelivered = findViewById(R.id.view_line_delivered);
        View dotShipping = findViewById(R.id.view_dot_shipping);
        View lineShipping = findViewById(R.id.view_line_shipping);
        View dotProcessing = findViewById(R.id.view_dot_processing);
        View lineProcessing = findViewById(R.id.view_line_processing);
        View dotShopConfirmed = findViewById(R.id.view_dot_shop_confirmed);
        View lineShopConfirmed = findViewById(R.id.view_line_shop_confirmed);
        View dotPendingConfirmation = findViewById(R.id.view_dot_pending_confirmation);

        int activeColor = ContextCompat.getColor(this, R.color.Primary100);
        int inactiveColor = ContextCompat.getColor(this, R.color.Neutral40);

        // Step 5 (Pending Confirmation) - index 0
        if (dotPendingConfirmation != null) {
            dotPendingConfirmation.setBackgroundTintList(ColorStateList.valueOf(activeLevel >= 0 ? activeColor : inactiveColor));
        }
        // Step 4 (Shop Confirmed) - index 1
        if (dotShopConfirmed != null) {
            dotShopConfirmed.setBackgroundTintList(ColorStateList.valueOf(activeLevel >= 1 ? activeColor : inactiveColor));
        }
        if (lineShopConfirmed != null) {
            lineShopConfirmed.setBackgroundColor(activeLevel >= 1 ? activeColor : inactiveColor);
        }
        // Step 3 (Processing) - index 2
        if (dotProcessing != null) {
            dotProcessing.setBackgroundTintList(ColorStateList.valueOf(activeLevel >= 2 ? activeColor : inactiveColor));
        }
        if (lineProcessing != null) {
            lineProcessing.setBackgroundColor(activeLevel >= 2 ? activeColor : inactiveColor);
        }
        // Step 2 (Shipping) - index 3
        if (dotShipping != null) {
            dotShipping.setBackgroundTintList(ColorStateList.valueOf(activeLevel >= 3 ? activeColor : inactiveColor));
        }
        if (lineShipping != null) {
            lineShipping.setBackgroundColor(activeLevel >= 3 ? activeColor : inactiveColor);
        }
        // Step 1 (Delivered) - index 4
        if (dotDelivered != null) {
            dotDelivered.setBackgroundTintList(ColorStateList.valueOf(activeLevel >= 4 ? activeColor : inactiveColor));
        }
        if (lineDelivered != null) {
            lineDelivered.setBackgroundColor(activeLevel >= 4 ? activeColor : inactiveColor);
        }
    }

    private void geocodeAndRouteToAddress(String addressStr) {
        executorService.execute(() -> {
            LatLng destLatLng = parseOrGeocodeLocation(addressStr);
            if (destLatLng != null) {
                initialCustomerLatLng = destLatLng;
                mainHandler.post(() -> drawRoute(initialStoreLatLng, initialCustomerLatLng));
            }
        });
    }

    private LatLng parseOrGeocodeLocation(String locStr) {
        if (locStr.contains(",")) {
            try {
                String[] parts = locStr.split(",");
                if (parts.length == 2) {
                    double lat = Double.parseDouble(parts[0].trim());
                    double lng = Double.parseDouble(parts[1].trim());
                    return new LatLng(lat, lng);
                }
            } catch (Exception ignored) {
            }
        }

        try {
            android.location.Geocoder geocoder = new android.location.Geocoder(this, Locale.getDefault());
            List<android.location.Address> addresses = geocoder.getFromLocationName(locStr, 1);
            if (addresses != null && !addresses.isEmpty()) {
                android.location.Address address = addresses.get(0);
                return new LatLng(address.getLatitude(), address.getLongitude());
            }
        } catch (Exception ignored) {
        }
        return null;
    }

    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {
        mMap = googleMap;
        mMap.getUiSettings().setZoomControlsEnabled(true);

        mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(initialStoreLatLng, 13f));

        // Draw route on map
        drawRoute(initialStoreLatLng, initialCustomerLatLng);
    }

    private void drawRoute(LatLng latLngA, LatLng latLngB) {
        if (mMap == null) return;

        executorService.execute(() -> {
            RouteResult routeResult = fetchRoute(latLngA, latLngB);

            mainHandler.post(() -> {
                mMap.clear();

                // Add Marker A (Store)
                mMap.addMarker(new MarkerOptions()
                        .position(latLngA)
                        .title("Store Location")
                        .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_GREEN)));

                // Add Marker B (Customer)
                mMap.addMarker(new MarkerOptions()
                        .position(latLngB)
                        .title("Destination")
                        .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_RED)));

                List<LatLng> polylinePoints = routeResult != null ? routeResult.points : new ArrayList<>();
                if (polylinePoints.isEmpty()) {
                    polylinePoints.add(latLngA);
                    polylinePoints.add(latLngB);
                }

                // Draw route line on map
                PolylineOptions lineOptions = new PolylineOptions()
                        .addAll(polylinePoints)
                        .width(14f)
                        .color(Color.parseColor("#316e6e"))
                        .geodesic(true);

                mMap.addPolyline(lineOptions);

                // Zoom map camera to fit both points A and B with padding
                LatLngBounds.Builder builder = new LatLngBounds.Builder();
                for (LatLng point : polylinePoints) {
                    builder.include(point);
                }
                LatLngBounds bounds = builder.build();
                mMap.animateCamera(CameraUpdateFactory.newLatLngBounds(bounds, 150));
            });
        });
    }

    private RouteResult fetchRoute(LatLng start, LatLng end) {
        return fetchOsrmRoute(start, end);
    }

    private RouteResult fetchOsrmRoute(LatLng start, LatLng end) {
        try {
            String urlStr = String.format(Locale.US,
                    "https://router.project-osrm.org/route/v1/driving/%.6f,%.6f;%.6f,%.6f?overview=full&geometries=polyline",
                    start.longitude, start.latitude, end.longitude, end.latitude);

            URL url = new URL(urlStr);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");
            connection.setRequestProperty("User-Agent", "FurnitureApp/1.0 (Android)");
            connection.setConnectTimeout(8000);
            connection.setReadTimeout(8000);

            if (connection.getResponseCode() == 200) {
                BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream(), StandardCharsets.UTF_8));
                StringBuilder builder = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    builder.append(line);
                }
                reader.close();

                JSONObject root = new JSONObject(builder.toString());
                JSONArray routes = root.optJSONArray("routes");
                if (routes != null && routes.length() > 0) {
                    JSONObject route = routes.getJSONObject(0);
                    double distanceMeters = route.optDouble("distance", 0);
                    double durationSeconds = route.optDouble("duration", 0);
                    String geometryStr = route.optString("geometry", "");

                    List<LatLng> decodedPoints = decodePolyline(geometryStr);
                    return new RouteResult(decodedPoints, distanceMeters / 1000.0, (int) Math.ceil(durationSeconds / 60.0));
                }
            }
        } catch (Exception ignored) {
        }
        return null;
    }

    private List<LatLng> decodePolyline(String encoded) {
        List<LatLng> poly = new ArrayList<>();
        if (encoded == null || encoded.isEmpty()) return poly;
        int index = 0, len = encoded.length();
        int lat = 0, lng = 0;

        while (index < len) {
            int b, shift = 0, result = 0;
            do {
                b = encoded.charAt(index++) - 63;
                result |= (b & 0x1f) << shift;
                shift += 5;
            } while (b >= 0x20);
            int dlat = ((result & 1) != 0 ? ~(result >> 1) : (result >> 1));
            lat += dlat;

            shift = 0;
            result = 0;
            do {
                b = encoded.charAt(index++) - 63;
                result |= (b & 0x1f) << shift;
                shift += 5;
            } while (b >= 0x20);
            int dlng = ((result & 1) != 0 ? ~(result >> 1) : (result >> 1));
            lng += dlng;

            LatLng p = new LatLng((((double) lat / 1E5)), (((double) lng / 1E5)));
            poly.add(p);
        }
        return poly;
    }

    private static class RouteResult {
        final List<LatLng> points;
        final double distanceKm;
        final int durationMin;

        RouteResult(List<LatLng> points, double distanceKm, int durationMin) {
            this.points = points;
            this.distanceKm = distanceKm;
            this.durationMin = durationMin;
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executorService.shutdown();
    }
}
