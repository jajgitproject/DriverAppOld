package com.ecodriverapp.databaseHandler;


import android.location.Location;
import android.os.Bundle;

import com.ecodriverapp.models.NotificationBean;
import com.ecodriverapp.request.SoapRequestData;
import com.ecodriverapp.response.Duty;

import java.util.ArrayList;
import java.util.Locale;

/**
 * Created by saurabhsriomi on 14/10/15.
 */
public interface Locals_Listener {

    int getCount();

    boolean addDuties(Duty course);

    boolean updateLocationOutDistance(String distance, String bookingNumber);

    boolean updateFinalDistance(String distance, String bookingNumber);

    Duty getDuty(String bookingNumber);

    boolean assignDuty(NotificationBean bean);

    boolean isDutyAccepted(String booking_id);

    NotificationBean getAssignment(String id);

    int getDutyCount();

    boolean uploadPhoto(SoapRequestData data);

    ArrayList<SoapRequestData> retrievePhoto(String booking_no);
    boolean recordPath(String booking_id,double lat, double lon,long time);
    boolean recordReach(String booking_id,double lat, double lon,String time);
    boolean recordStop(String booking_id, Location location);
    ArrayList<Duty> getRecodedPath(String booking_id,int fragment_id,int next_fragment_id);
    ArrayList<Duty> getRecodedReach(String booking_id);




//    ArrayList<BeanCourse> getAllComputerCourses(String id);
//    ArrayList<BeanCourse> getAllSubComputerCourses(String id, String cat_id);


//    boolean addUtilities(BeanCourse course);
//
//    ArrayList<BeanCourse> getAllUtilities(String id);
//
//    boolean addEduPack(String s);
//
//    ArrayList<String> getEdupack();
//
//    boolean addLanguageLink(BeanCourse langLink);
//
//    ArrayList<BeanCourse> getAllLangLink();
//
//    boolean addCourseHeader(BeanCourse courseHeader);
//
//    ArrayList<BeanCourse> getCourseHeader(String id);
//
//    boolean addSubCourse(BeanCourse sublink);
//
//    ArrayList<BeanCourse> getSubCourseLink(String id);
}
