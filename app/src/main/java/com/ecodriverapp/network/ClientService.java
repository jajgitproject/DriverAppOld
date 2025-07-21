package com.ecodriverapp.network;


import com.ecodriverapp.request.SoapEnvelop;
import com.ecodriverapp.response.SoapResponseEnvelope;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.Headers;
import retrofit2.http.POST;

public interface ClientService {

    @Headers({"Content-Type: text/xml", "Accept-Charset: utf-8"})
    @POST("Login_Validate.asmx")
    Call<SoapResponseEnvelope> requestLogin(@Body SoapEnvelop body);

    @Headers({"Content-Type: text/xml", "Accept-Charset: utf-8"})
    @POST("BookingInformation.asmx")
    Call<SoapResponseEnvelope> requestBooking(@Body SoapEnvelop body);

    @Headers({"Content-Type: text/xml", "Accept-Charset: utf-8"})
    @POST("Duty_image_uploder.asmx")
    Call<SoapResponseEnvelope> requestUploadPhoto(@Body SoapEnvelop body);

    @Headers({"Content-Type: text/xml", "Accept-Charset: utf-8"})
    @POST("Driver_Status.asmx")
    Call<SoapResponseEnvelope> requestDriverStatus(@Body SoapEnvelop body);

    @Headers({"Content-Type: text/xml", "Accept-Charset: utf-8"})
    @POST("Get_Special_instruction.asmx")
    Call<SoapResponseEnvelope> requestGetSpecialInstruction(@Body SoapEnvelop body);

    @Headers({"Content-Type: text/xml", "Accept-Charset: utf-8"})
    @POST("ForgotPassword.asmx")
    Call<SoapResponseEnvelope> requestForgetPassword(@Body SoapEnvelop body);

    @Headers({"Content-Type: text/xml", "Accept-Charset: utf-8"})
    @POST("Logout.asmx")
    Call<SoapResponseEnvelope> requestLogout(@Body SoapEnvelop body);

    @Headers({"Content-Type: text/xml", "Accept-Charset: utf-8"})
    @POST("LocationOut.asmx")
    Call<SoapResponseEnvelope> requestLocationOut(@Body SoapEnvelop body);

    @Headers({"Content-Type: text/xml", "Accept-Charset: utf-8"})
    @POST("StartTripStatus.asmx")
    Call<SoapResponseEnvelope> requestStartTripStatus(@Body SoapEnvelop body);

    @Headers({"Content-Type: text/xml", "Accept-Charset: utf-8"})
    @POST("TripStatusUpdate.asmx")
    Call<SoapResponseEnvelope> requestTripStatusUpdate(@Body SoapEnvelop body);

    @Headers({"Content-Type: text/xml", "Accept-Charset: utf-8"})
    @POST("Amenities.asmx")
    Call<SoapResponseEnvelope> requestAmenitiesStatus(@Body SoapEnvelop body);

    @Headers({"Content-Type: text/xml", "Accept-Charset: utf-8"})
    @POST("CustomerSignature.asmx")
    Call<SoapResponseEnvelope> requestCustomerSign(@Body SoapEnvelop body);

    @Headers({"Content-Type: text/xml", "Accept-Charset: utf-8"})
    @POST("Extras.asmx")
    Call<SoapResponseEnvelope> requestExtras(@Body SoapEnvelop body);

    @Headers({"Content-Type: text/xml", "Accept-Charset: utf-8"})
    @POST("TripEnding_service.asmx")
    Call<SoapResponseEnvelope> requestEndTrip(@Body SoapEnvelop body);

    @Headers({"Content-Type: text/xml", "Accept-Charset: utf-8"})
    @POST("get_bill.asmx")
    Call<SoapResponseEnvelope> requestBill(@Body SoapEnvelop body);

    @Headers({"Content-Type: text/xml", "Accept-Charset: utf-8"})
    @POST("SkipPhoto.asmx")
    Call<SoapResponseEnvelope> requestSkipPhoto(@Body SoapEnvelop body);

    @Headers({"Content-Type: text/xml", "Accept-Charset: utf-8"})
    @POST("BookingListForExtras.asmx")
    Call<SoapResponseEnvelope> requestRemainingExtras(@Body SoapEnvelop body);

    @Headers({"Content-Type: text/xml", "Accept-Charset: utf-8"})
    @POST("DriverCameraProb.asmx")
    Call<SoapResponseEnvelope> requestCameraProblem(@Body SoapEnvelop body);

    @Headers({"Content-Type: text/xml", "Accept-Charset: utf-8"})
    @POST("NoAmenitiesBooking.asmx")
    Call<SoapResponseEnvelope> requestRemainingAmenities(@Body SoapEnvelop body);

    @Headers({"Content-Type: text/xml", "Accept-Charset: utf-8"})
    @POST("NoPicBooking.asmx")
    Call<SoapResponseEnvelope> requestRemainingPhotos(@Body SoapEnvelop body);

    @Headers({"Content-Type: text/xml", "Accept-Charset: utf-8"})
    @POST("LocationOutActive.asmx")
    Call<SoapResponseEnvelope> requestCheckLocationOut(@Body SoapEnvelop body);

