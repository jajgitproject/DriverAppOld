package com.ecodriverapp.gpsTracker;

import static android.content.pm.ServiceInfo.FOREGROUND_SERVICE_TYPE_LOCATION;

import android.annotation.SuppressLint;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.content.IntentSender;
import android.content.pm.ServiceInfo;
import android.graphics.Color;
import android.location.Location;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.IBinder;
import android.os.PowerManager;

import androidx.annotation.NonNull;
import androidx.annotation.RequiresApi;
import androidx.core.app.NotificationCompat;

import android.util.Log;

import com.ecodriverapp.R;
import com.ecodriverapp.activity.Home;
import com.ecodriverapp.databaseHandler.DatabaseHandler;
import com.ecodriverapp.network.ClientConnection;
import com.ecodriverapp.network.ClientService;
import com.ecodriverapp.request.SoapBody;
import com.ecodriverapp.request.SoapEnvelop;
import com.ecodriverapp.request.SoapRequestData;
import com.ecodriverapp.response.Duty;
import com.ecodriverapp.response.SoapResponseEnvelope;
import com.ecodriverapp.sharedprefrences.SPreferenceKey;
import com.ecodriverapp.sharedprefrences.SharedPreferenceWriter;
import com.ecodriverapp.utils.KalmanLatLong;
import com.ecodriverapp.utils.LocationUtils;
import com.ecodriverapp.utils.ServiceGeoFence;
import com.google.android.gms.common.ConnectionResult;
import com.google.android.gms.common.GooglePlayServicesUtil;
import com.google.android.gms.common.api.Api;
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
import com.google.firebase.messaging.reporting.MessagingClientEvent;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

import static com.ecodriverapp.activity.Home.REQUEST_CHECK_SETTINGS;


