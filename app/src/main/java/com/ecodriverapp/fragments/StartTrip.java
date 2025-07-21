package com.ecodriverapp.fragments;

import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.location.Location;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.Handler;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import com.ecodriverapp.BuildConfig;
import com.ecodriverapp.R;
import com.ecodriverapp.callbacks.HomeTitleChangeListener;
import com.ecodriverapp.callbacks.MyLocationListener;
import com.ecodriverapp.databaseHandler.DatabaseHandler;
import com.ecodriverapp.network.ClientConnection;
import com.ecodriverapp.network.ClientService;
import com.ecodriverapp.request.SoapBody;
import com.ecodriverapp.request.SoapEnvelop;
import com.ecodriverapp.request.SoapRequestData;
import com.ecodriverapp.response.Duty;
import com.ecodriverapp.response.SoapResponseEnvelope;
import com.ecodriverapp.sharedprefrences.SPreferenceKey;
import com.ecodriverapp.sharedprefrences.SharedPreferenceWriter;
import com.ecodriverapp.utils.LocationUtils;
import com.ecodriverapp.utils.ProgressHUD;
import com.ecodriverapp.utils.UploadImage;
import com.google.firebase.analytics.FirebaseAnalytics;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

//import com.ecodriverapp.utils.LocationUtils;

/**
 * A simple {@link Fragment} subclass.
 * Activities that contain this fragment must implement the
 * {@link StartTrip} interface
 * to handle interaction events.
 * Use the {@link StartTrip#newInstance} factory method to
 * create an instance of this fragment.
 */
public class StartTrip extends Fragment implements View.OnClickListener, MyLocationListener {
    // TODO: Rename parameter arguments, choose names that match
    // the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";
    private static final String ARG_PARAM3 = "param3";
    private static final String ARG_PARAM4 = "param4";
    private Duty duty;

    // TODO: Rename and change types of parameters
    private String reading;
    private String booking_id;

    private HomeTitleChangeListener mListener;
    private Location myLocation;
    private DatabaseHandler db;
    private Duty d;
    private CountDownTimer countDownTimer;
    private long timeLeftInMillis;

    public StartTrip() {
        // Required empty public constructor
    }

    /**
     * Use this factory method to create a new instance of
     * this fragment using the provided parameters.
     *
     * @param param1 Parameter 1.
     * @param param2 Parameter 2.
     * @return A new instance of fragment StartTrip.
     */
    // TODO: Rename and change types and number of parameters
    public static StartTrip newInstance(String param1, String param2) {
        StartTrip fragment = new StartTrip();
        Bundle args = new Bundle();
        args.putString(ARG_PARAM1, param1);
        args.putString(ARG_PARAM2, param2);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            reading = getArguments().getString(ARG_PARAM1);
            booking_id = getArguments().getString(ARG_PARAM2);
        } else {
            booking_id = SharedPreferenceWriter.getInstance(getActivity()).getString(SPreferenceKey.BOOKING_ID);
        }
        UploadImage.getInstance().uploadPhotos(booking_id, getActivity());

    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View rootView = inflater.inflate(R.layout.fragment_trip, container, false);
        db = new DatabaseHandler(getActivity());
        d = db.getDuty(booking_id);
        ((TextView) rootView.findViewById(R.id.txt_last_reading)).setText(String.format("%s %s", getString(R.string.last_meter_reading), d.getMeterReading()));
        rootView.findViewById(R.id.btn_no_show).setOnClickListener(this);
        rootView.findViewById(R.id.btn_start_trip).setOnClickListener(this);
        SharedPreferenceWriter.getInstance(getActivity()).writeStringValue(SPreferenceKey.OTP,d.getStartOtp());

