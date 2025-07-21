package com.ecodriverapp.response;

import android.view.View;

import org.simpleframework.xml.Element;
import org.simpleframework.xml.Root;

import java.io.Serializable;

/**
 * Created by saura on 07-02-2017.
 */
@Root(name = "Duty", strict = false)
public class Duty implements Serializable {

    public int meterReading;
    public int distance;
    @Element(name = "Booking_number", required = false)
    private String Booking_number;
    @Element(name = "startOtp", required = false)
    private String startOtp;
    @Element(name = "endOtp", required = false)
    private String endOtp;
    @Element(name = "signature", required = false)
    private String signature;
    @Element(name = "App_Based", required = false)
    private String app_Based;
    @Element(name = "isLatLonRequired", required = false)
    private String isLatLonRequired;
    private boolean selectable;
    @Element(name = "Garage_Lat", required = false)
    private String garageLat;
    @Element(name = "Garage_Lon", required = false)
    private String garageLon;
    @Element(name = "Locatiot_out_time", required = false)
    private String Locatiot_out_time;
    @Element(name = "Total_HRS", required = false)
    private String Total_HRS;
    @Element(name = "Total_KM", required = false)
    private String Total_KM;
    @Element(name = "InterStateTax", required = false)
    private String InterStateTax;
    @Element(name = "Toll", required = false)
    private String Toll;
    @Element(name = "Guest_name", required = false)
    private String Guest_name;
    @Element(name = "Package", required = false)
    private String Package;
    @Element(name = "Rate", required = false)
    private String Rate;
    @Element(name = "Company_name", required = false)
    private String Company_name;
    @Element(name = "Special_instruction", required = false)
    private String Special_instruction;
    @Element(name = "Route", required = false)
    private String Route;
    @Element(name = "Pickup_date", required = false)
    private String Pickup_date;
    @Element(name = "Pickup_time", required = false)
    private String Pickup_time;
    @Element(name = "city", required = false)
    private String city;
    @Element(name = "Pickup_place", required = false)
    private String Pickup_place;
    @Element(name = "service_location", required = false)
    private String service_location;
    @Element(name = "service_geo_location", required = false)
    private String service_geo_location;
    @Element(name = "lat", required = false)
    private String service_location_lat;
    @Element(name = "lon", required = false)
    private String service_location_long;
    @Element(name = "Final_lat", required = false)
    private String final_lat;
    @Element(name = "Final_lng", required = false)
    private String final_lng;
    @Element(name = "Booking_Status", required = false)
    private String booking_Status;
    @Element(name = "Booker_name", required = false)
    private String booker_name;
    @Element(name = "Guest_mobile", required = false)
    private String Guest_mobile;
    @Element(name = "ds_no", required = false)
    private String ds_no;
    @Element(name = "Callbutton", required = false)
    private String callButton;
    @Element(name = "Customer_type", required = false)
    private String Customer_type;
    @Element(name = "gtrack", required = false)
    private String gTrack;
    @Element(name = "isRunningDetailsRequired", required = false)
    private String isRunningDetailsRequired;
    private String location_distance;
    private String final_distance;

    public String getStartOtp() {
        if (startOtp == null) {
            return "N/A";
        }
        return startOtp;
    }

    public void setStartOtp(String startOtp) {
        this.startOtp = startOtp;
    }

    public boolean isStartOTP() {
        return getStartOtp() != null && !getStartOtp().trim().equalsIgnoreCase("N/A") && getStartOtp().trim().length() >=4;
    }

    public boolean isEndOTP() {
        return getEndOtp() != null && !getEndOtp().trim().equalsIgnoreCase("N/A") && getEndOtp().trim().length() >=4;
    }

    public String getEndOtp() {
        if (endOtp == null) {
            return "N/A";
        }
        return endOtp;
    }

    public void setEndOtp(String endOtp) {
        this.endOtp = endOtp;
    }

    public Duty setSignature(String signature) {
        this.signature = signature;
        return this;
    }

    public String getApp_Based() {
        return app_Based;
    }

    public void setApp_Based(String app_Based) {
        this.app_Based = app_Based;
    }

    public boolean isAppBased() {
          return app_Based.equalsIgnoreCase("yes");
    }

    public String getLatLonRequired() {
        return isLatLonRequired;
    }

    public void setLatLonRequired(String isLatLonRequired) {
        this.isLatLonRequired = isLatLonRequired;
    }

    public boolean isSelectable() {
        return selectable;
    }

    public void setSelectable(boolean selectable) {
        this.selectable = selectable;
    }

    public String getGarageLat() {
        return garageLat;
    }

    public void setGarageLat(String garageLat) {
        this.garageLat = garageLat;
    }

    public String getGarageLon() {
        return garageLon;
    }

    public void setGarageLon(String garageLon) {
        this.garageLon = garageLon;
    }

    public int getMeterReading() {
        return meterReading;
    }

    public void setMeterReading(int meterReading) {
        this.meterReading = meterReading;
    }

    public int getDistance() {
        return distance;
    }

    public void setDistance(int distance) {
        this.distance = distance;
    }

    public String getLocatiot_out_time() {
        return Locatiot_out_time;
    }

