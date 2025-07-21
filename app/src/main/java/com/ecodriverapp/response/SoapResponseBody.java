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
import org.simpleframework.xml.Namespace;
import org.simpleframework.xml.Root;

/**
 * Class Description.
 *
 * @author asanchezyu@gmail.com.
 * @version 1.0.
 * @since 15/6/16.
 */
@Root(name = "Body", strict = false)
public class SoapResponseBody {

    @Element(name = "Login_validateResponse", required = false)
    @Namespace(reference = "http://ecorentacar.Loginbooking/")
    private SoapResponseResponse data;

    public SoapResponseResponse getRefreshLoginResponse() {
        return refreshLoginResponse;
    }

    @Element(name = "Driver_Car_ValidateResponse", required = false)
    @Namespace(reference = "http://ecorentacar.RefreshLogin/")
    private SoapResponseResponse refreshLoginResponse;
    @Element(name = "Booking_infoResponse", required = false)
    @Namespace(reference = "http://ecorentacar.BookingInformation/")
    private SoapResponseResponse bookingData;
    @Element(name = "Update_Driver_StatusResponse", required = false)
    @Namespace(reference = "http://ecorentacar.DriverStatus/")
    private SoapResponseResponse driverStatusData;
    @Element(name = "Special_InstructionResponse", required = false)
    @Namespace(reference = "http://ecorentacar.DriverStatus/")
    private SoapResponseResponse specialInstructionResponseData;
    @Element(name = "Forgot_PasswordResponse", required = false)
    @Namespace(reference = "http://ecorentacar.Forgot_Password/")
    private SoapResponseResponse forgotPasswordResponseData;
    @Element(name = "Log_outResponse", required = false)
    @Namespace(reference = "http://ecorentacar.Logout/")
    private SoapResponseResponse logOutResponseData;
    @Element(name = "Image_uploadResponse", required = false)
    @Namespace(reference = "http://ecorentacar.DriverStatus/")
    private SoapResponseResponse image_uploadResponseData;
    @Element(name = "Amenities_StatusResponse", required = false)
    @Namespace(reference = "http://ecorentacar.Amenities/")
    private SoapResponseResponse amenitiesResponseData;
    @Element(name = "UpdateLocationOutStatusResponse", required = false)
    @Namespace(reference = "http://ecorentacar.LocationOut/")
    private SoapResponseResponse updateLocationOutStatusResponseData;
    @Element(name = "UpdateTripStatusResponse", required = false)
    @Namespace(reference = "http://ecorentacar.TripStatus/")
    private SoapResponseResponse tripStatusData;
    @Element(name = "StartTripReadingResponse", required = false)
    @Namespace(reference = "http://ecorentacar.StartTrip/")
    private SoapResponseResponse startTripData;
    @Element(name = "Signature_uploadResponse", required = false)
    @Namespace(reference = "http://ecorentacar.CustomerSignature/")
    private SoapResponseResponse signatureUploadData;
    @Element(name = "Skip_PhotoResponse", required = false)
    @Namespace(reference = "http://ecorentacar.Skip_Photo/")
    private SoapResponseResponse Skip_PhotoResponse;
    @Element(name = "Get_Customer_BillResponse", required = false)
    @Namespace(reference = "http://ecorentacar.GetBill/")
    private SoapResponseResponse Get_Customer_BillResponse;
    @Element(name = "Extras_UploadResponse", required = false)
    @Namespace(reference = "http://ecorentacar.Extras/")
    private SoapResponseResponse extras_UploadData;
    @Element(name = "End_TripResponse", required = false)
    @Namespace(reference = "http://ecorentacar.End_the_Trip/")
    private SoapResponseResponse EndTripReadingResponse;
    @Element(name = "Driver_Camera_ProbResponse", required = false)
    @Namespace(reference = "http://ecorentacar.DriverCameraProb/")
    private SoapResponseResponse DriverCameraProb;
    @Element(name = "No_Amenities_BookingResponse", required = false)
    @Namespace(reference = "http://ecorentacar.NoAmenitiesBooking/")
    private SoapResponseResponse NoAmenitiesBookingResponse;
    @Element(name = "No_Pic_Booking_infoResponse", required = false)
    @Namespace(reference = "http://ecorentacar.No_Pic_Booking_infoResponse/")
    private SoapResponseResponse NoPicBookinginfoResponse;
    @Element(name = "CallMe_StatusResponse", required = false)
    @Namespace(reference = "http://ecorentacar.CallMe/")
    private SoapResponseResponse callMe_StatusResponse;
    @Element(name = "Location_Out_StatusResponse", required = false)
    @Namespace(reference = "http://ecorentacar.CallMe/")
    private SoapResponseResponse locationOutStatusResponse;
    @Element(name = "ETR_StatusResponse", required = false)
    @Namespace(reference = "http://ecorentacar.ETR/")
    private SoapResponseResponse etr_StatusResponse;
    @Element(name = "Check_photos_uploadResponse", required = false)
    @Namespace(reference = "http://ecorentacar.PhotsCheck/")
    private SoapResponseResponse checkPhotosUploadResponse;

