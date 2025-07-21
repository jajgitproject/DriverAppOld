package com.ecodriverapp.utils;

import static com.ecodriverapp.activity.Home.REQUEST_CHECK_SETTINGS;
import static com.ecodriverapp.gpsTracker.LocationUpdatesService.ACTION_BROADCAST;
import static com.ecodriverapp.gpsTracker.LocationUpdatesService.EXTRA_LOCATION;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.IntentSender;
import android.content.pm.PackageManager;
import android.location.Location;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;

import com.ecodriverapp.BuildConfig;
import com.google.android.gms.common.api.ApiException;
import com.google.android.gms.common.api.ResolvableApiException;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.Granularity;
import com.google.android.gms.location.LocationCallback;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationResult;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.LocationSettingsRequest;
import com.google.android.gms.location.LocationSettingsResponse;
import com.google.android.gms.location.LocationSettingsStatusCodes;
import com.google.android.gms.location.Priority;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.Task;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.UnknownHostException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

/**
 * Created by saura on 03-05-2017.
 */

public class LocationUtils {
    private static final String TAG = "LocationUtils";
    public static final String STOP = "Stop";
    private static LocationUtils mContext;
    private Activity activity;
    private Location location;
    private Location old_location;
    private BufferedReader br;
    private static BufferedReader bufferedReader;
    public static long milis;

    private FusedLocationProviderClient mFusedLocationClient;
    private LocationRequest locationRequest;
    private LocationCallback locationCallback;

    public LocationUtils(Activity activity) {
        this.activity = activity;
        this.mContext = this;
        if (locationRequest == null) {

            locationRequest = new LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 2000)
                    .setMinUpdateDistanceMeters(0)
                    .setIntervalMillis(2000).
                    setGranularity(Granularity.GRANULARITY_PERMISSION_LEVEL).
                    setWaitForAccurateLocation(true).build();

            mFusedLocationClient = LocationServices.getFusedLocationProviderClient(activity);
            locationCallback = new LocationCallback() {
                @Override
                public void onLocationResult(LocationResult locationResult) {
                    if (locationResult == null) {
                        return;
                    }
                    Location location = locationResult.getLastLocation();
                    Intent intent = new Intent(ACTION_BROADCAST);
                    intent.putExtra(EXTRA_LOCATION, location);
                    if (location != null && !location.isFromMockProvider()) {
                        LocalBroadcastManager.getInstance(activity).sendBroadcast(intent);
                    }
                    LocationUtils.this.location = location;

                }
            };// 5 seconds

            if (ActivityCompat.checkSelfPermission(activity, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(activity, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
                // TODO: Consider calling
                //    ActivityCompat#requestPermissions
                // here to request the missing permissions, and then overriding
                //   public void onRequestPermissionsResult(int requestCode, String[] permissions,
                //                                          int[] grantResults)
                // to handle the case where the user grants the permission. See the documentation
                // for ActivityCompat#requestPermissions for more details.
                return;
            }
            mFusedLocationClient.requestLocationUpdates(locationRequest, locationCallback, null);

        }
    }


    public static LocationUtils getContext() {
        return mContext;
    }

    LocationUtils() {
    }

    public void disconnect() {
        mFusedLocationClient.removeLocationUpdates(locationCallback);
    }


    /**
     * calculates the distance between two locations in MILES
     */
    private double distance(double lat1, double lng1, double lat2, double lng2) {

        double earthRadius = 6371; // in miles, change to 6371 for kilometer output

        double dLat = Math.toRadians(lat2 - lat1);
        double dLng = Math.toRadians(lng2 - lng1);

        double sindLat = Math.sin(dLat / 2);
        double sindLng = Math.sin(dLng / 2);

        double a = Math.pow(sindLat, 2) + Math.pow(sindLng, 2)
                * Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2));

        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        Log.e("Distance", "" + (earthRadius * c) * 1000 + " meter");