    public void setLocatiot_out_time(String locatiot_out_time) {
        if (locatiot_out_time == null) {
            Locatiot_out_time = "N/A";
            return;
        }
        Locatiot_out_time = locatiot_out_time;
    }

    public String getTotal_HRS() {
        return Total_HRS;
    }

    public void setTotal_HRS(String total_HRS) {
        Total_HRS = total_HRS;
    }

    public String getTotal_KM() {
        return Total_KM;
    }

    public void setTotal_KM(String total_KM) {
        Total_KM = total_KM;
    }

    public String getInterStateTax() {
        return InterStateTax;
    }

    public void setInterStateTax(String interStateTax) {
        InterStateTax = interStateTax;
    }

    public String getToll() {
        return Toll;
    }

    public void setToll(String toll) {
        Toll = toll;
    }

    public int isCallButton() {
        if (callButton != null && callButton.equalsIgnoreCase("Yes")) {
            return View.VISIBLE;
        } else {
            return View.GONE;
        }

    }

    public String getCallButton() {
        return callButton;
    }

    public Duty setCallButton(String callButton) {
        this.callButton = callButton;
        return this;
    }

    public String getCustomer_type() {
        return Customer_type;
    }

    public void setCustomer_type(String customer_type) {
        Customer_type = customer_type;
    }

    public boolean isGarageCustomer() {
        return Customer_type != null && Customer_type.equals("Garage To Garage");
    }

    public String getGTrack() {
        return gTrack;
    }

    public String getBooking_Status() {
        return booking_Status;
    }

    public void setBooking_Status(String booking_Status) {
        this.booking_Status = booking_Status;
    }

    public String getBooker_name() {
        return booker_name;
    }

    public void setBooker_name(String booker_name) {
        this.booker_name = booker_name;
    }

    public void setLocation_distance(String location_distance) {
        this.location_distance = location_distance;
    }

    public void setFinal_distance(String final_distance) {
        this.final_distance = final_distance;
    }

    public String getGuest_mobile() {
        if (Guest_mobile == null) {
            return "";
        }
        return Guest_mobile;
    }

    public void setGuest_mobile(String guest_mobile) {
        Guest_mobile = guest_mobile;
    }

    public String getFinal_lat() {

        return final_lat;
    }

    public void setFinal_lat(String final_lat) {
        this.final_lat = final_lat;
    }

    public String getFinal_lng() {
        return final_lng;
    }

    public void setFinal_lng(String final_lng) {
        this.final_lng = final_lng;
    }

    public String getService_location() {
        if (service_location == null) {
            return "N/A";
        }
        return service_location;
    }

    public void setService_location(String service_location) {
        this.service_location = service_location;
    }

    public String getService_geo_location() {
        if (service_geo_location == null) {
            return "N/A";
        }
        return service_geo_location;
    }

    public void setService_geo_location(String service_geo_location) {
        this.service_geo_location = service_geo_location;
    }

    public String getService_location_lat() {
        return service_location_lat;
    }

    public void setService_location_lat(String service_location_lat) {
        this.service_location_lat = service_location_lat;
    }

    public String getService_location_long() {
        return service_location_long;
    }

    public void setService_location_long(String service_location_long) {
        this.service_location_long = service_location_long;
    }

    public String getBooking_number() {
        return Booking_number;
    }

    public void setBooking_number(String booking_number) {
        Booking_number = booking_number;
    }

    public String getGuest_name() {
        return Guest_name;
    }

    public void setGuest_name(String guest_name) {
        Guest_name = guest_name;
    }

    public String getPackage() {
        return Package;
    }

    public void setPackage(String aPackage) {
        Package = aPackage;
    }

    public String getRate() {
        return Rate;
    }

    public void setRate(String rate) {
        Rate = rate;
    }

    public String getCompany_name() {
        return Company_name;
    }

    public void setCompany_name(String company_name) {
        Company_name = company_name;
    }

    public String getSpecial_instruction() {
        if (Special_instruction == null) {
            return "N/A";
        }
        return Special_instruction;
    }

    public void setSpecial_instruction(String special_instruction) {
        Special_instruction = special_instruction;
    }

    public String getRoute() {
        return Route;
    }

    public void setRoute(String route) {
        Route = route;
    }

    public String getPickup_date() {
        return Pickup_date;
    }

    public void setPickup_date(String pickup_date) {
        Pickup_date = pickup_date;
    }

    public String getPickup_time() {
        return Pickup_time;
    }

    public void setPickup_time(String pickup_time) {
        Pickup_time = pickup_time;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getPickup_place() {
        return Pickup_place;
    }

    public void setPickup_place(String pickup_place) {
        Pickup_place = pickup_place;
    }

    public boolean noSignature() {
        return signature!=null && signature.equals("No");
    }

    public String signature() {
        return signature;
    }

    public String getDsNo() {
        return ds_no;
    }

    public boolean isLatLongRequired() {
        return isLatLonRequired == null || isLatLonRequired.equals("Yes");
    }


    public String getIsRunningDetailsRequired() {
        return isRunningDetailsRequired;
    }
    public boolean isRunningDetailsRequired() {
        return isRunningDetailsRequired==null || isRunningDetailsRequired.equals("Yes");
    }

    public void setIsRunningDetailsRequired(String isRunningDetailsRequired) {
        this.isRunningDetailsRequired = isRunningDetailsRequired;
    }
}
