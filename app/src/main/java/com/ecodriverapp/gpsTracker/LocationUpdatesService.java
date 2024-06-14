/**
 * Copyright 2017 Google Inc. All Rights Reserved.
 * <p>
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 * <p>
 * http://www.apache.org/licenses/LICENSE-2.0
 * <p>
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.ecodriverapp.gpsTracker;

import static com.ecodriverapp.utils.LocationUtils.STOP;

import android.app.ActivityManager;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.ServiceInfo;
import android.content.res.Configuration;
import android.graphics.Color;
import android.location.Address;
import android.location.Geocoder;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.net.Uri;
import android.os.Binder;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.IBinder;
import android.os.Looper;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.RequiresApi;
import androidx.core.app.NotificationCompat;

import com.ecodriverapp.BuildConfig;
import com.ecodriverapp.R;
import com.ecodriverapp.activity.Home;
import com.ecodriverapp.databaseHandler.DatabaseHandler;
import com.ecodriverapp.network.ClientConnection;
import com.ecodriverapp.network.ClientService;
import com.ecodriverapp.request.CustomerSignature;
import com.ecodriverapp.request.EndTrip;
import com.ecodriverapp.request.LatLon;
import com.ecodriverapp.request.MissingLocation;
import com.ecodriverapp.request.SoapBody;
import com.ecodriverapp.request.SoapEnvelop;
import com.ecodriverapp.request.SoapRequestData;
import com.ecodriverapp.response.Duty;
import com.ecodriverapp.response.SoapResponseEnvelope;
import com.ecodriverapp.sharedprefrences.SPreferenceKey;
import com.ecodriverapp.sharedprefrences.SharedPreferenceWriter;
import com.ecodriverapp.utils.LocationUtils;
import com.ecodriverapp.utils.ServiceDriverBehaviour;
import com.ecodriverapp.utils.ServiceGeoFence;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationCallback;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationResult;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.analytics.FirebaseAnalytics;
import com.google.maps.android.PolyUtil;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.text.DateFormat;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TimeZone;
import java.util.stream.Collectors;

import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * A bound and started service that is promoted to a foreground service when location updates have
 * been requested and all clients unbind.
 * <p>
 * For apps running in the background on "O" devices, location is computed only once every 10
 * minutes and delivered batched every 30 minutes. This restriction applies even to apps
 * targeting "N" or lower which are run on "O" devices.
 * <p>
 * This sample show how to use a long-running service for location updates. When an activity is
 * bound to this service, frequent location updates are permitted. When the activity is removed
 * from the foreground, the service promotes itself to a foreground service, and location updates
 * continue. When the activity comes back to the foreground, the foreground service stops, and the
 * notification assocaited with that service is removed.
 */
public class LocationUpdatesService extends Service implements LocationListener {

    private static final String PACKAGE_NAME = BuildConfig.APPLICATION_ID;
    public static final String ACTION_BROADCAST = PACKAGE_NAME + ".broadcast";
    public static final String EXTRA_LOCATION = PACKAGE_NAME + ".location";
    private static final String TAG = LocationUpdatesService.class.getSimpleName();
    /**
     * The name of the channel for notifications.
     */
    private static final String CHANNEL_ID = "channel_01";
    private static final String EXTRA_STARTED_FROM_NOTIFICATION = PACKAGE_NAME + ".started_from_notification";
    /**
     * The desired interval for location updates. Inexact. Updates may be more or less frequent.
     */
    private static final long UPDATE_INTERVAL_IN_MILLISECONDS = 10000;
    /**
     * The fastest rate for active location updates. Updates will never be more frequent
     * than this value.
     */
    private static final long FASTEST_UPDATE_INTERVAL_IN_MILLISECONDS = UPDATE_INTERVAL_IN_MILLISECONDS / 2;
    /**
     * The identifier for the notification displayed for the foreground service.
     */
    private static final int NOTIFICATION_ID = 12345678;
    /**
     * Makes a request for location updates. Note that in this sample we merely log the
     * {@link SecurityException}.
     */

