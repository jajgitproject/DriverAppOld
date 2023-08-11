package com.ecodriverapp.utils;

import android.content.Context;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Message;

import com.ecodriverapp.callbacks.PhotosResponseListener;
import com.ecodriverapp.databaseHandler.DatabaseHandler;
import com.ecodriverapp.network.ClientConnection;
import com.ecodriverapp.network.ClientService;
import com.ecodriverapp.request.SoapBody;
import com.ecodriverapp.request.SoapEnvelop;
import com.ecodriverapp.request.SoapRequestData;
import com.ecodriverapp.response.SoapResponseEnvelope;
import com.ecodriverapp.sharedprefrences.SPreferenceKey;
import com.ecodriverapp.sharedprefrences.SharedPreferenceWriter;

import java.lang.ref.WeakReference;
import java.util.ArrayList;

import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;


public class PhotoUploadThread extends HandlerThread {
    private static final String TAG = "PhotoUploadThread";
    private static final int MESSAGE_UPDATED = 111;
    private Handler responseHandler;
    private Handler requestHandler;
    private PhotosResponseListener listener;
    private Context context;

    PhotoUploadThread(Handler responseHandler, PhotosResponseListener listener, Context context) {

        super(TAG);
        this.responseHandler = responseHandler;
        this.listener = listener;
        this.context = context;
    }


    @Override
    protected void onLooperPrepared() {
        requestHandler = new PhotoUploadThread.RequestHandler(this);
    }

    private void handleRequest(String bookingNumber) {
        if (bookingNumber == null || bookingNumber.equalsIgnoreCase("") || listener == null) {
            return;
        }
        DatabaseHandler handler = new DatabaseHandler(context);
        ArrayList<SoapRequestData> upload_data = handler.retrievePhoto(bookingNumber);
        if (upload_data.size() < 1) {
            //Goto UI thread
            responseHandler.post(new Runnable() {
                @Override
                public void run() {
                    listener.onSuccess(PhotoUploadThread.this);
                }
            });
            return;
        }
        for (int i = 0; i < upload_data.size(); i++) {
            try {
                callServiceUploadPhoto(upload_data.get(i));
            } catch (Exception e) {
                e.printStackTrace();
            }


        }


    }

    void uploadPhotos(String booking_number) {
        requestHandler.obtainMessage(MESSAGE_UPDATED, booking_number).sendToTarget();
    }

    private void callServiceUploadPhoto(final SoapRequestData data) throws Exception {
        SoapEnvelop envelop = new SoapEnvelop();
        SoapBody body = new SoapBody();
        data.setToken(SharedPreferenceWriter.getInstance(context).getString(SPreferenceKey.TOKEN));
        body.setImageUploadData(data);
        envelop.setBody(body);
        ClientService service = ClientConnection.getInstance().createService(HttpLoggingInterceptor.Level.NONE);
        Call<SoapResponseEnvelope> call = service.requestUploadPhoto(envelop);
        call.enqueue(new Callback<SoapResponseEnvelope>() {
            @Override
            public void onResponse(Call<SoapResponseEnvelope> call, Response<SoapResponseEnvelope> response) {

                if (response.isSuccessful() && response.body().getBody() != null && response.body().getBody().getImage_uploadResponseData().getImage_uploadResultData().getStatus().equalsIgnoreCase("SUCCESS") && response.body().getBody().getImage_uploadResponseData().getImage_uploadResultData().getRequestkey().equalsIgnoreCase("Upload_Car_Images")) {
                   DatabaseHandler d= new DatabaseHandler(context);
                   d.deleteUploadPhoto(data.getPhoto_type(), data.getBookingNumber());


                    ArrayList<SoapRequestData> upload_data = d.retrievePhoto(data.getBookingNumber());
                    d.close();
                    if (upload_data.size() < 1) {
                        //Goto UI thread
                        responseHandler.post(new Runnable() {
                            @Override
                            public void run() {
                                listener.onSuccess(PhotoUploadThread.this);
                            }
                        });
                    }
                }
            }

            @Override
            public void onFailure(Call<SoapResponseEnvelope> call, Throwable t) {

            }
        });

    }

    private static class RequestHandler extends Handler {
        //Using a weak reference means you won't prevent garbage collection
        private final WeakReference<PhotoUploadThread> weakReference;


        RequestHandler(PhotoUploadThread thread) {
            weakReference = new WeakReference<>(thread);
        }

        @Override
        public void handleMessage(Message msg) {
            PhotoUploadThread updateThread = this.weakReference.get();
            if (updateThread != null) {
                if (msg.what == MESSAGE_UPDATED) {
                    String booking_number = (String) msg.obj;
                    updateThread.handleRequest(booking_number);
                }
            }
        }
    }
}
