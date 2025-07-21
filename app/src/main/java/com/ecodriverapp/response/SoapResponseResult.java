/*
 * Copyright 2016. Alejandro Sánchez
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 *
 */

package com.ecodriverapp.response;

import org.simpleframework.xml.Element;
import org.simpleframework.xml.ElementList;
import org.simpleframework.xml.Root;

import java.io.Serializable;
import java.util.List;

/**
 * Class Description.
 *
 * @author asanchezyu@gmail.com.
 * @version 1.0.
 * @since 15/6/16.
 */
@Root(name = "Login_validateResult", strict = false)
public class SoapResponseResult implements Serializable {

    @Element(name = "Cab_type", required = false)
    private String Cab_Type;

    public String getBookingNo() {
        return bookingNo;
    }

    public void setBookingNo(String bookingNo) {
        this.bookingNo = bookingNo;
    }

    @Element(name = "BookingNo", required = false)
    private String bookingNo;

    public String getOthers() {
        return others;
    }

    public void setOthers(String others) {
        this.others = others;
    }

    @Element(name = "others", required = false)
    private String others;

    public String getType() {
        return type;
    }

    @Element(name = "type", required = false)
    private String type;

    public String getExtra_Hrs_total() {
        return Extra_Hrs_total;
    }

    public void setExtra_Hrs_total(String extra_Hrs_total) {
        Extra_Hrs_total = extra_Hrs_total;
    }

    @Element(name = "Extra_Hrs_total", required = false)
    private String Extra_Hrs_total;

    public String getExtra_Kms_total() {
        return Extra_Kms_total;
    }

    public void setExtra_Kms_total(String extra_Kms_total) {
        Extra_Kms_total = extra_Kms_total;
    }

    @Element(name = "Extra_Kms_total", required = false)
    private String Extra_Kms_total;

    public String getExtra_Hrs_Rate() {
        return Extra_Hrs_Rate;
    }

    public void setExtra_Hrs_Rate(String extra_Hrs_Rate) {
        Extra_Hrs_Rate = extra_Hrs_Rate;
    }

    @Element(name = "Extra_Hrs_Rate", required = false)
    private String Extra_Hrs_Rate;

    public String getExtra_Kms_Rate() {
        return Extra_Kms_Rate;
    }

    public void setExtra_Kms_Rate(String extra_Kms_Rate) {
        Extra_Kms_Rate = extra_Kms_Rate;
    }

    @Element(name = "Extra_Kms_Rate", required = false)
    private String Extra_Kms_Rate;

    public String getBasic_total_amount() {
        return Basic_total_amount;
    }

    public void setBasic_total_amount(String basic_total_amount) {
        Basic_total_amount = basic_total_amount;
    }

    @Element(name = "Basic_total_amount", required = false)
    private String Basic_total_amount;

    public String getBasic_Rate() {
        return Basic_Rate;
    }

    public void setBasic_Rate(String basic_Rate) {
        Basic_Rate = basic_Rate;
    }

    @Element(name = "Basic_Rate", required = false)
    private String Basic_Rate;
    @Element(name = "Cab_number", required = false)
    private String Cab_Number;
    @Element(name = "Token", required = false)
    private String Token;
    @Element(name = "Driver_Name", required = false)
    private String Driver_Name;
    @Element(name = "Status", required = false)
    private String Status;
    @Element(name = "Message", required = false)
    private String Message;
    @Element(name = "Requestkey", required = false)
    private String Requestkey;
    @Element(name = "SpecialInstruction", required = false)
    private String SpecialInstruction;
    @Element(name = "FromGarageKM", required = false)
    private String FromGarageKM;
    @Element(name = "Service_tax", required = false)
    private String Service_tax;
    @Element(name = "Inter_state_tax", required = false)
    private String Inter_state_tax;
    @Element(name = "Toll_Parking", required = false)
    private String Toll_Parking;
    @Element(name = "Date", required = false)
    private String Date;
    @Element(name = "Total_Amount", required = false)
    private String Total_Amount;
    @Element(name = "Booking_no", required = false)
    private String Booking_no;
    @Element(name = "tripstatus", required = false)
    private String tripstatus;

