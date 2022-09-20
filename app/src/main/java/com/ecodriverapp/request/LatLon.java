package com.ecodriverapp.request;

import org.simpleframework.xml.Element;
import org.simpleframework.xml.ElementList;
import org.simpleframework.xml.Root;

import java.util.ArrayList;
import java.util.List;

@Root(name = "SaveLatLonArray", strict = false)
public class LatLon {

    @Element(name = "BookingNumber", required = false)
    String BookingNumber;

    @Element(name = "Token", required = false)
    String Token;

    @ElementList(name = "latLon", required = false)
    List<String> latLon;

    public String getBookingNumber() {
        return BookingNumber;
    }

    public LatLon setBookingNumber(String bookingNumber) {
        BookingNumber = bookingNumber;
        return this;
    }

    public String getToken() {
        return Token;
    }

    public LatLon setToken(String token) {
        Token = token;
        return this;
    }

    public List<String> getLatLon() {
        return latLon;
    }

    public LatLon setLatLon(List<String> latLon) {
        this.latLon = latLon;
        return this;
    }
}