    public SoapResponseResponse getAppRunningDetailsResponse() {
        return appRunningDetailsResponse;
    }

    @Element(name = "AppRunningDetailsResponse", required = false)
    @Namespace(reference = "http://ecorentacar.App-Running-Details/")
    private SoapResponseResponse appRunningDetailsResponse;

    public SoapResponseResponse getSaveDriverHomeResponse() {
        return saveDriverHomeResponse;
    }

    @Element(name = "Save_Driver_HomeResponse", required = false)
    @Namespace(reference = "http://ecorentacar.DriverHome/")
    private SoapResponseResponse saveDriverHomeResponse;

    public SoapResponseResponse getUploadLatLonResponse() {
        return uploadLatLonResponse;
    }

    public void setUploadLatLonResponse(SoapResponseResponse uploadLatLonResponse) {
        this.uploadLatLonResponse = uploadLatLonResponse;
    }

    @Element(name = "Upload_latlonResponse", required = false)
    @Namespace(reference = "http://ecorentacar.AppLatLong/")
    private SoapResponseResponse uploadLatLonResponse;

    public SoapResponseResponse getTotalKmsTimeResponse() {
        return totalKmsTimeResponse;
    }

    public void setTotalKmsTimeResponse(SoapResponseResponse totalKmsTimeResponse) {
        this.totalKmsTimeResponse = totalKmsTimeResponse;
    }

    @Element(name = "TotalKMS_TimeResponse", required = false)
    @Namespace(reference = "http://ecorentacar.TotalKMS/")
    private SoapResponseResponse totalKmsTimeResponse;

    public SoapResponseResponse getTncStatusResponse() {
        return tncStatusResponse;
    }

    public void setTncStatusResponse(SoapResponseResponse tncStatusResponse) {
        this.tncStatusResponse = tncStatusResponse;
    }

    @Element(name = "TNC_StatusResponse", required = false)
    @Namespace(reference = "http://ecorentacar.TNCBooking/")
    private SoapResponseResponse tncStatusResponse;

    public SoapResponseResponse getUpdateTimeResponse() {
        return updateTimeResponse;
    }

    public void setUpdateTimeResponse(SoapResponseResponse updateTimeResponse) {
        this.updateTimeResponse = updateTimeResponse;
    }

    @Element(name = "Update_TimeResponse", required = false)
    @Namespace(reference = "http://ecorentacar.UpdatePickup/")
    private SoapResponseResponse updateTimeResponse;

    public SoapResponseResponse getTncCreateBookingResponse() {
        return tncCreateBookingResponse;
    }

    public void setTncCreateBookingResponse(SoapResponseResponse tncCreateBookingResponse) {
        this.tncCreateBookingResponse = tncCreateBookingResponse;
    }

    @Element(name = "TNC_CreateBookingResponse", required = false)
    @Namespace(reference = "http://ecorentacar.TNC/")
    private SoapResponseResponse tncCreateBookingResponse;

    public SoapResponseResponse getBookingStatusResponse() {
        return bookingStatusResponse;
    }

    @Element(name = "Booking_statusResponse", required = false)
    @Namespace(reference = "http://ecorentacar.BookingStatus/")
    private SoapResponseResponse bookingStatusResponse;

    public SoapResponseResponse getPhoneStatusResponse() {
        return phoneStatusResponse;
    }

    @Element(name = "Save_Driver_PhoneStatusResponse", required = false)
    @Namespace(reference = "http://ecorentacar.TrackPhoneStats/")
    private SoapResponseResponse phoneStatusResponse;

    public SoapResponseResponse getVersionResponse() {
        return versionResponse;
    }

    @Element(name = "App_VersionResponse", required = false)
    @Namespace(reference = "http://ecorentacar.TrackPhoneStats/")
    private SoapResponseResponse versionResponse;

    public SoapResponseResponse getGeoCageResponse() {
        return geoCageResponse;
    }

    @Element(name = "geoCageResponse", required = false)
    @Namespace(reference = "http://ecorentacar.Gtrack/")
    private SoapResponseResponse geoCageResponse ;

    public SoapResponseResponse getMissingAppLatLong() {
        return missingAppLatLong;
    }

    @Element(name = "Upload_MissinglatlonResponse", required = false)
    @Namespace(reference = "http://ecorentacar.MissingAppLatLong/")
    private SoapResponseResponse missingAppLatLong ;

