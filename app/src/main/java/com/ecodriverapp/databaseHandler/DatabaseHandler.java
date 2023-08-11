package com.ecodriverapp.databaseHandler;

/**
 * Created by saurabhsriomi on 13/10/15.
 */

import static com.ecodriverapp.utils.LocationUtils.STOP;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.location.Location;
import android.location.LocationManager;
import android.util.Log;

import com.ecodriverapp.gpsTracker.LocationService;
import com.ecodriverapp.models.NotificationBean;
import com.ecodriverapp.request.EndTrip;
import com.ecodriverapp.request.LatLon;
import com.ecodriverapp.request.MissingLocation;
import com.ecodriverapp.request.SoapRequestData;
import com.ecodriverapp.response.Duty;
import com.ecodriverapp.sharedprefrences.SPreferenceKey;
import com.ecodriverapp.sharedprefrences.SharedPreferenceWriter;
import com.ecodriverapp.utils.LocationUtils;
import com.google.android.gms.maps.model.LatLng;

import org.simpleframework.xml.Element;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Locale;


public class DatabaseHandler extends SQLiteOpenHelper implements Locals_Listener {

    /**
     * TABLE_NAME FOR LOCALS DATABASE
     */
    public static final String TABLE_DUTIES = "table_duties";
    public static final String TABLE_ALLOTED_DUTIES = "table_allotted_duties";
    public static final String TABLE_UPLOAD_PHOTO = "table_upload_photo";
    public static final String TABLE_SAVE_BUNDLE = "table_save_bundle";
    public static final String TABLE_SAVE_INSTANCE = "table_save_instance";
    public static final String TABLE_PATH_RECORDER = "table_path_recorder";
    public static final String TABLE_STOP_RECORDER = "table_stop_recorder";
    public static final String TABLE_TEMP_PATH_RECORDER = "table_tmp_path_recorder";
    public static final String TABLE_REACH_RECORDER = "table_reach_recorder";
    public static final String TABLE_DISTANCE = "table_distance";
    public static final String TABLE_FAILED = "table_failed";
    public static final String TABLE_GTRACK = "table_gtrack";
    public static final String TABLE_END_TRIP = "table_end_trip";
    public static final String TABLE_LAT_LON = "table_lat_lon";

//    public static final String TABLE_COURSE_HEADER = "table_course_header";
//    public static final String TABLE_SUBCOURSE_HEADERLINK = "table_subcourse_link";
    /**
     * DATABASE VERSION
     */
    private static final int DATABASE_VERSION = 15;
    /**
     * DATABASE NAME
     */

    private static final String DATABASE_NAME = "ECODRIVER";


    //    Id Common Key For Multi Table
    private static final String KEY_ID = "id";
    private static final String KEY_SRN = "sr_no";
    private static final String KEY_BOOKING_NO = "Booking_number";
    private static final String KEY_GUEST_NAME = "Guest_name";
    private static final String KEY_PACKAGE = "Package";
    private static final String KEY_RATE = "Rate";
    private static final String KEY_COMPANY_NAME = "Company_name";
    private static final String KEY_SPECIAL_INSTRUCTION = "Special_instruction";
    private static final String KEY_ROUTE = "Route";
    private static final String KEY_PICKUP_DATE = "Pickup_date";
    private static final String KEY_PICKUP_TIME = "Pickup_time";
    private static final String KEY_CITY = "city";
    private static final String KEY_PICKUP_PLACE = "Pickup_place";
    private static final String KEY_SERVICE_LOCATION = "service_location";
    private static final String KEY_SERVICE_GEO_LOCATION = "service_geo_location";
    private static final String KEY_SERVICE_LOCATION_LAT = "service_location_lat";
    private static final String KEY_SERVICE_LOCATION_LONG = "service_location_long";
    private static final String KEY_LOCATION_DISTANCE = "location_out_distance";
    private static final String KEY_FINAL_DISTANCE = "final_distance";
    private static final String KEY_TYPE = "type";
    private static final String KEY_ITEM_ID = "ItemId";
    private static final String KEY_TYPE_OF_SERVICE = "service";
    private static final String KEY_MESSAGE = "Message";
    private static final String KEY_CORPORATE_NAME = "corporateName";
    private static final String KEY_DISPATCH_REMARK = "dispatchRemark";
    private static final String KEY_TIME = "sent_time";
    private static final String KEY_FINAL_LAT = "final_lat";
    private static final String KEY_FINAL_LNG = "final_lng";
    private static final String KEY_BOOKING_STATUS = "booking_status";
    private static final String KEY_BOOKER_NAME = "booker_name";
    private static final String KEY_GUEST_MOBILE = "mobile_no";
    private static final String KEY_PHOTO = "photo";
    private static final String KEY_GARAGE_LAT = "garage_lat";
    private static final String KEY_GARAGE_LON = "garage_lon";
    private static final String KEY_METER = "meter_reading";
    private static final String KEY_BUNDLE = "save_bundle";
    private static final String KEY_FRAGMENT_ID = "fragment_id";
    private static final String KEY_CUSTOMER_TYPE = "customer_type";
    private static final String KEY_DISTANCE = "distance";
    private static final String KEY_BASE = "app_based";
    private static final String KEY_S_OTP = "start_otp";
    private static final String KEY_E_OTP = "end_otp";
    private static final String KEY_CALL = "call_button";
    private static final String KEY_LAT = "latitude";
    private static final String KEY_LNG = "longitude";
    private static final String KEY_SPEED = "speed";
    private static final String KEY_BEARING = "bearing";
    private static final String KEY_ACCURACY = "accuracy";
    private static final String KEY_G_TRACK = "g_track";
    private static final String KEY_TOKEN = "token";
    private static final String KEY_FROM_KM = "form_km";
    private static final String KEY_TO_KM = "to_km";
    private static final String KEY_ADDRESS = "address";
    private static final String KEY_IN_TIME = "in_time";
    private static final String KEY_IMAGE = "sign";
    private static final String KEY_MAP = "map_url";
    private static final String KEY_ACTION_TIME = "action_time";
    private static final String KEY_LOG = "log";
    private static final String KEY_RUNNING_DETAILS = "running_details";
    private static final String KEY_SIGNATURE = "signature";
    private static final String KEY_IS_LAT_LONG = "is_lat_long";
    private static final String KEY_IS_RUNNING_DETAILS_REQUIRED = "is_running_details_required";
    private static final String KEY_PROVIDER = "provider";


//    Create Table Operation For Block User

    private String CREATE_TABLE_DUTIES = "CREATE TABLE " + TABLE_DUTIES + " ("
            + KEY_SRN + " INTEGER PRIMARY KEY AUTOINCREMENT,"
            + KEY_BOOKING_NO + " TEXT UNIQUE,"
            + KEY_GUEST_NAME + " TEXT ,"
            + KEY_PACKAGE + " TEXT,"
            + KEY_RATE + " TEXT,"
            + KEY_COMPANY_NAME + " TEXT,"
            + KEY_SPECIAL_INSTRUCTION + " TEXT,"
            + KEY_ROUTE + " TEXT,"
            + KEY_PICKUP_DATE + " TEXT,"
            + KEY_PICKUP_TIME + " TEXT,"
            + KEY_CITY + " TEXT,"
            + KEY_PICKUP_PLACE + " TEXT,"
            + KEY_SERVICE_LOCATION + " TEXT,"
            + KEY_SERVICE_GEO_LOCATION + " TEXT,"
            + KEY_SERVICE_LOCATION_LAT + " TEXT,"
            + KEY_SERVICE_LOCATION_LONG + " TEXT,"
            + KEY_LOCATION_DISTANCE + " TEXT,"
            + KEY_FINAL_DISTANCE + " TEXT,"
            + KEY_FINAL_LAT + " TEXT,"
            + KEY_FINAL_LNG + " TEXT,"
            + KEY_BOOKING_STATUS + " TEXT,"
            + KEY_BOOKER_NAME + " TEXT,"
            + KEY_GUEST_MOBILE + " TEXT,"
            + KEY_GARAGE_LAT + " TEXT,"
            + KEY_GARAGE_LON + " TEXT,"
            + KEY_METER + " TEXT,"
            + KEY_CUSTOMER_TYPE + " TEXT,"
            + KEY_DISTANCE + " TEXT,"
            + KEY_BASE + " TEXT,"
            + KEY_S_OTP + " TEXT,"
            + KEY_E_OTP + " TEXT,"
            + KEY_CALL + " TEXT,"
            + KEY_SIGNATURE + " TEXT,"
            + KEY_IS_RUNNING_DETAILS_REQUIRED + " TEXT,"
            + KEY_IS_LAT_LONG + " TEXT)";