    @Headers({"Content-Type: text/xml", "Accept-Charset: utf-8"})
    @POST("Call_Me.asmx")
    Call<SoapResponseEnvelope> requestCallME(@Body SoapEnvelop body);

    @Headers({"Content-Type: text/xml", "Accept-Charset: utf-8"})
    @POST("ETR.asmx")
    Call<SoapResponseEnvelope> requestETR(@Body SoapEnvelop body);

    @Headers({"Content-Type: text/xml", "Accept-Charset: utf-8"})
    @POST("Check_photos.asmx")
    Call<SoapResponseEnvelope> requestCheckPhoto(@Body SoapEnvelop body);

    @Headers({"Content-Type: text/xml", "Accept-Charset: utf-8"})
    @POST("TNC_AvailableBooking.asmx")
    Call<SoapResponseEnvelope> requestCheckTNC(@Body SoapEnvelop body);

    @Headers({"Content-Type: text/xml", "Accept-Charset: utf-8"})
    @POST("Update_PickUp.asmx")
    Call<SoapResponseEnvelope> requestUpdateTimeTNC(@Body SoapEnvelop body);

    @Headers({"Content-Type: text/xml", "Accept-Charset: utf-8"})
    @POST("TNC.asmx")
    Call<SoapResponseEnvelope> requestUpdateTimeDateTNC(@Body SoapEnvelop body);

    @Headers({"Content-Type: text/xml", "Accept-Charset: utf-8"})
    @POST("Total_KMS_HRS.asmx")
    Call<SoapResponseEnvelope> requestTotalKmHrs(@Body SoapEnvelop body);

    @Headers({"Content-Type: text/xml", "Accept-Charset: utf-8"})
    @POST("NewApp_LatLong.asmx")
    Call<SoapResponseEnvelope> requestAppLatLong(@Body SoapEnvelop body);

    @Headers({"Content-Type: text/xml", "Accept-Charset: utf-8"})
    @POST("SaveDriversHome.asmx")
    Call<SoapResponseEnvelope> requestHomeLocation(@Body SoapEnvelop body);

    @Headers({"Content-Type: text/xml", "Accept-Charset: utf-8"})
    @POST("DriverDutyStatus.asmx")
    Call<SoapResponseEnvelope> driverDutyStatus(@Body SoapEnvelop body);

    @Headers({"Content-Type: text/xml", "Accept-Charset: utf-8"})
    @POST("TrackMobileStatus.asmx")
    Call<SoapResponseEnvelope> phoneStatus(@Body SoapEnvelop body);

    //************************// not added in lite app till now
    @Headers({"Content-Type: text/xml", "Accept-Charset: utf-8"})
    @POST("DriverAppVersionTrack.asmx")
    Call<SoapResponseEnvelope> versionUpdate(@Body SoapEnvelop body);

    @Headers({"Content-Type: text/xml", "Accept-Charset: utf-8"})
    @POST("ConsumingGtrack.asmx")
    Call<SoapResponseEnvelope> gTrack(@Body SoapEnvelop body);


    //************************// not added in lite app till now
    @Headers({"Content-Type: text/xml", "Accept-Charset: utf-8"})
    @POST("DriverCarChange.asmx")
    Call<SoapResponseEnvelope> refreshLogin(@Body SoapEnvelop body);

    @Headers({"Content-Type: text/xml", "Accept-Charset: utf-8"})
    @POST("geoCage.asmx")
    Call<SoapResponseEnvelope> geoCage(@Body SoapEnvelop body);

    @Headers({"Content-Type: text/xml", "Accept-Charset: utf-8"})
    @POST("driverbehavoiur.asmx")
    Call<SoapResponseEnvelope> driverBehaviour(@Body SoapEnvelop body);

    @Headers({"Content-Type: text/xml", "Accept-Charset: utf-8"})
    @POST("MissingLatLonData.asmx")
    Call<SoapResponseEnvelope> missingData(@Body SoapEnvelop body);

    @Headers({"Content-Type: text/xml", "Accept-Charset: utf-8"})
    @POST("app_running_details.asmx")
    Call<SoapResponseEnvelope> runningDetails(@Body SoapEnvelop body);

    @Headers({"Content-Type: text/xml", "Accept-Charset: utf-8"})
    @POST("EndTrip.asmx")
    Call<SoapResponseEnvelope> endTheTrip(@Body SoapEnvelop body);

    @Headers({"Content-Type: text/xml", "Accept-Charset: utf-8"})
    @POST("SkipOtp.asmx")
    Call<SoapResponseEnvelope> skipOtp(@Body SoapEnvelop body);

    @Headers({"Content-Type: text/xml", "Accept-Charset: utf-8"})
    @POST("LatLonArray.asmx")
    Call<SoapResponseEnvelope> latLon(@Body SoapEnvelop body);

    @Headers({"Content-Type: text/xml", "Accept-Charset: utf-8"})
    @POST("ResendOtp.asmx")
    Call<SoapResponseEnvelope> resend(@Body SoapEnvelop body);
}
