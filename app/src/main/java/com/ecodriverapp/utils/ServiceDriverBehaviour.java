package com.ecodriverapp.utils;

import android.content.Context;
import android.os.BatteryManager;
import android.os.PowerManager;

import androidx.annotation.NonNull;

import com.ecodriverapp.network.ClientConnection;
import com.ecodriverapp.request.SoapBody;
import com.ecodriverapp.request.SoapEnvelop;
import com.ecodriverapp.request.SoapRequestData;
import com.ecodriverapp.response.SoapResponseEnvelope;
import com.ecodriverapp.sharedprefrences.SPreferenceKey;
import com.ecodriverapp.sharedprefrences.SharedPreferenceWriter;

import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

import static android.content.Context.BATTERY_SERVICE;
import static android.content.Context.POWER_SERVICE;

public class ServiceDriverBehaviour {
    private static ServiceDriverBehaviour behaviour;

    public static final String Internet_OFF = "Internet_OFF";
    public static final String Internet_ON = "Internet_ON";
    public static final String GPS_OFF = "GPS_OFF";
    public static final String GPS_ON = "GPS_ON";
    public static final String SCREEN_OFF = "Screen_Lock";
    public static final String SCREEN_ON = "Screen_Unlock";
    public static final String POWER_SAVING = "Battery saving";
    public static final String Battery_Status = "Battery_Status";

    public static synchronized ServiceDriverBehaviour getInstance() {
        if (behaviour == null) {
            behaviour = new ServiceDriverBehaviour();
            return behaviour;
        }
        return behaviour;

    }

    private ServiceDriverBehaviour() {
    }


    public void setCall(String status, Context context, String offTimeStamp, boolean off) throws Exception {
        BatteryManager bm = (BatteryManager) context.getSystemService(BATTERY_SERVICE);
        PowerManager powerManager = (PowerManager) context.getSystemService(POWER_SERVICE);

        String mode = powerManager.isPowerSaveMode() ? POWER_SAVING : "";

        int batLevel = bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY);
        SoapEnvelop envelope = new SoapEnvelop();
        SoapBody body = new SoapBody();
        SoapRequestData data = new SoapRequestData();
        data.setTripstatus(status);
        data.setToken(SharedPreferenceWriter.getInstance(context).getString(SPreferenceKey.TOKEN));
        data.setBookingNo(SharedPreferenceWriter.getInstance(context).getString(SPreferenceKey.BOOKING_ID));
        data.setBookingNo(SharedPreferenceWriter.getInstance(context).getString(SPreferenceKey.BOOKING_ID));
        if (off) {
            data.setTime_stamp(offTimeStamp);
        } else {
            data.setTime_stamp(String.valueOf(System.currentTimeMillis()));
        }

        data.setBattery_status(String.valueOf(batLevel));
        data.setStatus_mode(mode);
        body.setDriver_behaviour(data);
        envelope.setBody(body);
        Call<SoapResponseEnvelope> call = ClientConnection.getInstance().createService(HttpLoggingInterceptor.Level.NONE).driverBehaviour(envelope);
        switch (status) {
            case Internet_OFF:
                serviceDriverBehaviour(call, status, context);
                break;
            case Internet_ON:
                serviceDriverBehaviour(call, status, context);
                break;
            case GPS_ON:
                serviceDriverBehaviour(call, status, context);
                break;
            case GPS_OFF:
                serviceDriverBehaviour(call, status, context);
                break;
            case Battery_Status:
                serviceDriverBehaviour(call, status, context);
                break;
            case SCREEN_OFF:
                serviceDriverBehaviour(call, status, context);
                break;
            case SCREEN_ON:
                serviceDriverBehaviour(call, status, context);
                break;
            default:
                break;
        }

    }

    private void serviceDriverBehaviour(Call<SoapResponseEnvelope> call, final String type, final Context context) {
        call.enqueue(new Callback<SoapResponseEnvelope>() {
            @Override
            public void onResponse(@NonNull Call<SoapResponseEnvelope> call, @NonNull Response<SoapResponseEnvelope> response) {
                if (response.isSuccessful()) {

                } else {

                }
            }

            @Override
            public void onFailure(@NonNull Call<SoapResponseEnvelope> call, @NonNull Throwable t) {


            }
        });
    }
}
