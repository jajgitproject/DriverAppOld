package com.ecodriverapp.utils;

import android.app.Application;
import android.content.Context;

/**
 * Created by saura on 10-04-2017.
 */
//@ReportsCrashes(formUri = "", mailTo = "maaxfury@gmail.com", mode = ReportingInteractionMode.TOAST, resToastText = R.string.crash_text)

public class EcoApplication extends Application {



    @Override
    protected void attachBaseContext(Context base) {
        super.attachBaseContext(base);

        new ConnectionStateMonitor().enable(base);
    }

    @Override
    public void onCreate() {
        super.onCreate();
        Foreground.init(this);
    }
}
