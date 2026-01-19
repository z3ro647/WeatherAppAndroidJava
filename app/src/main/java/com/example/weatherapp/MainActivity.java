package com.example.weatherapp;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.EditText;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import com.android.volley.Request;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;

import org.json.JSONArray;
import org.json.JSONObject;

public class MainActivity extends AppCompatActivity {

    private Button button;
    private TextView textView;
    private EditText editText;
    private FusedLocationProviderClient fusedLocationClient;

    private static final int LOCATION_PERMISSION_REQUEST_CODE = 100;
    private static final String API_KEY = "d2c557e2fb0a15a77dd9aaf2f184919e"; // Replace with your OpenWeatherMap API Key

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        editText = findViewById(R.id.editTextText);
        textView = findViewById(R.id.textView);
        button = findViewById(R.id.button);

        // Initialize location provider
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        //button.setOnClickListener(v -> checkLocationPermission());
        button.setOnClickListener(v -> {
            String city = editText.getText().toString().trim();

            String weatherUrl;

            if (city.isEmpty()) {
                weatherUrl = "https://api.openweathermap.org/data/2.5/weather?q=pokhara&units=metric&appid=" + API_KEY;
            } else {
                weatherUrl = "https://api.openweathermap.org/data/2.5/weather?q=" + city + "&units=metric&appid=" + API_KEY;
            }

            fetchWeatherCityData(weatherUrl);
        });
    }

    private void checkLocationPermission() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED &&
                ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {

            // Request location permissions
            ActivityCompat.requestPermissions(
                    this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION},
                    LOCATION_PERMISSION_REQUEST_CODE
            );
        } else {
            // Permissions already granted, fetch location
            fetchLocation();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == LOCATION_PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                // Permission granted, fetch location
                fetchLocation();
            } else {
                // Permission denied, show message
                Toast.makeText(this, "Location permission denied!", Toast.LENGTH_SHORT).show();
            }
        }
    }

    @SuppressLint("MissingPermission")
    private void fetchLocation() {
        fusedLocationClient.getLastLocation()
                .addOnSuccessListener(location -> {
                    if (location != null) {
                        double latitude = location.getLatitude();
                        double longitude = location.getLongitude();
                        String weatherUrl = "https://api.openweathermap.org/data/2.5/weather?lat=" + latitude + "&lon=" + longitude + "&units=metric&appid=" + API_KEY;
                        //String weatherUrl = "https://api.openweathermap.org/data/2.5/weather?q=" + editText + "&units=metric&appid=" + API_KEY;

                        // Debugging: Log URL
                        //System.out.println("Weather API URL: " + weatherUrl);
                        Log.d("Weeather API URL: ", weatherUrl);

                        fetchWeatherData(weatherUrl);
                    } else {
                        textView.setText("Could not get location.");
                    }
                })
                .addOnFailureListener(e -> Toast.makeText(this, "Failed to get location", Toast.LENGTH_SHORT).show());
    }

    private void fetchWeatherData(String url) {
        System.out.println("Weather API URL: " + url);
        StringRequest request = new StringRequest(Request.Method.GET, url,
                response -> {
                    try {
                        JSONObject jsonResponse = new JSONObject(response);
                        JSONObject main = jsonResponse.getJSONObject("main");
                        String temperature = main.getString("temp");
                        String city = jsonResponse.getString("name");
                        System.out.println("Weather response: " + main);

                        // Update UI with fetched data
                        //textView.setText(temperature + "°C in " + city);
                        textView.setText("Weather in " + city + " is " + temperature);
                    } catch (Exception e) {
                        textView.setText("Error parsing data!");
                        e.printStackTrace();
                    }
                },
                error -> {
                    textView.setText("Error fetching weather!");
                    error.printStackTrace();
                });

        Volley.newRequestQueue(this).add(request);
    }

    private void fetchWeatherCityData(String url) {
        StringRequest request = new StringRequest(Request.Method.GET, url,
                response -> {
                    try {
                        JSONObject jsonResponse = new JSONObject(response);
                        //System.out.println(jsonResponse);
                        JSONObject main = jsonResponse.getJSONObject("main");
                        JSONArray weatherArray = jsonResponse.getJSONArray("weather");
                        JSONObject weatherObject = weatherArray.getJSONObject(0);
                        String description = weatherObject.getString("description");
                        Log.d("WEATHER_DEBUG", "Weather description: " + description);
                        String temperature = main.getString("temp");
                        String city = jsonResponse.getString("name");
                        System.out.println("Weather response: " + main);

                        // Update UI with fetched data
                        //textView.setText(temperature + "°C in " + city);
                        textView.setText("Weather in " + city + " is " + temperature + " and it's " + description);
                    } catch (Exception e) {
                        textView.setText("Error parsing data!");
                        e.printStackTrace();
                    }
                },
                error -> {
                    textView.setText("Error fetching weather!");
                    error.printStackTrace();
                });

        Volley.newRequestQueue(this).add(request);
    }
}