    public String getTotalTime() {
        return totalTime;
    }

    public void setTotalTime(String totalTime) {
        this.totalTime = totalTime;
    }

    @Element(name = "Total_Time", required = false)
    private String totalTime;

    public String getTotalKM() {
        return totalKM;
    }

    public void setTotalKM(String totalKM) {
        this.totalKM = totalKM;
    }

    @Element(name = "Total_KM", required = false)
    private String totalKM;

    public String getBooking_status() {
        return booking_status;
    }

    public void setBooking_status(String booking_status) {
        this.booking_status = booking_status;
    }

    @Element(name = "booking_status", required = false)
    private String booking_status;

    public String getAppUrl() {
        return appUrl;
    }

    @Element(name = "AppUrl", required = false)
    private String appUrl;

    @Element(name = "signature", required = false)
    private String signature;

    public String getLatestVersion() {
        return latestVersion;
    }

    @Element(name = "LatestVersion", required = false)
    private String latestVersion;

    public String getOtp() {
        return otp;
    }

    public void setOtp(String otp) {
        this.otp = otp;
    }

    @Element(name = "otp", required = false)
    private String otp;

    public String getExpireTimeInMinutes() {
        return expireTimeInMinutes;
    }

    public void setExpireTimeInMinutes(String expireTimeInMinutes) {
        this.expireTimeInMinutes = expireTimeInMinutes;
    }

    @Element(name = "expirTimeInMinutes", required = false)
    private String expireTimeInMinutes;

    @ElementList(name = "CurrentDuties", required = false)
    private List<Duty> currentDuties;

    public String getFromGarageKM() {
        return FromGarageKM;
    }

    public String getService_tax() {
        return Service_tax;
    }

    public void setService_tax(String service_tax) {
        Service_tax = service_tax;
    }

    public String getInter_state_tax() {
        return Inter_state_tax;
    }

    public void setInter_state_tax(String inter_state_tax) {
        Inter_state_tax = inter_state_tax;
    }

    public String getToll_Parking() {
        return Toll_Parking;
    }

    public void setToll_Parking(String toll_Parking) {
        Toll_Parking = toll_Parking;
    }

    public String getDate() {
        return Date;
    }

    public void setDate(String date) {
        Date = date;
    }

    public String getTotal_Amount() {
        return Total_Amount;
    }

    public void setTotal_Amount(String total_Amount) {
        Total_Amount = total_Amount;
    }

    public String getTripstatus() {
        return tripstatus;
    }

    public String getBooking_no() {
        return Booking_no;
    }

    public void setBooking_no(String booking_no) {
        Booking_no = booking_no;
    }

    public String getSpecialInstruction() {
        return SpecialInstruction;
    }

    public void setSpecialInstruction(String specialInstruction) {
        SpecialInstruction = specialInstruction;
    }

    public String getStatus() {
        return Status;
    }

    public void setStatus(String status) {
        Status = status;
    }

    public List<Duty> getCurrentDuties() {
        return currentDuties;
    }

    public void setCurrentDuties(List<Duty> currentDuties) {
        this.currentDuties = currentDuties;
    }

    public String getMessage() {
        return Message;
    }

    public void setMessage(String message) {
        Message = message;
    }

    public String getRequestkey() {
        return Requestkey;
    }

    public void setRequestkey(String requestkey) {
        Requestkey = requestkey;
    }

    public String getDriver_Name() {
        return Driver_Name;
    }

    public void setDriver_Name(String driver_Name) {
        Driver_Name = driver_Name;
    }

    public String getCab_Type() {
        return Cab_Type;
    }

    public void setCab_Type(String cab_Type) {
        Cab_Type = cab_Type;
    }

    public String getCab_Number() {
        return Cab_Number;
    }

    public void setCab_Number(String cab_Number) {
        Cab_Number = cab_Number;
    }

    public String getToken() {
        return Token;
    }

    public void setToken(String token) {
        Token = token;
    }
}
