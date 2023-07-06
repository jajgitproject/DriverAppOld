package com.ecodriverapp.utils;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.BatteryManager;

import java.util.Objects;

public class BatteryLevelReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {


        if (Objects.equals(intent.getExtras(), BatteryManager.EXTRA_BATTERY_LOW)){
            try {
                ServiceDriverBehaviour.getInstance().setCall(ServiceDriverBehaviour.Battery_Status,context,BatteryManager.EXTRA_BATTERY_LOW,false);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
}
