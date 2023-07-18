package com.ecodriverapp.utils;

import android.Manifest;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.IntentSender;
import android.content.pm.PackageManager;
import android.location.Location;
import android.os.Bundle;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.app.ActivityCompat;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;

import com.ecodriverapp.BuildConfig;
import com.ecodriverapp.R;
import com.ecodriverapp.network.ClientConnection;
import com.ecodriverapp.request.EndTrip;
import com.ecodriverapp.request.LatLon;
import com.ecodriverapp.sharedprefrences.SPreferenceKey;
import com.ecodriverapp.sharedprefrences.SharedPreferenceWriter;
import com.google.android.gms.common.ConnectionResult;
import com.google.android.gms.common.api.GoogleApiClient;
import com.google.android.gms.common.api.PendingResult;
import com.google.android.gms.common.api.ResultCallback;
import com.google.android.gms.common.api.Status;
import com.google.android.gms.location.LocationListener;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.LocationSettingsRequest;
import com.google.android.gms.location.LocationSettingsResult;
import com.google.android.gms.location.LocationSettingsStates;
import com.google.android.gms.location.LocationSettingsStatusCodes;
import com.google.android.gms.maps.model.LatLng;
import com.google.maps.android.PolyUtil;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.UnknownHostException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import static com.ecodriverapp.activity.Home.REQUEST_CHECK_SETTINGS;
import static com.ecodriverapp.gpsTracker.LocationUpdatesService.ACTION_BROADCAST;
import static com.ecodriverapp.gpsTracker.LocationUpdatesService.EXTRA_LOCATION;

/**
 * Created by saura on 03-05-2017.
 */

public class LocationUtils implements GoogleApiClient.ConnectionCallbacks, GoogleApiClient.OnConnectionFailedListener, LocationListener {
    private static final String TAG = "LocationUtils";
    LocationRequest mLocationRequest;
    private GoogleApiClient mGoogleApiClient;
    private Context context;
    private static LocationUtils mContext;
    private Activity activity;
    private Location location;
    private Location old_location;
    private BufferedReader br;
    private static BufferedReader bufferedReader;
    public static long milis;
    public static List<Location> added_stop_points = new ArrayList<>();

    public LocationUtils(Context context, Activity activity) {
        if (mLocationRequest == null) {
            this.context = context;
            this.activity = activity;
            mContext = this;


            mGoogleApiClient = new GoogleApiClient.Builder(context)
                    .addConnectionCallbacks(this)
                    .addOnConnectionFailedListener(this)
                    .addApi(LocationServices.API)
                    .build();
            mGoogleApiClient.connect();
        }
    }

    public LocationUtils() {

    }

    public void stopLocationUpdates() {
        if (mGoogleApiClient != null && mGoogleApiClient.isConnected()) {
            mGoogleApiClient.disconnect();
        }
    }


    public static LocationUtils getContext() {
        if (mContext == null) {
            return null;
        }
        return mContext;
    }

    public void disconnect() {
        mGoogleApiClient.disconnect();
    }

    @Override
    public void onConnected(@Nullable Bundle bundle) {

        mLocationRequest = new LocationRequest();
        mLocationRequest.setInterval(5 * 1000); //5 seconds
        mLocationRequest.setFastestInterval(3 * 1000); //3 seconds
        mLocationRequest.setPriority(LocationRequest.PRIORITY_HIGH_ACCURACY);
//        mLocationRequest.setSmallestDisplacement(0.1F); //1/10 meter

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
        LocationServices.FusedLocationApi.requestLocationUpdates(mGoogleApiClient, mLocationRequest, this);
        settingRequest();
    }

    @Override
    public void onConnectionSuspended(int i) {

    }

    public void setPriority(int priority) {
        if (mLocationRequest != null) {
            mLocationRequest.setPriority(priority);
        }
    }

    @Override
    public void onConnectionFailed(@NonNull ConnectionResult connectionResult) {

    }

    @Override
    public void onLocationChanged(Location location) {
        Intent intent = new Intent(ACTION_BROADCAST);
        intent.putExtra(EXTRA_LOCATION, location);
        if (activity != null && !location.isFromMockProvider()) {
            LocalBroadcastManager.getInstance(activity).sendBroadcast(intent);
        }

        Log.e(TAG, "LocationUtils " + location.getLatitude() + " " + location.getLongitude());
        this.location = location;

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

        if (location == null ) {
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

    public static String getAddress(LatLng latLng) {

        final String[] parsedDistance = new String[1];


        Thread thread = new Thread(new Runnable() {
            @Override
            public void run() {
                try {

                    URL url = new URL("https://maps.googleapis.com/maps/api/geocode/json?latlng="
                            + latLng.latitude
                            + ","
                            + latLng.longitude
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
        LocationSettingsRequest.Builder builder = new LocationSettingsRequest.Builder().addLocationRequest(mLocationRequest);
        builder.setAlwaysShow(true); //this is the key ingredient

        PendingResult<LocationSettingsResult> result = LocationServices.SettingsApi.checkLocationSettings(mGoogleApiClient, builder.build());
        result.setResultCallback(new ResultCallback<LocationSettingsResult>() {
            @Override
            public void onResult(@NonNull LocationSettingsResult result) {
                final Status status = result.getStatus();
                final LocationSettingsStates state = result.getLocationSettingsStates();
                switch (status.getStatusCode()) {
                    case LocationSettingsStatusCodes.SUCCESS:
                        // All location settings are satisfied. The client can initialize location
                        // requests here.
                        break;
                    case LocationSettingsStatusCodes.RESOLUTION_REQUIRED:
                        // Location settings are not satisfied. But could be fixed by showing the user
                        // a dialog.
                        try {
                            // Show the dialog by calling startResolutionForResult(),
                            // and check the result in onActivityResult().
                            status.startResolutionForResult(activity, REQUEST_CHECK_SETTINGS);
                        } catch (IntentSender.SendIntentException e) {
                            // Ignore the error.
                        }
                        break;
                    case LocationSettingsStatusCodes.SETTINGS_CHANGE_UNAVAILABLE:
                        // Location settings are not satisfied. However, we have no way to fix the
                        // settings so we won't show the dialog.
                        break;
                }
            }
        });
    }

    public static void addStop(Location location) {

        added_stop_points.add(location);

    }



}