    private String CREATE_TABLE_ASSIGN_DUTIES = "CREATE TABLE " + TABLE_ALLOTED_DUTIES + " ("
            + KEY_SRN + " INTEGER PRIMARY KEY AUTOINCREMENT,"
            + KEY_ID + " TEXT UNIQUE,"
            + KEY_BOOKING_NO + " TEXT UNIQUE,"
            + KEY_CORPORATE_NAME + " TEXT ,"
            + KEY_MESSAGE + " TEXT,"
            + KEY_TIME + " TEXT,"
            + KEY_PICKUP_TIME + " TEXT,"
            + KEY_DISPATCH_REMARK + " TEXT,"
            + KEY_TYPE_OF_SERVICE + " TEXT,"
            + KEY_PICKUP_PLACE + " TEXT,"
            + KEY_TYPE + " TEXT,"
            + KEY_ITEM_ID + " TEXT)";

    private String CREATE_TABLE_END_TRIP = "CREATE TABLE " + TABLE_END_TRIP + " ("
            + KEY_SRN + " INTEGER PRIMARY KEY AUTOINCREMENT,"
            + KEY_TOKEN + " TEXT UNIQUE,"
            + KEY_BOOKING_NO + " TEXT UNIQUE,"
            + KEY_METER + " TEXT ,"
            + KEY_FROM_KM + " TEXT,"
            + KEY_LAT + " TEXT,"
            + KEY_LNG + " TEXT,"
            + KEY_TO_KM + " TEXT,"
            + KEY_ADDRESS + " TEXT,"
            + KEY_IN_TIME + " TEXT,"
            + KEY_IMAGE + " TEXT,"
            + KEY_MAP + " TEXT,"
            + KEY_SERVICE_LOCATION_LAT + " TEXT,"
            + KEY_SERVICE_LOCATION_LONG + " TEXT,"
            + KEY_ACTION_TIME + " TEXT,"
            + KEY_LOG + " TEXT,"
            + KEY_RUNNING_DETAILS + " TEXT)";

    private String CREATE_TABLE_UPLOAD_PHOTO = "CREATE TABLE " + TABLE_UPLOAD_PHOTO + " ("
            + KEY_SRN + " INTEGER PRIMARY KEY AUTOINCREMENT,"
            + KEY_ID + " TEXT UNIQUE,"
            + KEY_BOOKING_NO + " TEXT ,"
            + KEY_TYPE + " TEXT ,"
            + KEY_PHOTO + " TEXT)";

    private String CREATE_TABLE_DISTANCE = "CREATE TABLE " + TABLE_DISTANCE + " ("
            + KEY_SRN + " INTEGER PRIMARY KEY AUTOINCREMENT,"
            + KEY_LAT + " TEXT ,"
            + KEY_LNG + " TEXT ,"
            + KEY_DISTANCE + " TEXT ,"
            + KEY_TIME + " TEXT ,"
            + KEY_BOOKING_NO + " TEXT)";

    private String CREATE_TABLE_FAILED = "CREATE TABLE " + TABLE_FAILED + " ("
            + KEY_SRN + " INTEGER PRIMARY KEY AUTOINCREMENT,"
            + KEY_LAT + " TEXT ,"
            + KEY_LNG + " TEXT ,"
            + KEY_TIME + " TEXT ,"
            + KEY_SPEED + " TEXT ,"
            + KEY_BEARING + " TEXT ,"
            + KEY_ACCURACY + " TEXT ,"
            + KEY_BOOKING_NO + " TEXT)";

    private String CREATE_TABLE_LAT_LON = "CREATE TABLE " + TABLE_LAT_LON + " ("
            + KEY_SRN + " INTEGER PRIMARY KEY AUTOINCREMENT,"
            + KEY_BOOKING_NO + " TEXT ,"
            + KEY_LAT + " TEXT ,"
            + KEY_LNG + " TEXT)";

    private String CREATE_SAVE_INSTANCE = "CREATE TABLE " + TABLE_SAVE_INSTANCE + " ("
            + KEY_SRN + " INTEGER PRIMARY KEY AUTOINCREMENT,"
            + KEY_BOOKING_NO + " TEXT ,"
            + KEY_FRAGMENT_ID + " TEXT)";

    private String CREATE_TABLE_GTRACK = "CREATE TABLE " + TABLE_GTRACK + " ("
            + KEY_SRN + " INTEGER PRIMARY KEY AUTOINCREMENT,"
            + KEY_BOOKING_NO + " TEXT ,"
            + KEY_G_TRACK + " TEXT)";

    private String CREATE_TABLE_BUNDLE = "CREATE TABLE " + TABLE_SAVE_BUNDLE + " ("
            + KEY_SRN + " INTEGER PRIMARY KEY AUTOINCREMENT,"
            + KEY_ID + " TEXT ,"
            + KEY_BUNDLE + " BLOB)";

    private String CREATE_TABLE_PATH_RECORDER = "CREATE TABLE " + TABLE_PATH_RECORDER + " ("
            + KEY_SRN + " INTEGER PRIMARY KEY AUTOINCREMENT,"
            + KEY_BOOKING_NO + " TEXT ,"
            + KEY_SERVICE_LOCATION_LAT + " TEXT ,"
            + KEY_SERVICE_LOCATION_LONG + " TEXT ,"
            + KEY_TIME + " TEXT)";

    private String CREATE_TABLE_STOP_RECORDER = "CREATE TABLE " + TABLE_STOP_RECORDER + " ("
            + KEY_SRN + " INTEGER PRIMARY KEY AUTOINCREMENT,"
            + KEY_BOOKING_NO + " TEXT ,"
            + KEY_SERVICE_LOCATION_LAT + " TEXT ,"
            + KEY_SERVICE_LOCATION_LONG + " TEXT ,"
            + KEY_PROVIDER + " TEXT ,"
            + KEY_TIME + " TEXT)";

    private String CREATE_TABLE_TEMP_PATH_RECORDER = "CREATE TABLE " + TABLE_TEMP_PATH_RECORDER + " ("
            + KEY_SRN + " INTEGER PRIMARY KEY,"
            + KEY_BOOKING_NO + " TEXT ,"
            + KEY_SERVICE_LOCATION_LAT + " TEXT ,"
            + KEY_SERVICE_LOCATION_LONG + " TEXT ,"
            + KEY_TIME + " TEXT)";
    private String CREATE_TABLE_REACH_RECORDER = "CREATE TABLE " + TABLE_REACH_RECORDER + " ("
            + KEY_SRN + " INTEGER PRIMARY KEY AUTOINCREMENT,"
            + KEY_BOOKING_NO + " TEXT ,"
            + KEY_SERVICE_LOCATION_LAT + " TEXT ,"
            + KEY_SERVICE_LOCATION_LONG + " TEXT ,"
            + KEY_TIME + " TEXT)";


