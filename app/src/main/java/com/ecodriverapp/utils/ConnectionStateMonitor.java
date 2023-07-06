package com.ecodriverapp.utils;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.NetworkRequest;
import android.util.Log;

import androidx.annotation.NonNull;

import com.ecodriverapp.sharedprefrences.SPreferenceKey;
import com.ecodriverapp.sharedprefrences.SharedPreferenceWriter;

public class ConnectionStateMonitor extends ConnectivityManager.NetworkCallback {
    public static final String TAG= ConnectionStateMonitor.class.getSimpleName();

    private Context context;

   private final NetworkRequest networkRequest;

   public ConnectionStateMonitor() {
       networkRequest = new NetworkRequest.Builder().addTransportType(NetworkCapabilities.TRANSPORT_CELLULAR).addTransportType(NetworkCapabilities.TRANSPORT_WIFI).build();
   }

   public void enable(Context context) {
       this.context=context;
       ConnectivityManager connectivityManager = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
       if (connectivityManager != null) {
           connectivityManager.registerNetworkCallback(networkRequest , this);
       }
   }

   // Likewise, you can have a disable method that simply calls ConnectivityManager.unregisterNetworkCallback(NetworkCallback) too.


    @Override
    public void onAvailable(@NonNull Network network) {
        super.onAvailable(network);
        Log.e(TAG,TAG+network);

        if (SharedPreferenceWriter.getInstance(context).getBoolean(SPreferenceKey.INTERNET_OFF)){
            long milli=SharedPreferenceWriter.getInstance(context).getLong(SPreferenceKey.INTERNET_OFF_TIME);
            try {
                ServiceDriverBehaviour.getInstance().setCall(ServiceDriverBehaviour.Internet_OFF,context,String.valueOf(milli),true);
                ServiceDriverBehaviour.getInstance().setCall(ServiceDriverBehaviour.Internet_ON,context,"",false);
            } catch (Exception e) {
                e.printStackTrace();
            }

            SharedPreferenceWriter.getInstance(context).writeBooleanValue(SPreferenceKey.INTERNET_OFF,false);
        }
    }

    @Override
    public void onLost(@NonNull Network network) {
        super.onLost(network);
        Log.e(TAG,TAG+network);
        SharedPreferenceWriter.getInstance(context).writeLongValue(SPreferenceKey.INTERNET_OFF_TIME,System.currentTimeMillis());
        SharedPreferenceWriter.getInstance(context).writeBooleanValue(SPreferenceKey.INTERNET_OFF,true);
    }

    @Override
    public void onLosing(@NonNull Network network, int maxMsToLive) {
        super.onLosing(network, maxMsToLive);
        Log.e(TAG,TAG+network+maxMsToLive);
    }
}