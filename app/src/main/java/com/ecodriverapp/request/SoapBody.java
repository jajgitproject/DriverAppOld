package com.ecodriverapp.request;

import org.simpleframework.xml.Element;
import org.simpleframework.xml.Namespace;
import org.simpleframework.xml.Root;

/**
 * Created by mobulous1 on 1/2/17.
 */

@Root(name = "soap12:Body", strict = false)
public class SoapBody {

    @Element(name = "Login_validate", required = false)
    @Namespace(reference = "http://ecorentacar.Loginbooking/")
    private SoapRequestData loginRequestData;
    @Element(name = "Booking_info", required = false)
    @Namespace(reference = "http://ecorentacar.BookingInformation/")
    private SoapRequestData bookingRequestData;
    @Element(name = "Image_upload", required = false)
    @Namespace(reference = "http://ecorentacar.DriverStatus/")
    private SoapRequestData imageUploadData;
    @Element(name = "Update_Driver_Status", required = false)
    @Namespace(reference = "http://ecorentacar.DriverStatus/")
    private SoapRequestData driverStatusData;
    @Element(name = "Special_Instruction", required = false)
    @Namespace(reference = "http://ecorentacar.Specialinstrution/")
    private SoapRequestData specialInstructionData;
    @Element(name = "Forgot_Password", required = false)
    @Namespace(reference = "http://ecorentacar.Forgot_Password/")
    private SoapRequestData forgotPasswordData;
    @Element(name = "Log_out", required = false)
    @Namespace(reference = "http://ecorentacar.Logout/")
    private SoapRequestData logOutData;
    @Element(name = "UpdateLocationOutStatus", required = false)
    @Namespace(reference = "http://ecorentacar.LocationOut/")
    private SoapRequestData locationOutData;
    @Element(name = "Amenities_Status", required = false)
    @Namespace(reference = "http://ecorentacar.Amenities/")
    private SoapRequestData amenitiesData;
    @Element(name = "UpdateTripStatus", required = false)
    @Namespace(reference = "http://ecorentacar.TripStatus/")
    private SoapRequestData UpdateTripStatus;
    @Element(name = "StartTripReading", required = false)
    @Namespace(reference = "http://ecorentacar.StartTrip/")
    private SoapRequestData startTripStatus;
    @Element(name = "Signature_upload", required = false)
    @Namespace(reference = "http://ecorentacar.CustomerSignature/")
    private CustomerSignature Signature_upload;
    @Element(name = "Extras_Upload", required = false)
    @Namespace(reference = "http://ecorentacar.Extras/")
    private SoapRequestData Extras_Upload;
    @Element(name = "End_Trip", required = false)
    @Namespace(reference = "http://ecorentacar.End_the_Trip/")
    private EndTrip End_Trip;
    @Element(name = "Get_Customer_Bill", required = false)
    @Namespace(reference = "http://ecorentacar.GetBill/")
    private SoapRequestData Get_Customer_Bill;
    @Element(name = "Skip_Photo", required = false)
    @Namespace(reference = "http://ecorentacar.Skip_Photo/")
    private SoapRequestData Skip_Photo;
    @Element(name = "Driver_Camera_Prob", required = false)
    @Namespace(reference = "http://ecorentacar.DriverCameraProb/")
    private SoapRequestData requestCameraProblem;
    @Element(name = "No_Amenities_Booking", required = false)
    @Namespace(reference = "http://ecorentacar.NoAmenitiesBooking/")
    private SoapRequestData requestRemainingAmenities;
    @Element(name = "No_Pic_Booking_info", required = false)
    @Namespace(reference = "http://ecorentacar.NoPicBooking/")
    private SoapRequestData requestRemainingPhotos;
    @Element(name = "Location_Out_Status", required = false)
    @Namespace(reference = "http://ecorentacar.LocationOutTwoHour/")
    private SoapRequestData locationOutTwoHour;
    @Element(name = "CallMe_Status", required = false)
    @Namespace(reference = "http://ecorentacar.CallMe/")
    private SoapRequestData callMe;
    @Element(name = "ETR_Status", required = false)
    @Namespace(reference = "http://ecorentacar.ETR/")
    private SoapRequestData etr;
    @Element(name = "Check_photos_upload", required = false)
    @Namespace(reference = "http://ecorentacar.PhotsCheck/")
    private SoapRequestData photosCheck;
    @Element(name = "TNC_Status", required = false)
    @Namespace(reference = "http://ecorentacar.TNCBooking/")
    private SoapRequestData tncStatus;
    @Element(name = "Update_Time", required = false)
    @Namespace(reference = "http://ecorentacar.UpdatePickup/")
    private SoapRequestData updatePickup;
    @Element(name = "TNC_CreateBooking", required = false)
    @Namespace(reference = "http://ecorentacar.TNC/")
    private SoapRequestData tncCreateBooking;
    @Element(name = "TotalKMS_Time", required = false)
    @Namespace(reference = "http://ecorentacar.TotalKMS/")
    private SoapRequestData totalKMS;
    @Element(name = "Upload_latlon", required = false)
    @Namespace(reference = "http://ecorentacar.NewAppLatLong/")
    private SoapRequestData uploadLatLon;

