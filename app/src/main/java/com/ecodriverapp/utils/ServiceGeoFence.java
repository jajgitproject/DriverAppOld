package com.ecodriverapp.utils;

import android.content.Context;
import android.location.Location;
import androidx.annotation.NonNull;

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

public class ServiceGeoFence {
    private static ServiceGeoFence geoFence;
    public static final String PICKUPGEOIN = "PICKUPGEOIN";
    public static final String PICKUPGEOOUT = "PICKUPGEOOUT";
    public static final String DROPGEOIN = "DROPGEOIN";
    public static final String DROPGEOOUT = "DROPGEOOUT";

    private ServiceGeoFence() {

    }

    public static synchronized ServiceGeoFence getInstance() {
        if (geoFence == null) {
            geoFence = new ServiceGeoFence();
            return geoFence;
        }
        return geoFence;

    }


    public void setCall(Location location, String status, Context context) throws Exception {
        ClientService service = ClientConnection.getInstance().createService(HttpLoggingInterceptor.Level.NONE);
        Call<SoapResponseEnvelope> call;
        SoapEnvelop envelope = new SoapEnvelop();
        SoapBody body = new SoapBody();
        SoapRequestData data= new SoapRequestData();
        data.setStatus(status);
        data.setLat(String.valueOf(location.getLatitude()));
        data.setLon(String.valueOf(location.getLongitude()));
        data.setToken(SharedPreferenceWriter.getInstance(context).getString(SPreferenceKey.TOKEN));
        data.setBookingNo(SharedPreferenceWriter.getInstance(context).getString(SPreferenceKey.BOOKING_ID));
        body.setGeoCage(data);
        envelope.setBody(body);
        call = service.geoCage(envelope);
        switch (status) {
            case PICKUPGEOIN:
                serviceGeoCage(call, status, context);
                break;
            case PICKUPGEOOUT:
                serviceGeoCage(call, status, context);
                break;
            case DROPGEOIN:
                serviceGeoCage(call, status, context);
                break;
            case DROPGEOOUT:
                serviceGeoCage(call, status, context);
                break;
            default:
                break;
        }

    }

    private void serviceGeoCage(Call<SoapResponseEnvelope> call, final String type, final Context context) {
        call.enqueue(new Callback<SoapResponseEnvelope>() {
            @Override
            public void onResponse(@NonNull Call<SoapResponseEnvelope> call, @NonNull Response<SoapResponseEnvelope> response) {
                if (response.isSuccessful()) {
                    getCall(type, response, context);
                } else {
                    getCall(type, response, context);
                }
            }

            @Override
            public void onFailure(@NonNull Call<SoapResponseEnvelope> call, @NonNull Throwable t) {


            }
        });
    }


    private void getCall(String type, Response<SoapResponseEnvelope> response, Context context) {
        String status;
        SharedPreferenceWriter writer = SharedPreferenceWriter.getInstance(context);
        SoapResponseResult result;
        try {
            result = Objects.requireNonNull(response.body()).getBody().getGeoCageResponse().getGeoCageResult();
            status = result.getStatus();
        } catch (NullPointerException e) {
            status = null;

        }
        switch (type) {
            case PICKUPGEOIN:
                if (status != null && status.equalsIgnoreCase("SUCCESS")) {
                    writer.writeBooleanValue(SPreferenceKey.PICK_UP_IN, true);
                } else if (status != null && status.equalsIgnoreCase("FAILURE")) {
//                    writer.writeBooleanValue(SPreferenceKey.PICK_UP_IN, false);
                } else {
//                    writer.writeBooleanValue(SPreferenceKey.PICK_UP_IN, false);
                }
                break;

            case PICKUPGEOOUT:

                if (status != null && status.equalsIgnoreCase("SUCCESS")) {
                    writer.writeBooleanValue(SPreferenceKey.PICK_UP_OUT, true);
                } else if (status != null && status.equalsIgnoreCase("FAILURE")) {
//                    writer.writeBooleanValue(SPreferenceKey.PICK_UP_OUT, false);
                } else {
//                    writer.writeBooleanValue(SPreferenceKey.PICK_UP_OUT, false);
                }


                break;
            case DROPGEOIN:

                if (status != null && status.equalsIgnoreCase("SUCCESS")) {
                    writer.writeBooleanValue(SPreferenceKey.DROP_UP_IN, true);
                } else if (status != null && status.equalsIgnoreCase("FAILURE")) {
//                    writer.writeBooleanValue(SPreferenceKey.DROP_UP_IN, false);

                } else {
//                    writer.writeBooleanValue(SPreferenceKey.DROP_UP_IN, false);

                }


                break;

            case DROPGEOOUT:


                if (status != null && status.equalsIgnoreCase("SUCCESS")) {
                    writer.writeBooleanValue(SPreferenceKey.DROP_UP_OUT, true);

                } else if (status != null && status.equalsIgnoreCase("FAILURE")) {
//                    writer.writeBooleanValue(SPreferenceKey.DROP_UP_OUT, false);

                } else {
//                    writer.writeBooleanValue(SPreferenceKey.DROP_UP_OUT, false);

                }

                break;
            default:
                break;
        }

    }


}