    private static final int LOCATION_INTERVAL = 20000;
    private static final float LOCATION_DISTANCE = 10f;
    private final IBinder mBinder = new LocalBinder();
    BroadcastReceiver screenReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {

            if (intent.getAction() != null && intent.getAction().equals(Intent.ACTION_SCREEN_OFF)) {
                try {
                    ServiceDriverBehaviour.getInstance().setCall(ServiceDriverBehaviour.SCREEN_OFF, LocationUpdatesService.this, "", false);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            } else if (intent.getAction() != null && intent.getAction().equals(Intent.ACTION_SCREEN_ON)) {
                try {
                    ServiceDriverBehaviour.getInstance().setCall(ServiceDriverBehaviour.SCREEN_ON, LocationUpdatesService.this, "", false);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }

        }
    };
    private boolean endTripSending = false;
    /**
     * Used to check whether the bound activity has really gone away and not unbound as part of an
     * orientation change. We create a foreground service notification only if the former takes
     * place.
     */
    private boolean mChangingConfiguration = false;
    private NotificationManager mNotificationManager;
    /**
     * Contains parameters used by {@link com.google.android.gms.location.FusedLocationProviderClient}.
     */
    private LocationRequest mLocationRequest;
    /**
     * Provides access to the Fused Location Provider API.
     */
    private FusedLocationProviderClient mFusedLocationClient;
    /**
     * Callback for changes in location.
     */
    private LocationCallback mLocationCallback;
    private int count = 1;
    private int error = 1;
    private Handler mServiceHandler;
    /**
     * The current location.
     */
    private Location mLocation;
    private LocationManager mLocationManager;
    private int k = 0;

    public LocationUpdatesService() {
    }

    @Override
    public void onCreate() {
        mFusedLocationClient = LocationServices.getFusedLocationProviderClient(this);
        mLocationCallback = new LocationCallback() {
            @Override
            public void onLocationResult(LocationResult locationResult) {
                Location location = locationResult.getLastLocation();
                try {
                    if (!endTripSending) {
                        endTripSending = true;
                        sendEndTripData();
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }

                if (location != null && !location.isFromMockProvider() && location.getAccuracy() < 60) {
                    onNewLocation(locationResult.getLastLocation());
                } else if (location != null) {
                    Log.e("Location not good", "" + location.getAccuracy());
                }
                int value = SharedPreferenceWriter.getInstance(LocationUpdatesService.this).getInt(SPreferenceKey.TIMER);
                if (value == 0) {
                    value = 1;
                } else {
                    value = value + 1;
                }

                if (value >= 60 && SharedPreferenceWriter.getInstance(LocationUpdatesService.this).getBoolean(SPreferenceKey.PATH_RECORDING)) {
                    new DatabaseHandler(LocationUpdatesService.this).insertLatLon(location, SharedPreferenceWriter.getInstance(LocationUpdatesService.this).getString(SPreferenceKey.BOOKING_ID));
                    SharedPreferenceWriter.getInstance(LocationUpdatesService.this).writeIntValue(SPreferenceKey.TIMER, 0);
                } else {
                    Log.e("Timer:", "Count:" + value);
                    SharedPreferenceWriter.getInstance(LocationUpdatesService.this).writeIntValue(SPreferenceKey.TIMER, value);
                }

                super.onLocationResult(locationResult);
//                filterAndAddLocation(locationResult.getLastLocation());
            }
        };

        createLocationRequest();
        getLastLocation();

        HandlerThread handlerThread = new HandlerThread(TAG);
        handlerThread.start();
        mServiceHandler = new Handler(handlerThread.getLooper());
        mNotificationManager = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);

        // Android O requires a Notification Channel.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            CharSequence name = getString(R.string.app_name);
            // Create the channel for the notification
            NotificationChannel mChannel = new NotificationChannel(CHANNEL_ID, name, NotificationManager.IMPORTANCE_DEFAULT);
            mChannel.setSound(Uri.parse(""), Notification.AUDIO_ATTRIBUTES_DEFAULT);
            mChannel.setShowBadge(false);

            // Set the Notification Channel for the Notification Manager.
            mNotificationManager.createNotificationChannel(mChannel);
        }
    }

    private synchronized void onFailed(String bookingNumber, final Location location) {
        new DatabaseHandler(this).insertFailedData(bookingNumber, location);
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        Log.i(TAG, "Service started");
        if (intent != null && intent.getBooleanExtra(EXTRA_STARTED_FROM_NOTIFICATION, false)) {
            boolean startedFromNotification = intent.getBooleanExtra(EXTRA_STARTED_FROM_NOTIFICATION, false);

            // We got here because the user decided to remove location updates from the notification.
            if (startedFromNotification) {
                removeLocationUpdates();
                stopSelf();
            }
        }

        // Tells the system to not try to recreate the service after it has been killed.
        return START_STICKY;
    }

    @Override
    public void onConfigurationChanged(Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        mChangingConfiguration = true;
    }

    @Override
    public IBinder onBind(Intent intent) {
        // Called when a client (LocationActivity in case of this sample) comes to the foreground
        // and binds with this service. The service should cease to be a foreground service
        // when that happens.
        Log.i(TAG, "in onBind()");
        stopForeground(true);
        mChangingConfiguration = false;
        return mBinder;
    }

    @Override
    public void onRebind(Intent intent) {
        // Called when a client (LocationActivity in case of this sample) returns to the foreground
        // and binds once again with this service. The service should cease to be a foreground
        // service when that happens.
        Log.i(TAG, "in onRebind()");
        stopForeground(true);
        mChangingConfiguration = false;
        super.onRebind(intent);
    }

    @RequiresApi(api = Build.VERSION_CODES.Q)
    @Override
    public boolean onUnbind(Intent intent) {
        Log.i(TAG, "Last client unbound from service");

        // Called when the last client (LocationActivity in case of this sample) unbinds from this
        // service. If this method is called due to a configuration change in LocationActivity, we
        // do nothing. Otherwise, we make this service a foreground service.
        if (!mChangingConfiguration && Utils.requestingLocationUpdates(this)) {
            Log.i(TAG, "Starting foreground service");

            startForeground(NOTIFICATION_ID, getNotification(), ServiceInfo.FOREGROUND_SERVICE_TYPE_LOCATION);
        }
        return true; // Ensures onRebind() is called when a client re-binds.
    }

    @Override
    public void onDestroy() {
        mServiceHandler.removeCallbacksAndMessages(null);
        if (mLocationManager != null) {
            mLocationManager.removeUpdates(this);
        }

    }

    private void registerScreenReceiver() {
        IntentFilter filter = new IntentFilter();
        filter.addAction(Intent.ACTION_SCREEN_ON);
        filter.addAction(Intent.ACTION_SCREEN_OFF);
        registerReceiver(screenReceiver, filter);
    }

