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

import com.ecodriverapp.network.RootList;

import org.simpleframework.xml.Element;
import org.simpleframework.xml.Root;

/**
 * Class Description.
 *
 * @author asanchezyu@gmail.com.
 * @version 1.0.
 * @since 15/6/16.
 */
@RootList(value = {@Root(name = "Login_validateResponse", strict = false), @Root(name = "Booking_infoResponse", strict = false), @Root(name = "Update_Driver_StatusResponse", strict = false), @Root(name = "Special_InstructionResponse", strict = false), @Root(name = "Forgot_PasswordResponse", strict = false), @Root(name = "Log_outResponse", strict = false), @Root(name = "Image_uploadResponse", strict = false), @Root(name = "Amenities_StatusResponse", strict = false), @Root(name = "UpdateLocationOutStatusResponse", strict = false), @Root(name = "UpdateTripStatusResponse", strict = false), @Root(name = "StartTripReadingResponse", strict = false), @Root(name = "Signature_uploadResponse", strict = false), @Root(name = "Extras_UploadResponse", strict = false), @Root(name = "End_TripResponse", strict = false), @Root(name = "Get_Customer_BillResponse", strict = false), @Root(name = "Skip_PhotoResponse", strict = false), @Root(name = "No_Amenities_BookingResponse", strict = false), @Root(name = "No_Pic_Booking_infoResponse", strict = false), @Root(name = "Driver_Camera_Prob", strict = false), @Root(name = "Location_Out_Status", strict = false), @Root(name = "CallMe_StatusResponse", strict = false), @Root(name = "ETR_StatusResponse", strict = false), @Root(name = "Check_photos_uploadResponse", strict = false), @Root(name = "TNC_StatusResponse", strict = false), @Root(name = "Update_TimeResponse", strict = false), @Root(name = "TNC_CreateBookingResponse", strict = false), @Root(name = "TotalKMS_TimeResponse", strict = false), @Root(name = "Upload_latlonResponse", strict = false), @Root(name = "Save_Driver_HomeResponse", strict = false), @Root(name = "Booking_statusResponse", strict = false), @Root(name = "Save_Driver_PhoneStatusResponse", strict = false), @Root(name = "App_VersionResponse", strict = false), @Root(name = "Driver_Car_ValidateResponse", strict = false), @Root(name = "geoCageResponse", strict = false), @Root(name = "Upload_MissinglatlonResponse", strict = false), @Root(name = "AppRunningDetailsResponse", strict = false)})
public class SoapResponseResponse {

    @Element(name = "Booking_infoResult", required = false)
    private SoapResponseResult bookingResultData;
    @Element(name = "Login_validateResult", required = false)
    private SoapResponseResult data;
    @Element(name = "Update_Driver_StatusResult", required = false)
    private SoapResponseResult driverStatusResultData;
    @Element(name = "Special_InstructionResult", required = false)
    private SoapResponseResult specialInstructionResultData;
    @Element(name = "Forgot_PasswordResult", required = false)
    private SoapResponseResult forgotPasswordResultData;
    @Element(name = "Log_outResult", required = false)
    private SoapResponseResult log_outResultData;
    @Element(name = "Image_uploadResult", required = false)
    private SoapResponseResult image_uploadResultData;
    @Element(name = "Amenities_StatusResult", required = false)
    private SoapResponseResult amenities_StatusResultData;
    @Element(name = "UpdateLocationOutStatusResult", required = false)
    private SoapResponseResult updateLocationOutStatusResultData;
    @Element(name = "UpdateTripStatusResult", required = false)
    private SoapResponseResult tripStatusResultData;
    @Element(name = "StartTripReadingResult", required = false)
    private SoapResponseResult startTripResultData;
    @Element(name = "Get_Customer_BillResult", required = false)
    private SoapResponseResult Get_Customer_BillResult;
    @Element(name = "Signature_uploadResult", required = false)
    private SoapResponseResult signatureUploadResultData;
    @Element(name = "Extras_UploadResult", required = false)
    private SoapResponseResult extrasUploadResult;
    @Element(name = "Skip_PhotoResult", required = false)
    private SoapResponseResult Skip_PhotoResult;
    @Element(name = "End_TripResult", required = false)
    private SoapResponseResult EndTripReadingResult;
    @Element(name = "Driver_Camera_ProbResult", required = false)
    private SoapResponseResult Driver_Camera_ProbResult;
    @Element(name = "No_Amenities_BookingResult", required = false)
    private SoapResponseResult NoAmenitiesBookingResult;
    @Element(name = "No_Pic_Booking_infoResult", required = false)
    private SoapResponseResult NoPicBookinginfoResult;
    @Element(name = "Location_Out_StatusResult", required = false)
    private SoapResponseResult locationOutStatusResult;
    @Element(name = "ETR_StatusResult", required = false)
    private SoapResponseResult etr_StatusResult;
    @Element(name = "CallMe_StatusResult", required = false)
    private SoapResponseResult callMe_StatusResult;
    @Element(name = "Check_photos_uploadResult", required = false)
    private SoapResponseResult checkPhotosUploadResult;