    private String DROP_TABLE_DUTIES = "DROP TABLE IF EXISTS " + TABLE_DUTIES;
    private String DROP_TABLE_ASSIGN_DUTIES = "DROP TABLE IF EXISTS " + TABLE_ALLOTED_DUTIES;
    private String DROP_TABLE_UPLOAD_PHOTO = "DROP TABLE IF EXISTS " + TABLE_UPLOAD_PHOTO;
    private String DROP_TABLE_SAVE_BUNDLE = "DROP TABLE IF EXISTS " + TABLE_SAVE_BUNDLE;
    private String DROP_TABLE_SAVE_INSTANCE = "DROP TABLE IF EXISTS " + TABLE_SAVE_INSTANCE;
    private String DROP_TABLE_PATH_RECORDER = "DROP TABLE IF EXISTS " + TABLE_PATH_RECORDER;
    private String DROP_TABLE_TEMP_PATH_RECORDER = "DROP TABLE IF EXISTS " + TABLE_TEMP_PATH_RECORDER;
    private String DROP_TABLE_REACH_RECORDER = "DROP TABLE IF EXISTS " + TABLE_REACH_RECORDER;
    private String DROP_TABLE_DISTANCE = "DROP TABLE IF EXISTS " + TABLE_DISTANCE;
    private String DROP_TABLE_GTRACK = "DROP TABLE IF EXISTS " + TABLE_GTRACK;
    private String DROP_TABLE_END_TRIP = "DROP TABLE IF EXISTS " + TABLE_END_TRIP;
//
//    String CREATE_TABLE_UTILITIES = "CREATE TABLE " + TABLE_UTILITIES + " (" + KEY_SRN + " INTEGER PRIMARY KEY AUTOINCREMENT," + KEY_CATEGORY + " TEXT ," + KEY_CAT_ID + " TEXT ," + KEY_NAME + " TEXT," + KEY_IMAGE_URL + " BLOB)";
//    String DROP_TABLE_UTILITIES = "DROP TABLE IF EXISTS " + TABLE_UTILITIES;

//    String CREATE_TABLE_EDUCATION_PACK = "CREATE TABLE " + TABLE_EDUCATION_PACK + " (" + KEY_PACK + " TEXT)";
//    String DROP_TABLE_EDUCATION_PACK = "DROP TABLE IF EXISTS " + TABLE_EDUCATION_PACK;
//
//    String CREATE_TABLE_LANGUAGE_LINK = "CREATE TABLE " + TABLE_LANGUAGE_LINK + " (" + KEY_SRN + " INTEGER PRIMARY KEY AUTOINCREMENT," + KEY_LINK + " TEXT ," + KEY_IMAGE_URL + " BLOB)";
//    String DROP_TABLE_LANGUAGE_LINK = "DROP TABLE IF EXISTS " + TABLE_LANGUAGE_LINK;
//
//    String CREATE_TABLE_COURSE_HEADER = "CREATE TABLE " + TABLE_COURSE_HEADER + " (" + KEY_SRN + " INTEGER PRIMARY KEY AUTOINCREMENT," + KEY_DYNAMIC + " TEXT ," + KEY_ID + " TEXT ," + KEY_NAME + " TEXT)";
//    String DROP_TABLE_COURSE_HEADER = "DROP TABLE IF EXISTS " + TABLE_COURSE_HEADER;
//
//    String CREATE_TABLE_SUBCOURSE_HEADERLINK = "CREATE TABLE " + TABLE_SUBCOURSE_HEADERLINK + " (" + KEY_SRN + " INTEGER PRIMARY KEY AUTOINCREMENT," + KEY_ID + " TEXT ," + KEY_DYNAMIC + " TEXT ," + KEY_NAME + " TEXT ," + KEY_LINK + " TEXT)";
//    String DROP_TABLE_SUBCOURSE_HEADERLINK = "DROP TABLE IF EXISTS " + TABLE_SUBCOURSE_HEADERLINK;

//   All Database functionality starts *********************************************************************//`

    public DatabaseHandler(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }


    //Method for deleting all data at the time of login..
    public void clearAllTable() {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_DUTIES, null, null);
        db.delete(TABLE_ALLOTED_DUTIES, null, null);
        db.delete(TABLE_UPLOAD_PHOTO, null, null);
        db.delete(TABLE_SAVE_BUNDLE, null, null);
        db.delete(TABLE_SAVE_INSTANCE, null, null);
        db.delete(TABLE_PATH_RECORDER, null, null);
        db.delete(TABLE_TEMP_PATH_RECORDER, null, null);
        db.delete(TABLE_REACH_RECORDER, null, null);
//        db.delete(TABLE_COURSE_HEADER, null, null);
//        db.delete(TABLE_SUBCOURSE_HEADERLINK, null, null);
        db.close();
    }

    //Methods for deleting data independently....
    public void clearAssignDuties() {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_ALLOTED_DUTIES, null, null);
        db.close();

    }

    public void clearUploadPhoto() {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_ALLOTED_DUTIES, null, null);
        db.close();
    }

//    public boolean clearLangLink() {
//        SQLiteDatabase db = this.getWritableDatabase();
//        int i = db.delete(TABLE_LANGUAGE_LINK, null, null);
//        db.close();
//        return i > 0 ? true : false;
//
//    }
//
//    public boolean clearCourseTopic() {
//        SQLiteDatabase db = this.getWritableDatabase();
//        int i = db.delete(TABLE_COURSE_HEADER, null, null);
//        int j = db.delete(TABLE_SUBCOURSE_HEADERLINK, null, null);
//        db.close();
//        return i > 0 ? true : false;
//
//    }

    public void deleteRecord(String id) {
        SQLiteDatabase db = this.getWritableDatabase();
        try {
            db.delete(TABLE_ALLOTED_DUTIES, KEY_ID + " = " + id, null);
        } catch (Exception e) {
            e.printStackTrace();
        }
        db.close();
    }

    public boolean deleteUploadPhoto(String type, String booking_no) {
        int i = 0;
        SQLiteDatabase db = this.getWritableDatabase();
        try {
//            db.delete(TABLE_ALLOTED_DUTIES, KEY_BOOKING_NO + " = " + booking_no , null);
            i = db.delete(TABLE_UPLOAD_PHOTO, KEY_BOOKING_NO + " = '" + booking_no + "' AND " + KEY_TYPE + " = '" + type + "'", null);
        } catch (Exception e) {
            e.printStackTrace();
        }
        db.close();
        return (i == 1);
    }


//Database Method implementation Starts

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_TABLE_DUTIES);
        db.execSQL(CREATE_TABLE_ASSIGN_DUTIES);
        db.execSQL(CREATE_TABLE_UPLOAD_PHOTO);
        db.execSQL(CREATE_TABLE_BUNDLE);
        db.execSQL(CREATE_SAVE_INSTANCE);
        db.execSQL(CREATE_TABLE_PATH_RECORDER);
        db.execSQL(CREATE_TABLE_TEMP_PATH_RECORDER);
        db.execSQL(CREATE_TABLE_REACH_RECORDER);
        db.execSQL(CREATE_TABLE_DISTANCE);
        db.execSQL(CREATE_TABLE_FAILED);
        db.execSQL(CREATE_TABLE_GTRACK);
        db.execSQL(CREATE_TABLE_END_TRIP);
        db.execSQL(CREATE_TABLE_LAT_LON);
        db.execSQL(CREATE_TABLE_STOP_RECORDER);
    }


    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL(CREATE_TABLE_STOP_RECORDER);
    }