    private void unregisterScreenReceiver() {
        try {
            unregisterReceiver(screenReceiver);
        } catch (IllegalArgumentException e) {
            e.printStackTrace();
        }
    }

    public void requestLocationUpdates() {
        Log.i(TAG, "Requesting location updates");
        Utils.setRequestingLocationUpdates(this, true);
        startService(new Intent(getApplicationContext(), LocationUpdatesService.class));
        try {
            mFusedLocationClient.requestLocationUpdates(mLocationRequest, mLocationCallback, Looper.myLooper());
            mLocationManager = (LocationManager) getApplicationContext().getSystemService(Context.LOCATION_SERVICE);
            assert mLocationManager != null;
//            try {
//                Log.d(TAG, "Removing Test providers");
//                mLocationManager.removeTestProvider(LocationManager.GPS_PROVIDER);
//            } catch (IllegalArgumentException error) {
//                Log.d(TAG, "Got exception in removing test  provider");
//            }
            mLocationManager.requestLocationUpdates(LocationManager.GPS_PROVIDER, LOCATION_INTERVAL, LOCATION_DISTANCE, this, null);
            registerScreenReceiver();
            endTripSending = false;

        } catch (SecurityException unlikely) {
            Utils.setRequestingLocationUpdates(this, false);
            requestLocationUpdates();

            Log.e(TAG, "Lost location permission. Could not request updates. " + unlikely);
        }
    }

    /**
     * Removes location updates. Note that in this sample we merely log the
     * {@link SecurityException}.
     */
    public void removeLocationUpdates() {
        Log.i(TAG, "Removing location updates");
        try {
            mFusedLocationClient.removeLocationUpdates(mLocationCallback);
            Utils.setRequestingLocationUpdates(this, false);
            stopSelf();
            unregisterScreenReceiver();
        } catch (SecurityException unlikely) {
            unregisterScreenReceiver();
            Utils.setRequestingLocationUpdates(this, true);
            Log.e(TAG, "Lost location permission. Could not remove updates. " + unlikely);
        }

    }

    /**
     * Returns the {@link NotificationCompat} used as part of the foreground service.
     */
    private Notification getNotification() {
        Intent intent = new Intent(this, LocationUpdatesService.class);

        CharSequence text = Utils.getString(this, R.string.background);

        // Extra to help us figure out if we arrived in onStartCommand via the notification or not.
        intent.putExtra(EXTRA_STARTED_FROM_NOTIFICATION, true);

        // The PendingIntent that leads to a call to onStartCommand() in this service.
        PendingIntent servicePendingIntent = PendingIntent.getService(this, 0, intent, PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);

        // The PendingIntent to launch activity.
        PendingIntent activityPendingIntent = PendingIntent.getActivity(this, 0, new Intent(this, Home.class), PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);

        NotificationCompat.Builder builder = new NotificationCompat.Builder(this).setContentIntent(activityPendingIntent).setContentText(text).setContentTitle(Utils.getLocationTitle(this)).setOngoing(true).setPriority(Notification.PRIORITY_HIGH).setSmallIcon(R.drawable.push_car).setColor(Color.RED).setTicker(text).setWhen(System.currentTimeMillis());

        // Set the Channel ID for Android O.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            builder.setChannelId(CHANNEL_ID); // Channel ID
        } else {
            builder.setSound(null);
        }

