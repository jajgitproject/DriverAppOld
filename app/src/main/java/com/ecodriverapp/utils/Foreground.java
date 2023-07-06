package com.ecodriverapp.utils;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;

import com.ecodriverapp.sharedprefrences.SPreferenceKey;
import com.ecodriverapp.sharedprefrences.SharedPreferenceWriter;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

// From: https://gist.github.com/steveliles/11116937

/**
 * Usage:
 * <p/>
 * 1. Get the Foreground Singleton, passing a Context or Application object unless you
 * are sure that the Singleton has definitely already been initialised elsewhere.
 * <p/>
 * 2.a) Perform a direct, synchronous check: Foreground.isForeground() / .isBackground()
 * <p/>
 * or
 * <p/>
 * 2.b) Register to be notified (useful in Service or other non-UI components):
 * <p/>
 * Foreground.Listener myListener = new Foreground.Listener(){
 * void onBecameForeground(){
 * // ... whatever you want to do
 * }
 * void onBecameBackground(){
 * // ... whatever you want to do
 * }
 * }
 * <p/>
 * void onCreate(){
 * super.onCreate();
 * Foreground.get(this).addListener(listener);
 * }
 * <p/>
 * void onDestroy(){
 * super.onCreate();
 * Foreground.get(this).removeListener(listener);
 * }
 */
public class Foreground implements Application.ActivityLifecycleCallbacks {

    static final long CHECK_DELAY = 500;
    static final String TAG = Foreground.class.getName();

    public interface ForegroundListener {

        void onBecameForeground();

        void onBecameBackground();

    }

    private static Foreground instance;
    private static Context context;

    private boolean foreground = false, paused = true;
    private Handler handler = new Handler();
    private Application application;
    private List<ForegroundListener> listeners = new CopyOnWriteArrayList<ForegroundListener>();
    private Runnable check;

    /**
     * Its not strictly necessary to use this method - _usually_ invoking
     * get with a Context gives us a path to retrieve the Application and
     * initialise, but sometimes (e.g. in test harness) the ApplicationContext
     * is != the Application, and the docs make no guarantees.
     *
     * @param application
     * @return an initialised Foreground instance
     */
    static Foreground init(Application application) {
        context=application.getBaseContext();
        if (instance == null) {
            instance = new Foreground();
            application.registerActivityLifecycleCallbacks(instance);
        }
        return instance;
    }

    static Foreground get(Application application) {
        if (instance == null) {
            init(application);
        }
        return instance;
    }

    static Foreground get(Context ctx) {
        if (instance == null) {
            Context appCtx = ctx.getApplicationContext();
            if (appCtx instanceof Application) {
                init((Application) appCtx);
            }
            throw new IllegalStateException(
                    "Foreground is not initialised and " +
                            "cannot obtain the Application object");
        }
        return instance;
    }

    public static Foreground get() {
        if (instance == null) {
            throw new IllegalStateException(
                    "Foreground is not initialised - invoke " +
                            "at least once with parameterised init/get");
        }
        return instance;
    }

    public boolean isForeground() {
        return foreground;
    }

    boolean isBackground() {
        return !foreground;
    }

    boolean isTrackingBackground() {
        return !foreground&& SharedPreferenceWriter.getInstance(context).getBoolean(SPreferenceKey.TRACKING_STARTED) && SharedPreferenceWriter.getInstance(context).getBoolean(SPreferenceKey.LOGGEDIN);
    }

    public void addListener(ForegroundListener listener) {
        listeners.add(listener);
    }

    public void removeListener(ForegroundListener listener)
    {
        listeners.remove(listener);
    }

    @Override
    public void onActivityResumed(Activity activity) {

        paused = false;
        boolean wasBackground = !foreground;
        foreground = true;

        if (check != null)
            handler.removeCallbacks(check);

        if (wasBackground) {
            SharedPreferenceWriter.getInstance(context).writeBooleanValue(SPreferenceKey.BACKGROUND,false);
            Log.d(TAG, "went foreground");
            for (ForegroundListener l : listeners) {
                try {
                    l.onBecameForeground();
                } catch (Exception exc) {
                    Log.e(TAG, "Listener threw exception!", exc);
                }
            }
        } else {
            Log.d(TAG, "still foreground");
        }
    }

    @Override
    public void onActivityPaused(Activity activity) {
        paused = true;

        if (check != null)
            handler.removeCallbacks(check);

        handler.postDelayed(check = new Runnable() {
            @Override
            public void run() {
                if (foreground && paused) {
                    foreground = false;
                    Log.d(TAG, "went background");
                    SharedPreferenceWriter.getInstance(context).writeBooleanValue(SPreferenceKey.BACKGROUND,true);
                    for (ForegroundListener l : listeners) {
                        try {
                            l.onBecameBackground();
                        } catch (Exception exc) {
                            Log.e(TAG, "Listener threw exception!", exc);
                        }
                    }
                } else {
                    Log.d(TAG, "still foreground");
                }
            }
        }, CHECK_DELAY);
    }

    @Override
    public void onActivityCreated(Activity activity, Bundle savedInstanceState) {
    }

    @Override
    public void onActivityStarted(Activity activity) {
    }

    @Override
    public void onActivityStopped(Activity activity) {
    }

    @Override
    public void onActivitySaveInstanceState(Activity activity, Bundle outState) {
    }

    @Override
    public void onActivityDestroyed(Activity activity) {
    }
}