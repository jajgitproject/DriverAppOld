package com.ecodriverapp.utils;

import android.app.IntentService;
import android.content.Intent;
import androidx.annotation.Nullable;
import android.util.Log;

import com.ecodriverapp.network.ClientConnection;
import com.ecodriverapp.network.ClientService;
import com.ecodriverapp.request.SoapBody;
import com.ecodriverapp.request.SoapEnvelop;
import com.ecodriverapp.request.SoapRequestData;
import com.ecodriverapp.response.SoapResponseEnvelope;

import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MyWebService  extends IntentService {
 
 private static final String LOG_TAG = "MyWebService";
    public static final String REQUEST_STRING = "myRequest";
    public static final String RESPONSE_STRING = "myResponse";
    public static final String RESPONSE_MESSAGE = "myResponseMessage";
    public static final String RESPONSE_URL = "myResponseUrl";
    public static final String RESPONSE_VERSION = "myResponseVersion";

    private String URL = null;
    private static final int REGISTRATION_TIMEOUT = 3 * 1000;
    private static final int WAIT_TIMEOUT = 30 * 1000;
 
    public MyWebService() {
        super("MyWebService");
    }

    @Override
    public void onStart(@Nullable Intent intent, int startId) {
        super.onStart(intent, startId);
    }

    @Override
    public int onStartCommand(@Nullable Intent intent, int flags, int startId) {
        return super.onStartCommand(intent, flags, startId);
    }

    @Override
    protected void onHandleIntent(Intent intent) {

        String requestString = intent.getStringExtra(REQUEST_STRING);
        Log.v(LOG_TAG, requestString);
        String responseMessage = "";
        try {
            serviceCallME();
        } catch (Exception e) {
            e.printStackTrace();
        }

//        try {
//
//            URL = requestString;
//            HttpClient httpclient = new DefaultHttpClient();
//            HttpParams params = httpclient.getParams();
//
//            HttpConnectionParams.setConnectionTimeout((org.apache.http.params.HttpParams) params, REGISTRATION_TIMEOUT);
//            HttpConnectionParams.setSoTimeout((org.apache.http.params.HttpParams) params, WAIT_TIMEOUT);
//            ConnManagerParams.setTimeout(params, WAIT_TIMEOUT);
//
//            HttpGet httpGet = new HttpGet(URL);
//            HttpResponse response = httpclient.execute(httpGet);
//
//            StatusLine statusLine = response.getStatusLine();
//            if(statusLine.getStatusCode() == HttpStatus.SC_OK){
//                ByteArrayOutputStream out = new ByteArrayOutputStream();
//                response.getEntity().writeTo(out);
//                out.close();
//                responseMessage = out.toString();
//            }
//
//            else{
//                Log.w("HTTP1:",statusLine.getReasonPhrase());
//                response.getEntity().getContent().close();
//                throw new IOException(statusLine.getReasonPhrase());
//            }
//
//        } catch (ClientProtocolException e) {
//            Log.w("HTTP2:",e );
//            responseMessage = e.getMessage();
//        } catch (IOException e) {
//            Log.w("HTTP3:",e );
//            responseMessage = e.getMessage();
//        }catch (Exception e) {
//            Log.w("HTTP4:",e );
//            responseMessage = e.getMessage();
//        }
//

    }





    private void serviceCallME() throws Exception {
        if(!ClientConnection.getInstance().isNetworkAvailable(this)){
            android.widget.Toast.makeText(this, "Please check your internet connection", android.widget.Toast.LENGTH_SHORT).show();
            return;
        }
        SoapEnvelop envelop = new SoapEnvelop();
        SoapBody body = new SoapBody();
        SoapRequestData data = new SoapRequestData();
        data.setType("version");
        body.setVersion(data);
        envelop.setBody(body);
        ClientService service = ClientConnection.getInstance().createService(HttpLoggingInterceptor.Level.NONE);
        service.versionUpdate(envelop).enqueue(new Callback<SoapResponseEnvelope>() {
            @Override
            public void onResponse(Call<SoapResponseEnvelope> call, Response<SoapResponseEnvelope> response) {
                if (response.isSuccessful()){
                    if(response.body().getBody().getVersionResponse()!=null
                            && response.body().getBody().getVersionResponse().getVersionResult()!=null
                            && response.body().getBody().getVersionResponse().getVersionResult().getStatus()!=null
                            &&response.body().getBody().getVersionResponse().getVersionResult().getStatus().equalsIgnoreCase("SUCCESS")){


                        String version=response.body().getBody().getVersionResponse().getVersionResult().getLatestVersion();
                        String url=response.body().getBody().getVersionResponse().getVersionResult().getAppUrl();
                        Intent broadcastIntent = new Intent();
//                        broadcastIntent.setAction(Splash.MyWebReceiver.PROCESS_RESPONSE);
                        broadcastIntent.addCategory(Intent.CATEGORY_DEFAULT);
                        broadcastIntent.putExtra(RESPONSE_MESSAGE, url);
                        broadcastIntent.putExtra(RESPONSE_URL, url);
                        broadcastIntent.putExtra(RESPONSE_VERSION, version);
                        sendBroadcast(broadcastIntent);

                    }
                    }
                }



            @Override
            public void onFailure(Call<SoapResponseEnvelope> call, Throwable t) {

            }
        });
    }
 
}