//    Locals Listener Interface Methods Implementation Starts


    @Override
    public int getCount() {

        return 0;
    }


    /***********************************/


    @Override
    public boolean addDuties(Duty duty) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(KEY_BOOKING_NO, duty.getBooking_number());
        values.put(KEY_GUEST_NAME, duty.getGuest_name());
        values.put(KEY_PACKAGE, duty.getPackage());
        values.put(KEY_RATE, duty.getRate());
        values.put(KEY_COMPANY_NAME, duty.getCompany_name());
        values.put(KEY_SPECIAL_INSTRUCTION, duty.getSpecial_instruction());
        values.put(KEY_ROUTE, duty.getRoute());
        values.put(KEY_PICKUP_DATE, duty.getPickup_date());
        values.put(KEY_PICKUP_TIME, duty.getPickup_time());
        values.put(KEY_CITY, duty.getCity());
        values.put(KEY_PICKUP_PLACE, duty.getPickup_place());
        values.put(KEY_SERVICE_LOCATION, duty.getService_location());
        values.put(KEY_SERVICE_GEO_LOCATION, duty.getService_geo_location());
        values.put(KEY_SERVICE_LOCATION_LAT, duty.getService_location_lat());
        values.put(KEY_SERVICE_LOCATION_LONG, duty.getService_location_long());
        values.put(KEY_FINAL_LAT, duty.getFinal_lat());
        values.put(KEY_FINAL_LNG, duty.getFinal_lng());
        values.put(KEY_BOOKING_STATUS, duty.getBooking_Status());
        values.put(KEY_BOOKER_NAME, duty.getBooker_name());
        values.put(KEY_GUEST_MOBILE, duty.getGuest_mobile());
        values.put(KEY_GARAGE_LAT, duty.getGarageLat());
        values.put(KEY_GARAGE_LON, duty.getGarageLon());
        values.put(KEY_METER, "0");
        values.put(KEY_CUSTOMER_TYPE, duty.getCustomer_type());
        values.put(KEY_DISTANCE, 0);
        values.put(KEY_BASE, duty.getApp_Based());
        values.put(KEY_S_OTP, duty.getStartOtp());
        values.put(KEY_E_OTP, duty.getEndOtp());
        values.put(KEY_CALL, duty.getCallButton());
        values.put(KEY_SIGNATURE, duty.signature());
        values.put(KEY_IS_RUNNING_DETAILS_REQUIRED, duty.getIsRunningDetailsRequired());
        values.put(KEY_IS_LAT_LONG, duty.getLatLonRequired());
        db.insertWithOnConflict(TABLE_DUTIES, null, values, SQLiteDatabase.CONFLICT_REPLACE);
        db.close();
        return true;
    }

    @Override
    public boolean updateLocationOutDistance(String distance, String bookingNumber) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(KEY_LOCATION_DISTANCE, distance);
        int i = db.update(TABLE_DUTIES, values, "Booking_number=" + bookingNumber, null);
        db.close();
        return i > 0;
    }

    public boolean updateCallButton(String visible, String bookingNumber) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(KEY_CALL, visible);
        int i = db.update(TABLE_DUTIES, values, "Booking_number=" + bookingNumber, null);
        db.close();
        return i > 0;
    }

    public boolean updateMeterReading(String reading, String bookingNumber) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(KEY_METER, reading);
        int i = db.update(TABLE_DUTIES, values, "Booking_number=" + bookingNumber, null);
        db.close();
        return i > 0;
    }

    public boolean updateDistanceReading(int distance, String bookingNumber) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(KEY_DISTANCE, distance);
        int i = db.update(TABLE_DUTIES, values, "Booking_number=" + bookingNumber, null);
        db.close();
        return i > 0;
    }

    @Override
    public boolean updateFinalDistance(String distance, String bookingNumber) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(KEY_LOCATION_DISTANCE, distance);
        int i = db.update(TABLE_DUTIES, values, "Booking_number=" + bookingNumber, null);
        db.close();
        return i > 0;
    }

    @Override
    public Duty getDuty(String bookingNumber) {
        SQLiteDatabase db = this.getReadableDatabase();
        Duty duty = new Duty();
        String selectQuery = "SELECT  * FROM " + TABLE_DUTIES + " WHERE " + KEY_BOOKING_NO + " = '" + bookingNumber + "'";
        Cursor cursor = db.rawQuery(selectQuery, null);
        if (cursor.moveToFirst()) {
            do {
                duty.setBooking_number(cursor.getString(1));
                duty.setGuest_name(cursor.getString(2));
                duty.setPackage(cursor.getString(3));
                duty.setRate(cursor.getString(4));
                duty.setCompany_name(cursor.getString(5));
                duty.setSpecial_instruction(cursor.getString(6));
                duty.setRoute(cursor.getString(7));
                duty.setPickup_date(cursor.getString(8));
                duty.setPickup_time(cursor.getString(9));
                duty.setCity(cursor.getString(10));
                duty.setPickup_place(cursor.getString(11));
                duty.setService_location(cursor.getString(12));
                duty.setService_geo_location(cursor.getString(13));
                duty.setService_location_lat(cursor.getString(14));
                duty.setService_location_long(cursor.getString(15));
                duty.setLocation_distance(cursor.getString(16));
                duty.setFinal_distance(cursor.getString(17));
                duty.setFinal_lat(cursor.getString(18));
                duty.setFinal_lng(cursor.getString(19));
                duty.setBooking_Status(cursor.getString(20));
                duty.setBooker_name(cursor.getString(21));
                duty.setGuest_mobile(cursor.getString(22));
                duty.setGarageLat(cursor.getString(23));
                duty.setGarageLon(cursor.getString(24));
                if (cursor.getString(25) != null && !cursor.getString(25).trim().equalsIgnoreCase("")) {
                    duty.setMeterReading(Integer.parseInt(cursor.getString(25)));
                }
                duty.setCustomer_type(cursor.getString(26));
                if (cursor.getString(27) != null && !cursor.getString(27).trim().equalsIgnoreCase("")) {
                    duty.setDistance(cursor.getInt(27));
                }
                duty.setApp_Based(cursor.getString(28));
                duty.setStartOtp(cursor.getString(29));
                duty.setEndOtp(cursor.getString(30));
                duty.setCallButton(cursor.getString(31));
                duty.setSignature(cursor.getString(32));
                duty.setIsRunningDetailsRequired(cursor.getString(33));
                duty.setLatLonRequired(cursor.getString(34));
            } while (cursor.moveToNext());
        }
        cursor.getCount();
        cursor.close();
        db.close();

        return duty;
    }

    @Override
    public boolean assignDuty(NotificationBean bean) {

        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(KEY_BOOKING_NO, bean.getBookingID());
        values.put(KEY_CORPORATE_NAME, bean.getCorporateName());
        values.put(KEY_MESSAGE, bean.getMessage());
        values.put(KEY_TIME, bean.getTime());
        values.put(KEY_PICKUP_TIME, bean.getPickupLocation());
        values.put(KEY_DISPATCH_REMARK, bean.getDispatchRemark());
        values.put(KEY_TYPE_OF_SERVICE, bean.getTypeofService());
        values.put(KEY_PICKUP_PLACE, bean.getPickupLocation());
        values.put(KEY_TYPE, bean.getType());
        values.put(KEY_ITEM_ID, bean.getItemId());
        values.put(KEY_ID, bean.getPushId());
        db.insertWithOnConflict(TABLE_ALLOTED_DUTIES, null, values, SQLiteDatabase.CONFLICT_REPLACE);
        db.close();
        return true;
    }


    public boolean recordEndTrip(EndTrip trip) {

        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(KEY_TOKEN, trip.getToken());
        values.put(KEY_BOOKING_NO, trip.getBookingNo());
        values.put(KEY_METER, trip.getMeterreading());
        values.put(KEY_FROM_KM, trip.getFromgaragekm());
        values.put(KEY_LAT, trip.getLat());
        values.put(KEY_LNG, trip.getLon());
        values.put(KEY_TO_KM, trip.getGpsPickUPToEndKM());
        values.put(KEY_ADDRESS, trip.getAddress());
        values.put(KEY_IN_TIME, trip.getGarageInTime());
        values.put(KEY_IMAGE, trip.getImage());
        values.put(KEY_MAP, trip.getMap());
        values.put(KEY_SERVICE_LOCATION_LAT, trip.getGarageLat());
        values.put(KEY_SERVICE_LOCATION_LONG, trip.getGarageLng());
        values.put(KEY_ACTION_TIME, trip.getActual_time());
        values.put(KEY_LOG, trip.getLog());
        values.put(KEY_RUNNING_DETAILS, trip.getRunning_details());
        long i = db.insertWithOnConflict(TABLE_END_TRIP, null, values, SQLiteDatabase.CONFLICT_REPLACE);
        db.close();
        return i > 0;
    }


    public EndTrip getEndTrip() {
        SQLiteDatabase db = this.getReadableDatabase();
        EndTrip duty = new EndTrip();


        Cursor cursor = db.rawQuery("SELECT * FROM table_end_trip Limit 1", null);
        if (cursor.moveToFirst()) {
            do {
                duty.setToken(cursor.getString(1));
                duty.setBookingNo(cursor.getString(2));
                duty.setMeterreading(cursor.getString(3));
                duty.setFromgaragekm(cursor.getString(4));
                duty.setLat(cursor.getString(5));
                duty.setLon(cursor.getString(6));
                duty.setGpsPickUPToEndKM(cursor.getString(7));
                duty.setAddress(cursor.getString(8));
                duty.setGarageInTime(cursor.getString(9));
                duty.setImage(cursor.getString(10));
                duty.setMap(cursor.getString(11));
                duty.setGarageLat(cursor.getString(12));
                duty.setGarageLng(cursor.getString(13));
                duty.setActual_time(cursor.getString(14));
                duty.setLog(cursor.getString(15));
                duty.setRunning_details(cursor.getString(16));
            } while (cursor.moveToNext());
        }
        cursor.getCount();
        cursor.close();
        db.close();

        return duty;
    }

    public ArrayList<EndTrip> getAllEndTrip() {
        SQLiteDatabase db = this.getReadableDatabase();
        ArrayList<EndTrip> list= new ArrayList<>();

        Cursor cursor = db.rawQuery("SELECT * FROM table_end_trip", null);
        if (cursor.moveToFirst()) {
            do {
                EndTrip duty = new EndTrip();
                duty.setToken(cursor.getString(1));
                duty.setBookingNo(cursor.getString(2));
                duty.setMeterreading(cursor.getString(3));
                duty.setFromgaragekm(cursor.getString(4));
                duty.setLat(cursor.getString(5));
                duty.setLon(cursor.getString(6));
                duty.setGpsPickUPToEndKM(cursor.getString(7));
                duty.setAddress(cursor.getString(8));
                duty.setGarageInTime(cursor.getString(9));
                duty.setImage(cursor.getString(10));
                duty.setMap(cursor.getString(11));
                duty.setGarageLat(cursor.getString(12));
                duty.setGarageLng(cursor.getString(13));
                duty.setActual_time(cursor.getString(14));
                duty.setLog(cursor.getString(15));
                duty.setRunning_details(cursor.getString(16));
                list.add(duty);
            } while (cursor.moveToNext());
        }
        cursor.getCount();
        cursor.close();
        db.close();

        return list;
    }

    @Override
    public boolean isDutyAccepted(String booking_id) {
        SQLiteDatabase db = this.getReadableDatabase();
        Duty duty = new Duty();
        String selectQuery = "SELECT  * FROM " + TABLE_DUTIES + " WHERE " + KEY_BOOKING_NO + " = '" + booking_id + "'";
        Cursor cursor = db.rawQuery(selectQuery, null);
        if (cursor.moveToFirst()) {
            do {
                duty.setBooking_number(cursor.getString(1));
            } while (cursor.moveToNext());
        }
        cursor.getCount();
        cursor.close();
        db.close();
        return duty.getBooking_number() != null && duty.getBooking_number().equalsIgnoreCase(booking_id);
    }

    @Override
    public NotificationBean getAssignment(String id) {
        SQLiteDatabase db = this.getReadableDatabase();
        NotificationBean duty = new NotificationBean();
        String selectQuery = "SELECT  * FROM " + TABLE_ALLOTED_DUTIES + " WHERE " + KEY_ID + " = '" + id + "'";
        Cursor cursor = db.rawQuery(selectQuery, null);
        if (cursor.moveToFirst()) {
            do {
                duty.setBookingID(cursor.getString(2));
                duty.setCorporateName(cursor.getString(3));
                duty.setMessage(cursor.getString(4));
                duty.setTime(cursor.getString(5));
                duty.setPickupTime(cursor.getString(6));
                duty.setDispatchRemark(cursor.getString(7));
                duty.setTypeofService(cursor.getString(8));
                duty.setPickupLocation(cursor.getString(9));
                duty.setType(cursor.getString(10));
                duty.setItemId(cursor.getString(11));
            } while (cursor.moveToNext());
        }
        cursor.getCount();
        cursor.close();
        db.close();

        return duty;
    }

    @Override
    public int getDutyCount() {
        String countQuery = "SELECT  * FROM " + TABLE_DUTIES;
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(countQuery, null);
        int cnt = cursor.getCount();
        cursor.close();
        db.close();
        return cnt;
    }

    @Override
    public boolean uploadPhoto(SoapRequestData data) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(KEY_BOOKING_NO, data.getBookingNumber());
        values.put(KEY_TYPE, data.getPhoto_type());
        values.put(KEY_PHOTO, data.getImage());
        db.insertWithOnConflict(TABLE_UPLOAD_PHOTO, null, values, SQLiteDatabase.CONFLICT_REPLACE);
        db.close();
        return true;
    }


    @Override
    public ArrayList<SoapRequestData> retrievePhoto(String booking_no) {
        SQLiteDatabase db = this.getReadableDatabase();
        ArrayList<SoapRequestData> upload_data = new ArrayList<>();
        String selectQuery = "SELECT  * FROM " + TABLE_UPLOAD_PHOTO + " WHERE " + KEY_BOOKING_NO + " = '" + booking_no + "'";
        Cursor cursor = db.rawQuery(selectQuery, null);
        if (cursor.moveToFirst()) {
            do {
                SoapRequestData data = new SoapRequestData();
                data.setBookingNumber(cursor.getString(2));
                data.setPhoto_type(cursor.getString(3));
                data.setImage(cursor.getString(4));

                upload_data.add(data);
            } while (cursor.moveToNext());
        }
        cursor.getCount();
        cursor.close();
        db.close();

        return upload_data;
    }


    private void updateTripDistance(double distance, String bookingNumber, double lat, double lng) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(KEY_LAT, lat);
        values.put(KEY_LNG, lng);
        values.put(KEY_DISTANCE, distance);
        values.put(KEY_BOOKING_NO, bookingNumber);
        int i = db.updateWithOnConflict(TABLE_DISTANCE, values, "Booking_number=" + bookingNumber, null, SQLiteDatabase.CONFLICT_REPLACE);
        db.close();
        Log.e("TripDistance", distance + "");
    }

    public void insertTripData(double distance, String bookingNumber, double lat, double lng) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(KEY_LAT, lat);
        values.put(KEY_LNG, lng);
        values.put(KEY_DISTANCE, distance);
        values.put(KEY_TIME, System.currentTimeMillis());
        values.put(KEY_BOOKING_NO, bookingNumber);
        long i = db.insertWithOnConflict(TABLE_DISTANCE, null, values, SQLiteDatabase.CONFLICT_REPLACE);
        db.close();
        Log.e("failed_data", i + " data");
    }

    public synchronized void insertFailedData(String bookingNumber, final Location location) {
        DecimalFormat form = new DecimalFormat("0.00");
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(KEY_LAT, location.getLatitude());
        values.put(KEY_LNG, location.getLongitude());
        values.put(KEY_TIME, location.getTime());
        values.put(KEY_SPEED, form.format(location.getSpeed()));
        values.put(KEY_BEARING, form.format(location.getBearing()));
        values.put(KEY_ACCURACY, form.format(location.getAccuracy()));
        values.put(KEY_BOOKING_NO, bookingNumber);
        long i = db.insertWithOnConflict(TABLE_FAILED, null, values, SQLiteDatabase.CONFLICT_REPLACE);
        db.close();
        Log.e("trip_data", i + " data");
    }

    public synchronized void insertLatLon(final Location location,String bookingNo) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(KEY_BOOKING_NO, bookingNo);
        values.put(KEY_LAT, location.getLatitude());
        values.put(KEY_LNG, location.getLongitude());
        long i = db.insertWithOnConflict(TABLE_LAT_LON, null, values, SQLiteDatabase.CONFLICT_REPLACE);
        db.close();
        Log.e("lat_lon_data", i + " data");
    }

    public synchronized void insertGTrackData(String bookingNumber, final String value) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(KEY_BOOKING_NO, bookingNumber);
        values.put(KEY_G_TRACK, value);
        long i = db.insertWithOnConflict(TABLE_GTRACK, null, values, SQLiteDatabase.CONFLICT_REPLACE);
        db.close();
        Log.e("gtrack", i + value);
    }

    public LatLon getLatLon(String booking_id,String token) {

        SQLiteDatabase db = this.getReadableDatabase();
        LatLon latLon = new LatLon();
        latLon.setBookingNumber(booking_id);
        latLon.setToken(token);
        ArrayList<String> location = new ArrayList<>();
        String selectQuery = "SELECT  * FROM " + TABLE_LAT_LON + " WHERE " + KEY_BOOKING_NO + " = '" + booking_id + "'";

        Cursor cursor = db.rawQuery(selectQuery, null);
        if (cursor.moveToFirst()) {
            do {
                location.add(cursor.getString(2)+","+cursor.getString(3));
            } while (cursor.moveToNext());
        }
        cursor.getCount();
        cursor.close();
        db.close();
        latLon.setLatLon(location);
        return latLon;

    }

    public TripLocation getLastLocation(String booking_id) {

        SQLiteDatabase db = this.getReadableDatabase();
        TripLocation location = new TripLocation();
        String selectQuery = "SELECT  * FROM " + TABLE_DISTANCE + " WHERE " + KEY_BOOKING_NO + " = '" + booking_id + "'";

        Cursor cursor = db.rawQuery(selectQuery, null);
        if (cursor.moveToFirst()) {
            do {
                location.setLatitude(cursor.getDouble(1));
                location.setLongitude(cursor.getDouble(2));
                location.setDistance(cursor.getDouble(3));
                location.setMillis(cursor.getLong(4));
            } while (cursor.moveToNext());
        }
        cursor.getCount();
        cursor.close();
        db.close();
        return location;

    }

    public boolean getGtrack(String booking_id) {

        SQLiteDatabase db = this.getReadableDatabase();
        String selectQuery = "SELECT  * FROM " + TABLE_GTRACK + " WHERE " + KEY_BOOKING_NO + " = '" + booking_id + "'";
        String value = "";
        Cursor cursor = db.rawQuery(selectQuery, null);
        if (cursor.moveToFirst()) {
            do {
                value = cursor.getString(2);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return value.equals("Yes");

    }

    public synchronized ArrayList<MissingLocation> getFailedData(Context context) {

        SQLiteDatabase db = this.getReadableDatabase();
        ArrayList<MissingLocation> locations = new ArrayList<>();
        Cursor cursor = db.rawQuery("SELECT * FROM table_failed Limit 10", null);
//        String selectQuery = "SELECT  * FROM " + TABLE_FAILED + " WHERE " + KEY_BOOKING_NO + " = '" + booking_id + "' LIMIT 10";
//
//        Cursor cursor = db.rawQuery(selectQuery, null);
        if (cursor.moveToFirst()) {
            do {
                MissingLocation location = new MissingLocation();
                location.setLatitude(cursor.getString(1));
                location.setLongitude(cursor.getString(2));
                location.setMillis(cursor.getString(3));
                location.setSpeed(cursor.getString(4));
                location.setBearing(cursor.getString(5));
                location.setAccuracy(cursor.getString(6));
                location.setToken(SharedPreferenceWriter.getInstance(context).getString(SPreferenceKey.TOKEN));
                location.setBookingNumber(cursor.getString(7));
                location.setAddress(SharedPreferenceWriter.getInstance(context).getString(SPreferenceKey.TRIP_STATUS));
                location.setCursor(cursor);
                locations.add(location);
            } while (cursor.moveToNext());
        }
        cursor.getCount();
        db.close();
        return locations;

    }


    public class TripLocation {

        DecimalFormat form = new DecimalFormat("0.00");

        public double getLatitude() {
            return latitude;
        }

        void setLatitude(double latitude) {
            this.latitude = latitude;

        }

        public double getLongitude() {
            return longitude;
        }

        void setLongitude(double longitude) {
            this.longitude = longitude;
        }

        public double getDistance() {
            return distance;
        }

        void setDistance(double distance) {
            this.distance = distance;
        }

        @Element(name = "lat", required = false)
        double latitude;
        @Element(name = "Token", required = false)
        String token;
        @Element(name = "BookingNumber", required = false)
        String BookingNumber;
        @Element(name = "lon", required = false)
        double longitude;


        double distance;

        @Element(name = "timeStamp", required = false)
        long millis;

        public float getSpeed() {
            return Float.parseFloat(form.format(speed));
        }

        public void setSpeed(float speed) {
            this.speed = Float.parseFloat(form.format(speed));
        }

        public float getBearing() {
            return Float.parseFloat(form.format(bearing));
        }

        public void setBearing(float bearing) {
            this.bearing = Float.parseFloat(form.format(bearing));
        }

        @Element(name = "speed", required = false)
        float speed;

        @Element(name = "bearing", required = false)
        float bearing;


        public long getMillis() {
            return millis;
        }

        public void setMillis(long millis) {
            this.millis = millis;
        }


    }


    private double getDistanceBetween(double lat, double lng, double lat2, double lng2) {

        float[] result = new float[1];
        Location.distanceBetween(lat, lng, lat2, lng2, result);
        return (double) result[0];
    }


    public synchronized void tempRecordPath(String booking_id, double lat, double lon, long time) {
        TripLocation location = getLastLocation(booking_id);
        double d = getDistanceBetween(location.getLatitude(), location.getLongitude(), lat, lon);
        double newDistance = d + location.getDistance();
        updateTripDistance(newDistance, booking_id, lat, lon);
        recordPath(booking_id, lat, lon, time);
    }

    @Override
    public boolean recordPath(String booking_id, double lat, double lon, long time) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(KEY_BOOKING_NO, booking_id);
        values.put(KEY_SERVICE_LOCATION_LAT, lat);
        values.put(KEY_SERVICE_LOCATION_LONG, lon);
        values.put(KEY_TIME, time);
        long i = db.insertWithOnConflict(TABLE_PATH_RECORDER, null, values, SQLiteDatabase.CONFLICT_REPLACE);
        db.close();
        Log.e("New entry", "" + i);
        return true;
    }

    @Override
    public boolean recordStop(String booking_id, Location location) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(KEY_BOOKING_NO, booking_id);
        values.put(KEY_SERVICE_LOCATION_LAT, location.getLatitude());
        values.put(KEY_SERVICE_LOCATION_LONG, location.getLongitude());
        values.put(KEY_PROVIDER, STOP);
        values.put(KEY_TIME, location.getTime());
        long i = db.insertWithOnConflict(TABLE_STOP_RECORDER, null, values, SQLiteDatabase.CONFLICT_REPLACE);
        db.close();
        Log.e("New entry", "" + i);
        return true;
    }

    @Override
    public boolean recordReach(String booking_id, double lat, double lon, String time) {
        try {
            SQLiteDatabase db = this.getWritableDatabase();
            ContentValues values = new ContentValues();
            values.put(KEY_BOOKING_NO, booking_id);
            values.put(KEY_SERVICE_LOCATION_LAT, lat);
            values.put(KEY_SERVICE_LOCATION_LONG, lon);
            values.put(KEY_TIME, 0);
            long i = db.insertWithOnConflict(TABLE_REACH_RECORDER, null, values, SQLiteDatabase.CONFLICT_REPLACE);
            db.close();
            return true;
        }catch (NullPointerException e){
            return false;
        }
    }

    @Override
    public ArrayList<Duty> getRecodedPath(String booking_id, int fragment_id, int next_fragment_id) {
        SQLiteDatabase db = this.getReadableDatabase();
        ArrayList<Duty> path_data = new ArrayList<>();
        String selectQuery = "SELECT  * FROM " + TABLE_PATH_RECORDER + " WHERE " + KEY_BOOKING_NO + " = '" + booking_id + "'";

        Cursor cursor = db.rawQuery(selectQuery, null);
        if (cursor.moveToFirst()) {
            do {
                Duty data = new Duty();
                data.setService_location_lat(cursor.getString(2));
                data.setService_location_long(cursor.getString(3));
                path_data.add(data);
            } while (cursor.moveToNext());
        }
        cursor.getCount();
        cursor.close();
        db.close();
        return path_data;
    }


    public ArrayList<LatLng> getRecodedLine(String booking_id) {
        SQLiteDatabase db = this.getReadableDatabase();
        ArrayList<LatLng> path_data = new ArrayList<>();
        String selectQuery = "SELECT  * FROM " + TABLE_PATH_RECORDER + " WHERE " + KEY_BOOKING_NO + " = '" + booking_id + "'";

        Cursor cursor = db.rawQuery(selectQuery, null);
        if (cursor.moveToFirst()) {
            do {
                LatLng latLng = new LatLng(cursor.getDouble(2), cursor.getDouble(3));
                path_data.add(latLng);
            } while (cursor.moveToNext());
        }
        cursor.getCount();
        cursor.close();
        db.close();
        return path_data;
    }


    public ArrayList<Location> getRecodedWayPoints(String booking_id) {
        SQLiteDatabase db = this.getReadableDatabase();
        ArrayList<Location> path_data = new ArrayList<>();
        String selectQuery = "SELECT  * FROM " + TABLE_PATH_RECORDER + " WHERE " + KEY_BOOKING_NO + " = '" + booking_id + "'";

        Cursor cursor = db.rawQuery(selectQuery, null);
        if (cursor.moveToFirst()) {
            do {
                Location location= new Location(LocationManager.KEY_LOCATIONS);
                location.setLatitude(cursor.getDouble(2));
                location.setLongitude(cursor.getDouble(3));
                location.setTime(cursor.getLong(4));
                path_data.add(location);
            } while (cursor.moveToNext());
        }
        cursor.getCount();
        cursor.close();
        db.close();
        return path_data;
    }

    public ArrayList<Location> getStops(String booking_id) {
        SQLiteDatabase db = this.getReadableDatabase();
        ArrayList<Location> path_data = new ArrayList<>();
        String selectQuery = "SELECT  * FROM " + TABLE_STOP_RECORDER + " WHERE " + KEY_BOOKING_NO + " = '" + booking_id + "'";

        Cursor cursor = db.rawQuery(selectQuery, null);
        if (cursor.moveToFirst()) {
            do {
                Location location= new Location(STOP);
                location.setLatitude(cursor.getDouble(2));
                location.setLongitude(cursor.getDouble(3));
                location.setProvider(STOP);
                location.setTime(cursor.getLong(5));
                path_data.add(location);
            } while (cursor.moveToNext());
        }
        cursor.getCount();
        cursor.close();
        db.close();
        return path_data;
    }

    private ArrayList<Duty> getTempRecodedPath(String booking_id, int fragment_id, int next_fragment_id) {
        SQLiteDatabase db = this.getReadableDatabase();
        ArrayList<Duty> path_data = new ArrayList<>();
        String selectQuery = "SELECT  * FROM " + TABLE_TEMP_PATH_RECORDER + " WHERE " + KEY_BOOKING_NO + " = '" + booking_id + "'";

        Cursor cursor = db.rawQuery(selectQuery, null);
        if (cursor.moveToFirst()) {
            do {
                Duty data = new Duty();
                data.setService_location_lat(cursor.getString(2));
                data.setService_location_long(cursor.getString(3));
                path_data.add(data);
            } while (cursor.moveToNext());
        }
        cursor.getCount();
        cursor.close();
        db.close();
        return path_data;
    }

    @Override
    public ArrayList<Duty> getRecodedReach(String booking_id) {
        SQLiteDatabase db = this.getReadableDatabase();
        ArrayList<Duty> path_data = new ArrayList<>();
        String selectQuery = "SELECT  * FROM " + TABLE_REACH_RECORDER + " WHERE " + KEY_BOOKING_NO + " = '" + booking_id + "'";

        Cursor cursor = db.rawQuery(selectQuery, null);
        if (cursor.moveToFirst()) {
            do {
                Duty data = new Duty();
                data.setService_location_lat(cursor.getString(2));
                data.setService_location_long(cursor.getString(3));
                path_data.add(data);
            } while (cursor.moveToNext());
        }
        cursor.getCount();
        cursor.close();
        db.close();
        return path_data;
    }

    public void deleteRecordedPath(String id) {
        SQLiteDatabase db = this.getWritableDatabase();
        try {
            db.delete(TABLE_PATH_RECORDER, KEY_BOOKING_NO + " = " + id, null);
        } catch (Exception e) {
            e.printStackTrace();
        }
        db.close();
    }

    public void deleteStops(String id) {
        SQLiteDatabase db = this.getWritableDatabase();
        try {
            db.delete(TABLE_STOP_RECORDER, KEY_BOOKING_NO + " = " + id, null);
        } catch (Exception e) {
            e.printStackTrace();
        }
        db.close();
    }

    public boolean deleteMissingData(String id, Cursor cursor) {
        SQLiteDatabase db = this.getWritableDatabase();

//        String selectQuery = "SELECT  * FROM " + TABLE_FAILED+ " WHERE " + KEY_BOOKING_NO + " = '" + id + "' LIMIT 10";
//
//        Cursor cursor = db.rawQuery(selectQuery, null);
        if (cursor.moveToFirst()) {
            do {
                db.delete(TABLE_FAILED, KEY_TIME + " = " + cursor.getLong(3), null);
            } while (cursor.moveToNext());
        }
        int i = cursor.getCount();
        cursor.close();
        db.close();
        return i > 0;
    }

    public void deleteEndTrip(String booking_id) {
        SQLiteDatabase db = this.getWritableDatabase();
        try {
            db.delete(TABLE_END_TRIP, KEY_BOOKING_NO + " = " + booking_id, null);
        } catch (Exception e) {
            e.printStackTrace();
        }
        db.close();
    }

    public void deleteLatLon(String booking_id) {
        SQLiteDatabase db = this.getWritableDatabase();
        try {
            db.delete(TABLE_LAT_LON, KEY_BOOKING_NO + " = " + booking_id, null);
        } catch (Exception e) {
            e.printStackTrace();
        }
        db.close();
    }

    public void deleteTempRecordedPath(String id) {
        SQLiteDatabase db = this.getWritableDatabase();
        try {
            db.delete(TABLE_TEMP_PATH_RECORDER, KEY_BOOKING_NO + " = " + id, null);
        } catch (Exception e) {
            e.printStackTrace();
        }
        db.close();
    }

    public void deleteRecordedReach(String id) {
        SQLiteDatabase db = this.getWritableDatabase();
        try {
            db.delete(TABLE_REACH_RECORDER, KEY_BOOKING_NO + " = " + id, null);
        } catch (Exception e) {
            e.printStackTrace();
        }
        db.close();
    }

    public void deleteDuty(String id) {
        SQLiteDatabase db = this.getWritableDatabase();
        try {
            db.delete(TABLE_DUTIES, KEY_BOOKING_NO + " = " + id, null);
            db.delete(TABLE_FAILED, KEY_BOOKING_NO + " = " + id, null);
        } catch (Exception e) {
            e.printStackTrace();
        }
        db.close();
    }