    public SoapResponseResult getDriverCarValidateResult() {
        return driverCarValidateResult;
    }

    @Element(name = "Driver_Car_ValidateResult", required = false)
    private SoapResponseResult driverCarValidateResult;

    public SoapResponseResult getSaveDriverHomeResult() {
        return saveDriverHomeResult;
    }

    @Element(name = "Save_Driver_HomeResult", required = false)
    private SoapResponseResult saveDriverHomeResult;

    public SoapResponseResult getUploadLatLonResult() {
        return uploadLatLonResult;
    }

    public void setUploadLatLonResult(SoapResponseResult uploadLatLonResult) {
        this.uploadLatLonResult = uploadLatLonResult;
    }

    @Element(name = "Upload_latlonResult", required = false)
    private SoapResponseResult uploadLatLonResult;

    public SoapResponseResult getTotalKmsTimeResult() {
        return totalKmsTimeResult;
    }

    public void setTotalKmsTimeResult(SoapResponseResult totalKmsTimeResult) {
        this.totalKmsTimeResult = totalKmsTimeResult;
    }

    @Element(name = "TotalKMS_TimeResult", required = false)
    private SoapResponseResult totalKmsTimeResult;

    public SoapResponseResult getTncStatusResult() {
        return tncStatusResult;
    }

    public void setTncStatusResult(SoapResponseResult tncStatusResult) {
        this.tncStatusResult = tncStatusResult;
    }

    @Element(name = "TNC_StatusResult", required = false)
    private SoapResponseResult tncStatusResult;

    public SoapResponseResult getUpdateTimeResult() {
        return updateTimeResult;
    }

    public void setUpdateTimeResult(SoapResponseResult updateTimeResult) {
        this.updateTimeResult = updateTimeResult;
    }

    @Element(name = "Update_TimeResult", required = false)
    private SoapResponseResult updateTimeResult;

    public SoapResponseResult getTncCreateBookingResult() {
        return tncCreateBookingResult;
    }

    public void setTncCreateBookingResult(SoapResponseResult tncCreateBookingResult) {
        this.tncCreateBookingResult = tncCreateBookingResult;
    }

    @Element(name = "TNC_CreateBookingResult", required = false)
    private SoapResponseResult tncCreateBookingResult;

    public SoapResponseResult getBookingStatusResult() {
        return bookingStatusResult;
    }

    @Element(name = "Booking_statusResult", required = false)
    private SoapResponseResult bookingStatusResult;

    public SoapResponseResult getSkip_OTPResult() {
        return Skip_OTPResult;
    }

    @Element(name = "Skip_OTPResult", required = false)
    private SoapResponseResult Skip_OTPResult;

    public SoapResponseResult getPhoneStatusResult() {
        return phoneStatusResult;
    }

    @Element(name = "Save_Driver_PhoneStatusResult", required = false)
    private SoapResponseResult phoneStatusResult;

    public SoapResponseResult getVersionResult() {
        return versionResult;
    }

    @Element(name = "App_VersionResult", required = false)
    private SoapResponseResult versionResult;

    public SoapResponseResult getGeoCageResult() {
        return geoCageResult;
    }

    @Element(name = "geoCageResult", required = false)
    private SoapResponseResult geoCageResult;

    public SoapResponseResult getUploadMissinglatlonResult() {
        return uploadMissinglatlonResult;
    }

    @Element(name = "Upload_MissinglatlonResult", required = false)
    private SoapResponseResult uploadMissinglatlonResult;

