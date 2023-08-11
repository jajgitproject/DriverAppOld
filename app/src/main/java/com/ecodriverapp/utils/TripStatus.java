package com.ecodriverapp.utils;

import android.app.Activity;
import android.content.Context;
import androidx.fragment.app.Fragment;

import android.widget.Toast;

import com.ecodriverapp.network.ClientConnection;
import com.ecodriverapp.network.ClientService;
import com.ecodriverapp.request.SoapBody;
import com.ecodriverapp.request.SoapEnvelop;
import com.ecodriverapp.request.SoapRequestData;
import com.ecodriverapp.response.SoapResponseEnvelope;
import com.ecodriverapp.response.SoapResponseResult;
import com.ecodriverapp.sharedprefrences.SPreferenceKey;
import com.ecodriverapp.sharedprefrences.SharedPreferenceWriter;

import java.util.Objects;

import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Created by mobulous1 on 6/3/17.
 */

public class TripStatus {


    OnResponseListener listener;
    private Fragment fragment;
    private Context context;
    private Activity activity;

    public TripStatus(Activity activity, String token, String booking_no, String status, String no_show, OnResponseListener listener) throws Exception {
        this.activity = activity;
        this.listener = listener;
        servicetTripStatus(token, booking_no, status, no_show, activity);
    }

    public TripStatus(Context context, String token, String booking_no, String status, String no_show, OnResponseListener listener) throws Exception {
        this.context = context;
        this.listener = listener;
        servicetTripStatus(token, booking_no, status, no_show, context);

    }

    public TripStatus(Fragment fragment, String token, String booking_no, String status, String no_show, OnResponseListener listener) throws Exception {
        this.fragment = fragment;
        this.listener = listener;
        servicetTripStatus(token, booking_no, status, no_show, fragment.getContext());
    }

    private void servicetTripStatus(String token, final String booking_no, final String status, String no_show, Context context) throws Exception {
        if (!ClientConnection.getInstance().isNetworkAvailable(context)) {
            android.widget.Toast.makeText(context, "Please check your internet connection", Toast.LENGTH_SHORT).show();
            return;
        }


        SoapEnvelop envelope = new SoapEnvelop();

        SoapBody body = new SoapBody();

        SoapRequestData data = new SoapRequestData();
        data.setToken(token);
        data.setBookingNo(booking_no);
        data.setTripstatus(status);
        data.setNoshowreason(status);
        data.setLat(String.valueOf(Objects.requireNonNull(LocationUtils.getContext()).getLocation().getLatitude()));
        data.setLon(String.valueOf(Objects.requireNonNull(LocationUtils.getContext()).getLocation().getLongitude()));
        data.setAddress("");


        body.setUpdateTripStatusData(data);

        envelope.setBody(body);
        ClientService service = ClientConnection.getInstance().createService(HttpLoggingInterceptor.Level.NONE);


        Call<SoapResponseEnvelope> call = service.requestTripStatusUpdate(envelope);

        call.enqueue(new retrofit2.Callback<SoapResponseEnvelope>() {
            @Override
            public void onResponse(Call<SoapResponseEnvelope> call, final Response<SoapResponseEnvelope> response) {
                if (response.isSuccessful() && listener != null && response.body() != null && response.body().getBody() != null && response.body().getBody().getTripStatusData() != null && response.body().getBody().getTripStatusData().getTripStatusResultData() != null && response.body().getBody().getTripStatusData().getTripStatusResultData().getRequestkey() != null) {
                    listener.onSuccess(response.body().getBody().getTripStatusData().getTripStatusResultData());
                    setGTrack(status,booking_no);


                } else {
                    listener.onFailure(null);
                }

                ProgressHUD.cancelDialog();
            }

            @Override
            public void onFailure(Call<SoapResponseEnvelope> call, Throwable t) {
                listener.onError(call, t);
                ProgressHUD.cancelDialog();
            }
        });


    }

    public interface OnResponseListener {
        void onError(Call<SoapResponseEnvelope> call, Throwable t);

        void onSuccess(SoapResponseResult result);

        void onFailure(SoapResponseResult result);

    }

    private void setGTrack(String status, String booking_id) {

        switch (status) {
            case "Driver Accept Duty":
                try {
                    callGTrackService(booking_id,status);
                } catch (Exception e) {
                    e.printStackTrace();
                }
                break;
            case "LocationOut":
                try {
                    callGTrackService(booking_id,status);
                } catch (Exception e) {
                    e.printStackTrace();
                }
                break;
            case "Reached pickup point":
                try {
                    callGTrackService(booking_id,status);
                } catch (Exception e) {
                    e.printStackTrace();
                }
                break;
            case "StartTrip":
                try {
                    callGTrackService(booking_id,status);
                } catch (Exception e) {
                    e.printStackTrace();
                }
                break;
            case "EndTrip":
                try {
                    callGTrackService(booking_id,status);
                } catch (Exception e) {
                    e.printStackTrace();
                }
                break;
        }
    }


    private void callGTrackService(String booking_no, String status) throws Exception {
        SoapEnvelop envelope = new SoapEnvelop();
        SoapBody body = new SoapBody();
        SoapRequestData data = new SoapRequestData();
        data.setToken(SharedPreferenceWriter.getInstance(context).getString(SPreferenceKey.TOKEN));
        data.setBookingNo(booking_no);
        data.setTripstatus(status);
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
}