    public void setMapUpload(SoapRequestData mapUpload) {
        this.mapUpload = mapUpload;
    }

    @Element(name = "Map_upload", required = false)
    @Namespace(reference = "http://ecorentacar.GoogleMap/")
    private SoapRequestData mapUpload;

    public void setSaveHomeRequest(SoapRequestData saveHomeRequest) {
        this.saveHomeRequest = saveHomeRequest;
    }

    @Element(name = "Save_Driver_Home", required = false)
    @Namespace(reference = "http://ecorentacar.DriverHome/")
    private SoapRequestData saveHomeRequest;

    public void setBookingStatus(SoapRequestData bookingStatus) {
        this.bookingStatus = bookingStatus;
    }

    @Element(name = "Booking_status", required = false)
    @Namespace(reference = "http://ecorentacar.BookingStatus/")
    private SoapRequestData bookingStatus;

    public void setPhoneStatus(SoapRequestData phoneStatus) {
        this.phoneStatus = phoneStatus;
    }

    @Element(name = "Save_Driver_PhoneStatus", required = false)
    @Namespace(reference = "http://ecorentacar.TrackPhoneStats/")
    private SoapRequestData phoneStatus;

    public void setVersion(SoapRequestData version) {
        this.version = version;
    }

    @Element(name = "App_Version", required = false)
    @Namespace(reference = "http://ecorentacar.AppVersion/")
    private SoapRequestData version;

    public void setSendData(SoapRequestData sendData) {
        this.sendData = sendData;
    }

    @Element(name = "SendData", required = false)
    @Namespace(reference = "http://ecorentacar.Gtrack/")
    private SoapRequestData sendData;

    public void setRefreshLogin(SoapRequestData refreshLogin) {
        RefreshLogin = refreshLogin;
    }

    @Element(name = "Driver_Car_Validate", required = false)
    @Namespace(reference = "http://ecorentacar.RefreshLogin/")
    private SoapRequestData RefreshLogin;


    public void setGeoCage(SoapRequestData geoCage) {
        this.geoCage = geoCage;
    }

    @Element(name = "geoCage", required = false)
    @Namespace(reference = "http://ecorentacar.Gtrack/")
    private SoapRequestData geoCage;

    public void setDriver_behaviour(SoapRequestData driver_behaviour) {
        this.driver_behaviour = driver_behaviour;
    }

    public void setMissing_data(SoapRequestData missing_data) {
        this.missing_data = missing_data;
    }

    @Element(name = "updateDriverBehavoiur", required = false)
    @Namespace(reference = "http://ecorentacar.DriverBehaviour/")
    private SoapRequestData driver_behaviour;

    @Element(name = "Upload_Missinglatlon", required = false)
    @Namespace(reference = "http://ecorentacar.MissingAppLatLong/")
    private SoapRequestData missing_data;

    @Element(name = "AppRunningDetails", required = false)
    @Namespace(reference = "http://ecorentacar.App-Running-Details/")
    private SoapRequestData appRunningDetails;

    public void setSkip_OTP(SoapRequestData skip_OTP) {
        Skip_OTP = skip_OTP;
    }

    @Element(name = "Skip_OTP", required = false)
    @Namespace(reference = "http://tempuri.org/")
    private SoapRequestData Skip_OTP;

    @Element(name = "SaveLatLonArray", required = false)
    @Namespace(reference = "http://tempuri.org/")
    private LatLon SaveLatLonArray;

    public SoapRequestData getResendOtp() {
        return ResendOtp;
    }

    public void setResendOtp(SoapRequestData resendOtp) {
        ResendOtp = resendOtp;
    }

    @Element(name = "ResendOtp", required = false)
    @Namespace(reference = "http://tempuri.org/")
    private SoapRequestData ResendOtp;

    public SoapRequestData getUploadLatLon() {
        return uploadLatLon;
    }

    public void setLatLonArray(LatLon array) {
        this.SaveLatLonArray = array;
    }

    public void setUploadLatLon(SoapRequestData uploadLatLon) {
        this.uploadLatLon = uploadLatLon;
    }

