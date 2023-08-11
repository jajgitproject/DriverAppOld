package com.ecodriverapp.utils;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Message;

import com.ecodriverapp.callbacks.UploadResponseListener;
import com.ecodriverapp.network.ClientConnection;
import com.ecodriverapp.network.ClientService;
import com.ecodriverapp.request.SoapBody;
import com.ecodriverapp.request.SoapEnvelop;
import com.ecodriverapp.request.SoapRequestData;
import com.ecodriverapp.response.SoapResponseEnvelope;
import com.ecodriverapp.response.SoapResponseResult;

import java.lang.ref.WeakReference;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;


public class UploadLocationThread extends HandlerThread {
    private static final int MESSAGE_PRIMARY_UPDATED = 0;
    private static final String TAG = "IconUpdateThread";
    private Handler requestHandler;
    private Handler responseHandler;
    private UploadResponseListener listener;
    private ClientService service;


    public UploadLocationThread(Handler responseHandler, UploadResponseListener listener) {
        super(TAG);
        this.responseHandler = responseHandler;
        this.listener = listener;
    }


    @Override
    protected void onLooperPrepared() {

        requestHandler = new UploadLocationThread.RequestHandler(this);
    }

    public void updateLocation(String token, String bookingId, String lat, String lon) {
        SoapRequestData data = new SoapRequestData();
        data.setToken(token);
        data.setBookingNumber(bookingId);
        data.setLat(lat);
        data.setLon(lon);
        requestHandler.obtainMessage(MESSAGE_PRIMARY_UPDATED, data).sendToTarget();

    }

    private void uploadLocationService(SoapRequestData data) {
//        if (service == null) {
//            try {
//                service = ClientConnection.getInstance().createService(HttpLoggingInterceptor.Level.NONE);
//            } catch (Exception e) {
//                e.printStackTrace();
//            }
//        }
//        SoapBody body = new SoapBody();
//        SoapEnvelop envelop = new SoapEnvelop();
//        body.setUploadLatLon(data);
//        envelop.setBody(body);
//
//
//        Call<SoapResponseEnvelope> call = service.requestAppLatLong(envelop);
//        call.enqueue(new Callback<SoapResponseEnvelope>() {
//            @Override
//            public void onResponse(Call<SoapResponseEnvelope> call, Response<SoapResponseEnvelope> response) {
//
//                if (response.isSuccessful() && response.body() != null) {
//                    if (response.body().getBody() != null && response.body().getBody().getUploadLatLonResponse() != null && response.body().getBody().getUploadLatLonResponse().getUploadLatLonResult() != null) {
//                        final SoapResponseResult result = response.body().getBody().getUploadLatLonResponse().getUploadLatLonResult();
//                        if (result.getStatus()!=null && result.getStatus().equalsIgnoreCase("SUCCESS")) {
//                            responseHandler.post(new Runnable() {
//                                @Override
//                                public void run() {
//                                    listener.onSuccess(result.getBookingNo());
//                                }
//                            });
//
//
//                        } else if (result.getStatus()!=null && result.getStatus().equalsIgnoreCase("FAILURE")) {
//                            responseHandler.post(new Runnable() {
//                                @Override
//                                public void run() {
//                                    listener.onFailure();
//                                }
//                            });
//                        }else {
//                            responseHandler.post(new Runnable() {
//                                @Override
//                                public void run() {
//                                    listener.onFailure();
//                                }
//                            });
//                        }
//
//
//                    }
//
//                } else {
//                    responseHandler.post(new Runnable() {
//                        @Override
//                        public void run() {
//                            listener.onFailure();
//                        }
//                    });
//                }
//            }
//
//            @Override
//            public void onFailure(Call<SoapResponseEnvelope> call, Throwable t) {
//                responseHandler.post(new Runnable() {
//                    @Override
//                    public void run() {
//                        listener.onFailure();
//                    }
//                });
//            }
//        });

    }


    private static class RequestHandler extends Handler {
        //Using a weak reference means you won't prevent garbage collection
        private final WeakReference<UploadLocationThread> weakReference;

        RequestHandler(UploadLocationThread thread) {
            weakReference = new WeakReference<>(thread);
        }

        @Override
        public void handleMessage(Message msg) {
            UploadLocationThread updateThread = this.weakReference.get();
            if (updateThread != null) {
                if (msg.what == MESSAGE_PRIMARY_UPDATED) {
                    SoapRequestData model = (SoapRequestData) msg.obj;
                    updateThread.uploadLocationService(model);

                }
            }
        }
    }




}