    public SoapResponseResponse getSkip_OTPResponse() {
        return Skip_OTPResponse;
    }

    @Element(name = "Skip_OTPResponse", required = false)
    @Namespace(reference = "http://tempuri.org/")
    private SoapResponseResponse Skip_OTPResponse ;

    @Element(name = "SaveLatLonArrayResponse", required = false)
    @Namespace(reference = "http://tempuri.org/")
    private SoapResponseResponse saveLatLonArrayResponse ;

    public SoapResponseResponse getResendOtpResponse() {
        return resendOtpResponse;
    }

    public void setResendOtpResponse(SoapResponseResponse resendOtpResponse) {
        this.resendOtpResponse = resendOtpResponse;
    }

    @Element(name = "ResendOtpResponse", required = false)
    @Namespace(reference = "http://tempuri.org/")
    private SoapResponseResponse resendOtpResponse ;

    public SoapResponseResponse getLocationOutStatusResponse() {
        return locationOutStatusResponse;
    }

    public void setLocationOutStatusResponse(SoapResponseResponse locationOutStatusResponse) {
        this.locationOutStatusResponse = locationOutStatusResponse;
    }

    public SoapResponseResponse getCallMe_StatusResponse() {
        return callMe_StatusResponse;
    }

    public void setCallMe_StatusResponse(SoapResponseResponse callMe_StatusResponse) {
        this.callMe_StatusResponse = callMe_StatusResponse;
    }

    public SoapResponseResponse getEtr_StatusResponse() {
        return etr_StatusResponse;
    }

    public void setEtr_StatusResponse(SoapResponseResponse etr_StatusResponse) {
        this.etr_StatusResponse = etr_StatusResponse;
    }

    public SoapResponseResponse getCheckPhotosUploadResponse() {
        return checkPhotosUploadResponse;
    }

    public void setCheckPhotosUploadResponse(SoapResponseResponse checkPhotosUploadResponse) {
        this.checkPhotosUploadResponse = checkPhotosUploadResponse;
    }

    public SoapResponseResponse getDriverCameraProb() {
        return DriverCameraProb;
    }

    public void setDriverCameraProb(SoapResponseResponse driverCameraProb) {
        DriverCameraProb = driverCameraProb;
    }

    public SoapResponseResponse getNoAmenitiesBookingResponse() {
        return NoAmenitiesBookingResponse;
    }

    public void setNoAmenitiesBookingResponse(SoapResponseResponse noAmenitiesBookingResponse) {
        NoAmenitiesBookingResponse = noAmenitiesBookingResponse;
    }

    public SoapResponseResponse getNoPicBookinginfoResponse() {
        return NoPicBookinginfoResponse;
    }

    public void setNoPicBookinginfoResponse(SoapResponseResponse noPicBookinginfoResponse) {
        NoPicBookinginfoResponse = noPicBookinginfoResponse;
    }

    public SoapResponseResponse getSkip_PhotoResponse() {
        return Skip_PhotoResponse;
    }

    public void setSkip_PhotoResponse(SoapResponseResponse skip_PhotoResponse) {
        Skip_PhotoResponse = skip_PhotoResponse;
    }

    public SoapResponseResponse getGet_Customer_BillResponse() {
        return Get_Customer_BillResponse;
    }

    public SoapResponseResponse getExtras_UploadData() {
        return extras_UploadData;
    }

    public SoapResponseResponse getEndTripReadingResponse() {
        return EndTripReadingResponse;
    }

    public SoapResponseResponse getSignatureUploadData() {
        return signatureUploadData;
    }

    public SoapResponseResponse getStartTripData() {
        return startTripData;
    }

    public SoapResponseResponse getTripStatusData() {
        return tripStatusData;
    }

    public SoapResponseResponse getUpdateLocationOutStatusResponseData() {
        return updateLocationOutStatusResponseData;
    }

    public SoapResponseResponse getAmenitiesResponseData() {
        return amenitiesResponseData;
    }

    public SoapResponseResponse getImage_uploadResponseData() {
        return image_uploadResponseData;
    }

    public SoapResponseResponse getLogOutResponseData() {
        return logOutResponseData;
    }

    public SoapResponseResponse getForgotPasswordResponseData() {
        return forgotPasswordResponseData;
    }

    public SoapResponseResponse getSpecialInstructionResponseData() {
        return specialInstructionResponseData;
    }

    public SoapResponseResponse getDriverStatusData() {
        return driverStatusData;
    }

    public SoapResponseResponse getBookingResponse() {
        return bookingData;
    }

    public SoapResponseResponse getResponse() {
        return data;
    }

    public void setResponse(SoapResponseResponse data) {
        this.data = data;
    }

    public SoapResponseResponse getSaveLatLonArrayResponse() {
        return saveLatLonArrayResponse;
    }
}
