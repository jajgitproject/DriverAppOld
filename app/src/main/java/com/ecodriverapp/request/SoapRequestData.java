package com.ecodriverapp.request;

import com.ecodriverapp.databaseHandler.DatabaseHandler;
import com.ecodriverapp.network.RootList;

import org.simpleframework.xml.Element;
import org.simpleframework.xml.ElementList;
import org.simpleframework.xml.Root;

import java.util.List;

/**
 * Created by mobulous1 on 1/2/17.
 */
@RootList(value = {@Root(name = "Login_validate", strict = false), @Root(name = "Booking_info", strict = false),@Root(name = "Skip_OTP", strict = false), @Root(name = "Image_upload", strict = false), @Root(name = "Update_Driver_Status", strict = false), @Root(name = "Special_Instruction", strict = false), @Root(name = "Forgot_Password", strict = false), @Root(name = "Log_out", strict = false), @Root(name = "UpdateLocationOutStatus", strict = false), @Root(name = "Amenities_Status", strict = false), @Root(name = "UpdateTripStatus", strict = false), @Root(name = "StartTripReading", strict = false), @Root(name = "Signature_upload", strict = false), @Root(name = "Extras_Upload", strict = false), @Root(name = "End_the_Trip", strict = false), @Root(name = "Get_Customer_Bill", strict = false), @Root(name = "Skip_Photo", strict = false), @Root(name = "Driver_Camera_Prob", strict = false), @Root(name = "No_Amenities_Booking", strict = false), @Root(name = "No_Pic_Booking_info", strict = false), @Root(name = "Location_Out_Status", strict = false), @Root(name = "CallMe_Status", strict = false), @Root(name = "CallMe_Status", strict = false), @Root(name = "TNC_Status", strict = false), @Root(name = "Update_Time", strict = false), @Root(name = "TNC", strict = false), @Root(name = "TotalKMS_Time", strict = false), @Root(name = "Upload_latlon", strict = false), @Root(name = "DriverHome", strict = false), @Root(name = "Booking_status", strict = false), @Root(name = "Save_Driver_PhoneStatus", strict = false), @Root(name = "App_Version", strict = false), @Root(name = "SendData", strict = false), @Root(name = "Map_upload", strict = false), @Root(name = "Driver_Car_Validate", strict = false), @Root(name = "geoCage", strict = false), @Root(name = "Upload_Missinglatlon", strict = false), @Root(name = "AppRunningDetails", strict = false), @Root(name = "End_Trip", strict = false), @Root(name = "SaveLatLonArray", strict = false)})
public class SoapRequestData {

    @Element(name = "User_mobile", required = false)
    private String User_mobile;

    public void setSpeed(String speed) {
        this.speed = speed;
    }

    public void setBearing(String bearing) {
        this.bearing = bearing;
    }

    @Element(name = "speed", required = false)
    private String speed;

    @Element(name = "bearing", required = false)
    private String bearing;

    public String getGarageInTime() {
        return GarageInTime;
    }

    public void setGarageInTime(String garageInTime) {
        GarageInTime = garageInTime;
    }

    @Element(name = "GarageInTime", required = false)
    private String GarageInTime;

    public SoapRequestData setAccuracy(String accuracy) {
        this.accuracy = accuracy;
        return this;
    }

    @Element(name = "accuracy", required = false)
    private String accuracy;

    public void setHomeLocation(String homeLocation) {
        this.homeLocation = homeLocation;
    }

    @Element(name = "home", required = false)
    private String homeLocation;

    public String getAppVersion() {
        return appVersion;
    }

    public void setAppVersion(String appVersion) {
        this.appVersion = appVersion;
    }

    @Element(name = "app_version", required = false)
    private String appVersion;

    public String getDevice_imei() {
        return device_imei;
    }

    public void setDevice_imei(String device_imei) {
        this.device_imei = device_imei;
    }

    public String getDevice_model() {
        return device_model;
    }

    public void setDevice_model(String device_model) {
        this.device_model = device_model;
    }

    @Element(name = "device_imei", required = false)
    private String device_imei;
    @Element(name = "device_model", required = false)
    private String device_model;

    public void setActual_time(String actual_time) {
        this.actual_time = actual_time;
    }

    @Element(name = "ActualTime", required = false)
    String actual_time;

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    @Element(name = "address", required = false)
    private String address;

    public String getGaragestartKM() {
        return garagestartKM;
    }

    public void setGaragestartKM(String garagestartKM) {
        this.garagestartKM = garagestartKM;
    }

    @Element(name = "garage_start_KM", required = false)
    private String garagestartKM;

    public String getGpsPickUPToEndKM() {
        return gpsPickUPToEndKM;
    }

    public void setGpsPickUPToEndKM(String gpsPickUPToEndKM) {
        this.gpsPickUPToEndKM = gpsPickUPToEndKM;
    }

