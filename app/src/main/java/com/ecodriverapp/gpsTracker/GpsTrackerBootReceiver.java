package com.ecodriverapp.gpsTracker;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;

import com.ecodriverapp.BuildConfig;
import com.ecodriverapp.activity.Home;
import com.ecodriverapp.network.ClientConnection;
import com.ecodriverapp.network.ClientService;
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

public class GpsTrackerBootReceiver extends BroadcastReceiver {
    private static final String TAG = "GpsTrackerBootReceiver";

    @Override
    public void onReceive(Context context, Intent intent) {
//        Intent restartServiceIntent = new Intent(context,LocationUpdatesService.class).putExtra("from","boot");
//        restartServiceIntent.setPackage(BuildConfig.APPLICATION_ID);
//        context.startService(restartServiceIntent);
        try {
            if (SharedPreferenceWriter.getInstance(context).getBoolean(SPreferenceKey.LOCATION_OUT)) {
                phoneStatusService(context);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void phoneStatusService(Context context) throws Exception {
        SoapEnvelop envelop = new SoapEnvelop();
        SoapBody body = new SoapBody();
        SoapRequestData data = new SoapRequestData();
        data.setToken(SharedPreferenceWriter.getInstance(context).getString(SPreferenceKey.TOKEN));
        data.setStatus("ON");
        data.setBookingNo(SharedPreferenceWriter.getInstance(context).getString(SPreferenceKey.BOOKING_ID));
        body.setPhoneStatus(data);
        envelop.setBody(body);
        ClientService service = ClientConnection.getInstance().createService(HttpLoggingInterceptor.Level.NONE);
        service.phoneStatus(envelop).enqueue(new Callback<SoapResponseEnvelope>() {
            @Override
            public void onResponse(Call<SoapResponseEnvelope> call, Response<SoapResponseEnvelope> response) {

            }

            @Override
            public void onFailure(Call<SoapResponseEnvelope> call, Throwable t) {

            }
        });

    }
}