    public SoapResponseResult getAppRunningDetailsResult() {
        return appRunningDetailsResult;
    }

    @Element(name = "AppRunningDetailsResult", required = false)
    private SoapResponseResult appRunningDetailsResult;
    @Element(name = "SaveLatLonArrayResult", required = false)
    private SoapResponseResult saveLatLonArrayResult;

    public SoapResponseResult getResendOtpResult() {
        return resendOtpResult;
    }

    public void setResendOtpResult(SoapResponseResult resendOtpResult) {
        this.resendOtpResult = resendOtpResult;
    }

    @Element(name = "ResendOtpResult", required = false)
    private SoapResponseResult resendOtpResult;

    public SoapResponseResult getLocationOutStatusResult() {
        return locationOutStatusResult;
    }

    public void setLocationOutStatusResult(SoapResponseResult locationOutStatusResult) {
        this.locationOutStatusResult = locationOutStatusResult;
    }

    public SoapResponseResult getEtr_StatusResult() {
        return etr_StatusResult;
    }

    public void setEtr_StatusResult(SoapResponseResult etr_StatusResult) {
        this.etr_StatusResult = etr_StatusResult;
    }

    public SoapResponseResult getCallMe_StatusResult() {
        return callMe_StatusResult;
    }

    public void setCallMe_StatusResult(SoapResponseResult callMe_StatusResult) {
        this.callMe_StatusResult = callMe_StatusResult;
    }

    public SoapResponseResult getCheckPhotosUploadResult() {
        return checkPhotosUploadResult;
    }

    public void setCheckPhotosUploadResult(SoapResponseResult checkPhotosUploadResult) {
        this.checkPhotosUploadResult = checkPhotosUploadResult;
    }

    public SoapResponseResult getDriver_Camera_ProbResult() {
        return Driver_Camera_ProbResult;
    }

    public void setDriver_Camera_ProbResult(SoapResponseResult driver_Camera_ProbResult) {
        Driver_Camera_ProbResult = driver_Camera_ProbResult;
    }

    public SoapResponseResult getNoAmenitiesBookingResult() {
        return NoAmenitiesBookingResult;
    }

    public SoapResponseResult getNoPicBookinginfoResult() {
        return NoPicBookinginfoResult;
    }

    public void setNoPicBookinginfoResult(SoapResponseResult noPicBookinginfoResult) {
        NoPicBookinginfoResult = noPicBookinginfoResult;
    }

    public SoapResponseResult getGet_Customer_BillResult() {
        return Get_Customer_BillResult;
    }

    public SoapResponseResult getSignatureUploadResultData() {
        return signatureUploadResultData;
    }

    public SoapResponseResult getExtrasUploadResult() {
        return extrasUploadResult;
    }

    public SoapResponseResult getSkip_PhotoResult() {
        return Skip_PhotoResult;
    }

    public void setSkip_PhotoResult(SoapResponseResult skip_PhotoResult) {
        Skip_PhotoResult = skip_PhotoResult;
    }

    public SoapResponseResult getEndTripReadingResult() {
        return EndTripReadingResult;
    }

    public SoapResponseResult getTripStatusResultData() {
        return tripStatusResultData;
    }

    public SoapResponseResult getStartTripResultData() {
        return startTripResultData;
    }

    public SoapResponseResult getUpdateLocationOutStatusResultData() {
        return updateLocationOutStatusResultData;
    }

    public SoapResponseResult getAmenities_StatusResultData() {
        return amenities_StatusResultData;
    }

    public SoapResponseResult getImage_uploadResultData() {
        return image_uploadResultData;
    }

    public SoapResponseResult getLog_outResultData() {
        return log_outResultData;
    }

    public SoapResponseResult getForgotPasswordResultData() {
        return forgotPasswordResultData;
    }

    public SoapResponseResult getSpecialInstructionResultData() {
        return specialInstructionResultData;
    }

    public SoapResponseResult getDriverStatusResultData() {
        return driverStatusResultData;
    }

    public SoapResponseResult getBookingResultData() {
        return bookingResultData;
    }


    public SoapResponseResult getResult() {
        return data;
    }

    public SoapResponseResult getSaveLatLonArrayResult() {
        return saveLatLonArrayResult;
    }
}