    @Element(name = "GpsPickUPToEndKM", required = false)
    private String gpsPickUPToEndKM;

    public String getSatrtGpsKM() {
        return satrtGpsKM;
    }

    public void setSatrtGpsKM(String satrtGpsKM) {
        this.satrtGpsKM = satrtGpsKM;
    }

    @Element(name = "satrt_Gps_KM", required = false)
    private String satrtGpsKM;

    public String getGpsKM() {
        return gpsKM;
    }

    public void setGpsKM(String gpsKM) {
        this.gpsKM = gpsKM;
    }

    @Element(name = "Gps_KM", required = false)
    private String gpsKM;
    @Element(name = "Password", required = false)
    private String Password;
    @Element(name = "Device_Type", required = false)
    private String Device_Type;
    @Element(name = "Device_Id", required = false)
    private String Device_Id;
    @Element(name = "Device_Token", required = false)
    private String Device_Token;
    @Element(name = "Token", required = false)
    private String Token;

    public void setPhotoType(String photoType) {
        this.photoType = photoType;
    }

    @Element(name = "photoType", required = false)
    private String photoType;

    public String getUser_token() {
        return user_token;
    }

    public void setUser_token(String user_token) {
        this.user_token = user_token;
    }

    @Element(name = "token", required = false)
    private String user_token;
    @Element(name = "BookingNumber", required = false)
    private String BookingNumber;
    @Element(name = "image", required = false)
    private String image;
    @Element(name = "Photo_type", required = false)
    private String Photo_type;
    @Element(name = "Reg_Phone", required = false)
    private String Reg_Phone;
    @Element(name = "Status", required = false)
    private String Status;
    @Element(name = "status", required = false)
    private String call_status;
    @Element(name = "BookingNo", required = false)
    private String BookingNo;
    @Element(name = "Booking_no", required = false)
    private String Bookink_no;
    @Element(name = "Camera_status", required = false)
    private String Camera_status;
    @Element(name = "water", required = false)
    private String water;
    @Element(name = "newspaper", required = false)
    private String newspaper;
    @Element(name = "tissue", required = false)
    private String tissue;
    @Element(name = "meterreading",data=true, required = false)
    private String meterreading;
    @Element(name = "tripstatus", required = false)
    private String tripstatus;
    @Element(name = "noshowreason", required = false)
    private String noshowreason;
    @Element(name = "rating", required = false)
    private String rating;
    @Element(name = "FromGarageKM", required = false)
    private String FromGarageKM;
    @Element(name = "fromgaragekm", required = false)
    private String fromgaragekm;
    @Element(name = "Type", required = false)
    private String Type;
    @Element(name = "Amount", required = false)
    private String Amount;
    @Element(name = "lat", required = false)
    private String lat;
    @Element(name = "lon", required = false)
    private String lon;
    @Element(name = "start_trip_lon", required = false)
    private String start_trip_lon;
    @Element(name = "start_trip_lat", required = false)
    private String start_trip_lat;
    @Element(name = "location_out_lat", required = false)
    private String location_out_lat;
    @Element(name = "location_out_lon", required = false)
    private String location_out_lon;
    @Element(name = "booking_no", required = false)
    private String booking_no;
    @Element(name = "time", required = false)
    private String time;
    @Element(name = "date", required = false)
    private String date;
    public void setData(String data) {
        this.data = data;
    }

    @Element(name = "data", required = false)
    private String data;

    public void setRunning_details(String running_details) {
        this.running_details = running_details;
    }

    @Element(name = "running_details", required = false)
    private String running_details;

    public void setLoctoreachedKM(String loctoreachedKM) {
        this.loctoreachedKM = loctoreachedKM;
    }

    @Element(name = "loctoreachedKM", required = false)
    private String loctoreachedKM;

    public String getPickUpTime() {
        return PickUpTime;
    }

    public void setPickUpTime(String pickUpTime) {
        PickUpTime = pickUpTime;
    }

    @Element(name = "PickUpTime", required = false)
    private String PickUpTime;

    public SoapRequestData setStatus_mode(String status_mode) {
        this.status_mode = status_mode;
        return this;
    }

    @Element(name = "statusmode", required = false)
    private String status_mode;

    public String getPickuptime() {
        return pickuptime;
    }

    public void setPickuptime(String pickuptime) {
        this.pickuptime = pickuptime;
    }

    @Element(name = "pickuptime", required = false)
    private String pickuptime;

    public String getPickupdate() {
        return pickupdate;
    }

    public void setPickupdate(String pickupdate) {
        this.pickupdate = pickupdate;
    }

    @Element(name = "pickupdate", required = false)
    private String pickupdate;

    public void setBattery_status(String battery_status) {
        this.battery_status = battery_status;
    }

    @Element(name = "batteryStatus", required = false)
    private String battery_status;

