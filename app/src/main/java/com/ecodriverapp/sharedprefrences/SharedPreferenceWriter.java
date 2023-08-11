package com.ecodriverapp.sharedprefrences;

import static com.ecodriverapp.utils.LocationUtils.STOP;

import android.content.Context;
import android.content.SharedPreferences;
import android.location.Location;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;

public class SharedPreferenceWriter {
    private static Context context = null;
    private static SharedPreferenceWriter sharePref = null;
    private static SharedPreferences mPrefs;
    private static SharedPreferences.Editor prefEditor = null;

    private SharedPreferenceWriter() {
        // TODO Auto-generated constructor stub
    }

    public static SharedPreferenceWriter getInstance(Context c) {
        context = c;
        if (null == sharePref) {
            sharePref = new SharedPreferenceWriter();
            mPrefs = context.getSharedPreferences("SUPLIER_RESPONSE", Context.MODE_PRIVATE);
            prefEditor = mPrefs.edit();
        }
        return sharePref;
    }

    public void writeStringValue(String key, String value) {

        prefEditor.putString(key, value);
        prefEditor.commit();
    }

    public void writeIntValue(String key, int value) {

        prefEditor.putInt(key, value);
        prefEditor.commit();
    }


    public void writeBooleanValue(String key, boolean value) {

        prefEditor.putBoolean(key, value);
        prefEditor.commit();
    }

    public void writeLongValue(String key, long value) {

        prefEditor.putLong(key, value);
        prefEditor.commit();
    }

    public void writeFloatValue(String key, float value) {

        prefEditor.putFloat(key, value);
        prefEditor.commit();
    }

    public void clearPreferenceValue(String key, String value) {

        prefEditor.putString(key, "");
        prefEditor.commit();

    }

    public String getString(String key) {

        return mPrefs.getString(key, "");

    }
    public float getFloat(String key) {

        return mPrefs.getFloat(key, 0.0f);

    }

    public int getInt(String key) {

        return mPrefs.getInt(key, 0);
    }

    public boolean getBoolean(String key) {

        return mPrefs.getBoolean(key, false);
    }

    public long getLong(String key) {

        return mPrefs.getLong(key, 0);
    }

    public void clearPreferenceValues(String key) {
        prefEditor.clear();
        prefEditor.commit();

    }
}
