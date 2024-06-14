package com.ecodriverapp.activity;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.NotificationManager;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;

import com.ecodriverapp.R;
import com.ecodriverapp.models.NotificationBean;
import com.ecodriverapp.network.ClientConnection;
import com.ecodriverapp.network.ClientService;
import com.ecodriverapp.request.SoapBody;
import com.ecodriverapp.request.SoapEnvelop;
import com.ecodriverapp.request.SoapRequestData;
import com.ecodriverapp.response.SoapResponseEnvelope;
import com.ecodriverapp.sharedprefrences.SPreferenceKey;
import com.ecodriverapp.sharedprefrences.SharedPreferenceWriter;
import com.ecodriverapp.utils.ProgressHUD;
import com.google.firebase.analytics.FirebaseAnalytics;

import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class Login extends AppCompatActivity implements View.OnClickListener {

    private NotificationBean bean = null;
    private static final int PERMISSION_REQUEST_CODE = 89;
    private static final int LOCATION_REQUEST_CODE = 90;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);
        Button btn_login = (Button) findViewById(R.id.btn_login);
//        assert btn_login != null;
        assert btn_login != null;
        btn_login.setOnClickListener(this);
        TextView txt_forgot_pass = (TextView) findViewById(R.id.txt_forgot_pass);
//        assert txt_forgot_pass != null;
        assert txt_forgot_pass != null;
        txt_forgot_pass.setOnClickListener(this);
        if (getIntent().getSerializableExtra("driver_data") != null) {
            bean = (NotificationBean) getIntent().getSerializableExtra("driver_data");
        }
        checkPermissions();

    }


    private boolean checkPermissions() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                requestPermissions(new String[]{Manifest.permission.INTERNET, Manifest.permission.POST_NOTIFICATIONS, Manifest.permission.CAMERA, Manifest.permission.READ_EXTERNAL_STORAGE, Manifest.permission.MANAGE_EXTERNAL_STORAGE, Manifest.permission.READ_PHONE_STATE, Manifest.permission.WAKE_LOCK, Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.FOREGROUND_SERVICE_LOCATION, Manifest.permission.FOREGROUND_SERVICE}, PERMISSION_REQUEST_CODE);
            } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                requestPermissions(new String[]{Manifest.permission.INTERNET, Manifest.permission.POST_NOTIFICATIONS, Manifest.permission.CAMERA, Manifest.permission.READ_EXTERNAL_STORAGE, Manifest.permission.MANAGE_EXTERNAL_STORAGE, Manifest.permission.READ_PHONE_STATE, Manifest.permission.WAKE_LOCK, Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.FOREGROUND_SERVICE}, PERMISSION_REQUEST_CODE);
            } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                requestPermissions(new String[]{Manifest.permission.INTERNET, Manifest.permission.CAMERA, Manifest.permission.READ_EXTERNAL_STORAGE, Manifest.permission.MANAGE_EXTERNAL_STORAGE, Manifest.permission.READ_PHONE_STATE, Manifest.permission.WAKE_LOCK, Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.FOREGROUND_SERVICE}, PERMISSION_REQUEST_CODE);
            } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                requestPermissions(new String[]{Manifest.permission.INTERNET, Manifest.permission.CAMERA, Manifest.permission.READ_EXTERNAL_STORAGE, Manifest.permission.MANAGE_EXTERNAL_STORAGE, Manifest.permission.READ_PHONE_STATE, Manifest.permission.WAKE_LOCK, Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.FOREGROUND_SERVICE}, PERMISSION_REQUEST_CODE);
            } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                requestPermissions(new String[]{Manifest.permission.INTERNET, Manifest.permission.CAMERA, Manifest.permission.READ_EXTERNAL_STORAGE, Manifest.permission.WRITE_EXTERNAL_STORAGE, Manifest.permission.READ_PHONE_STATE, Manifest.permission.WAKE_LOCK, Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.FOREGROUND_SERVICE, Manifest.permission.ACCESS_BACKGROUND_LOCATION}, PERMISSION_REQUEST_CODE);
            } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                requestPermissions(new String[]{Manifest.permission.INTERNET, Manifest.permission.CAMERA, Manifest.permission.READ_EXTERNAL_STORAGE, Manifest.permission.WRITE_EXTERNAL_STORAGE, Manifest.permission.READ_PHONE_STATE, Manifest.permission.WAKE_LOCK, Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.FOREGROUND_SERVICE}, PERMISSION_REQUEST_CODE);
            } else {
                requestPermissions(new String[]{Manifest.permission.INTERNET, Manifest.permission.CAMERA, Manifest.permission.READ_EXTERNAL_STORAGE, Manifest.permission.WRITE_EXTERNAL_STORAGE, Manifest.permission.READ_PHONE_STATE, Manifest.permission.WAKE_LOCK, Manifest.permission.ACCESS_FINE_LOCATION}, PERMISSION_REQUEST_CODE);
            }
            return false;
        } else if (checkBackgroundPermissions()) {
            return true;
        } else {
            return true;
        }
    }

    private boolean checkBackgroundPermissions() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_BACKGROUND_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                requestPermissions(new String[]{Manifest.permission.ACCESS_BACKGROUND_LOCATION}, LOCATION_REQUEST_CODE);
            }
            return false;
        } else {
            return true;
        }
    }

    @SuppressLint({"MissingPermission", "HardwareIds"})
    private String getDeviceDetails() {
        return Settings.Secure.getString(getContentResolver(), Settings.Secure.ANDROID_ID);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {

            switch (requestCode) {
                case PERMISSION_REQUEST_CODE:
                    checkBackgroundPermissions();
                    break;
                case LOCATION_REQUEST_CODE:
                    getDeviceDetails();
                    break;
            }
        } else {
            Toast.makeText(this, "Please accept permissions due to security purpose", Toast.LENGTH_SHORT).show();
            checkPermissions();
        }
    }

    @Override
    public void onClick(View view) {

        switch (view.getId()) {
            case R.id.btn_login:

                if (onValidate()) {
                    try {
                        ProgressHUD.showDialog(this, getString(R.string.please_wait), true, true).show();
                        if (checkPermissions()) {
                            serviceLogin();
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }

//                try {
//                    new Home().serviceLogout();
//                } catch (Exception e) {
//                    e.printStackTrace();
//                }


//                startActivity(new Intent(this, Home.class));
//                overridePendingTransition(R.anim.pull_in_left, R.anim.push_out_right);
                break;
            case R.id.txt_forgot_pass:
                startActivity(new Intent(this, ForgotPassword.class));
                overridePendingTransition(R.anim.pull_in_left, R.anim.push_out_right);
                break;
            default:
                break;

        }

    }


    public boolean onValidate() {
        if (((EditText) findViewById(R.id.edt_user_name)).getText().toString().trim().isEmpty()) {
            Toast.makeText(this, "Please Enter User Name", Toast.LENGTH_SHORT).show();
            return false;
        } else if (((EditText) findViewById(R.id.edt_password)).getText().toString().trim().isEmpty()) {
            Toast.makeText(this, "Please Enter Password", Toast.LENGTH_SHORT).show();
            return false;
        }
        return true;
    }


    public void serviceLogin() throws Exception {
        if (!ClientConnection.getInstance().isNetworkAvailable(this)) {
            Toast.makeText(this, "Please check your internet connection", Toast.LENGTH_SHORT).show();
            return;
        }
        SoapEnvelop envelope = new SoapEnvelop();

        SoapBody body = new SoapBody();

        SoapRequestData data = new SoapRequestData();


        data.setUser_mobile(((EditText) findViewById(R.id.edt_user_name)).getText().toString().trim());
        data.setPassword(((EditText) findViewById(R.id.edt_password)).getText().toString().trim());
        data.setDevice_Type("Android");
        data.setDevice_Token(SharedPreferenceWriter.getInstance(this).getString(SPreferenceKey.DEVICETOKEN));
        data.setDevice_Id("dfshfksdhfdlkfhdsfhkjsdfhdsk");
        data.setDevice_imei(getDeviceDetails());
        data.setDevice_model(getDeviceName());
        data.setAppVersion(this.getPackageManager().getPackageInfo(getPackageName(), PackageManager.GET_SERVICES).versionName);

        body.setData(data);

        envelope.setBody(body);
        ClientService service = ClientConnection.getInstance().createService(HttpLoggingInterceptor.Level.NONE);


        Call<SoapResponseEnvelope> call = service.requestLogin(envelope);

        call.enqueue(new retrofit2.Callback<SoapResponseEnvelope>() {
            @Override
            public void onResponse(Call<SoapResponseEnvelope> call, final Response<SoapResponseEnvelope> response) {
                if (response.isSuccessful() && response.body().getBody().getResponse().getResult().getStatus().equalsIgnoreCase("SUCCESS")
                        && response.body().getBody().getResponse().getResult().getRequestkey().equalsIgnoreCase("Login_validate")) {
                    try {

                        Toast.makeText(Login.this, response.body().getBody().getResponse().getResult().getMessage(), Toast.LENGTH_SHORT).show();
                        SharedPreferenceWriter.getInstance(Login.this).writeStringValue(SPreferenceKey.TOKEN, response.body().getBody().getResponse().getResult().getToken());
                        SharedPreferenceWriter.getInstance(Login.this).writeBooleanValue(SPreferenceKey.LOGGEDIN, true);
                        SharedPreferenceWriter.getInstance(Login.this).writeStringValue(SPreferenceKey.CABNUMBER, response.body().getBody().getResponse().getResult().getCab_Number());
                        SharedPreferenceWriter.getInstance(Login.this).writeStringValue(SPreferenceKey.CABTYPE, response.body().getBody().getResponse().getResult().getCab_Type());
                        SharedPreferenceWriter.getInstance(Login.this).writeStringValue(SPreferenceKey.DRIVERNAME, response.body().getBody().getResponse().getResult().getDriver_Name());
                        SharedPreferenceWriter.getInstance(Login.this).writeStringValue(SPreferenceKey.DRIVERMOBILE, ((EditText) findViewById(R.id.edt_user_name)).getText().toString().trim());
                        FirebaseAnalytics mFirebaseAnalytics = FirebaseAnalytics.getInstance(Login.this);
                        Bundle fBundle = new Bundle();
                        fBundle.putString(FirebaseAnalytics.Param.ITEM_ID, "login");
                        fBundle.putString(FirebaseAnalytics.Param.ITEM_NAME, response.body().getBody().getResponse().getResult().getDriver_Name());
                        fBundle.putString(FirebaseAnalytics.Param.CONTENT_TYPE, "text");
                        mFirebaseAnalytics.logEvent(FirebaseAnalytics.Event.SELECT_CONTENT, fBundle);


                        Bundle bundle = new Bundle();
                        if (bean != null) {
                            bundle.putSerializable("driver_data", bean);

                        } else {
                            String ns = Context.NOTIFICATION_SERVICE;
                            NotificationManager manager = (NotificationManager) getApplicationContext()
                                    .getSystemService(ns);
                            manager.cancel(SharedPreferenceWriter.getInstance(Login.this).getInt(SPreferenceKey.PUSH_ID));
                        }
                        bundle.putSerializable("user_data", response.body().getBody().getResponse().getResult());
                        serviceOnGoOffDuty(bundle);
                    } catch (Exception e) {
                        e.printStackTrace();
                        ProgressHUD.cancelDialog();
                    }

                } else if (response.isSuccessful() && response.body().getBody().getResponse().getResult().getStatus().equalsIgnoreCase("FAILURE")
                        && response.body().getBody().getResponse().getResult().getRequestkey().equalsIgnoreCase("Login_validate")) {
                    Toast.makeText(Login.this, response.body().getBody().getResponse().getResult().getMessage(), Toast.LENGTH_SHORT).show();

                    ((EditText) findViewById(R.id.edt_user_name)).setText("");
                    ((EditText) findViewById(R.id.edt_user_name)).requestFocus();
                    ((EditText) findViewById(R.id.edt_password)).setText("");
                    SharedPreferenceWriter.getInstance(Login.this).writeBooleanValue(SPreferenceKey.LOGGEDIN, false);
                    ProgressHUD.cancelDialog();
                }

            }

            @Override
            public void onFailure(Call<SoapResponseEnvelope> call, Throwable t) {

                Toast.makeText(Login.this, "Something went wrong, Please try again !", Toast.LENGTH_SHORT).show();

                ((EditText) findViewById(R.id.edt_user_name)).setText("");
                ((EditText) findViewById(R.id.edt_user_name)).requestFocus();
                ((EditText) findViewById(R.id.edt_password)).setText("");

                ProgressHUD.cancelDialog();
            }
        });
    }


    private void serviceOnGoOffDuty(Bundle bundle) throws Exception {
        if (!ClientConnection.getInstance().isNetworkAvailable(this)) {
            Toast.makeText(this, "Please check your internet connection", Toast.LENGTH_SHORT).show();
            return;
        }
        SoapEnvelop envelop = new SoapEnvelop();
        SoapBody body = new SoapBody();
        SoapRequestData data = new SoapRequestData();
        data.setToken(SharedPreferenceWriter.getInstance(this).getString(SPreferenceKey.TOKEN));
        data.setStatus("ON DUTY");
        body.setDriverStatusData(data);
        envelop.setBody(body);

        ClientService service = ClientConnection.getInstance().createService(HttpLoggingInterceptor.Level.NONE);
        service.requestDriverStatus(envelop).enqueue(new Callback<SoapResponseEnvelope>() {
            @Override
            public void onResponse(Call<SoapResponseEnvelope> call, Response<SoapResponseEnvelope> response) {
                if (response.isSuccessful() && response.body().getBody().getDriverStatusData().getDriverStatusResultData().getRequestkey().equalsIgnoreCase("Update_Driver_Status")) {
                    SharedPreferenceWriter.getInstance(Login.this).writeStringValue(SPreferenceKey.DRIVERSTATUS, "ON DUTY");
                    startActivity(new Intent(Login.this, Home.class).putExtras(bundle).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK));
                    overridePendingTransition(R.anim.pull_in_left, R.anim.push_out_right);
//                    scheduleJob(bean);
                    finish();
                }
                ProgressHUD.cancelDialog();
            }

            @Override
            public void onFailure(Call<SoapResponseEnvelope> call, Throwable t) {
                ProgressHUD.cancelDialog();
            }
        });
    }

    private void scheduleJob(NotificationBean bean) {
        Log.d("sender", "Broadcasting message");
        Intent intent = new Intent("send");
        intent.putExtra("driver_data", bean);
        LocalBroadcastManager.getInstance(this).sendBroadcast(intent);
    }


    public String getDeviceName() {
        String manufacturer = Build.MANUFACTURER;
        String model = Build.MODEL;
        if (model.startsWith(manufacturer)) {
            return capitalize(model);
        }
        return capitalize(manufacturer) + " " + model;
    }

    private static String capitalize(String str) {
        if (TextUtils.isEmpty(str)) {
            return str;
        }
        char[] arr = str.toCharArray();
        boolean capitalizeNext = true;

        StringBuilder phrase = new StringBuilder();
        for (char c : arr) {
            if (capitalizeNext && Character.isLetter(c)) {
                phrase.append(Character.toUpperCase(c));
                capitalizeNext = false;
                continue;
            } else if (Character.isWhitespace(c)) {
                capitalizeNext = true;
            }
            phrase.append(c);
        }

        return phrase.toString();
    }

}