    public void setTime_stamp(String time_stamp) {
        this.time_stamp = time_stamp;
    }

    @Element(name = "timeStamp", required = false)
    private String time_stamp;

    @Element(name = "map", required = false)
    private String map;

    @Element(name = "Count", required = false)
    private String count;

    public void setMissing_data(List<MissingLocation> missing_data) {
        this.missing_data = missing_data;
    }

    @ElementList(name = "missingData", data = true,required = false)
    private List<MissingLocation> missing_data;

    @ElementList(name = "latLon", data = true,required = false)
    private List<String> latLon;

    public String getBookingNumber() {
        return BookingNumber;
    }

    public void setBookingNumber(String bookingNumber) {
        BookingNumber = bookingNumber;
    }

    public String getImage() {
        return image;
    }

    public void setImage(String image) {
        this.image = image;
    }

    public String getPhoto_type() {
        return Photo_type;
    }

    public void setPhoto_type(String photo_type) {
        Photo_type = photo_type;
    }

    public String getCall_status() {
        return call_status;
    }

    public void setCall_status(String call_status) {
        this.call_status = call_status;
    }

    public String getTime() {
        return time;
    }

    public void setTime(String time) {
        this.time = time;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public String getBookink_no() {
        return Bookink_no;
    }

    public void setBookink_no(String bookink_no) {
        Bookink_no = bookink_no;
    }

    public String getCamera_status() {
        return Camera_status;
    }

    public void setCamera_status(String camera_status) {
        Camera_status = camera_status;
    }

    public String getStart_trip_lon() {
        return start_trip_lon;
    }

    public void setStart_trip_lon(String start_trip_lon) {
        this.start_trip_lon = start_trip_lon;
    }

    public String getStart_trip_lat() {
        return start_trip_lat;
    }

    public void setStart_trip_lat(String start_trip_lat) {
        this.start_trip_lat = start_trip_lat;
    }

    public String getLocation_out_lat() {
        return location_out_lat;
    }

    public void setLocation_out_lat(String location_out_lat) {
        this.location_out_lat = location_out_lat;
    }

    public String getLocation_out_lon() {
        return location_out_lon;
    }

    public void setLocation_out_lon(String location_out_lon) {
        this.location_out_lon = location_out_lon;
    }

    public String getBooking_no() {
        return booking_no;
    }

    public void setBooking_no(String booking_no) {
        this.booking_no = booking_no;
    }

    public String getLat() {
        return lat;
    }

    public void setLat(String lat) {
        this.lat = lat;
    }

    public String getLon() {
        return lon;
    }

    public void setLon(String lon) {
        this.lon = lon;
    }

    public void setFromGarageKM(String fromGarageKM) {
        FromGarageKM = fromGarageKM;
    }

    public void setFromgaragekm(String fromgaragekm) {
        this.fromgaragekm = fromgaragekm;
    }

    public void setType(String type) {
        Type = type;
    }

    public void setAmount(String amount) {
        Amount = amount;
    }

    public void setRating(String rating) {
        this.rating = rating;
    }

    public void setMeterreading(String meterreading) {
        this.meterreading = meterreading;
    }

    public void setTripstatus(String tripstatus) {
        this.tripstatus = tripstatus;
    }

    public void setNoshowreason(String noshowreason) {
        this.noshowreason = noshowreason;
    }

    public void setTissue(String tissue) {
        this.tissue = tissue;
    }

    public void setNewspaper(String newspaper) {
        this.newspaper = newspaper;
    }

    public void setWater(String water) {
        this.water = water;
    }

    public void setBookingNo(String bookingNo) {
        BookingNo = bookingNo;
    }

    public void setReg_Phone(String reg_Phone) {
        Reg_Phone = reg_Phone;
    }

    public String getStatus() {
        return Status;
    }

    public void setStatus(String status) {
        Status = status;
    }

    public String getToken() {
        return Token;
    }

    public void setToken(String token) {
        Token = token;
    }


    public void setUser_mobile(String user_mobile) {
        User_mobile = user_mobile;
    }


    public void setPassword(String password) {
        Password = password;
    }


    public void setDevice_Type(String device_Type) {
        Device_Type = device_Type;
    }


    public void setDevice_Id(String device_Id) {
        Device_Id = device_Id;
    }


    public void setDevice_Token(String device_Token) {
        Device_Token = device_Token;
    }

    public void setMap(String map) {
        this.map=map;
    }

    public SoapRequestData setCount(String count) {
        this.count = count;
        return this;
    }

//    @Element(name = "inputParameters",required = false)
//    private SoapInputParameters usStatesRequestData;
//
//    public SoapInputParameters getLoginRequestData() {
//        return usStatesRequestData;
//    }
//
//    public void setData(SoapInputParameters usStatesRequestData) {
//        this.usStatesRequestData = usStatesRequestData;
//    }
}
