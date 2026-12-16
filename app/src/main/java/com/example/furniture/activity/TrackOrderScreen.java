package com.example.furniture.activity;

import android.content.Intent;
import android.graphics.Color;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;

import com.example.furniture.BaseActivity;
import com.example.furniture.R;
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

public class TrackOrderScreen extends BaseActivity implements OnMapReadyCallback {

    private GoogleMap mMap;
    private final ExecutorService executorService = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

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

        View btnHomeIcon = findViewById(R.id.btn_home_icon);
        if (btnHomeIcon != null) {
            btnHomeIcon.setOnClickListener(v -> {
                Intent intent = new Intent(this, MainScreen.class);
                startActivity(intent);
                finish();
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
            tvTitle.setText("Track Order");
        }
    }

    @Override
    protected void data() {

    }

    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {
        mMap = googleMap;
        mMap.getUiSettings().setZoomControlsEnabled(true);

        // Initial default location: Ho Chi Minh City & Store
        LatLng defaultStore = new LatLng(10.848054, 106.786647);
        LatLng defaultCustomer = new LatLng(10.776530, 106.700980);

        mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(defaultStore, 13f));

        // Draw demo route on map
        drawRoute(defaultStore, defaultCustomer);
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
