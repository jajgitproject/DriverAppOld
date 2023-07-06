package com.ecodriverapp.request;

import android.database.Cursor;

import org.simpleframework.xml.Element;
import org.simpleframework.xml.Root;

import java.text.DecimalFormat;
import java.util.Locale;

@Root(name = "MissingData", strict = false)
public class MissingLocation {

    DecimalFormat form = new DecimalFormat("0.00");

    public String getLatitude() {
        return latitude;
    }

    public void setLatitude(String latitude) {
        this.latitude = latitude;

    }

    public String getLongitude() {
        return longitude;
    }

    public void setLongitude(String longitude) {
        this.longitude = longitude;
    }

    public String getDistance() {
        return distance;
    }

    void setDistance(String distance) {
        this.distance = distance;
    }

    @Element(name = "lat", required = false)
    String latitude;

    public void setToken(String token) {
        this.token = token;
    }

    public void setBookingNumber(String bookingNumber) {
        BookingNumber = bookingNumber;
    }

    @Element(name = "Token", required = false)
    String token;

    public String getBookingNumber() {
        return BookingNumber;
    }

    @Element(name = "BookingNumber", required = false)
    String BookingNumber;
    @Element(name = "lon", required = false)
    String longitude;


    String distance;

    @Element(name = "timeStamp", required = false)
    String millis;

    public String getSpeed() {
        return form.format(speed);
    }

    public void setSpeed(String speed) {
        this.speed =speed;
    }

    public String getBearing() {
        return form.format(bearing);
    }

    public void setBearing(String bearing) {
        this.bearing =bearing;
    }

    @Element(name = "speed", required = false)
    String speed;

    @Element(name = "bearing", required = false)
    String bearing;

    public MissingLocation setAccuracy(String accuracy) {
        this.accuracy = accuracy;
        return this;
    }

    @Element(name = "accuracy", required = false)
    String accuracy;

    @Element(name = "address", required = false)
    private String address;


    public String getMillis() {
        return millis;
    }

    public void setMillis(String millis) {
        this.millis = millis;
    }


    public Cursor getCursor() {
        return cursor;
    }

    public void setCursor(Cursor cursor) {
        this.cursor = cursor;
    }

    Cursor cursor;


    public String getAddress() {
        return address;
    }

    public MissingLocation setAddress(String address) {
        this.address = address;
        return this;
    }
}