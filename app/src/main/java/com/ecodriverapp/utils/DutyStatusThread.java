package com.ecodriverapp.utils;

import android.content.Context;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Message;

import com.ecodriverapp.callbacks.StatusResponseListener;
import com.ecodriverapp.network.ClientConnection;
import com.ecodriverapp.network.ClientService;
import com.ecodriverapp.request.SoapBody;
import com.ecodriverapp.request.SoapEnvelop;
import com.ecodriverapp.request.SoapRequestData;
import com.ecodriverapp.response.SoapResponseEnvelope;
import com.ecodriverapp.sharedprefrences.SPreferenceKey;
import com.ecodriverapp.sharedprefrences.SharedPreferenceWriter;

import java.lang.ref.WeakReference;

import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Created by saura on 27-12-2017.
 */

public class DutyStatusThread extends HandlerThread {

    private static final String TAG = "PhotoUploadThread";
    private static final int MESSAGE_UPDATED = 111;
    private Handler responseHandler;
    private Handler requestHandler;
    private StatusResponseListener listener;
    private Context context;

    public DutyStatusThread(Handler responseHandler, StatusResponseListener listener, Context context) {

        super(TAG);
        this.responseHandler = responseHandler;
        this.listener = listener;
        this.context = context;
    }

    @Override
    protected void onLooperPrepared() {
        requestHandler = new RequestHandler(this);
    }

    public void getStatus(String booking_number) {
        requestHandler.obtainMessage(MESSAGE_UPDATED, booking_number).sendToTarget();
    }

    private static class RequestHandler extends Handler {
        //Using a weak reference means you won't prevent garbage collection
        private final WeakReference<DutyStatusThread> weakReference;


        RequestHandler(DutyStatusThread thread) {
            weakReference = new WeakReference<>(thread);
        }

        @Override
        public void handleMessage(Message msg) {
            DutyStatusThread statusThread = this.weakReference.get();
            if (statusThread != null) {
                if (msg.what == MESSAGE_UPDATED) {
                    String booking_number = (String) msg.obj;
                    try {
                        statusThread.handleRequest(booking_number);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            }
        }
    }

    private void handleRequest(String bookingNumber) throws Exception {
        if (bookingNumber == null || bookingNumber.equalsIgnoreCase("") || listener == null) {
            return;
        }
        callServiceDutyStatus(bookingNumber);


    }


    private void callServiceDutyStatus(String booking_no) throws Exception {
        SoapEnvelop envelop = new SoapEnvelop();
        SoapBody body = new SoapBody();
        SoapRequestData data = new SoapRequestData();
        data.setToken(SharedPreferenceWriter.getInstance(context).getString(SPreferenceKey.TOKEN));
        data.setBooking_no(booking_no);
        body.setBookingStatus(data);
        envelop.setBody(body);
        ClientService service = ClientConnection.getInstance().createService(HttpLoggingInterceptor.Level.NONE);
        Call<SoapResponseEnvelope> call = service.driverDutyStatus(envelop);
        call.enqueue(new Callback<SoapResponseEnvelope>() {
            @Override
            public void onResponse(Call<SoapResponseEnvelope> call, Response<SoapResponseEnvelope> response) {
                if (response.isSuccessful() && response.body() != null && response.body().getBody().getBookingStatusResponse() != null
                        && response.body().getBody().getBookingStatusResponse().getBookingStatusResult() != null
                        && response.body().getBody().getBookingStatusResponse().getBookingStatusResult().getStatus() != null
                        && response.body().getBody().getBookingStatusResponse().getBookingStatusResult().getStatus().equalsIgnoreCase("SUCCESS")) {

                    responseHandler.post(new Runnable() {
                        @Override
                        public void run() {
                            listener.onDutyStatusChange();

                        }
                    });
                }
            }

            @Override
            public void onFailure(Call<SoapResponseEnvelope> call, Throwable t) {

            }
        });

    }
}