//
//
//    @Override
//    public ArrayList<BeanCourse> getAllSubComputerCourses(String category, String cat_id) {
//        SQLiteDatabase db = this.getReadableDatabase();
//        ArrayList<BeanCourse> courses = new ArrayList<>();
//        String selectQuery = "SELECT  * FROM " + TABLE_COMPUTER_COURSES + " WHERE " + KEY_CATEGORY + " = '" + category + "' AND " + KEY_CAT_ID + " = '" + cat_id + "'";
//        Cursor cursor = db.rawQuery(selectQuery, null);
//        if (cursor.moveToFirst()) {
//            do {
//                BeanCourse course = new BeanCourse();
//                course.setCategory(cursor.getString(1));
//                course.setCourse_category_id(cursor.getString(2));
//                course.setCourse_category_name(cursor.getString(3));
//                course.setCourse_category_image(cursor.getString(4));
//
//                courses.add(course);
//            } while (cursor.moveToNext());
//        }
//
//        db.close();
//
//        return courses;
//    }
//
//    @Override
//    public boolean addUtilities(BeanCourse course) {
////        SQLiteDatabase db = this.getWritableDatabase();
////        ContentValues values = new ContentValues();
////        values.put(KEY_CATEGORY, course.getCategory());
////        values.put(KEY_CAT_ID, course.getCourse_category_id());
////        values.put(KEY_NAME, course.getCourse_category_name());
////        values.put(KEY_IMAGE_URL, course.getCourse_category_image());
////        db.insertWithOnConflict(TABLE_UTILITIES, null, values, SQLiteDatabase.CONFLICT_REPLACE);
////        db.close();
//        return false;
//    }
//
//    @Override
//    public ArrayList<BeanCourse> getAllUtilities(String category) {
//
//        return new ArrayList<BeanCourse>();
//    }
//
//    @Override
//    public boolean addEduPack(String s) {
//        SQLiteDatabase db = this.getWritableDatabase();
//
//        ContentValues values = new ContentValues();
//        values.put(KEY_PACK, s);
//        db.insertWithOnConflict(TABLE_EDUCATION_PACK, null, values, SQLiteDatabase.CONFLICT_REPLACE);
//        db.close();
//        return true;
//    }
//
//    @Override
//    public ArrayList<String> getEdupack() {
//        SQLiteDatabase db = this.getReadableDatabase();
//        ArrayList<String> s = new ArrayList<>();
//        String selectQuery = "SELECT  * FROM " + TABLE_EDUCATION_PACK;
//        Cursor cursor = db.rawQuery(selectQuery, null);
//        if (cursor.moveToFirst()) {
//            do {
//                s.add(cursor.getString(0));
//            } while (cursor.moveToNext());
//        }
//        db.close();
//        return s;
//    }
//
//    @Override
//    public boolean addLanguageLink(BeanCourse langLink) {
//        SQLiteDatabase db = this.getWritableDatabase();
//        ContentValues values = new ContentValues();
//        values.put(KEY_LINK, langLink.getCourse_link());
//        values.put(KEY_IMAGE_URL, langLink.getCourse_category_image());
//        long i = db.insertWithOnConflict(TABLE_LANGUAGE_LINK, null, values, SQLiteDatabase.CONFLICT_REPLACE);
//        db.close();
//        return i > 0 ? true : false;
//    }
//
//    @Override
//    public ArrayList<BeanCourse> getAllLangLink() {
//        SQLiteDatabase db = this.getReadableDatabase();
//        ArrayList<BeanCourse> link = new ArrayList<>();
//        String selectQuery = "SELECT  * FROM " + TABLE_LANGUAGE_LINK;
//        Cursor cursor = db.rawQuery(selectQuery, null);
//        if (cursor.moveToFirst()) {
//            do {
//                BeanCourse langLink = new BeanCourse();
//                langLink.setCourse_link(cursor.getString(1));
//                langLink.setCourse_category_image(cursor.getString(2));
//
//                link.add(langLink);
//            } while (cursor.moveToNext());
//        }
//
//        db.close();
//
//        return link;
//    }
//
//    @Override
//    public boolean addCourseHeader(BeanCourse courseHeader) {
//        SQLiteDatabase db = this.getWritableDatabase();
//        ContentValues values = new ContentValues();
//        values.put(KEY_DYNAMIC, courseHeader.getDynamic_id());
//        values.put(KEY_ID, courseHeader.getId());
//        values.put(KEY_NAME, courseHeader.getCourse_category_name());
//        long i = db.insertWithOnConflict(TABLE_COURSE_HEADER, null, values, SQLiteDatabase.CONFLICT_REPLACE);
//        db.close();
//        return i > 0 ? true : false;
//    }
//
//    @Override
//    public ArrayList<BeanCourse> getCourseHeader(String dynamic_id) {
//        SQLiteDatabase db = getReadableDatabase();
//        ArrayList<BeanCourse> header = new ArrayList<>();
//        String selectQuery = "SELECT * FROM " + TABLE_COURSE_HEADER + " WHERE " + KEY_DYNAMIC + " = " + dynamic_id;
//        Cursor cursor = db.rawQuery(selectQuery, null);
//        if (cursor.moveToFirst()) {
//            do {
//                BeanCourse bean = new BeanCourse();
//                bean.setId(cursor.getString(2));
//                bean.setCourse_category_name(cursor.getString(3));
//                header.add(bean);
//            } while (cursor.moveToNext());
//        }
//        db.close();
//        return header;
//    }
//
//    @Override
//    public boolean addSubCourse(BeanCourse sublink) {
//        SQLiteDatabase db = this.getWritableDatabase();
//        ContentValues values = new ContentValues();
//        values.put(KEY_DYNAMIC, sublink.getDynamic_id());
//        values.put(KEY_ID, sublink.getId());
//        values.put(KEY_NAME, sublink.getCourse_category_name());
//        values.put(KEY_LINK, sublink.getCourse_link());
//        long i = db.insertWithOnConflict(TABLE_SUBCOURSE_HEADERLINK, null, values, SQLiteDatabase.CONFLICT_REPLACE);
//        db.close();
//        return i > 0 ? true : false;
//    }
//
//    @Override
//    public ArrayList<BeanCourse> getSubCourseLink(String dynamic_id) {
//        SQLiteDatabase db = getReadableDatabase();
//        ArrayList<BeanCourse> header = new ArrayList<>();
//        String QUERY = "SELECT * FROM " + TABLE_SUBCOURSE_HEADERLINK + " WHERE " + KEY_DYNAMIC + " = " + dynamic_id;
////        final String QUERY = "SELECT * FROM table_course_header a INNER JOIN table_subcourse_link b ON a.id=b.id";
//        Cursor cursor = db.rawQuery(QUERY, null);
//        if (cursor.moveToFirst()) {
//            do {
//                BeanCourse bean = new BeanCourse();
//                bean.setCourse_category_id(cursor.getString(1));
//                bean.setCourse_sub_category_name(cursor.getString(3));
//                bean.setCourse_link(cursor.getString(4));
//                header.add(bean);
//            } while (cursor.moveToNext());
//        }
//        db.close();
//        return header;
//    }

}