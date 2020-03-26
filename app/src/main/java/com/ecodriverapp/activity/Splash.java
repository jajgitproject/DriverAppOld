package com.ecodriverapp.activity;

import android.content.Context;
import android.content.Intent;
import android.content.IntentSender;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.os.Handler;
import android.provider.Settings;
import android.util.Log;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.ecodriverapp.R;
import com.ecodriverapp.sharedprefrences.SPreferenceKey;
import com.ecodriverapp.sharedprefrences.SharedPreferenceWriter;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.android.play.core.appupdate.AppUpdateInfo;
import com.google.android.play.core.appupdate.AppUpdateManager;
import com.google.android.play.core.appupdate.AppUpdateManagerFactory;
import com.google.android.play.core.install.model.AppUpdateType;
import com.google.android.play.core.install.model.UpdateAvailability;
import com.google.firebase.iid.FirebaseInstanceId;
import com.google.firebase.iid.InstanceIdResult;

import java.util.List;
import java.util.Objects;

public class Splash extends AppCompatActivity {

    private static final String TAG = "MyFirebaseIIDService";
    private static final int MY_REQUEST_CODE = 498;

    /**
     * Called when the activity is first created.
     */
    @Override
    public void onCreate(Bundle icicle) {
        super.onCreate(icicle);
        setContentView(R.layout.activity_splash);
        SharedPreferenceWriter.getInstance(this).writeBooleanValue(SPreferenceKey.SENDING, false);
//        SharedPreferenceWriter.getInstance(this).writeStringValue(SPreferenceKey.TOKEN,"iUqruJWDPwZ1npI");
//        SharedPreferenceWriter.getInstance(this).writeBooleanValue(SPreferenceKey.PICK_UP_IN,false);
//        SharedPreferenceWriter.getInstance(this).writeBooleanValue(SPreferenceKey.PICK_UP_OUT,false);
//        SharedPreferenceWriter.getInstance(this).writeBooleanValue(SPreferenceKey.DROP_UP_IN,false);
//        SharedPreferenceWriter.getInstance(this).writeBooleanValue(SPreferenceKey.DROP_UP_OUT,false);

        FirebaseInstanceId.getInstance().getInstanceId()
                .addOnCompleteListener(new OnCompleteListener<InstanceIdResult>() {
                    @Override
                    public void onComplete(@NonNull Task<InstanceIdResult> task) {
                        if (!task.isSuccessful()) {
                            Log.w(TAG, "getInstanceId failed", task.getException());
                            return;
                        }

                        // Get new Instance ID token
                        String token = Objects.requireNonNull(task.getResult()).getToken();
                        Log.d(TAG, "Found Device token: " + token);
                        SharedPreferenceWriter.getInstance(getApplicationContext()).writeStringValue(SPreferenceKey.DEVICETOKEN, token);


                    }
                });

        if (SharedPreferenceWriter.getInstance(getApplicationContext()).getString(SPreferenceKey.DEVICETOKEN) != null || !SharedPreferenceWriter.getInstance(getApplicationContext()).getString(SPreferenceKey.DEVICETOKEN).equals(""))
            // TODO: Implement this method to send token to your app server.
            Log.d(TAG, "Device token: " + SharedPreferenceWriter.getInstance(getApplicationContext()).getString(SPreferenceKey.DEVICETOKEN));


        /**
         * Duration of wait
         **/
        int SPLASH_DISPLAY_LENGTH = 3000;
        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {

                checkUpdate();
            }
        }, SPLASH_DISPLAY_LENGTH);


//


    }

    private void gotoNextActivity(Class aClass) {
        if (isMockSettingsOff(this)) {
            startActivity(new Intent(Splash.this, aClass).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK));
            overridePendingTransition(R.anim.pull_in_left, R.anim.push_out_right);
            finish();
        } else {
            Toast.makeText(this, "Please remove all FAKE GPS Apps & turn off mock location setting to use this app.", Toast.LENGTH_LONG).show();
        }
    }

    private void checkUpdate() {
// Creates instance of the manager.
        AppUpdateManager appUpdateManager = AppUpdateManagerFactory.create(this);

// Returns an intent object that you use to check for an update.
        com.google.android.play.core.tasks.Task<AppUpdateInfo> appUpdateInfoTask = appUpdateManager.getAppUpdateInfo();

// Checks that the platform will allow the specified type of update.
        appUpdateInfoTask.addOnSuccessListener(appUpdateInfo -> {
            if (appUpdateInfo.updateAvailability() == UpdateAvailability.UPDATE_AVAILABLE
                    // For a flexible update, use AppUpdateType.FLEXIBLE
                    && appUpdateInfo.isUpdateTypeAllowed(AppUpdateType.IMMEDIATE)) {
                // Request the update.
                try {
                    appUpdateManager.startUpdateFlowForResult(
                            // Pass the intent that is returned by 'getAppUpdateInfo()'.
                            appUpdateInfo,
                            // Or 'AppUpdateType.FLEXIBLE' for flexible updates.
                            AppUpdateType.IMMEDIATE,
                            // The current activity making the update request.
                            this,
                            // Include a request code to later monitor this update request.
                            MY_REQUEST_CODE);
                } catch (IntentSender.SendIntentException e) {
                    e.printStackTrace();
                }
            } else {
                if (SharedPreferenceWriter.getInstance(Splash.this).getBoolean(SPreferenceKey.LOGGEDIN)) {
                    gotoNextActivity(Home.class);
                } else {
                    gotoNextActivity(Login.class);
                }
            }
        });
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        if (requestCode == MY_REQUEST_CODE) {
            if (resultCode != RESULT_OK) {
//                checkUpdate();
                // If the update is cancelled or fails,
                // you can request to start the update again.
//            } else {
                if (SharedPreferenceWriter.getInstance(Splash.this).getBoolean(SPreferenceKey.LOGGEDIN)) {
                    gotoNextActivity(Home.class);
                } else {
                    gotoNextActivity(Login.class);
                }
            }
        }
        super.onActivityResult(requestCode, resultCode, data);
    }

    public boolean isMockSettingsOff(Context context) {
        // returns true if mock location enabled, false if not enabled.
        if (Settings.Secure.getString(context.getContentResolver(),
                Settings.Secure.ALLOW_MOCK_LOCATION).equals("0"))
            return true;
        else
            return false;
    }


    public boolean noMockPermissionApps(Context context) {
        int count = 0;

        PackageManager pm = context.getPackageManager();
        List<ApplicationInfo> packages =
                pm.getInstalledApplications(PackageManager.GET_META_DATA);

        for (ApplicationInfo applicationInfo : packages) {
            try {
                PackageInfo packageInfo = pm.getPackageInfo(applicationInfo.packageName,
                        PackageManager.GET_PERMISSIONS);

                // Get Permissions
                String[] requestedPermissions = packageInfo.requestedPermissions;

                if (requestedPermissions != null) {
                    for (int i = 0; i < requestedPermissions.length; i++) {
                        if (requestedPermissions[i]
                                .equals("android.permission.ACCESS_MOCK_LOCATION")
                                && !applicationInfo.packageName.equals(context.getPackageName())) {
                            count++;
                        }
                    }
                }
            } catch (PackageManager.NameNotFoundException e) {
                Log.e("Got exception ", e.getMessage());
            }
        }

        if (count < 0) {
            return true;
        } else {
            return false;
        }
    }
}





