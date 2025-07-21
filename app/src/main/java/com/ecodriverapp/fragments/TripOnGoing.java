package com.ecodriverapp.fragments;

import static com.ecodriverapp.utils.LocationUtils.STOP;

import android.Manifest;
import android.app.Activity;
import android.app.DatePickerDialog;
import android.app.Dialog;
import android.app.TimePickerDialog;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.location.Address;
import android.location.Geocoder;
import android.location.Location;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.Environment;
import android.os.Handler;
import android.provider.Settings;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.TimePicker;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.RequiresApi;
import androidx.core.app.ActivityCompat;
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
import com.ecodriverapp.request.EndTrip;
import com.ecodriverapp.request.LatLon;
import com.ecodriverapp.request.SoapBody;
import com.ecodriverapp.request.SoapEnvelop;
import com.ecodriverapp.request.SoapRequestData;
import com.ecodriverapp.response.Duty;
import com.ecodriverapp.response.SoapResponseEnvelope;
import com.ecodriverapp.response.SoapResponseResult;
import com.ecodriverapp.sharedprefrences.SPreferenceKey;
import com.ecodriverapp.sharedprefrences.SharedPreferenceWriter;
import com.ecodriverapp.utils.LocationUtils;
import com.ecodriverapp.utils.ProgressHUD;
import com.ecodriverapp.utils.SlideToActView;
import com.ecodriverapp.utils.TimePickerDialogs;
import com.ecodriverapp.utils.UploadImage;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.LatLngBounds;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.material.navigation.NavigationView;
import com.google.firebase.analytics.FirebaseAnalytics;
import com.google.maps.android.PolyUtil;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.concurrent.TimeUnit;

import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

//import com.ecodriverapp.utils.LocationUtils;

/**
 * A simple {@link Fragment} subclass.
 * Activities that contain this fragment must implement the
 * {@link TripOnGoing} interface
 * to handle interaction events.
 * Use the {@link TripOnGoing#newInstance} factory method to
 * create an instance of this fragment.
 */
public class TripOnGoing extends Fragment implements OnMapReadyCallback, MyLocationListener, GoogleMap.OnMapLoadedCallback {
    public static final int REQUEST_CHECK_SETTINGS = 58;
    // TODO: Rename parameter arguments, choose names that match
    // the fragment initialization parameters, e.g. ARG_ITEM_NUMBER


    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";
    private static final int PERMISSION_REQUEST_CODE = 100;
    private static final int CAMERA_EXTERNAL_STORAGE_PERMISSION_REQUEST_CODE = 111;
    //    private final static int TIME_PICKER_INTERVAL = 15;
    //    LocationRequest mLocationRequest;
    Marker currLocationMarker;
    Location myLocation;
    private String booking_id;
    private Menu menu;
    private GoogleMap googleMap;
    private HomeTitleChangeListener mListener;
    private View view;
    private String location;
    private String contact;
    private Marker destinationMarker;
    private String time;
    private String time2;
    private String date;
    private String name;
    private boolean map_loaded = false;
    private String meterReading = null;
    private SupportMapFragment supportMapFragment;
    private Duty d;
    private int last_reading;

    private int count = 1;
    private int error = 1;

    private long trip_end_time;
    private CountDownTimer countDownTimer;
    private long timeLeftInMillis;

    private Dialog dialog;

    public TripOnGoing() {
        // Required empty public constructor
    }