        return earthRadius * c; // output distance, in KM
    }


    public Location getLocation() {
        if (location != null) {
            return location;
        }
        return null;
    }


    public String getCurrentAddress() {

        if (location == null) {
            return "0";
        }

        final String[] parsedDistance = new String[1];


        Thread thread = new Thread(new Runnable() {
            @Override
            public void run() {
                try {

                    URL url = new URL("https://maps.googleapis.com/maps/api/geocode/json?latlng="
                            + location.getLatitude()
                            + ","
                            + location.getLongitude()
                            + "&sensor=true&key=" + BuildConfig.MAP_KEY);
                    final HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                    conn.setRequestMethod("POST");

                    try {

                        br = new BufferedReader(new InputStreamReader(conn.getInputStream(), "UTF-8"));
//                    InputStream in = new BufferedInputStream(conn.getInputStream());

                    } catch (UnknownHostException exception) {

                        exception.printStackTrace();
                    }
                    String result = "";


                    String str;
                    if (br != null) {

                        while ((str = br.readLine()) != null) {
                            result += str;
                        }
                    }
//                    response = IOUtils.toString(in, "UTF-8");
//                    response = result;

                    JSONObject jObject = new JSONObject(result);
                    if (jObject.getString("status").equalsIgnoreCase("OK")) {
                        JSONArray resultArr = jObject.getJSONArray("results");
                        JSONObject addrObj = resultArr.getJSONObject(0);
                        JSONArray addrArr = addrObj.getJSONArray("address_components");

                        String premise = "";
                        String sublocality = "";
                        String sublocality_level_1 = "";
                        String locality = "";

                        try {
                            premise = addrArr.getJSONObject(0).getString(
                                    "short_name");
                            sublocality = addrArr.getJSONObject(1).getString(
                                    "short_name");
                            sublocality_level_1 = addrArr.getJSONObject(2)
                                    .getString("short_name");
                            locality = addrArr.getJSONObject(3).getString(
                                    "short_name");
                        } catch (Exception e1) {
                            e1.printStackTrace();
                        }

                        parsedDistance[0] = addrObj.getString("formatted_address");
                    } else {
                        parsedDistance[0] = "0";
                    }

                } catch (IOException | JSONException e) {
                    e.printStackTrace();
                }
            }
        });
        thread.start();
        try {
            thread.join();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        if (parsedDistance[0] != null && !parsedDistance[0].trim().equalsIgnoreCase("")) {
            Log.e("ADDRESS", parsedDistance[0]);
            return parsedDistance[0];
        } else {
            Log.e("ADDRESS", "NOT FOUND");
            return "0";
        }

    }

    public static String getAddress(Location latLng) {

        final String[] parsedDistance = new String[1];


        Thread thread = new Thread(new Runnable() {
            @Override
            public void run() {
                try {

                    URL url = new URL("https://maps.googleapis.com/maps/api/geocode/json?latlng="
                            + latLng.getLatitude()
                            + ","
                            + latLng.getLongitude()
                            + "&sensor=true&key=" + BuildConfig.MAP_KEY);
                    final HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                    conn.setRequestMethod("POST");

                    try {

                        bufferedReader = new BufferedReader(new InputStreamReader(conn.getInputStream(), "UTF-8"));
//                    InputStream in = new BufferedInputStream(conn.getInputStream());

                    } catch (UnknownHostException exception) {

                        parsedDistance[0] = "0";
                    }
                    String result = "";


                    String str;
                    if (bufferedReader != null) {

                        while ((str = bufferedReader.readLine()) != null) {
                            result += str;
                        }
                    }
//                    response = IOUtils.toString(in, "UTF-8");
//                    response = result;

                    JSONObject jObject = new JSONObject(result);
                    if (jObject.getString("status").equalsIgnoreCase("OK")) {
                        JSONArray resultArr = jObject.getJSONArray("results");
                        JSONObject addrObj = resultArr.getJSONObject(0);
                        JSONArray addrArr = addrObj.getJSONArray("address_components");

                        String premise = "";
                        String sublocality = "";
                        String sublocality_level_1 = "";
                        String locality = "";

                        try {
                            premise = addrArr.getJSONObject(0).getString(
                                    "short_name");
                            sublocality = addrArr.getJSONObject(1).getString(
                                    "short_name");
                            sublocality_level_1 = addrArr.getJSONObject(2)
                                    .getString("short_name");
                            locality = addrArr.getJSONObject(3).getString(
                                    "short_name");
                        } catch (Exception e1) {
                            parsedDistance[0] = "0";
                        }

                        parsedDistance[0] = addrObj.getString("formatted_address");
                    } else {
                        parsedDistance[0] = "0";
                    }

                } catch (IOException | JSONException e) {
                    parsedDistance[0] = "0";
                }
            }
        });
        thread.start();
        try {
            thread.join();
        } catch (InterruptedException e) {
            parsedDistance[0] = "0";
        }

        if (parsedDistance[0] != null && !parsedDistance[0].trim().equalsIgnoreCase("")) {
            Log.e("ADDRESS", parsedDistance[0]);
            return parsedDistance[0];
        } else {
            Log.e("ADDRESS", "NOT FOUND");
            return "0";
        }

    }


    public void settingRequest() {
        LocationSettingsRequest.Builder builder = new LocationSettingsRequest.Builder().addLocationRequest(locationRequest);
        builder.setAlwaysShow(true); //this is the key ingredient

        Task<LocationSettingsResponse> result = LocationServices.getSettingsClient(activity).checkLocationSettings(builder.build());
        result.addOnFailureListener(activity, new OnFailureListener() {
            @Override
            public void onFailure(@NonNull Exception e) {
                int statusCode = ((ApiException) e).getStatusCode();
                switch (statusCode) {
                    case LocationSettingsStatusCodes.RESOLUTION_REQUIRED -> {
                        try {
                            // Show the dialog by calling startResolutionForResult(), and check the
                            // result in onActivityResult().
                            ResolvableApiException rae = (ResolvableApiException) e;
                            rae.startResolutionForResult(activity, REQUEST_CHECK_SETTINGS);
                        } catch (IntentSender.SendIntentException sie) {
                            Log.i(TAG, "PendingIntent unable to execute request.");
                        }
                    }
                    case LocationSettingsStatusCodes.SETTINGS_CHANGE_UNAVAILABLE -> {
                        String errorMessage = "Location settings are inadequate, and cannot be " +
                                "fixed here. Fix in Settings.";
                        Log.e(TAG, errorMessage);
                    }
                }
            }
        });
    }

    public static String getDateTime(long milliSeconds) {
        // Create a DateFormatter object for displaying date in specified format.
        SimpleDateFormat formatter = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale.getDefault());

        // Create a calendar object that will convert the date and time value in milliseconds to date.
        Calendar calendar = Calendar.getInstance();
        calendar.setTimeInMillis(milliSeconds);
        return formatter.format(calendar.getTime());
    }

    public static String getExpireTimeInFormat(long timeLeftInMillis) {
        int minutes = (int) (timeLeftInMillis / 1000) / 60;
        int seconds = (int) (timeLeftInMillis / 1000) % 60;
        return String.format(Locale.getDefault(),"%02d:%02d", minutes, seconds);
    }
    public static Long getExpireTime(long timeLeftInMillis,Location location) {
        return timeLeftInMillis-location.getTime();
    }

    public static String getSymbol(int index) {
        char symbol = "0ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789abcdefghijklmnopqrstuvwxyz".charAt((index));
        return String.valueOf(symbol);
    }


}