        return builder.build();
    }

    private void getLastLocation() {
        try {
            mFusedLocationClient.getLastLocation().addOnCompleteListener(new OnCompleteListener<Location>() {
                @Override
                public void onComplete(@NonNull Task<Location> task) {
                    if (task.isSuccessful() && task.getResult() != null) {
                        mLocation = task.getResult();
                        SharedPreferenceWriter.getInstance(LocationUpdatesService.this).writeBooleanValue(SPreferenceKey.GPS_ON, true);
                    } else {
                        Log.w(TAG, "Failed to get location.");
                    }
                }
            });
        } catch (SecurityException unlikely) {
            Log.e(TAG, "Lost location permission." + unlikely);
        }
    }

    private synchronized void onNewLocation(final Location location) {

        mLocation = location;
        if (SharedPreferenceWriter.getInstance(this).getBoolean(SPreferenceKey.TRACKING_STARTED)) {
            recordTripRoute(location);
        }
        if (SharedPreferenceWriter.getInstance(this).getBoolean(SPreferenceKey.IS_LAT_LNG_REQUIRED)) {
            handleLocationUpdate(location);
        }

        geoCage(location);

        // Update notification content if running as a foreground service.
        if (serviceIsRunningInForeground(this)) {
            mNotificationManager.notify(NOTIFICATION_ID, getNotification());
        }

    }

    private void handleLocationUpdate(final Location location) {
        if (SharedPreferenceWriter.getInstance(this).getBoolean(SPreferenceKey.TRACKING_STARTED)) {
            try {
                uploadLocationService(location);
            } catch (Exception e) {
                onFailed(SharedPreferenceWriter.getInstance(this).getString(SPreferenceKey.BOOKING_ID), location);
                Log.e(TAG, "Insertion location failed" + location.getLatitude() + "," + location.getLongitude());
                e.printStackTrace();
            }
        } else if (!SharedPreferenceWriter.getInstance(LocationUpdatesService.this).getBoolean(SPreferenceKey.SENDING) && ClientConnection.getInstance().isNetworkAvailable(this)) {
            SharedPreferenceWriter.getInstance(LocationUpdatesService.this).writeBooleanValue(SPreferenceKey.SENDING, true);
            try {
                sendMissingData();
            } catch (Exception e) {
                SharedPreferenceWriter.getInstance(LocationUpdatesService.this).writeBooleanValue(SPreferenceKey.SENDING, false);
                e.printStackTrace();
            }
        }
    }

    /**
     * Sets the location request parameters.
     */
    private void createLocationRequest() {
        mLocationRequest = new LocationRequest();
        mLocationRequest.setInterval(UPDATE_INTERVAL_IN_MILLISECONDS);
        mLocationRequest.setFastestInterval(FASTEST_UPDATE_INTERVAL_IN_MILLISECONDS);
        mLocationRequest.setPriority(LocationRequest.PRIORITY_HIGH_ACCURACY);
//        mLocationRequest.setSmallestDisplacement(10);
    }

    @Override
    public void onLocationChanged(Location location) {
        if (!location.isFromMockProvider()) {

            Log.i(TAG, "LocationManager:" + location);
        }

//        onNewLocation(location);
    }

    @Override
    public void onStatusChanged(String provider, int status, Bundle extras) {
        Log.i(TAG, provider + status);
    }

    @Override
    public void onProviderEnabled(String provider) {

        SharedPreferenceWriter.getInstance(this).writeBooleanValue(SPreferenceKey.GPS_ON, true);

        try {
            ServiceDriverBehaviour.getInstance().setCall(ServiceDriverBehaviour.GPS_ON, this, "", false);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void onProviderDisabled(String provider) {
        boolean off = SharedPreferenceWriter.getInstance(this).getBoolean(SPreferenceKey.GPS_ON);
        if (off) {
            try {
                ServiceDriverBehaviour.getInstance().setCall(ServiceDriverBehaviour.GPS_OFF, this, "", false);
                SharedPreferenceWriter.getInstance(this).writeBooleanValue(SPreferenceKey.GPS_ON, false);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    /**
     * Returns true if this is a foreground service.
     *
     * @param context The {@link Context}.
     */
    public boolean serviceIsRunningInForeground(Context context) {
        ActivityManager manager = (ActivityManager) context.getSystemService(Context.ACTIVITY_SERVICE);
        for (ActivityManager.RunningServiceInfo service : manager.getRunningServices(Integer.MAX_VALUE)) {
            if (getClass().getName().equals(service.service.getClassName())) {
                if (service.foreground) {
                    return true;
                }
            }
        }
        return false;
    }

    private void geoCage(Location driverLocation) {
        SharedPreferenceWriter writer = SharedPreferenceWriter.getInstance(this);

        Duty duty = new DatabaseHandler(this).getDuty(writer.getString(SPreferenceKey.BOOKING_ID));

        if (duty.getBooking_number() == null) {
            return;
        }

        Location targetLocation = new Location("");//provider name is unnecessary


        if (!writer.getBoolean(SPreferenceKey.PICK_UP_IN)) {

            targetLocation.setLatitude(Double.parseDouble(duty.getService_location_lat()));//your coords of course
            targetLocation.setLongitude(Double.parseDouble(duty.getService_location_long()));
            if (getGeoDistance(driverLocation, targetLocation) < 2000) {
                writer.writeBooleanValue(SPreferenceKey.PICK_UP_IN, true);
                try {

                    Log.e(ServiceGeoFence.PICKUPGEOIN, "pick_up_in");
                    ServiceGeoFence.getInstance().setCall(driverLocation, ServiceGeoFence.PICKUPGEOIN, this);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        } else if (writer.getBoolean(SPreferenceKey.PICK_UP_IN) && !writer.getBoolean(SPreferenceKey.PICK_UP_OUT)) {

            targetLocation.setLatitude(Double.parseDouble(duty.getService_location_lat()));//your coords of course
            targetLocation.setLongitude(Double.parseDouble(duty.getService_location_long()));
            if (getGeoDistance(driverLocation, targetLocation) > 2500) {
                writer.writeBooleanValue(SPreferenceKey.PICK_UP_OUT, true);
                try {


                    Log.e(ServiceGeoFence.PICKUPGEOOUT, "pick_up_out");
                    ServiceGeoFence.getInstance().setCall(driverLocation, ServiceGeoFence.PICKUPGEOOUT, this);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        } else if (writer.getBoolean(SPreferenceKey.PICK_UP_IN) && writer.getBoolean(SPreferenceKey.PICK_UP_OUT) && !writer.getBoolean(SPreferenceKey.DROP_UP_IN)) {

            if (duty.getFinal_lat() != null) {
                targetLocation.setLatitude(Double.parseDouble(duty.getFinal_lat()));//your coords of course
                targetLocation.setLongitude(Double.parseDouble(duty.getFinal_lng()));
                if (getGeoDistance(driverLocation, targetLocation) < 2000) {
                    writer.writeBooleanValue(SPreferenceKey.DROP_UP_IN, true);
                    try {

                        Log.e(ServiceGeoFence.DROPGEOIN, "drop_up_in");
                        ServiceGeoFence.getInstance().setCall(driverLocation, ServiceGeoFence.DROPGEOIN, this);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            }
        } else if (writer.getBoolean(SPreferenceKey.PICK_UP_IN) && writer.getBoolean(SPreferenceKey.PICK_UP_OUT) && writer.getBoolean(SPreferenceKey.DROP_UP_IN) && !writer.getBoolean(SPreferenceKey.DROP_UP_OUT)) {

            if (duty.getFinal_lat() != null) {
                targetLocation.setLatitude(Double.parseDouble(duty.getFinal_lat()));//your coords of course
                targetLocation.setLongitude(Double.parseDouble(duty.getFinal_lng()));
                if (getGeoDistance(driverLocation, targetLocation) > 3000) {
                    writer.writeBooleanValue(SPreferenceKey.DROP_UP_OUT, true);
                    try {

                        Log.e(ServiceGeoFence.DROPGEOOUT, "drop_up_out");
                        ServiceGeoFence.getInstance().setCall(driverLocation, ServiceGeoFence.DROPGEOOUT, this);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            }
        }

    }

    private float getGeoDistance(Location driverLocation, Location destinationLocation) {
        float[] resultList = new float[1];
        Location.distanceBetween(driverLocation.getLatitude(), driverLocation.getLongitude(), destinationLocation.getLatitude(), destinationLocation.getLongitude(), resultList);

        return resultList[0];


    }

    private synchronized void sendMissingData() throws Exception {


        ArrayList<MissingLocation> locations = new DatabaseHandler(this).getFailedData(this);

        if (locations.size() > 0) {
            SoapRequestData data = new SoapRequestData();
            data.setMissing_data(locations);
            SoapBody body = new SoapBody();
            SoapEnvelop envelop = new SoapEnvelop();
            body.setMissing_data(data);
            envelop.setBody(body);
            Call<SoapResponseEnvelope> call = ClientConnection.getInstance().createService(HttpLoggingInterceptor.Level.NONE).missingData(envelop);
            call.enqueue(new Callback<SoapResponseEnvelope>() {
                @Override
                public void onResponse(Call<SoapResponseEnvelope> call, Response<SoapResponseEnvelope> response) {
                    if (response.isSuccessful() && response.body() != null && response.body().getBody() != null && response.body().getBody().getMissingAppLatLong() != null && response.body().getBody().getMissingAppLatLong().getUploadMissinglatlonResult() != null && response.body().getBody().getMissingAppLatLong().getUploadMissinglatlonResult().getStatus().equals("SUCCESS")) {
                        if (new DatabaseHandler(LocationUpdatesService.this).deleteMissingData(locations.get(0).getBookingNumber(), locations.get(0).getCursor())) {
                            try {
                                sendMissingData();
                                Log.e("MissingData", "Sent");
                            } catch (Exception e) {
                                SharedPreferenceWriter.getInstance(LocationUpdatesService.this).writeBooleanValue(SPreferenceKey.SENDING, false);
                                e.printStackTrace();
                                Log.e("MissingData", "Sent Failed" + e.getMessage());
                            }
                        }
                    } else {
                        Log.e("MissingData", "Sent False");
                        SharedPreferenceWriter.getInstance(LocationUpdatesService.this).writeBooleanValue(SPreferenceKey.SENDING, false);

                    }

                }

                @Override
                public void onFailure(Call<SoapResponseEnvelope> call, Throwable t) {
                    SharedPreferenceWriter.getInstance(LocationUpdatesService.this).writeBooleanValue(SPreferenceKey.SENDING, false);
                }
            });
        } else {
            SharedPreferenceWriter.getInstance(LocationUpdatesService.this).writeBooleanValue(SPreferenceKey.SENDING, false);
        }
    }

    private boolean matchCase(String address) {

        String value = SharedPreferenceWriter.getInstance(this).getString(SPreferenceKey.ADDRESS);
        String newValue;
        if (address.contains(",")) {
            newValue = address.toLowerCase().replace(",", "");
        } else {
            newValue = address.toLowerCase();
        }

        if (!newValue.equals(value)) {
            String store;
            if (value.trim().equals("")) {
                store = address;
            } else {
                store = value + ", " + address;
            }

            SharedPreferenceWriter.getInstance(this).writeStringValue(SPreferenceKey.ADDRESS, store);
            return true;
        } else {
            return false;
        }
    }

    private void recordTripRoute(final Location location) {
        if (SharedPreferenceWriter.getInstance(this).getBoolean(SPreferenceKey.PATH_RECORDING)) {
            DateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
            dateFormat.setTimeZone(TimeZone.getDefault());
            Date date = new Date(location.getTime());
            if ((location.getSpeed() * 3.6) > 20) {
                SharedPreferenceWriter.getInstance(this).writeBooleanValue(SPreferenceKey.TRAVELLED, true);
            }
            DatabaseHandler d = new DatabaseHandler(this);
            d.tempRecordPath(SharedPreferenceWriter.getInstance(this).getString(SPreferenceKey.BOOKING_ID), location.getLatitude(), location.getLongitude(), location.getTime());
            d.close();
            Log.e(TAG, "Inserted location" + location.getLatitude() + "," + location.getLongitude() + " " + date);
        }
    }

    private synchronized void uploadLocationService(final Location location) throws Exception {
        DecimalFormat form = new DecimalFormat("0.00");

        SoapRequestData data = new SoapRequestData();
        data.setToken(SharedPreferenceWriter.getInstance(this).getString(SPreferenceKey.TOKEN));
        data.setBookingNumber(SharedPreferenceWriter.getInstance(this).getString(SPreferenceKey.BOOKING_ID));
        data.setLat(String.valueOf(location.getLatitude()));
        data.setLon(String.valueOf(location.getLongitude()));
        data.setSpeed(form.format(location.getSpeed()));
        data.setBearing(form.format(location.getBearing()));
        data.setTime_stamp(String.valueOf(location.getTime()));
        data.setAccuracy(form.format(location.getAccuracy()));
        data.setAddress(SharedPreferenceWriter.getInstance(this).getString(SPreferenceKey.TRIP_STATUS));
        SoapBody body = new SoapBody();
        SoapEnvelop envelop = new SoapEnvelop();
        body.setUploadLatLon(data);
        envelop.setBody(body);


        Call<SoapResponseEnvelope> call = ClientConnection.getInstance().createService(HttpLoggingInterceptor.Level.NONE).requestAppLatLong(envelop);
        call.enqueue(new Callback<SoapResponseEnvelope>() {
            @Override
            public void onResponse(Call<SoapResponseEnvelope> call, Response<SoapResponseEnvelope> response) {
                if (response.isSuccessful() && response.body() != null && response.body().getBody() != null && response.body().getBody().getUploadLatLonResponse() != null && response.body().getBody().getUploadLatLonResponse().getUploadLatLonResult() != null && response.body().getBody().getUploadLatLonResponse().getUploadLatLonResult().getStatus() != null && response.body().getBody().getUploadLatLonResponse().getUploadLatLonResult().getStatus().equals("SUCCESS")) {

                    if (!SharedPreferenceWriter.getInstance(LocationUpdatesService.this).getBoolean(SPreferenceKey.SENDING)) {
                        SharedPreferenceWriter.getInstance(LocationUpdatesService.this).writeBooleanValue(SPreferenceKey.SENDING, true);
                        try {
                            sendMissingData();
                        } catch (Exception e) {
                            SharedPreferenceWriter.getInstance(LocationUpdatesService.this).writeBooleanValue(SPreferenceKey.SENDING, false);
                            e.printStackTrace();
                        }
                    }

                    Log.e("Upload", "Success");
                } else {
                    onFailed(SharedPreferenceWriter.getInstance(LocationUpdatesService.this).getString(SPreferenceKey.BOOKING_ID), location);
                    Log.e("Upload", "Failed Not success");
                }

            }

            @Override
            public void onFailure(Call<SoapResponseEnvelope> call, Throwable t) {

                Log.e("Upload", "Failure" + t.getMessage());

                onFailed(SharedPreferenceWriter.getInstance(LocationUpdatesService.this).getString(SPreferenceKey.BOOKING_ID), location);

            }
        });
    }

    private void sendEndTripData() {

        EndTrip trip = new DatabaseHandler(this).getEndTrip();
        if (trip.getBookingNo() != null && ClientConnection.getInstance().isNetworkAvailable(this)) {
            trip.setToken(SharedPreferenceWriter.getInstance(LocationUpdatesService.this).getString(SPreferenceKey.TOKEN));
            if (trip.hasData()) {
                try {
                    serviceEndTripStatus(trip);
                } catch (Exception e) {
                    endTripSending = true;
                    e.printStackTrace();
                }
            } else {
                try {
                   if(!SharedPreferenceWriter.getInstance(LocationUpdatesService.this).getBoolean(SPreferenceKey.GTRACK) && SharedPreferenceWriter.getInstance(LocationUpdatesService.this).getBoolean(SPreferenceKey.IS_RUNNING_DETAILS_REQUIRED)){
                        getAddresses(trip);
                    }else {
                       DatabaseHandler db=new DatabaseHandler(this);
                       List<LatLng> mapPoints = db.getRecodedLine(trip.getBookingNo());
                       db.close();
                       int size = mapPoints.size();
                       String count = String.valueOf(size);
                       getDistance(trip, "",  count);
                   }

                } catch (IOException e) {
                    endTripSending = true;
                    e.printStackTrace();
                }
            }
        } else {
            endTripSending = false;
        }
    }

    private void getAddresses(EndTrip trip) throws IOException {
        String isFromStop="";
        StringBuilder running_details = new StringBuilder();
        DatabaseHandler db =new DatabaseHandler(this);
        List<Location> way_points = db.getRecodedWayPoints(trip.getBookingNo());
        List<Location> stops = new ArrayList<>();
        int size = way_points.size();
        String count = String.valueOf(size);

        if (size > 15) {
            for (int i = 2; i <= 15; i++) {
                float value = 17f / i;
                int index = Math.round(size / value);
                if (index == size) {
                    index = index - 1;
                }
                stops.add( way_points.get(index));
            }
        } else {
            stops.addAll(way_points);
        }


        HashSet<Location> hashSet = new HashSet<>(stops);
        stops.clear();
        stops.addAll(hashSet);
        List<Location> stopList = db.getStops(trip.getBookingNo());
        stops.addAll(stopList);

        Collections.sort(stops, new Comparator<Location>() {
            @Override
            public int compare(Location o1, Location o2) {
                return (int) (o1.getTime()-o2.getTime());
            }
        });

        Geocoder geocoder = new Geocoder(this);

        for (int i = 1; i <= (stops.size()-1); i++) {
            Location stop =stops.get(i);
            String address;
            String dateTime;
            List<Address> addresses= new ArrayList<>();
            try {
                addresses = geocoder.getFromLocation(stop.getLatitude(), stop.getLongitude(), 1);
            }catch (Exception e){
                e.printStackTrace();
            }
            if (addresses!=null && addresses.size()>0){
                 address= addresses.get(0).getAddressLine(0).replaceAll(",", "");
            }else {
                address=LocationUtils.getAddress(stop);
            }

                if(stop.getProvider().equals(STOP)){
                    isFromStop="*";
                }else {
                    isFromStop="";
                }
                dateTime=LocationUtils.getDateTime(stop.getTime());




            if (i == 1) {
                running_details = new StringBuilder(LocationUtils.getSymbol(i)+": "+dateTime+"- "+isFromStop+address);
            } else {
                running_details.append(",\n").append(LocationUtils.getSymbol(i)).append(": ").append(dateTime).append("- ").append(isFromStop).append(address);
            }
//            String marker_waypoint = "color:blue|label:"+ LocationUtils.getSymbol(i) +"|" + stop.getLatitude() + "," + stop.getLongitude();
            String marker_stop = "color:yellow|label:"+ LocationUtils.getSymbol(i) +"|" + stop.getLatitude() + "," + stop.getLongitude();
            String marker= isFromStop.equals("") ? "": marker_stop;
            trip.setMap(trip.getMap()+"&markers=" +marker);

            if (i>=62){
                break;
            }
        }
        db.close();
        getDistance(trip, running_details.toString(), count);
    }

    private void getDistance(EndTrip trip, String running_details, String data_count) {


        Thread thread = new Thread(new Runnable() {
            @Override
            public void run() {
                try {

                    URL url = new URL("https://maps.googleapis.com/maps/api/distancematrix/json?units=metric&origins=" + trip.getLat() + "," + trip.getLon() + "&destinations=" + trip.getGarageLat() + "," + trip.getGarageLng() + "&key=" + BuildConfig.MAP_KEY);
                    final HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                    conn.setRequestMethod("POST");

                    BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8));

                    StringBuilder result = new StringBuilder();


                    String str;
                    while ((str = br.readLine()) != null) {
                        result.append(str);
                    }

                    JSONObject jsonObject = new JSONObject(result.toString());
                    JSONArray array_destination = jsonObject.getJSONArray("destination_addresses");
                    JSONArray array_origins = jsonObject.getJSONArray("origin_addresses");
                    JSONArray rows = jsonObject.getJSONArray("rows");
                    JSONArray elements = rows.getJSONObject(0).getJSONArray("elements");
                    JSONObject distance = elements.getJSONObject(0).getJSONObject("distance");
                    JSONObject duration = elements.getJSONObject(0).getJSONObject("duration");
                    String total_distance = "1";
                    String total_duration = "1";
                    String address = "1";

                    if (distance.getInt("value") > 1000) {
                        total_distance = String.valueOf(distance.getInt("value") / 1000);
                    }
                    address = array_origins.getString(0);
                    total_duration = String.valueOf(duration.getInt("value") / 60);
                    trip.setFromgaragekm(total_distance);
                    trip.setGarageInTime(total_duration);
                    trip.setAddress(address);
                    trip.setRunning_details(running_details);
                    trip.setCount(data_count);
                    DatabaseHandler databaseHandler = new DatabaseHandler(LocationUpdatesService.this);
                    databaseHandler.deleteEndTrip(trip.getBookingNo());
                    databaseHandler.recordEndTrip(trip);
                    databaseHandler.close();
                    SharedPreferenceWriter.getInstance(LocationUpdatesService.this).writeStringValue(SPreferenceKey.ADDRESS, "");
                    serviceEndTripStatus(trip);
                    Log.e(TAG, "Distance matrix API called" + count);
                    count++;

                } catch (Exception e) {
                    Log.e(TAG, "Distance matrix API ERROR" + error);
                    error++;
                    endTripSending = false;
                    e.printStackTrace();
                }
            }
        });
        thread.start();
        try {
            thread.join();
        } catch (InterruptedException e) {
            Log.e(TAG, "Distance matrix API ERROR" + error);
            error++;
            endTripSending = false;
            e.printStackTrace();
        }
    }


    private void serviceEndTripStatus(EndTrip trip) throws Exception {

        Log.e(TAG, "End trip service called");


        SoapEnvelop envelop = new SoapEnvelop();
        SoapBody body = new SoapBody();
        body.setEndTrip(trip);
        envelop.setBody(body);
        ClientService service = ClientConnection.getInstance().createService(HttpLoggingInterceptor.Level.BODY);
        service.endTheTrip(envelop).enqueue(new Callback<SoapResponseEnvelope>() {
            @Override
            public void onResponse(Call<SoapResponseEnvelope> call, Response<SoapResponseEnvelope> response) {
                if (response.isSuccessful() && response != null && response.body() != null && response.body().getBody() != null && response.body().getBody().getEndTripReadingResponse() != null && response.body().getBody().getEndTripReadingResponse().getEndTripReadingResult() != null && response.body().getBody().getEndTripReadingResponse().getEndTripReadingResult().getStatus() != null && response.body().getBody().getEndTripReadingResponse().getEndTripReadingResult().getStatus().equalsIgnoreCase("SUCCESS")) {
//
                    new DatabaseHandler(LocationUpdatesService.this).deleteEndTrip(trip.getBookingNo());
                    new DatabaseHandler(LocationUpdatesService.this).deleteRecordedPath(trip.getBookingNo());
                    new DatabaseHandler(LocationUpdatesService.this).deleteStops(trip.getBookingNo());
//
                    endTripSending = false;
                    EndTrip trip1 = new DatabaseHandler(LocationUpdatesService.this).getEndTrip();
                    try {
//                        sendSignature(trip);
                        sendLatLon(trip.getBookingNo());
                        callGTrackService(trip.getBookingNo());
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                    if (trip1.getBookingNo() == null && !SharedPreferenceWriter.getInstance(LocationUpdatesService.this).getBoolean(SPreferenceKey.LOCATION_OUT)) {
                        removeLocationUpdates();
                    }
                    FirebaseAnalytics mFirebaseAnalytics = FirebaseAnalytics.getInstance(LocationUpdatesService.this);
                    Bundle fBundle = new Bundle();
                    fBundle.putString(FirebaseAnalytics.Param.ITEM_ID, "endTrip");
                    fBundle.putString(FirebaseAnalytics.Param.ITEM_NAME, trip.getBookingNo());
                    fBundle.putString(FirebaseAnalytics.Param.CONTENT_TYPE, "text");
                    mFirebaseAnalytics.logEvent(FirebaseAnalytics.Event.SELECT_CONTENT, fBundle);

                } else {
                    endTripSending = false;
                }

            }

            @Override
            public void onFailure(Call<SoapResponseEnvelope> call, Throwable t) {
                endTripSending = false;
            }
        });

    }


    private void sendSignature(EndTrip trip) throws Exception {
        SoapEnvelop envelop = new SoapEnvelop();
        SoapBody body = new SoapBody();
        body.setCustomerSignature(new CustomerSignature().setBookingNumber(trip.getBookingNo()).setToken(trip.getToken()).setRating("3").setImage(trip.getImage()));
        envelop.setBody(body);
        ClientService service = ClientConnection.getInstance().createService(HttpLoggingInterceptor.Level.NONE);
        service.requestCustomerSign(envelop).enqueue(new Callback<SoapResponseEnvelope>() {

            @Override
            public void onResponse(Call<SoapResponseEnvelope> call, Response<SoapResponseEnvelope> response) {
                if (response.isSuccessful() && response != null && response.body() != null && response.body().getBody() != null && response.body().getBody().getSignatureUploadData() != null && response.body().getBody().getSignatureUploadData().getSignatureUploadResultData() != null && response.body().getBody().getSignatureUploadData().getSignatureUploadResultData().getStatus() != null && response.body().getBody().getSignatureUploadData().getSignatureUploadResultData().getStatus().equalsIgnoreCase("SUCCESS")) {

                } else {
                    try {
//                        sendSignature(trip);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }

            }

            @Override
            public void onFailure(Call<SoapResponseEnvelope> call, Throwable t) {
                try {
//                    sendSignature(trip);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }

        });

    }

    private void sendLatLon(String bookingId) throws Exception {
        Log.e(TAG, "End trip service called");
        String token = SharedPreferenceWriter.getInstance(LocationUpdatesService.this).getString(SPreferenceKey.TOKEN);
        LatLon latLon = new DatabaseHandler(this).getLatLon(bookingId, token);
        SoapEnvelop envelop = new SoapEnvelop();
        SoapBody body = new SoapBody();
        body.setLatLonArray(latLon);
        envelop.setBody(body);
        ClientService service = ClientConnection.getInstance().createService(HttpLoggingInterceptor.Level.NONE);
        service.latLon(envelop).enqueue(new Callback<SoapResponseEnvelope>() {
            @Override
            public void onResponse(Call<SoapResponseEnvelope> call, Response<SoapResponseEnvelope> response) {
                if (response.isSuccessful() && response != null && response.body() != null && response.body().getBody() != null && response.body().getBody().getSaveLatLonArrayResponse() != null && response.body().getBody().getSaveLatLonArrayResponse().getSaveLatLonArrayResult() != null && response.body().getBody().getSaveLatLonArrayResponse().getSaveLatLonArrayResult().getStatus() != null && response.body().getBody().getSaveLatLonArrayResponse().getSaveLatLonArrayResult().getStatus().equalsIgnoreCase("SUCCESS")) {
                    new DatabaseHandler(LocationUpdatesService.this).deleteLatLon(bookingId);
                } else if (k <= 10) {
                    k++;
                    try {
                        sendLatLon(bookingId);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                } else {
                    k = 0;
                    new DatabaseHandler(LocationUpdatesService.this).deleteLatLon(bookingId);
                }
            }

            @Override
            public void onFailure(Call<SoapResponseEnvelope> call, Throwable t) {
                if (k <= 10) {
                    k++;
                    try {
                        sendLatLon(bookingId);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                } else {
                    k = 0;
                    new DatabaseHandler(LocationUpdatesService.this).deleteLatLon(bookingId);
                }
            }
        });
    }

    private void callGTrackService(String booking_no) throws Exception {
        SoapEnvelop envelope = new SoapEnvelop();
        SoapBody body = new SoapBody();
        SoapRequestData data = new SoapRequestData();
        data.setToken(SharedPreferenceWriter.getInstance(this).getString(SPreferenceKey.TOKEN));
        data.setBookingNo(booking_no);
        data.setTripstatus(getString(R.string.end_the_trip));
        body.setSendData(data);
        envelope.setBody(body);
        ClientService service = ClientConnection.getInstance().createService(HttpLoggingInterceptor.Level.NONE);


        service.gTrack(envelope).enqueue(new Callback<SoapResponseEnvelope>() {
            @Override
            public void onResponse(Call<SoapResponseEnvelope> call, Response<SoapResponseEnvelope> response) {


            }

            @Override
            public void onFailure(Call<SoapResponseEnvelope> call, Throwable t) {


            }
        });
    }

    /**
     * Class used for the client Binder.  Since this service runs in the same process as its
     * clients, we don't need to deal with IPC.
     */
    public class LocalBinder extends Binder {
        public LocationUpdatesService getService() {
            return LocationUpdatesService.this;
        }
    }
}