        return rootView;
    }


    public void getDistance(View view, String meterReading) {

        final Duty duty = new DatabaseHandler(getActivity()).getDuty(booking_id);


        if (myLocation != null && duty.getGarageLat() != null && duty.getGarageLon() != null) {


            Thread thread = new Thread(new Runnable() {
                @Override
                public void run() {
                    try {

                        URL url = new URL("https://maps.googleapis.com/maps/api/distancematrix/json?units=metric&origins=" + myLocation.getLatitude() + "," + myLocation.getLongitude() + "&destinations=" + duty.getGarageLat() + "," + duty.getGarageLon() + "&key=" + BuildConfig.MAP_KEY);
                        final HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                        conn.setRequestMethod("POST");

                        BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream(), "UTF-8"));
//                    InputStream in = new BufferedInputStream(conn.getInputStream());

                        String result = "";


                        String str;
                        while ((str = br.readLine()) != null) {
                            result += str;
                        }
//                    response = IOUtils.toString(in, "UTF-8");
//                    response = result;

                        JSONObject jsonObject = new JSONObject(result);
                        JSONArray array_destination = jsonObject.getJSONArray("destination_addresses");
                        JSONArray array_origins = jsonObject.getJSONArray("origin_addresses");
                        JSONArray rows = jsonObject.getJSONArray("rows");
                        JSONArray elements = rows.getJSONObject(0).getJSONArray("elements");
                        JSONObject distance = elements.getJSONObject(0).getJSONObject("distance");
                        JSONObject duration = elements.getJSONObject(0).getJSONObject("duration");
                        String total_distance = "1";
                        String address = "1";

                        if (distance.getInt("value") > 1000) {
                            total_distance = String.valueOf(distance.getInt("value") / 1000);
                        }

                        address = array_origins.getString(0);
                        Log.e("DISTANCE", total_distance);
                        serviceStartTrip(view, meterReading, address, total_distance);

                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            });
            thread.start();
            try {
                thread.join();
            } catch (InterruptedException e) {
                e.printStackTrace();
            }

        } else {
            Toast.makeText(getActivity(), "Something went wrong, Please try again!", Toast.LENGTH_SHORT).show();
        }

    }


    // TODO: Rename method, update argument and hook method into UI event

    @Override
    public void onAttach(Context context) {
        super.onAttach(context);
        if (context instanceof HomeTitleChangeListener) {
            mListener = (HomeTitleChangeListener) context;
        } else {
            throw new RuntimeException(context.toString()
                    + " must implement HomeTitleChangeListener");
        }
    }

    @Override
    public void onDetach() {
        mListener = null;

        super.onDetach();
    }

    @Override
    public void onResume() {
        mListener.onFragmentLoad("Start Trip", this);
        super.onResume();
    }

    @Override
    public void onPause() {
        mListener.onFragmentLoad("Start Trip", null);
        super.onPause();
    }

    /**
     * This interface must be implemented by activities that contain this
     * fragment to allow an interaction in this fragment to be communicated
     * to the activity and potentially other fragments contained in that
     * activity.
     * <p>
     * See the Android Training lesson <a href=
     * "http://developer.android.com/training/basics/fragments/communicating.html"
     * >Communicating with Other Fragments</a> for more information.
     */
    private void transactFragment(Fragment fragment) {
        SharedPreferenceWriter.getInstance(getActivity()).writeStringValue(SPreferenceKey.FRAGMENT, fragment.getClass().getSimpleName());
        FragmentManager fm = getActivity().getSupportFragmentManager();
        FragmentTransaction ft = fm.beginTransaction();
        ft.replace(R.id.container, fragment);
        ft.addToBackStack("from_welcome");
        ft.setTransition(FragmentTransaction.TRANSIT_FRAGMENT_OPEN);
        ft.commitAllowingStateLoss();
    }

    @Override
    public void onClick(View v) {

        switch (v.getId()) {
            case R.id.btn_no_show:
                transactFragment(NoShow.newInstance(reading, booking_id));
                break;
            case R.id.btn_start_trip:
                if (!ClientConnection.getInstance().isNetworkAvailable(getActivity())) {
                    android.widget.Toast.makeText(getActivity(), "Please check your internet connection", Toast.LENGTH_SHORT).show();
                    return;
                }
                if (myLocation == null || myLocation.getLatitude() == 0.0) {
                    android.widget.Toast.makeText(getActivity(), "Please check your location service", Toast.LENGTH_SHORT).show();
                    return;
                }
                if (!((EditText) v.getRootView().findViewById(R.id.edt_meter_reading)).getText().toString().isEmpty()) {
                    if (d.getMeterReading() < Integer.parseInt(((EditText) v.getRootView().findViewById(R.id.edt_meter_reading)).getText().toString())) {
                        db.close();
                        if (d.isStartOTP()) {
                            dialogOTP(v.getRootView(), ((EditText) v.getRootView().findViewById(R.id.edt_meter_reading)).getText().toString());
                        } else {
                            dialogWindow(v.getRootView(), ((EditText) v.getRootView().findViewById(R.id.edt_meter_reading)).getText().toString());

                        }
                    } else {
                        Toast.makeText(getActivity(), "Please enter correct meter reading", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(getActivity(), "Please enter meter reading", Toast.LENGTH_SHORT).show();
                }
                break;
            default:
                break;
        }

    }

    public static String getDate(long milliSeconds) {
        // Create a DateFormatter object for displaying date in specified format.
        SimpleDateFormat formatter = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale.getDefault());

        // Create a calendar object that will convert the date and time value in milliseconds to date.
        Calendar calendar = Calendar.getInstance();
        calendar.setTimeInMillis(milliSeconds);
        return formatter.format(calendar.getTime());
    }

    private void serviceStartTrip(View view, final String meter_reading, String address, String distance) throws Exception {
        if (!ClientConnection.getInstance().isNetworkAvailable(getActivity())) {
            Toast.makeText(getActivity(), "Please check your internet connection", Toast.LENGTH_SHORT).show();
            ProgressHUD.cancelDialog();
            return;
        }
        if (myLocation == null) {
            Toast.makeText(getActivity(), "Please wait for GPS initialization & Retry!", Toast.LENGTH_SHORT).show();
            ProgressHUD.cancelDialog();
            return;
        }


        SoapEnvelop envelope = new SoapEnvelop();
        final SharedPreferenceWriter writer = SharedPreferenceWriter.getInstance(getActivity());

        SoapBody body = new SoapBody();

        SoapRequestData data = new SoapRequestData();
        data.setToken(writer.getString(SPreferenceKey.TOKEN));
        data.setBookingNo(booking_id);


        data.setSatrtGpsKM(distance);
        data.setGaragestartKM(distance);

        data.setStart_trip_lat(String.valueOf(myLocation.getLatitude()));
        data.setStart_trip_lon(String.valueOf(myLocation.getLongitude()));

        data.setMeterreading(((EditText) view.getRootView().findViewById(R.id.edt_meter_reading)).getText().toString());
        data.setAddress(address);
        data.setLoctoreachedKM(calculateDistanceFromReach());
        data.setActual_time(getDate(myLocation.getTime()));


        SharedPreferenceWriter.getInstance(getActivity()).writeStringValue(SPreferenceKey.PICKUP_LAT, String.valueOf(myLocation.getLatitude()));
        SharedPreferenceWriter.getInstance(getActivity()).writeStringValue(SPreferenceKey.PICKUP_LNG, String.valueOf(myLocation.getLongitude()));

        body.setStartTripStatus(data);
        envelope.setBody(body);

        ClientService service = ClientConnection.getInstance().createService(HttpLoggingInterceptor.Level.NONE);
        service.requestStartTripStatus(envelope).enqueue(new Callback<SoapResponseEnvelope>() {
            @Override
            public void onResponse(Call<SoapResponseEnvelope> call, Response<SoapResponseEnvelope> response) {
                if (response != null && response.body() != null && response.body().getBody() != null && response.body().getBody().getStartTripData() != null && response.body().getBody().getStartTripData().getStartTripResultData() != null) {
                    if (response.isSuccessful() && response.body().getBody().getStartTripData().getStartTripResultData().getStatus() != null && response.body().getBody().getStartTripData().getStartTripResultData().getStatus().equalsIgnoreCase("SUCCESS") && response.body().getBody().getStartTripData().getStartTripResultData().getRequestkey().equalsIgnoreCase("StartTripReading")) {

                        if (distance != null && !distance.trim().equalsIgnoreCase("")) {

                            float f = Float.parseFloat(distance);
                            int d = Math.round(f);
                            new DatabaseHandler(getActivity()).updateDistanceReading(d, booking_id);
                            Log.e(" Garage Distance", distance);
                        }
                        SharedPreferenceWriter.getInstance(getActivity()).writeLongValue(SPreferenceKey.OTP_EXPIRE_TIME,0);
                        SharedPreferenceWriter.getInstance(getActivity()).writeStringValue(SPreferenceKey.TRIP_STATUS, "StartTrip");
                        SharedPreferenceWriter.getInstance(getActivity()).writeStringValue(SPreferenceKey.ADDRESS, address);
                        SharedPreferenceWriter.getInstance(getActivity()).writeBooleanValue(SPreferenceKey.PATH_RECORDING, true);
                        SharedPreferenceWriter.getInstance(getActivity()).writeBooleanValue(SPreferenceKey.GTRACK, new DatabaseHandler(getActivity()).getGtrack(booking_id));
                        SharedPreferenceWriter.getInstance(getActivity()).writeLongValue(SPreferenceKey.INTERVAL, System.currentTimeMillis());
                        SharedPreferenceWriter.getInstance(getActivity()).writeBooleanValue(SPreferenceKey.TRAVELLED, true);
                        new DatabaseHandler(getActivity()).updateLocationOutDistance(response.body().getBody().getStartTripData().getStartTripResultData().getFromGarageKM(), booking_id);
                        Toast.makeText(getActivity(), response.body().getBody().getStartTripData().getStartTripResultData().getMessage(), Toast.LENGTH_SHORT).show();
                        try {
                            callGTrackService(booking_id, "StartTrip");
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                        new DatabaseHandler(getActivity()).updateMeterReading(meter_reading, booking_id);
                        new DatabaseHandler(getActivity()).insertTripData(0, booking_id, myLocation.getLatitude(), myLocation.getLongitude());
                        getActivity().getSupportFragmentManager().popBackStack(null, FragmentManager.POP_BACK_STACK_INCLUSIVE);
                        transactFragment(TripOnGoing.newInstance(reading, booking_id));
                        new DatabaseHandler(getActivity()).deleteRecordedReach(booking_id);
                        FirebaseAnalytics mFirebaseAnalytics = FirebaseAnalytics.getInstance(getActivity());
                        Bundle fBundle = new Bundle();
                        fBundle.putString(FirebaseAnalytics.Param.ITEM_ID, "startTrip");
                        fBundle.putString(FirebaseAnalytics.Param.ITEM_NAME, booking_id);
                        fBundle.putString(FirebaseAnalytics.Param.CONTENT_TYPE, "text");
                        mFirebaseAnalytics.logEvent(FirebaseAnalytics.Event.SELECT_CONTENT, fBundle);
                        ProgressHUD.cancelDialog();
                    } else {
                        ProgressHUD.cancelDialog();
                        Toast.makeText(getActivity(), response.body().getBody().getStartTripData().getStartTripResultData().getMessage(), Toast.LENGTH_SHORT).show();
                    }

                } else {
                    ProgressHUD.cancelDialog();
                    Toast.makeText(getActivity(), "Something went wrong, Please try again", Toast.LENGTH_SHORT).show();
                }
                ProgressHUD.cancelDialog();
            }

            @Override
            public void onFailure(Call<SoapResponseEnvelope> call, Throwable t) {
                ProgressHUD.cancelDialog();
                Toast.makeText(getActivity(), "Something went wrong, Please try again", Toast.LENGTH_SHORT).show();

            }


        });


    }

    private void callGTrackService(String booking_no, String status) throws Exception {
        SoapEnvelop envelope = new SoapEnvelop();
        SoapBody body = new SoapBody();
        SoapRequestData data = new SoapRequestData();
        data.setToken(SharedPreferenceWriter.getInstance(getActivity()).getString(SPreferenceKey.TOKEN));
        data.setBookingNo(booking_no);
        data.setTripstatus(status);
        body.setSendData(data);
        envelope.setBody(body);
        ClientService service = ClientConnection.getInstance().createService(HttpLoggingInterceptor.Level.NONE);


        service.gTrack(envelope).enqueue(new Callback<SoapResponseEnvelope>() {
            @Override
            public void onResponse(Call<SoapResponseEnvelope> call, Response<SoapResponseEnvelope> response) {


            }

            @Override
            public void onFailure(Call<SoapResponseEnvelope> call, Throwable t) {


            }
        });
    }

    public void dialogWindow(final View rootView, final String meter_reading) {

        final Dialog dialog = new Dialog(getActivity(), R.style.MyDialogTheme);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.dialog_trip);
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.parseColor("#00000000")));
        dialog.setCancelable(false);
        dialog.findViewById(R.id.btn_no).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
            }
        });
        dialog.findViewById(R.id.btn_yes).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (!ClientConnection.getInstance().isNetworkAvailable(getActivity())) {
                    android.widget.Toast.makeText(getActivity(), "Please check your internet connection", Toast.LENGTH_SHORT).show();
                    return;
                }
                if (myLocation == null || myLocation.getLatitude() == 0.0) {
                    android.widget.Toast.makeText(getActivity(), "Please check your location service", Toast.LENGTH_SHORT).show();
                    return;
                }
                dialog.dismiss();
                new Handler().postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        ProgressHUD.showDialog(getActivity(), getString(R.string.please_wait), true, true).show();
                        try {
                            getDistance(rootView, meter_reading);
                        } catch (Exception e) {
                            ProgressHUD.cancelDialog();
                            Toast.makeText(getActivity(), "Please try again!", Toast.LENGTH_SHORT).show();
                            e.printStackTrace();
                        }
                    }
                }, 500);


            }
        });

        dialog.show();
    }

    public void dialogOTP(final View rootView, final String meter_reading) {

        final Dialog dialog = new Dialog(getActivity(), R.style.MyDialogTheme);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.start_otp);
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.parseColor("#00000000")));
        dialog.setCancelable(false);
        ((TextView) dialog.findViewById(R.id.otp_title)).setText(R.string.start_otp);
        dialog.findViewById(R.id.btn_skip_otp).setVisibility(View.GONE);
        final EditText otp = dialog.findViewById(R.id.edt_otp);
        final TextView timer = dialog.findViewById(R.id.tv_timer);
        dialog.findViewById(R.id.btn_submit).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                if (otp.getText().toString().trim().equalsIgnoreCase(SharedPreferenceWriter.getInstance(getActivity()).getString(SPreferenceKey.OTP))) {
                    dialog.dismiss();
                    dialogWindow(rootView, meter_reading);
                } else {
                    otp.setText("");
                    Toast.makeText(getActivity(), "Please enter the correct OTP", Toast.LENGTH_SHORT).show();
                }
            }
        });

        dialog.findViewById(R.id.btn_skip_otp).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                try {
                    ProgressHUD.showDialog(getActivity(), getString(R.string.please_wait), true, true).show();
                    serviceSkipOtp(rootView, meter_reading);
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            }
        });

        dialog.findViewById(R.id.btn_resend).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                try {
                    ProgressHUD.showDialog(getActivity(), getString(R.string.please_wait), true, true).show();
                    serviceResendOtp(timer,otp, dialog.findViewById(R.id.btn_submit));
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            }
        });
        startOtpTimer(timer,otp, dialog.findViewById(R.id.btn_submit));

        dialog.show();
    }


    @Override
    public void onLocationUpdate(Location location) {
        this.myLocation = location;
        if (location != null) {
            new DatabaseHandler(getActivity()).recordReach(booking_id, location.getLatitude(), location.getLongitude(), "0");
        }
    }

    private String calculateDistanceFromReach() {
        if (!ClientConnection.getInstance().isNetworkAvailable(getActivity())) {
            Toast.makeText(getActivity(), "Please check your internet connection", Toast.LENGTH_SHORT).show();
            return "0";
        }
        double km;
        DatabaseHandler handler = new DatabaseHandler(getActivity());
        ArrayList<Duty> arrayList = handler.getRecodedReach(booking_id);

        float result = 0;
        float[] resultList = new float[1];
        for (int k = 0; k < arrayList.size() - 1; k++) {
            Location.distanceBetween(Double.parseDouble(arrayList.get(k).getService_location_lat()), Double.parseDouble(arrayList.get(k).getService_location_long()), Double.parseDouble(arrayList.get(k + 1).getService_location_lat()), Double.parseDouble(arrayList.get(k + 1).getService_location_long()), resultList);
            result = result + resultList[0];

        }


//        Toast.makeText(getActivity(), String.valueOf(result), Toast.LENGTH_LONG).show();
        handler.close();


        km = result / 1000;
        DecimalFormat formatter = new DecimalFormat("#0.00");

        Log.e("Distance", String.valueOf(km));
        return formatter.format(km);
    }

    private void serviceResendOtp(TextView timer, EditText editOtp, Button submit) throws Exception {
        if (!ClientConnection.getInstance().isNetworkAvailable(getActivity())) {
            Toast.makeText(getActivity(), "Please check your internet connection", Toast.LENGTH_SHORT).show();
            ProgressHUD.cancelDialog();
            return;
        }
        if (myLocation == null) {
            Toast.makeText(getActivity(), "Please wait for GPS initialization & Retry!", Toast.LENGTH_SHORT).show();
            ProgressHUD.cancelDialog();
            return;
        }

        SoapEnvelop envelope = new SoapEnvelop();
        SoapBody body = new SoapBody();
        SoapRequestData data = new SoapRequestData();
        data.setToken(SharedPreferenceWriter.getInstance(getActivity()).getString(SPreferenceKey.TOKEN));
        data.setBookingNo(booking_id);
        data.setType("StartTrip");
        body.setResendOtp(data);
        envelope.setBody(body);
        ClientService service = ClientConnection.getInstance().createService(HttpLoggingInterceptor.Level.NONE);


        service.resend(envelope).enqueue(new Callback<SoapResponseEnvelope>() {
            @Override
            public void onResponse(Call<SoapResponseEnvelope> call, Response<SoapResponseEnvelope> response) {
                ProgressHUD.cancelDialog();
                if (response != null && response.body() != null
                        && response.body().getBody() != null
                        && response.body().getBody().getResendOtpResponse() != null
                        && response.body().getBody().getResendOtpResponse().getResendOtpResult() != null) {
                    if (response.isSuccessful()
                            && response.body().getBody().getResendOtpResponse().getResendOtpResult().getStatus() != null
                            && response.body().getBody().getResendOtpResponse().getResendOtpResult().getStatus().equalsIgnoreCase("SUCCESS")
                            && response.body().getBody().getResendOtpResponse().getResendOtpResult().getRequestkey().equalsIgnoreCase("ResendOtp")) {
                        ProgressHUD.cancelDialog();
                        Toast.makeText(getActivity(),  response.body().getBody().getResendOtpResponse().getResendOtpResult().getMessage(), Toast.LENGTH_SHORT).show();
                        SharedPreferenceWriter.getInstance(getActivity()).writeStringValue(SPreferenceKey.OTP, response.body().getBody().getResendOtpResponse().getResendOtpResult().getOtp());

                        String time = response.body().getBody().getResendOtpResponse().getResendOtpResult().getExpireTimeInMinutes();
                        if (time != null && !time.isEmpty()) {
                            SharedPreferenceWriter.getInstance(getActivity()).writeLongValue(SPreferenceKey.OTP_EXPIRE_TIME, TimeUnit.MINUTES.toMillis(Long.parseLong(time))+myLocation.getTime());
                        } else {
                            SharedPreferenceWriter.getInstance(getActivity()).writeLongValue(SPreferenceKey.OTP_EXPIRE_TIME, 0);
                        }

                        editOtp.setEnabled(true);
                        submit.setEnabled(true);
                        startOtpTimer(timer, editOtp, submit);


                    } else {
                        ProgressHUD.cancelDialog();
                        Toast.makeText(getActivity(), "Something went wrong, Please try again", Toast.LENGTH_SHORT).show();

                    }
                }
            }

            @Override
            public void onFailure(Call<SoapResponseEnvelope> call, Throwable t) {

                ProgressHUD.cancelDialog();
                Toast.makeText(getActivity(), "Something went wrong, Please try again", Toast.LENGTH_SHORT).show();

            }
        });
    }

    private void serviceSkipOtp(final View rootView, final String meter_reading) throws Exception {
        if (!ClientConnection.getInstance().isNetworkAvailable(getActivity())) {
            Toast.makeText(getActivity(), "Please check your internet connection", Toast.LENGTH_SHORT).show();
            ProgressHUD.cancelDialog();
            return;
        }
        if (myLocation == null) {
            Toast.makeText(getActivity(), "Please wait for GPS initialization & Retry!", Toast.LENGTH_SHORT).show();
            ProgressHUD.cancelDialog();
            return;
        }

        SoapEnvelop envelope = new SoapEnvelop();
        SoapBody body = new SoapBody();
        SoapRequestData data = new SoapRequestData();
        data.setToken(SharedPreferenceWriter.getInstance(getActivity()).getString(SPreferenceKey.TOKEN));
        data.setBookingNo(booking_id);
        data.setTripstatus("StartTrip");
        data.setActual_time(getDate(myLocation.getTime()));
        body.setSkip_OTP(data);
        envelope.setBody(body);
        ClientService service = ClientConnection.getInstance().createService(HttpLoggingInterceptor.Level.NONE);


        service.skipOtp(envelope).enqueue(new Callback<SoapResponseEnvelope>() {
            @Override
            public void onResponse(Call<SoapResponseEnvelope> call, Response<SoapResponseEnvelope> response) {
                if (response != null && response.body() != null
                        && response.body().getBody() != null
                        && response.body().getBody().getSkip_OTPResponse() != null
                        && response.body().getBody().getSkip_OTPResponse().getSkip_OTPResult() != null) {
                    if (response.isSuccessful()
                            && response.body().getBody().getSkip_OTPResponse().getSkip_OTPResult().getStatus() != null
                            && response.body().getBody().getSkip_OTPResponse().getSkip_OTPResult().getStatus().equalsIgnoreCase("SUCCESS")
                            && response.body().getBody().getSkip_OTPResponse().getSkip_OTPResult().getRequestkey().equalsIgnoreCase("Skip_OTPResponse")) {

                        ProgressHUD.cancelDialog();
                        dialogWindow(rootView, meter_reading);

                    } else {
                        ProgressHUD.cancelDialog();
                        Toast.makeText(getActivity(), "Something went wrong, Please try again", Toast.LENGTH_SHORT).show();
                    }
                }
            }

            @Override
            public void onFailure(Call<SoapResponseEnvelope> call, Throwable t) {
                ProgressHUD.cancelDialog();
                Toast.makeText(getActivity(), "Something went wrong, Please try again", Toast.LENGTH_SHORT).show();

            }
        });
    }

    private void startOtpTimer(TextView timer, EditText editOtp, Button submit) {
        if (countDownTimer!=null){
            countDownTimer.cancel();
        }

        Long time = LocationUtils.getExpireTime(SharedPreferenceWriter.getInstance(getActivity()).getLong(SPreferenceKey.OTP_EXPIRE_TIME),myLocation);
        countDownTimer = new CountDownTimer(time, 1000) {
//        countDownTimer = new CountDownTimer(10000, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                timeLeftInMillis = millisUntilFinished;
                timer.setText(LocationUtils.getExpireTimeInFormat(timeLeftInMillis));
            }

            @Override
            public void onFinish() {
                timer.setText(getString(R.string.expired));
                editOtp.setEnabled(false);
                submit.setEnabled(false);

                // Handle OTP expiration (e.g., disable input or show resend button)
            }
        }.start();
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }
    }
}