    public SoapRequestData getTncStatus() {
        return tncStatus;
    }

    public void setTncStatus(SoapRequestData tncStatus) {
        this.tncStatus = tncStatus;
    }

    public SoapRequestData getUpdatePickup() {
        return updatePickup;
    }

    public void setUpdatePickup(SoapRequestData updatePickup) {
        this.updatePickup = updatePickup;
    }

    public SoapRequestData getTncCreateBooking() {
        return tncCreateBooking;
    }

    public void setTncCreateBooking(SoapRequestData tncCreateBooking) {
        this.tncCreateBooking = tncCreateBooking;
    }

    public SoapRequestData getTotalKMS() {
        return totalKMS;
    }

    public void setTotalKMS(SoapRequestData totalKMS) {
        this.totalKMS = totalKMS;
    }

    public SoapRequestData getPhotosCheck() {
        return photosCheck;
    }

    public void setPhotosCheck(SoapRequestData photosCheck) {
        this.photosCheck = photosCheck;
    }

    public SoapRequestData getLocationOutTwoHour() {
        return locationOutTwoHour;
    }

    public void setLocationOutTwoHour(SoapRequestData locationOutTwoHour) {
        this.locationOutTwoHour = locationOutTwoHour;
    }

    public SoapRequestData getCallMe() {
        return callMe;
    }

    public void setCallMe(SoapRequestData callMe) {
        this.callMe = callMe;
    }

    public SoapRequestData getEtr() {
        return etr;
    }

    public void setEtr(SoapRequestData etr) {
        this.etr = etr;
    }

    public SoapRequestData getRequestRemainingAmenities() {
        return requestRemainingAmenities;
    }

    public void setRequestRemainingAmenities(SoapRequestData requestRemainingAmenities) {
        this.requestRemainingAmenities = requestRemainingAmenities;
    }

    public SoapRequestData getRequestRemainingPhotos() {
        return requestRemainingPhotos;
    }

    public void setRequestRemainingPhotos(SoapRequestData requestRemainingPhotos) {
        this.requestRemainingPhotos = requestRemainingPhotos;
    }

    public SoapRequestData getRequestCameraProblem() {
        return requestCameraProblem;
    }

    public void setRequestCameraProblem(SoapRequestData requestCameraProblem) {
        this.requestCameraProblem = requestCameraProblem;
    }

    public SoapRequestData getSkip_Photo() {
        return Skip_Photo;
    }

    public void setSkip_Photo(SoapRequestData skip_Photo) {
        Skip_Photo = skip_Photo;
    }

    public void setGet_Customer_Bill(SoapRequestData get_Customer_Bill) {
        Get_Customer_Bill = get_Customer_Bill;
    }

    public void setExtras_Upload(SoapRequestData extras_Upload) {
        Extras_Upload = extras_Upload;
    }

    public void setEndTrip(EndTrip endTrip) {
        End_Trip = endTrip;
    }

    public void setCustomerSignature(CustomerSignature Signature_upload) {
        this.Signature_upload = Signature_upload;
    }

    public void setStartTripStatus(SoapRequestData startTripStatus) {
        this.startTripStatus = startTripStatus;
    }

    public void setAmenitiesData(SoapRequestData amenitiesData) {
        this.amenitiesData = amenitiesData;
    }

    public void setUpdateTripStatusData(SoapRequestData UpdateTripStatus) {
        this.UpdateTripStatus = UpdateTripStatus;
    }

    public void setLocationOutData(SoapRequestData locationOutData) {
        this.locationOutData = locationOutData;
    }

    public void setLogOutData(SoapRequestData logOutData) {
        this.logOutData = logOutData;
    }

    public void setForgotPasswordData(SoapRequestData forgotPasswordData) {
        this.forgotPasswordData = forgotPasswordData;
    }

    public void setSpecialInstructionData(SoapRequestData specialInstructionData) {
        this.specialInstructionData = specialInstructionData;
    }

    public void setDriverStatusData(SoapRequestData driverStatusData) {
        this.driverStatusData = driverStatusData;
    }

    public void setImageUploadData(SoapRequestData imageUploadData) {
        this.imageUploadData = imageUploadData;
    }

    public void setBookingRequestData(SoapRequestData bookingRequestData) {
        this.bookingRequestData = bookingRequestData;
    }

    public void setData(SoapRequestData loginRequestData) {
        this.loginRequestData = loginRequestData;
    }

    public void setAppRunningDetails(SoapRequestData appRunningDetails) {
        this.appRunningDetails = appRunningDetails;
    }
}
