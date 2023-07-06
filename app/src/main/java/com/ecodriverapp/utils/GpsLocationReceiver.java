package com.ecodriverapp.utils;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.location.LocationManager;
import android.os.PowerManager;
import android.util.Log;

import com.ecodriverapp.activity.Home;

import static android.content.Context.POWER_SERVICE;

/**
 * Created by saura on 13-08-2017.
 */

public class GpsLocationReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {


        final LocationManager manager = (LocationManager) context.getSystemService(Context.LOCATION_SERVICE);
        PowerManager powerManager= (PowerManager) context.getSystemService(POWER_SERVICE);
        if (manager.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
            Log.e("GPS", "ON");
            try {
                ServiceDriverBehaviour.getInstance().setCall(ServiceDriverBehaviour.GPS_ON, context, "", false);
            } catch (Exception e) {
                e.printStackTrace();
            }
        } else if (!manager.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
            try {
                ServiceDriverBehaviour.getInstance().setCall(ServiceDriverBehaviour.GPS_OFF, context, "", false);
            } catch (Exception e) {
                e.printStackTrace();
            }
            Log.e("GPS", "OFF");
            Intent i = new Intent();
            i.setClassName("com.ecodriverapp", Home.class.getName());
            i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            context.startActivity(i);
        } else if (intent.getAction().equals(Intent.ACTION_SCREEN_ON)) {
            try {
                ServiceDriverBehaviour.getInstance().setCall(ServiceDriverBehaviour.SCREEN_ON, context, "", false);
            } catch (Exception e) {
                e.printStackTrace();
            }

        }else if (intent.getAction().equals(Intent.ACTION_SCREEN_OFF)) {
            try {
                ServiceDriverBehaviour.getInstance().setCall(ServiceDriverBehaviour.SCREEN_OFF, context, "", false);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

    }
}
