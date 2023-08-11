package com.ecodriverapp.request;

import android.content.Context;
import android.location.Address;
import android.location.Geocoder;

import org.simpleframework.xml.Element;
import org.simpleframework.xml.Root;

import java.util.List;
import java.util.Locale;

@Root(name = "End_Trip", strict = false)
public class EndTrip {
    public String getToken() {
        return Token;
    }

    public EndTrip setToken(String token) {
        Token = token;
        return this;
    }

    public String getBookingNo() {
        return BookingNo;
    }



    public EndTrip setBookingNo(String bookingNo) {
        BookingNo = bookingNo;
        return this;
    }

    public String getMeterreading() {
        return meterreading;
    }

    public EndTrip setMeterreading(String meterreading) {
        this.meterreading = meterreading;
        return this;
    }

    public String getFromgaragekm() {
        return fromgaragekm;
    }

    public EndTrip setFromgaragekm(String fromgaragekm) {
        this.fromgaragekm = fromgaragekm;
        return this;
    }

    public String getLat() {
        return lat;
    }

    public EndTrip setLat(String lat) {
        this.lat = lat;
        return this;
    }

    public String getLon() {
        return lon;
    }

    public EndTrip setLon(String lon) {
        this.lon = lon;
        return this;
    }

    public String getGpsPickUPToEndKM() {
        return GpsPickUPToEndKM;
    }

    public EndTrip setGpsPickUPToEndKM(String gpsPickUPToEndKM) {
        GpsPickUPToEndKM = gpsPickUPToEndKM;
        return this;
    }

    public String getAddress() {
        return address;
    }

    public EndTrip setAddress(String address) {
        this.address = address;
        return this;
    }

    public String getGarageInTime() {
        return GarageInTime;
    }

    public EndTrip setGarageInTime(String garageInTime) {
        GarageInTime = garageInTime;
        return this;
    }

    public String getImage() {
        return image;
    }

    public EndTrip setImage(String image) {
        this.image = image;
        return this;
    }

    public String getMap() {
        return map;
    }

    public EndTrip setMap(String map) {
        this.map = map;
        return this;
    }

    @Element(name = "Token", required = false)
    String Token;

    @Element(name = "BookingNo", required = false)
    String BookingNo;

    @Element(name = "meterreading", required = false)
    String meterreading;

    @Element(name = "fromgaragekm", required = false)
    String fromgaragekm;

    @Element(name = "lat", required = false)
    String lat;

    @Element(name = "lon", required = false)
    String lon;

    @Element(name = "GpsPickUPToEndKM", required = false)
    String GpsPickUPToEndKM;

    @Element(name = "address", required = false)
    String address;

    @Element(name = "GarageInTime", required = false)
    String GarageInTime;

    String image;

    @Element(name = "map", data=true, required = false)
    String map;

    @Element(name = "ActualTime", required = false)
    String actual_time;

    @Element(name = "log", required = false)
    String log;
    @Element(name = "Count", required = false)
    String count;

    @Element(name = "running_details", required = false)
    public String running_details;

    public String getGarageLat() {
        return garageLat;
    }

    public EndTrip setGarageLat(String garageLat) {
        this.garageLat = garageLat;
        return this;
    }

    public EndTrip setCount(String count) {
        this.count = count;
        return this;
    }

    public String getGarageLng() {
        return garageLng;
    }
    public String getCount() {
        return count;
    }

    public EndTrip setGarageLng(String garageLng) {
        this.garageLng = garageLng;
        return this;
    }

    public EndTrip setActual_time(String actual_time) {
        this.actual_time = actual_time;
        return this;
    }

    public String getActual_time() {
        return actual_time;
    }

    public String getLog() {
        return log;
    }

    public String getRunning_details() {
        return running_details;
    }

    public void setRunning_details(String running_details) {
        this.running_details = running_details;
    }

    public EndTrip setLog(String log) {
        this.log = log;
        return this;
    }

    public boolean hasData(){
        return (!address.equals("XXX000MMM") && !address.trim().equals(""));
    }
    public boolean hasRunningDetails(){
        return !running_details.equals("");
    }

    String garageLat;
    String garageLng;
}