public class LocationService extends Service implements
        GoogleApiClient.ConnectionCallbacks,
        GoogleApiClient.OnConnectionFailedListener,
        LocationListener {
    private static final String TAG = "LocationService";
    private ClientService clientService;

    // use the websmithing defaultUploadWebsite for testing and then check your
    // location with your browser here: https://www.websmithing.com/gpstracker/displaymap.php


    private boolean currentlyProcessingLocation = false;
    private LocationRequest locationRequest;
    private GoogleApiClient googleApiClient;
    private PowerManager.WakeLock wl;
    private KalmanLatLong kalmanFilter;

    @Override
    public void onCreate() {
        super.onCreate();


    }

    @RequiresApi(api = Build.VERSION_CODES.O)
    private void startMyOwnForeground() {
        String NOTIFICATION_CHANNEL_ID = "com.ecodriverapp";
        String channelName = "My Background Service";
        NotificationChannel chan = new NotificationChannel(NOTIFICATION_CHANNEL_ID, channelName, NotificationManager.IMPORTANCE_NONE);
        chan.setLightColor(Color.BLUE);
        chan.setLockscreenVisibility(Notification.VISIBILITY_PRIVATE);
        NotificationManager manager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
        assert manager != null;
        manager.createNotificationChannel(chan);

        NotificationCompat.Builder notificationBuilder = new NotificationCompat.Builder(this, NOTIFICATION_CHANNEL_ID);
        Notification notification = notificationBuilder.setOngoing(true)
                .setSmallIcon(R.drawable.eye_show)
                .setContentTitle("App is running in background")
                .setPriority(NotificationManager.IMPORTANCE_MIN)
                .setCategory(Notification.CATEGORY_SERVICE)
                .build();
        if(Build.VERSION.SDK_INT>=Build.VERSION_CODES.Q){
            startForeground(1, notification, FOREGROUND_SERVICE_TYPE_LOCATION);
        }else {
            startForeground(1, notification);
        }

    }


    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        // if we are currently trying to get a location and the alarm manager has called this again,
        // no need to start processing a new location.

        PowerManager pm = (PowerManager) getSystemService(Context.POWER_SERVICE);
        if (pm != null) {
            wl = pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "ECO:WAKE_LOCK");
        }
        wl.setReferenceCounted(true);
        wl.acquire();

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
            startMyOwnForeground();
        else
            startForeground(1, new Notification());


        if (!currentlyProcessingLocation) {
            currentlyProcessingLocation = true;
            startTracking();
        } else if (locationRequest == null) {
            settingRequest();
        } else if (currentlyProcessingLocation && locationRequest != null) {
            Log.e(TAG, "Currently Processing");
            stopLocationUpdates();
            stopLocationUpdates();
            wl.release();
            stopSelf();
            startAgain();
        }
        kalmanFilter=new KalmanLatLong(3);

        return START_STICKY;
    }

    private void startTracking() {
        Log.d(TAG, "startTracking");

        if (googleApiClient == null && GooglePlayServicesUtil.isGooglePlayServicesAvailable(this) == ConnectionResult.SUCCESS) {

            googleApiClient = new GoogleApiClient.Builder(this)
                    .addApi(LocationServices.API)
                    .addConnectionCallbacks(this)
                    .addOnConnectionFailedListener(this)
                    .build();

            if (!googleApiClient.isConnected() || !googleApiClient.isConnecting()) {
                googleApiClient.connect();
            }
        } else {
            Log.e(TAG, "unable to connect to google play services.");
        }
    }

    public void settingRequest() {
        if (Home.getHomeInstance() == null) {
            return;
        }
        LocationSettingsRequest.Builder builder = new LocationSettingsRequest.Builder().addLocationRequest(new LocationRequest());
        builder.setAlwaysShow(true); //this is the key ingredient

        PendingResult<LocationSettingsResult> result = LocationServices.SettingsApi.checkLocationSettings(googleApiClient, builder.build());
        result.setResultCallback(new ResultCallback<LocationSettingsResult>() {
            @Override
            public void onResult(@NonNull LocationSettingsResult result) {
                final Status status = result.getStatus();
                final LocationSettingsStates state = result.getLocationSettingsStates();
                switch (status.getStatusCode()) {
                    case LocationSettingsStatusCodes.SUCCESS:
                        // All location settings are satisfied. The client can initialize location
                        // requests here.
                        startTracking();
                        break;
                    case LocationSettingsStatusCodes.RESOLUTION_REQUIRED:
                        // Location settings are not satisfied. But could be fixed by showing the user
                        // a dialog.
                        try {
                            // Show the dialog by calling startResolutionForResult(),
                            // and check the result in onActivityResult().
                            if (SharedPreferenceWriter.getInstance(LocationService.this).getBoolean(SPreferenceKey.BACKGROUND) && SharedPreferenceWriter.getInstance(LocationService.this).getBoolean(SPreferenceKey.LOGGEDIN)) {
                                Log.e("GPS", "OFF");
                                Intent i = new Intent();
                                i.setClassName("com.ecodriverapp", Home.class.getName());
                                i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                                startActivity(i);
                                sendNotification("Please Enable your GPS, GPS IS OFF");
                            }
                            status.startResolutionForResult(Home.getHomeInstance(), REQUEST_CHECK_SETTINGS);
                        } catch (IntentSender.SendIntentException e) {
                            // Ignore the error.
                        }
                        break;
                    case LocationSettingsStatusCodes.SETTINGS_CHANGE_UNAVAILABLE:
                        // Location settings are not satisfied. However, we have no way to fix the
                        // settings so we won't show the dialog.
                        startAgain();
                        break;
                }
            }
        });
    }





    private void uploadLocationService(Location location) {
//        DateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
//        dateFormat.setTimeZone(TimeZone.getDefault());
//        Date date = new Date(location.getTime());
//        if (SharedPreferenceWriter.getInstance(this).getBoolean(SPreferenceKey.PATH_RECORDING)) {
//            new DatabaseHandler(this).tempRecordPath(SharedPreferenceWriter.getInstance(this).getString(SPreferenceKey.BOOKING_ID), location.getLatitude(), location.getLongitude(), "0");
//            Log.e("Location time", date.toString());
//        }
//
//        if (!SharedPreferenceWriter.getInstance(this).getBoolean(SPreferenceKey.TRACKING_STARTED)) {
//            wl.release();
//            stopLocationUpdates();
//            stopSelf();
//            Log.e("Location stop", date.toString());
//        }
//
//
//        if (clientService == null) {
//            try {
//                clientService = ClientConnection.getInstance().createService(HttpLoggingInterceptor.Level.NONE);
//            } catch (Exception e) {
//                sendNotification("Client Service Exception");
//                wl.release();
//                stopSelf();
//                e.printStackTrace();
//                startAgain();
//            }
//        }
//
//        SoapRequestData data = new SoapRequestData();
//        data.setToken(SharedPreferenceWriter.getInstance(this).getString(SPreferenceKey.TOKEN));
//        data.setBookingNumber(SharedPreferenceWriter.getInstance(this).getString(SPreferenceKey.BOOKING_ID));
//        data.setLat(String.valueOf(location.getLatitude()));
//        data.setLon(String.valueOf(location.getLongitude()));
//        data.setSpeed(String.valueOf(location.getSpeed()));
//        data.setBearing(String.valueOf(location.getBearing()));
//        if (LocationUtils.isInterval()) {
//            try {
//                data.setAddress(LocationUtils.getContext().getCurrentAddress());
//                Log.e("Address Send", "true");
//            } catch (Exception ignored) {
//                Log.e("Address Send", "false");
//            }
//
//        } else {
//            data.setAddress("");
//        }
//        SoapBody body = new SoapBody();
//        SoapEnvelop envelop = new SoapEnvelop();
//        body.setUploadLatLon(data);
//        envelop.setBody(body);
//
//
//        Call<SoapResponseEnvelope> call = clientService.requestAppLatLong(envelop);
//        call.enqueue(new Callback<SoapResponseEnvelope>() {
//            @Override
//            public void onResponse(Call<SoapResponseEnvelope> call, Response<SoapResponseEnvelope> response) {
//
//                Log.e("Upload", "Success");
//
//            }
//
//            @Override
//            public void onFailure(Call<SoapResponseEnvelope> call, Throwable t) {
//
//                Log.e("Upload", "Failure");
//
//            }
//        });
    }


    @Override
    public void onDestroy() {
        stopForeground(true);
        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override
    public void onLocationChanged(Location location) {
        if (location != null && !location.isFromMockProvider()) {
            Log.e(TAG, "position: " + location.getLatitude() + ", " + location.getLongitude() + " accuracy: " + location.getAccuracy());

            geoCage(location);
            if (location.getAccuracy() < 30.0f) {
                uploadLocationService(location);
                Log.e(TAG, "Inserted location" + location.getLatitude() + "," + location.getLongitude());
            } else {
                stopLocationUpdates();
                if (wl != null && wl.isHeld())
                    wl.release();

                stopSelf();
                Log.e(TAG, "Condition Failed");
                startAgain();
            }

        } else {

            if (wl != null && wl.isHeld())
                wl.release();
            stopSelf();
            Log.e(TAG, "Location Failure");
            startAgain();
            stopLocationUpdates();
        }
    }

    private void stopLocationUpdates() {
        if (googleApiClient != null && googleApiClient.isConnected()) {
            googleApiClient.disconnect();
        }
    }

    /**
     * Called by Location Services when the request to connect the
     * client finishes successfully. At this point, you can
     * request the current location or start periodic updates
     */
    @SuppressLint("MissingPermission")
    @Override
    public void onConnected(Bundle bundle) {
        Log.d(TAG, "onConnected");

        locationRequest = LocationRequest.create();
        locationRequest.setInterval(10 * 1000); // milliseconds
        locationRequest.setFastestInterval(5 * 1000); // the fastest rate in milliseconds at which your app can handle location updates
        locationRequest.setPriority(LocationRequest.PRIORITY_HIGH_ACCURACY);

        LocationServices.FusedLocationApi.requestLocationUpdates(googleApiClient, locationRequest, this);
//        LocationServices.getFusedLocationProviderClient(this).requestLocationUpdates( locationRequest, this);;
        settingRequest();
    }

    @Override
    public void onConnectionFailed(@NonNull ConnectionResult connectionResult) {
        Log.e(TAG, "onConnectionFailed");
        stopLocationUpdates();
        wl.release();
        stopSelf();
        startAgain();
    }

    private void startAgain() {
        if (SharedPreferenceWriter.getInstance(LocationService.this).getBoolean(SPreferenceKey.TRACKING_STARTED)) {


            new Handler().postDelayed(new Runnable() {
                @Override
                public void run() {
                    startService(new Intent(LocationService.this, LocationService.class));
                }
            }, 5000);

        }
    }

    @Override
    public void onConnectionSuspended(int i) {

        Log.e(TAG, "GoogleApiClient connection has been suspend");
    }


    private void sendNotification(String msg) {
        PendingIntent pendingIntent;
        if (SharedPreferenceWriter.getInstance(this).getBoolean(SPreferenceKey.LOGGEDIN) && SharedPreferenceWriter.getInstance(this).getBoolean(SPreferenceKey.BACKGROUND)) {
            pendingIntent = PendingIntent.getActivity(this, 951 /* Request code */, new Intent(),
                    PendingIntent.FLAG_UPDATE_CURRENT);

        } else {
            return;
        }


        Uri defaultSoundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION);
        NotificationCompat.Builder notificationBuilder = new NotificationCompat.Builder(this)
                .setSmallIcon(R.drawable.push_car).setColor(Color.RED)
                .setContentTitle("Hello " + SharedPreferenceWriter.getInstance(this).getString(SPreferenceKey.DRIVERNAME))
                .setContentText(msg)
                .setAutoCancel(true)
                .setSound(defaultSoundUri)
                .setContentIntent(pendingIntent);

        NotificationManager notificationManager =
                (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);

        notificationManager.notify(951 /* ID of notification */, notificationBuilder.build());
    }

    public static double distance(double lat1, double lng1, double lat2, double lng2) {

        double earthRadius = 6371; // in miles, change to 6371 for kilometer output

        double dLat = Math.toRadians(lat2 - lat1);
        double dLng = Math.toRadians(lng2 - lng1);

        double sindLat = Math.sin(dLat / 2);
        double sindLng = Math.sin(dLng / 2);

        double a = Math.pow(sindLat, 2) + Math.pow(sindLng, 2)
                * Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2));

        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        Log.e(TAG, "Distance " + (earthRadius * c) * 1000 + " meter");

        return earthRadius * c; // output distance, in KM
    }


    private void geoCage(Location driverLocation) {
        SharedPreferenceWriter writer = SharedPreferenceWriter.getInstance(this);

        Duty duty = new DatabaseHandler(this).getDuty(writer.getString(SPreferenceKey.BOOKING_ID));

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

}