    /**
     * Use this factory method to create a new instance of
     * this fragment using the provided parameters.
     *
     * @param param1 Parameter 1.
     * @param param2 Parameter 2.
     * @return A new instance of fragment TripOnGoing.
     */
    // TODO: Rename and change types and number of parameters
    public static TripOnGoing newInstance(String param1, String param2) {
        TripOnGoing fragment = new TripOnGoing();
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
            booking_id = getArguments().getString(ARG_PARAM2);
        } else {
            booking_id = SharedPreferenceWriter.getInstance(getActivity()).getString(SPreferenceKey.BOOKING_ID);
        }
        if (new DatabaseHandler(getActivity()).getDuty(booking_id) != null) {
            d = new DatabaseHandler(getActivity()).getDuty(booking_id);
            SharedPreferenceWriter.getInstance(getActivity()).writeStringValue(SPreferenceKey.OTP, d.getEndOtp());
            location = d.getRoute();
            contact = d.getGuest_mobile();
            name = d.getGuest_name();

        }
        UploadImage.getInstance().uploadPhotos(booking_id, getActivity());
        playInstructions();
    }


    public void dialogOTP() {
        dialog = new Dialog(requireActivity(), R.style.MyDialogTheme);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.start_otp);
        Objects.requireNonNull(dialog.getWindow()).setBackgroundDrawable(new ColorDrawable(Color.parseColor("#00000000")));
        dialog.setCancelable(false);
        ((TextView) dialog.findViewById(R.id.otp_title)).setText(R.string.end_otp);
        final EditText otp = dialog.findViewById(R.id.edt_otp);
        final TextView timer = dialog.findViewById(R.id.tv_timer);
        dialog.findViewById(R.id.btn_submit).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (!ClientConnection.getInstance().isNetworkAvailable(getActivity())) {
                    Toast.makeText(getActivity(), "Please check your internet connection", Toast.LENGTH_SHORT).show();
                    return;
                }
                if (myLocation == null || myLocation.getLatitude() == 0.0) {
                    android.widget.Toast.makeText(getActivity(), "Please check your location service", Toast.LENGTH_SHORT).show();
                    return;
                }

                if (otp.getText().toString().trim().equalsIgnoreCase(SharedPreferenceWriter.getInstance(getActivity()).getString(SPreferenceKey.OTP))) {
                    dialog.dismiss();
                    if (d.isAppBased()) {
                        try {
                            route();
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    } else {
                        dialogWindow();
                    }
                } else {
                    otp.setText("");
                    Toast.makeText(getActivity(), "Please enter the correct OTP", Toast.LENGTH_SHORT).show();
                }
            }
        });

        dialog.findViewById(R.id.btn_skip_otp).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (!ClientConnection.getInstance().isNetworkAvailable(getActivity())) {
                    Toast.makeText(getActivity(), "Please check your internet connection", Toast.LENGTH_SHORT).show();
                    return;
                }
                if (myLocation == null || myLocation.getLatitude() == 0.0) {
                    android.widget.Toast.makeText(getActivity(), "Please check your location service", Toast.LENGTH_SHORT).show();
                    return;
                }
                try {
                    serviceSkipOtp(dialog);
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
                    serviceResendOtp();
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            }
        });
        startOtpTimer(timer, otp, dialog.findViewById(R.id.btn_submit));
        dialog.show();

    }


    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        if (view == null) {
            view = inflater.inflate(R.layout.fragment_trip_on_going, container, false);
        }
        supportMapFragment = ((SupportMapFragment) getChildFragmentManager().findFragmentById(R.id.trip_on_going_map));
        if (supportMapFragment != null) {
            supportMapFragment.getMapAsync(this);
        }


        setHasOptionsMenu(true);
        view.findViewById(R.id.btn_end).setOnLongClickListener(new View.OnLongClickListener() {
            @Override
            public boolean onLongClick(View v) {

                if (!ClientConnection.getInstance().isNetworkAvailable(getActivity())) {
                    Toast.makeText(getActivity(), "Please check your internet connection", Toast.LENGTH_SHORT).show();
                    return false;
                }
                if (myLocation == null || myLocation.getLatitude() == 0.0) {
                    android.widget.Toast.makeText(getActivity(), "Please check your location service", Toast.LENGTH_SHORT).show();
                    return false;
                }
                trip_end_time = myLocation.getTime();
                SharedPreferenceWriter.getInstance(getActivity()).writeBooleanValue(SPreferenceKey.PATH_RECORDING, false);
                SharedPreferenceWriter.getInstance(getActivity()).writeBooleanValue(SPreferenceKey.TRACKING_STARTED, false);
                if (SharedPreferenceWriter.getInstance(getActivity()).getBoolean(SPreferenceKey.SKIP)) {
                    route();
                } else if (d.isEndOTP()) {
                    try {
                        if (SharedPreferenceWriter.getInstance(getActivity()).getLong(SPreferenceKey.OTP_EXPIRE_TIME)==0){
                            serviceResendOtp();
                        }else {
                            openOtpDialog();
                        }
                    } catch (Exception e) {
                        throw new RuntimeException(e);
                    }
                } else if (d.isAppBased()) {
                    try {
                        route();
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                } else {
                    dialogWindow();
                }
                return false;
            }
        });

        ((TextView) view.findViewById(R.id.txt_destination)).setText(location);
        ((TextView) view.findViewById(R.id.txt_client_contact)).setText(contact);
        ((TextView) view.findViewById(R.id.txt_client_name)).setText(name);
        view.findViewById(R.id.btn_expected_time).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                datePicker();
            }
        });

        ((SlideToActView) view.findViewById(R.id.add_stop)).setOnSlideCompleteListener(new SlideToActView.OnSlideCompleteListener() {
            @Override
            public void onSlideComplete(@NonNull SlideToActView view) {
                ProgressHUD.showDialog(getActivity(), getString(R.string.please_wait), true, true).show();
                new DatabaseHandler(getActivity()).recordStop(booking_id, myLocation);
                ProgressHUD.cancelDialog();
                view.resetSlider();
            }
        });

        hideItem();

        return view;
    }


    // TODO: Rename method, update argument and hook method into UI event


    @Override
    public void onAttach(Context context) {
        super.onAttach(context);
        if (context instanceof HomeTitleChangeListener) {
            mListener = (HomeTitleChangeListener) context;
        } else {
            throw new RuntimeException(context.toString()
                    + " must implement OnFragmentInteractionListener");
        }
    }

    @Override
    public void onResume() {
        mListener.onFragmentLoad("Duty in Progress", this);
        super.onResume();
    }

    @Override
    public void onPause() {
        mListener.onFragmentLoad("Duty in Progress", null);
        super.onPause();
    }

    @Override
    public void onPrepareOptionsMenu(Menu menu) {
        if (menu != null) {
            this.menu = menu;
            if (menu.findItem(R.id.trip) != null) {
                menu.findItem(R.id.trip).setVisible(true);
            }
            super.onPrepareOptionsMenu(menu);
        }
    }

    @Override
    public void onDetach() {
        mListener = null;
        if (menu != null && menu.findItem(R.id.trip) != null) {
            menu.findItem(R.id.trip).setVisible(false);
        }
        super.onDetach();
    }

    private void hideItem() {
        NavigationView navigationView = requireActivity().findViewById(R.id.nav_view);
        if (navigationView != null && navigationView.getMenu() != null && navigationView.getMenu().findItem(R.id.logout) != null) {
            navigationView.getMenu().findItem(R.id.logout).setVisible(false);
        }
    }

    @Override
    public void onDestroy() {
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }
        super.onDestroy();
    }


    @Override
    public void onMapReady(GoogleMap googleMap) {
        this.googleMap = googleMap;
        googleMap.setOnMapLoadedCallback(TripOnGoing.this);
        if (ActivityCompat.checkSelfPermission(requireActivity(), Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(requireActivity(), Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            // TODO: Consider calling
            //    ActivityCompat#requestPermissions
            // here to request the missing permissions, and then overriding
            //   public void onRequestPermissionsResult(int requestCode, String[] permissions,
            //                                          int[] grantResults)
            // to handle the case where the user grants the permission. See the documentation
            // for ActivityCompat#requestPermissions for more details.
            if (ActivityCompat.shouldShowRequestPermissionRationale(getActivity(), Manifest.permission.ACCESS_FINE_LOCATION)) {
                Toast.makeText(getActivity(), "Location permission needed. Please allow in App Settings for additional functionality.", Toast.LENGTH_LONG).show();
                Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", getActivity().getPackageName(), null));
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                startActivityForResult(intent, 123);

            } else {
                requestPermissions(new String[]{Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION}, CAMERA_EXTERNAL_STORAGE_PERMISSION_REQUEST_CODE);
            }
        } else {
            googleMap.getUiSettings().setAllGesturesEnabled(true);
            googleMap.getUiSettings().setMapToolbarEnabled(true);
            Duty d = new DatabaseHandler(getActivity()).getDuty(booking_id);
            if (d.getFinal_lat() != null && !d.getFinal_lat().equalsIgnoreCase("") && !d.getFinal_lat().equalsIgnoreCase("0.0") && d.getFinal_lat() != null && !d.getFinal_lng().equalsIgnoreCase("") && !d.getFinal_lng().equalsIgnoreCase("0.0")) {
                MarkerOptions markerDestination = new MarkerOptions();
                markerDestination.position(new LatLng(Double.parseDouble(d.getFinal_lat()), Double.parseDouble(d.getFinal_lng())));
                markerDestination.title("Destination");
                markerDestination.icon(BitmapDescriptorFactory.fromResource(R.mipmap.flag));
                destinationMarker = googleMap.addMarker(markerDestination);
            } else {
                Toast.makeText(getActivity(), "No destination Coordinates found", Toast.LENGTH_SHORT).show();
            }

        }

    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        switch (requestCode) {
            case CAMERA_EXTERNAL_STORAGE_PERMISSION_REQUEST_CODE:
                // If request is cancelled, the result arrays are empty.
                onMapReady(googleMap);
                break;
            case PERMISSION_REQUEST_CODE:
                break;


        }
    }


    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        // Check for the integer request code originally supplied to startResolutionForResult().
        if (requestCode == REQUEST_CHECK_SETTINGS) {
            switch (resultCode) {
                case Activity.RESULT_OK:
                    onMapReady(googleMap);
                    break;
                case Activity.RESULT_CANCELED:
//                        settingRequest();//keep asking if imp or do whatever
                    break;
            }
        }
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
        SharedPreferenceWriter.getInstance(getActivity()).writeLongValue(SPreferenceKey.END_TRIP_TIME, trip_end_time);
        SharedPreferenceWriter.getInstance(getActivity()).writeStringValue(SPreferenceKey.LAT, String.valueOf(myLocation.getLatitude()));
        SharedPreferenceWriter.getInstance(getActivity()).writeStringValue(SPreferenceKey.LNG, String.valueOf(myLocation.getLongitude()));
        SharedPreferenceWriter.getInstance(getActivity()).writeBooleanValue(SPreferenceKey.PATH_RECORDING, false);
        SharedPreferenceWriter.getInstance(getActivity()).writeBooleanValue(SPreferenceKey.TRACKING_STARTED, false);
        SharedPreferenceWriter.getInstance(getActivity()).writeBooleanValue(SPreferenceKey.IS_LAT_LNG_REQUIRED, false);
        ProgressHUD.cancelDialog();
        FragmentManager fm = requireActivity().getSupportFragmentManager();
        FragmentTransaction ft = fm.beginTransaction();
        ft.replace(R.id.container, fragment);
        ft.addToBackStack("from_welcome");
        ft.setTransition(FragmentTransaction.TRANSIT_FRAGMENT_OPEN);
        ft.commitAllowingStateLoss();
    }


    public void dialogWindow() {
        final Dialog dialog = new Dialog(requireActivity(), R.style.MyDialogTheme);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.location_out);
        Objects.requireNonNull(dialog.getWindow()).setBackgroundDrawable(new ColorDrawable(Color.parseColor("#00000000")));
        dialog.setCancelable(false);
        final DatabaseHandler db = new DatabaseHandler(getActivity());
        final Duty d = db.getDuty(booking_id);
        last_reading = d.getMeterReading();


        ((TextView) dialog.findViewById(R.id.dialog_title)).setText(R.string.end_trip);
        dialog.findViewById(R.id.txt_last_reading).setVisibility(View.VISIBLE);
        ((TextView) dialog.findViewById(R.id.txt_last_reading)).setText(String.format("%s %s", getString(R.string.last_meter_reading), last_reading));
        dialog.findViewById(R.id.btn_cancel).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
            }
        });

        dialog.findViewById(R.id.btn_submit).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                try {
                    if (!ClientConnection.getInstance().isNetworkAvailable(getActivity())) {
                        Toast.makeText(getActivity(), "Please check your internet connection", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    if (myLocation == null || myLocation.getLatitude() == 0.0) {
                        android.widget.Toast.makeText(getActivity(), "Please check your location service", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    if (!((EditText) dialog.findViewById(R.id.edt_reading)).getText().toString().trim().isEmpty()) {
                        int current = Integer.parseInt(((EditText) dialog.findViewById(R.id.edt_reading)).getText().toString());

                        if (last_reading < current) {
                            db.close();
                            meterReading = ((EditText) dialog.findViewById(R.id.edt_reading)).getText().toString();
                            int distance = current - last_reading;
                            SharedPreferenceWriter.getInstance(getActivity()).writeIntValue(SPreferenceKey.METER, distance);
                            route();
                            dialog.dismiss();
                        } else {
                            Toast.makeText(getActivity(), "Please enter correct meter reading", Toast.LENGTH_SHORT).show();
                        }
                    } else {
                        Toast.makeText(getActivity(), "Please enter your current meter reading", Toast.LENGTH_SHORT).show();
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }

            }
        });
        dialog.show();
    }


    @Override
    public void onLocationUpdate(Location location) {

        if (googleMap != null && map_loaded) {
            if (currLocationMarker != null) {
                currLocationMarker.remove();
            }
            myLocation = location;
            MarkerOptions markerOptions = new MarkerOptions();
            markerOptions.position(new LatLng(myLocation.getLatitude(), myLocation.getLongitude()));
            markerOptions.title("Current Position");
            markerOptions.icon(BitmapDescriptorFactory.fromResource(R.drawable.location_two));
            currLocationMarker = googleMap.addMarker(markerOptions);

//        Toast.makeText(getActivity(),"Location Changed",Toast.LENGTH_SHORT).show();

            //zoom to current position:
            LatLngBounds.Builder boundsBuilder = new LatLngBounds.Builder();
            boundsBuilder.include(currLocationMarker.getPosition());
            if (destinationMarker != null) {
                boundsBuilder.include(destinationMarker.getPosition());
            }
// pan to see all markers on map:
            LatLngBounds bounds = boundsBuilder.build();
//        googleMap.moveCamera(CameraUpdateFactory.newLatLngBounds(bounds, 3));

//        Toast.makeText(getActivity(),"Location Changed",Toast.LENGTH_SHORT).show();
            int width = getResources().getDisplayMetrics().widthPixels;
            int height = supportMapFragment.requireView().getHeight();
            int padding = (int) (width * 0.12); // offset from edges of the map 12% of screen

            if (width != 0 && height != 0 && padding != 0) {
                googleMap.animateCamera(CameraUpdateFactory.newLatLngBounds(bounds, width, height, padding));
            }

            //zoom to current position:


            //If you only need one location, unregister the listener
            //LocationServices.FusedLocationApi.removeLocationUpdates(mGoogleApiClient, this);
        }
    }

    @RequiresApi(api = Build.VERSION_CODES.LOLLIPOP)
    private void datePicker() {
        final Calendar calendar = Calendar.getInstance();
        calendar.add(Calendar.YEAR, 0);
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);
        final TimePickerDialogs time_dialog = new TimePickerDialogs(getActivity(), new TimePickerDialog.OnTimeSetListener() {


            @Override
            public void onTimeSet(TimePicker timePicker, int i, int i1) {
                if (i1 % 15 == 0 || i1 % 15 == 1 || i1 % 15 == 2 || i1 % 15 == 3 || i1 % 15 == 4) {
                    time = String.valueOf((new StringBuilder().append(i).append(":")
                            .append(i1)));

                    try {
                        serviceCallETR();
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                } else {
                    Toast.makeText(getActivity(), "Please select time in the multiple of 15", Toast.LENGTH_LONG).show();
                    new Handler().post(new Runnable() {
                        @Override
                        public void run() {
                            datePicker();
                        }
                    });
                }
            }
        }, calendar.get(Calendar.HOUR_OF_DAY), calendar.get(Calendar.MINUTE), true);

        DatePickerDialog dialog = new DatePickerDialog(requireActivity(), new DatePickerDialog.OnDateSetListener() {
            @Override
            public void onDateSet(DatePicker datePicker, final int i, final int i1, final int i2) {
                new Handler().post(new Runnable() {
                    @Override
                    public void run() {
                        final String[] MONTHS = {"01", "02", "03", "04", "05", "06", "07", "08", "09", "10", "11", "12"};
                        date = String.valueOf((new StringBuilder().append(i2).append("/")
                                .append(MONTHS[i1]).append("/").append(i)));
                        time_dialog.show();
                    }
                });

            }
        }, year, month, day);
        dialog.getDatePicker().setMinDate(calendar.getTime().getTime());
        dialog.show();
    }


    private void serviceCallETR() throws Exception {
        if (!ClientConnection.getInstance().isNetworkAvailable(getActivity())) {
            Toast.makeText(getActivity(), "Please check your internet connection", Toast.LENGTH_SHORT).show();
            return;
        }
        ProgressHUD.showDialog(getActivity(), getString(R.string.please_wait), true, true).show();
        SoapEnvelop envelop = new SoapEnvelop();
        SoapBody body = new SoapBody();
        SoapRequestData data = new SoapRequestData();


        data.setToken(SharedPreferenceWriter.getInstance(getActivity()).getString(SPreferenceKey.TOKEN));
        data.setBookingNo(booking_id);
        data.setDate(date);
        data.setTime(time);
        body.setEtr(data);
        envelop.setBody(body);
        ClientService service = ClientConnection.getInstance().createService(HttpLoggingInterceptor.Level.NONE);
        service.requestETR(envelop).enqueue(new Callback<SoapResponseEnvelope>() {
            @Override
            public void onResponse(Call<SoapResponseEnvelope> call, Response<SoapResponseEnvelope> response) {
                if (response.isSuccessful()) {
                    if (response.body() != null && response.body().getBody().getEtr_StatusResponse() != null && response.body().getBody().getEtr_StatusResponse().getEtr_StatusResult() != null) {
                        SoapResponseResult result = response.body().getBody().getEtr_StatusResponse().getEtr_StatusResult();
                        if (result.getStatus().equalsIgnoreCase("SUCCESS")) {
                            Toast.makeText(getActivity(), result.getMessage() != null ? result.getMessage() : "Something went wrong, please try again", Toast.LENGTH_SHORT).show();
                        } else {
                            Toast.makeText(getActivity(), result.getMessage() != null ? result.getMessage() : "Something went wrong, please try again", Toast.LENGTH_SHORT).show();
                        }

                    } else {
                        Toast.makeText(getActivity(), "Something went wrong, please try again", Toast.LENGTH_SHORT).show();
                    }
                }
                ProgressHUD.cancelDialog();
            }

            @Override
            public void onFailure(Call<SoapResponseEnvelope> call, Throwable t) {
                Toast.makeText(getActivity(), "Something went wrong, please try again", Toast.LENGTH_SHORT).show();
                ProgressHUD.cancelDialog();
            }
        });
    }


    @Override
    public void onMapLoaded() {
        map_loaded = true;
    }


    private void playInstructions() {
        MediaPlayer mPlayer = MediaPlayer.create(getActivity(), R.raw.instruction);
        mPlayer.start();
        mPlayer.setOnCompletionListener(new MediaPlayer.OnCompletionListener() {
            @Override
            public void onCompletion(MediaPlayer mp) {
                mp.stop();
                mp.reset();
                mp.release();
            }
        });
    }


    private String getTime() {
        // Create a DateFormatter object for displaying date in specified format.
        SimpleDateFormat formatter = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale.getDefault());

        // Create a calendar object that will convert the date and time value in milliseconds to date.
        Calendar calendar = Calendar.getInstance();
        long milliSeconds = trip_end_time;
        calendar.setTimeInMillis(milliSeconds);
        time2 = formatter.format(calendar.getTime());
        return time2;

    }

    private void route() {
        if (!ClientConnection.getInstance().isNetworkAvailable(getActivity())) {
            Toast.makeText(getActivity(), "Please check your internet connection", Toast.LENGTH_SHORT).show();
            return;
        }
        if (myLocation == null || myLocation.getLatitude() == 0.0) {
            android.widget.Toast.makeText(getActivity(), "Please check your location service", Toast.LENGTH_SHORT).show();
            return;
        }
        ProgressHUD.showDialog(getActivity(), getString(R.string.please_wait), true, false).show();
        Date date = new Date();
        CharSequence format = android.text.format.DateFormat.format("yyyy-MM-dd_hh.mm.ss", date);
        View rootView = getActivity().getWindow().getDecorView().findViewById(android.R.id.content);
        View screenView = rootView.getRootView();
        screenView.setDrawingCacheEnabled(true);
        Bitmap bm = Bitmap.createBitmap(screenView.getDrawingCache());
        screenView.setDrawingCacheEnabled(false);
        final String dirPath = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS).getAbsolutePath() + "/Eco";
        File dir = new File(dirPath);
        if (!dir.exists()) {
            dir.mkdirs();
        }
        try {
            ByteArrayOutputStream bytes = new ByteArrayOutputStream();
            bm.compress(Bitmap.CompressFormat.JPEG, 40, bytes);
            File file = new File(dirPath, booking_id + "_" + format + ".jpeg");
            file.createNewFile();
            FileOutputStream fo = new FileOutputStream(file);
            fo.write(bytes.toByteArray());
            fo.flush();
            fo.close();
            Toast.makeText(getActivity(), "Screenshot taken", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(getActivity(), "Screenshot not taken", Toast.LENGTH_SHORT).show();
        }


        if (myLocation == null) {
            Toast.makeText(getActivity(), "Please wait for GPS initialization & Retry", Toast.LENGTH_SHORT).show();
            ProgressHUD.cancelDialog();
            return;
        }

        String lat = String.valueOf(myLocation.getLatitude());
        String lng = String.valueOf(myLocation.getLongitude());

        DatabaseHandler databaseHandler = new DatabaseHandler(getActivity());


        List<LatLng> mapPoints = databaseHandler.getRecodedLine(booking_id);
        double distance = databaseHandler.getLastLocation(booking_id).getDistance();
        String actual_Drive = "1";
        if (distance > 1000) {
            double m = distance / 1000;
            long value = Math.round(m);

            if (d.isAppBased()) {
                value = value + ((value * 10) / 100);
            } else {
                value = value + ((value * 15) / 100);
            }
            actual_Drive = String.valueOf(Math.round(value));
        }
        mapPoints.add(new LatLng(myLocation.getLatitude(), myLocation.getLongitude()));


        List<LatLng> way_points = PolyUtil.simplify(mapPoints, 1);

        String polyline = PolyUtil.encode(way_points);
        String count = String.valueOf(mapPoints.size());

        String marker_start = "color:green|label:S|" + mapPoints.get(0).latitude + "," + mapPoints.get(0).longitude;
        String marker_dest = "color:red|label:E|" + lat + "," + lng;
        String STATIC_MAP_API_URL = "https://maps.googleapis.com/maps/api/staticmap?size=640x340&maptype=roadmap&key=" + BuildConfig.MAP_KEY + "&path=weight:5|color:0x000000|geodesic:true|enc:" + polyline + "&markers=" + marker_start + "&markers=" + marker_dest;


        if (meterReading == null) {
            try {
                createEndTrip(d.getMeterReading() + Integer.parseInt(actual_Drive), actual_Drive, STATIC_MAP_API_URL, count);
            } catch (Exception e) {
                e.printStackTrace();
            }
        } else {
            try {
                createEndTrip(Integer.parseInt(meterReading), actual_Drive, STATIC_MAP_API_URL, count);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }


    }

    private void createEndTrip(final int reading, String distance, String map_url, String count) throws Exception {
        double lat = myLocation.getLatitude();
        double lon = myLocation.getLongitude();

        EndTrip trip = new EndTrip();
        trip.setToken(SharedPreferenceWriter.getInstance(getActivity()).getString(SPreferenceKey.TOKEN));
        trip.setBookingNo(booking_id);
        trip.setMeterreading(String.valueOf(reading));
        trip.setFromgaragekm("0");
        trip.setLat(String.valueOf(lat));
        trip.setLon(String.valueOf(lon));
        trip.setGpsPickUPToEndKM(distance);
        trip.setAddress("XXX000MMM");
        trip.setGarageInTime("0");
        trip.setImage("");
        trip.setMap(map_url);
        trip.setGarageLat(d.getGarageLat());
        trip.setGarageLng(d.getGarageLon());
        trip.setActual_time(getTime());
        trip.setLog("");
        trip.setRunning_details("");
        boolean recorded = new DatabaseHandler(getActivity()).recordEndTrip(trip);
        SharedPreferenceWriter.getInstance(getActivity()).writeStringValue(SPreferenceKey.TRIP_STATUS, "EndTrip");
        if (recorded) {
            SharedPreferenceWriter.getInstance(getActivity()).writeBooleanValue(SPreferenceKey.IS_LAT_LNG_REQUIRED, false);
            SharedPreferenceWriter.getInstance(getActivity()).writeBooleanValue(SPreferenceKey.LOCATION_OUT, false);
            SharedPreferenceWriter.getInstance(getActivity()).writeStringValue(SPreferenceKey.TNC_BOOKING_NO, "");
            SharedPreferenceWriter.getInstance(getActivity()).writeStringValue(SPreferenceKey.BOOKING_STATUS, "");
        } else {
            ProgressHUD.cancelDialog();
            Toast.makeText(getActivity(), "Something went wrong, Please try again", Toast.LENGTH_SHORT).show();
        }
        if (!SharedPreferenceWriter.getInstance(getActivity()).getBoolean(SPreferenceKey.GTRACK) && SharedPreferenceWriter.getInstance(getActivity()).getBoolean(SPreferenceKey.IS_RUNNING_DETAILS_REQUIRED)) {
            getAddresses(trip);
        } else {
            DatabaseHandler db = new DatabaseHandler(getActivity());
            List<LatLng> latLng = db.getRecodedLine(booking_id);
            db.close();
            int size = latLng.size();
            String sizeCount = String.valueOf(size);
            getDistance(trip, "", sizeCount);
        }
    }

    private void getAddresses(EndTrip trip) throws IOException {
        String isFromStop = "";
        StringBuilder running_details = new StringBuilder();
        DatabaseHandler db = new DatabaseHandler(getActivity());
        List<Location> way_points = db.getRecodedWayPoints(trip.getBookingNo());
        List<Location> stops = new ArrayList<>();
        int size = way_points.size();
        String count = String.valueOf(size);

        if (size > 15) {
            for (int i = 2; i <= 15; i++) {
                float value = 17f / i;
                int index = Math.round(size / value);
                if (index == size) {
                    index = index - 1;
                }
                stops.add(way_points.get(index));
            }
        } else {
            stops.addAll(way_points);
        }


        HashSet<Location> hashSet = new HashSet<>(stops);
        stops.clear();
        stops.addAll(hashSet);
        List<Location> stopList = db.getStops(trip.getBookingNo());
        stops.addAll(stopList);

        Collections.sort(stops, new Comparator<Location>() {
            @Override
            public int compare(Location o1, Location o2) {
                return (int) (o1.getTime() - o2.getTime());
            }
        });

        Geocoder geocoder = new Geocoder(getActivity());

        for (int i = 1; i <= (stops.size() - 1); i++) {
            Location stop = stops.get(i);
            String address;
            String dateTime;
            List<Address> addresses = new ArrayList<>();
            try {
                addresses = geocoder.getFromLocation(stop.getLatitude(), stop.getLongitude(), 1);
            } catch (Exception e) {
                e.printStackTrace();
            }
            if (addresses != null && addresses.size() > 0) {
                address = addresses.get(0).getAddressLine(0).replaceAll(",", "");
            } else {
                address = LocationUtils.getAddress(stop);
            }

            if (stop.getProvider().equals(STOP)) {
                isFromStop = "*";
            } else {
                isFromStop = "";
            }
            dateTime = LocationUtils.getDateTime(stop.getTime());


            if (i == 1) {
                running_details = new StringBuilder(LocationUtils.getSymbol(i) + ": " + dateTime + "- " + isFromStop + address);
            } else {
                running_details.append(",\n").append(LocationUtils.getSymbol(i)).append(": ").append(dateTime).append("- ").append(isFromStop).append(address);
            }
//            String marker_waypoint = "color:blue|label:"+ LocationUtils.getSymbol(i) +"|" + stop.getLatitude() + "," + stop.getLongitude();
            String marker_stop = "color:yellow|label:" + LocationUtils.getSymbol(i) + "|" + stop.getLatitude() + "," + stop.getLongitude();
            String marker = isFromStop.equals("") ? "" : marker_stop;
            if (isFromStop.equals("")) {
                trip.setMap(trip.getMap());
            } else {
                trip.setMap(trip.getMap() + "&markers=" + marker);
            }


            if (i >= 62) {
                break;
            }
        }
        db.close();
        getDistance(trip, running_details.toString(), count);
    }

    private void getDistance(EndTrip trip, String running_details, String data_count) {


        Thread thread = new Thread(new Runnable() {
            @Override
            public void run() {
                try {

                    URL url = new URL("https://maps.googleapis.com/maps/api/distancematrix/json?units=metric&origins=" + trip.getLat() + "," + trip.getLon() + "&destinations=" + trip.getGarageLat() + "," + trip.getGarageLng() + "&key=" + BuildConfig.MAP_KEY);
                    final HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                    conn.setRequestMethod("POST");

                    BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8));

                    StringBuilder result = new StringBuilder();


                    String str;
                    while ((str = br.readLine()) != null) {
                        result.append(str);
                    }

                    JSONObject jsonObject = new JSONObject(result.toString());
                    JSONArray array_destination = jsonObject.getJSONArray("destination_addresses");
                    JSONArray array_origins = jsonObject.getJSONArray("origin_addresses");
                    JSONArray rows = jsonObject.getJSONArray("rows");
                    JSONArray elements = rows.getJSONObject(0).getJSONArray("elements");
                    JSONObject distance = elements.getJSONObject(0).getJSONObject("distance");
                    JSONObject duration = elements.getJSONObject(0).getJSONObject("duration");
                    String total_distance = "1";
                    String total_duration = "1";
                    String address = "1";

                    if (distance.getInt("value") > 1000) {
                        total_distance = String.valueOf(distance.getInt("value") / 1000);
                    }
                    address = array_origins.getString(0);
                    total_duration = String.valueOf(duration.getInt("value") / 60);
                    trip.setFromgaragekm(total_distance);
                    trip.setGarageInTime(total_duration);
                    trip.setAddress(address);
                    trip.setRunning_details(running_details);
                    trip.setCount(data_count);
                    SharedPreferenceWriter.getInstance(getActivity()).writeStringValue(SPreferenceKey.ADDRESS, "");
                    sendLatLon(trip.getBookingNo(), trip);
                    Log.e("Trip on going", "Distance matrix API called" + count);
                    count++;

                } catch (Exception e) {
                    ProgressHUD.cancelDialog();
                    Log.e("Trip on going", "Distance matrix API ERROR" + error);
                    error++;
                    e.printStackTrace();
                }
            }
        });
        thread.start();
        try {
            thread.join();
        } catch (InterruptedException e) {
            ProgressHUD.cancelDialog();
            Log.e(this.getClass().getName(), "Distance matrix API ERROR" + error);
            error++;
            e.printStackTrace();
        }
    }

    private void sendLatLon(String bookingId, EndTrip trip) throws Exception {
        Log.e("Trip on going", "End trip service called");
        String token = SharedPreferenceWriter.getInstance(getActivity()).getString(SPreferenceKey.TOKEN);
        LatLon latLon = new DatabaseHandler(getActivity()).getLatLon(bookingId, token);
        SoapEnvelop envelop = new SoapEnvelop();
        SoapBody body = new SoapBody();
        body.setLatLonArray(latLon);
        envelop.setBody(body);
        ClientService service = ClientConnection.getInstance().createService(HttpLoggingInterceptor.Level.NONE);
        service.latLon(envelop).enqueue(new Callback<SoapResponseEnvelope>() {
            @Override
            public void onResponse(Call<SoapResponseEnvelope> call, Response<SoapResponseEnvelope> response) {
                if (response.isSuccessful() && response != null && response.body() != null && response.body().getBody() != null && response.body().getBody().getSaveLatLonArrayResponse() != null && response.body().getBody().getSaveLatLonArrayResponse().getSaveLatLonArrayResult() != null && response.body().getBody().getSaveLatLonArrayResponse().getSaveLatLonArrayResult().getStatus() != null && response.body().getBody().getSaveLatLonArrayResponse().getSaveLatLonArrayResult().getStatus().equalsIgnoreCase("SUCCESS")) {
                    try {
                        serviceEndTrip(trip);
                        callGTrackService(trip);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                    new DatabaseHandler(getActivity()).deleteLatLon(bookingId);
                } else {
                    try {
                        serviceEndTrip(trip);
                        callGTrackService(trip);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            }

            @Override
            public void onFailure(Call<SoapResponseEnvelope> call, Throwable t) {
                ProgressHUD.cancelDialog();
                Toast.makeText(getActivity(), "Something went wrong, please try again", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void serviceEndTrip(EndTrip trip) throws Exception {

        Log.e("Trip on going", "End trip service called");


        SoapEnvelop envelop = new SoapEnvelop();
        SoapBody body = new SoapBody();
        body.setEndTrip(trip);
        envelop.setBody(body);
        ClientService service = ClientConnection.getInstance().createService(HttpLoggingInterceptor.Level.BODY);
        service.endTheTrip(envelop).enqueue(new Callback<SoapResponseEnvelope>() {
            @Override
            public void onResponse(Call<SoapResponseEnvelope> call, Response<SoapResponseEnvelope> response) {
                ProgressHUD.cancelDialog();
                if (response.isSuccessful() && response != null && response.body() != null && response.body().getBody() != null && response.body().getBody().getEndTripReadingResponse() != null && response.body().getBody().getEndTripReadingResponse().getEndTripReadingResult() != null && response.body().getBody().getEndTripReadingResponse().getEndTripReadingResult().getStatus() != null && response.body().getBody().getEndTripReadingResponse().getEndTripReadingResult().getStatus().equalsIgnoreCase("SUCCESS")) {
                    DatabaseHandler databaseHandler = new DatabaseHandler(getActivity());
                    databaseHandler.deleteEndTrip(trip.getBookingNo());
                    databaseHandler.recordEndTrip(trip);
                    databaseHandler.deleteRecordedPath(trip.getBookingNo());
                    databaseHandler.deleteStops(trip.getBookingNo());
                    databaseHandler.close();
                    EndTrip trip1 = new DatabaseHandler(getActivity()).getEndTrip();
                    if (trip1.getBookingNo() == null && !SharedPreferenceWriter.getInstance(getActivity()).getBoolean(SPreferenceKey.LOCATION_OUT)) {
                        mListener.onTripComplete();
                    }
                    FirebaseAnalytics mFirebaseAnalytics = FirebaseAnalytics.getInstance(getActivity());
                    Bundle fBundle = new Bundle();
                    fBundle.putString(FirebaseAnalytics.Param.ITEM_ID, "endTrip");
                    fBundle.putString(FirebaseAnalytics.Param.ITEM_NAME, trip.getBookingNo());
                    fBundle.putString(FirebaseAnalytics.Param.CONTENT_TYPE, "text");
                    mFirebaseAnalytics.logEvent(FirebaseAnalytics.Event.SELECT_CONTENT, fBundle);
                    transactFragment(Customer_Sign.newInstance(meterReading, booking_id, time2));
                } else {
                    Toast.makeText(getActivity(), "Something went wrong, please try again", Toast.LENGTH_SHORT).show();
                }

            }

            @Override
            public void onFailure(Call<SoapResponseEnvelope> call, Throwable t) {
                ProgressHUD.cancelDialog();
                Toast.makeText(getActivity(), "Something went wrong, please try again", Toast.LENGTH_SHORT).show();
            }
        });

    }


    private void callGTrackService(EndTrip trip) throws Exception {
        SoapEnvelop envelope = new SoapEnvelop();
        SoapBody body = new SoapBody();
        SoapRequestData data = new SoapRequestData();
        data.setToken(SharedPreferenceWriter.getInstance(getActivity()).getString(SPreferenceKey.TOKEN));
        data.setBookingNo(trip.getBookingNo());
        data.setTripstatus(getString(R.string.end_the_trip));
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


    private void serviceSkipOtp(Dialog dialog) throws Exception {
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
        data.setTripstatus(getString(R.string.end_the_trip));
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
                            && response.body().getBody().getSkip_OTPResponse().getSkip_OTPResult().getRequestkey().equalsIgnoreCase("Skip_OTP")) {
                        Toast.makeText(getActivity(), response.body().getBody().getSkip_OTPResponse().getSkip_OTPResult().getMessage(), Toast.LENGTH_SHORT).show();
                        ProgressHUD.cancelDialog();
                        SharedPreferenceWriter.getInstance(getActivity()).writeBooleanValue(SPreferenceKey.SKIP, true);

                        if (d.isAppBased()) {
                            try {
                                route();
                            } catch (Exception e) {
                                e.printStackTrace();
                            }
                        } else {
                            dialogWindow();
                        }
                        dialog.dismiss();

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

    public static String getDate(long milliSeconds) {
        // Create a DateFormatter object for displaying date in specified format.
        SimpleDateFormat formatter = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale.getDefault());

        // Create a calendar object that will convert the date and time value in milliseconds to date.
        Calendar calendar = Calendar.getInstance();
        calendar.setTimeInMillis(milliSeconds);
        return formatter.format(calendar.getTime());
    }


    private void startOtpTimer(TextView timer, EditText editOtp, Button submit) {
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }
        Long time = LocationUtils.getExpireTime(SharedPreferenceWriter.getInstance(getActivity()).getLong(SPreferenceKey.OTP_EXPIRE_TIME), myLocation);
        countDownTimer = new CountDownTimer(time, 1000) {//        countDownTimer = new CountDownTimer(30000, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                timeLeftInMillis = millisUntilFinished;
                timer.setText(LocationUtils.getExpireTimeInFormat(timeLeftInMillis));
            }

            @Override
            public void onFinish() {
                timer.setText(getActivity().getString(R.string.expired));
                editOtp.setEnabled(false);
                submit.setEnabled(false);

                // Handle OTP expiration (e.g., disable input or show resend button)
            }
        }.start();
    }

    private void serviceResendOtp() throws Exception {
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
        data.setType("EntTrip");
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
                        Toast.makeText(getActivity(), "OTP sent", Toast.LENGTH_SHORT).show();
                        SharedPreferenceWriter.getInstance(getActivity()).writeStringValue(SPreferenceKey.OTP, response.body().getBody().getResendOtpResponse().getResendOtpResult().getOtp());

                        String time = response.body().getBody().getResendOtpResponse().getResendOtpResult().getExpireTimeInMinutes();
                        if (time != null && !time.isEmpty()) {
                            SharedPreferenceWriter.getInstance(getActivity()).writeLongValue(SPreferenceKey.OTP_EXPIRE_TIME, TimeUnit.MINUTES.toMillis(Long.parseLong(time)) + myLocation.getTime());
                        } else {
                            SharedPreferenceWriter.getInstance(getActivity()).writeLongValue(SPreferenceKey.OTP_EXPIRE_TIME, 0);

                        }


                        openOtpDialog();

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

    private void openOtpDialog() {
        if (dialog == null) {
            dialogOTP();
        } else {
            EditText otp = dialog.findViewById(R.id.edt_otp);
            otp.setEnabled(true);
            Button submit = dialog.findViewById(R.id.btn_submit);
            submit.setEnabled(true);
            startOtpTimer(dialog.findViewById(R.id.tv_timer), otp, submit);
        }
    }
}
