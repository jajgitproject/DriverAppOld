package com.ecodriverapp.fragments;

import android.Manifest;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;

import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import com.ecodriverapp.R;
import com.ecodriverapp.activity.Home;
import com.ecodriverapp.callbacks.HomeTitleChangeListener;
import com.ecodriverapp.callbacks.MyLocationListener;
import com.ecodriverapp.databaseHandler.DatabaseHandler;
import com.ecodriverapp.network.ClientConnection;
import com.ecodriverapp.response.Duty;
import com.ecodriverapp.response.SoapResponseEnvelope;
import com.ecodriverapp.response.SoapResponseResult;
import com.ecodriverapp.sharedprefrences.SPreferenceKey;
import com.ecodriverapp.sharedprefrences.SharedPreferenceWriter;
import com.ecodriverapp.utils.ProgressHUD;
import com.ecodriverapp.utils.TripStatus;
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

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.Objects;
import java.util.concurrent.TimeUnit;

import retrofit2.Call;

/**
 * A simple {@link Fragment} subclass.
 * Activities that contain this fragment must implement the
 * {@link ClientLocation} interface
 * to handle interaction events.
 * Use the {@link ClientLocation#newInstance} factory method to
 * create an instance of this fragment.
 */
public class ClientLocation extends Fragment implements OnMapReadyCallback, MyLocationListener {
    public static final int REQUEST_CHECK_SETTINGS = 55;
    // TODO: Rename parameter arguments, choose names that match
    // the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";
    private static final int CAMERA_EXTERNAL_STORAGE_PERMISSION_REQUEST_CODE = 111;
    private static final int PERMISSION_REQUEST_CODE = 100;
    Marker currLocationMarker;
    Marker destinationMarker;
    LatLng latLng;
    View view;
    // TODO: Rename and change types of parameters
    private String reading;
    private String booking_id;
    private String location;
    private String contact = "";
    private HomeTitleChangeListener mListener;
    private GoogleMap googleMap;
    private Bundle bundle;
    private Location myLocation;
    private String name;
    private SupportMapFragment supportMapFragment;
    private String pickup_date;
    private String formated_time;
    private Date pickupDate;

    public ClientLocation() {
        // Required empty public constructor
    }

    /**
     * Use this factory method to create a new instance of
     * this fragment using the provided parameters.
     *
     * @param param1 Parameter 1.
     * @param param2 Parameter 2.
     * @return A new instance of fragment ClientLocation.
     */
    // TODO: Rename and change types and number of parameters
    public static ClientLocation newInstance(String param1, String param2) {
        ClientLocation fragment = new ClientLocation();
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
        if (new DatabaseHandler(getActivity()).getDuty(booking_id) != null) {
            Duty d = new DatabaseHandler(getActivity()).getDuty(booking_id);
            location = d.getCity() + "\n" + d.getPickup_place();
            contact = d.getGuest_mobile();
            name = d.getGuest_name();
            pickup_date = d.getPickup_date().split(" ")[0];
            String time = d.getPickup_time().replace("hrs", ":");


            SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());

            try {

                SimpleDateFormat _24HourSDF = new SimpleDateFormat("HH:mm", Locale.getDefault());
                SimpleDateFormat _12HourSDF = new SimpleDateFormat("hh:mm a", Locale.getDefault());
                Date _24HourDt = _24HourSDF.parse(time);
                formated_time = _12HourSDF.format(_24HourDt);

                pickupDate = dateFormat.parse(pickup_date + " " + time);

            } catch (Exception e) {
                //java.text.ParseException: Unparseable date: Geting error
                System.out.println("Excep" + e);
            }

        }
        UploadImage.getInstance().uploadPhotos(booking_id, getActivity());
    }

    private long compare() {


        return TimeUnit.MILLISECONDS.toMinutes(pickupDate.getTime() - System.currentTimeMillis());
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        if (view == null) {
            view = inflater.inflate(R.layout.fragment_client_location, container, false);
        }

        // Inflate the layout for this fragment
        ((TextView) view.findViewById(R.id.txt_client_address)).setText(SharedPreferenceWriter.getInstance(getActivity()).getString(SPreferenceKey.PICKUP));

        supportMapFragment = ((SupportMapFragment) getChildFragmentManager().findFragmentById(R.id.navigation_map));
        if (supportMapFragment != null) {
            supportMapFragment.getMapAsync(this);
        }
        ((TextView) view.findViewById(R.id.txt_client_address)).setText(location);
        ((TextView) view.findViewById(R.id.txt_client_contact)).setText(contact);
        ((TextView) view.findViewById(R.id.txt_client_name)).setText(name);
        ((TextView) view.findViewById(R.id.txt_pickup_time)).setText(String.format("Pickup Time %s %s", pickup_date, formated_time));


        view.findViewById(R.id.btn_reach).setOnLongClickListener(new View.OnLongClickListener() {
            @Override
            public boolean onLongClick(View view) {
                try {
                    if (compare() <= 15) {
                        tripStatus("Reached pickup point");
                    } else {

                        Toast.makeText(getActivity(), "Reach before 15 minute only", Toast.LENGTH_SHORT).show();
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
                return false;
            }
        });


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
    public void onPause() {
        mListener.onFragmentLoad("Location Out", null);
        super.onPause();
    }

    @Override
    public void onDetach() {
        mListener = null;
        super.onDetach();
    }

    @Override
    public void onResume() {
        mListener.onFragmentLoad("Location Out", this);
        super.onResume();

    }

    @Override
    public void onMapReady(GoogleMap googleMap) {
        this.googleMap = googleMap;
        if (ActivityCompat.checkSelfPermission(getActivity(), Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(getActivity(), Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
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
            if (d.getService_location_lat() != null && !d.getService_location_lat().equalsIgnoreCase("") && d.getService_location_long() != null && !d.getService_location_long().equalsIgnoreCase("")) {
                MarkerOptions markerDestination = new MarkerOptions();
                markerDestination.position(new LatLng(Double.parseDouble(d.getService_location_lat()), Double.parseDouble(d.getService_location_long())));
                markerDestination.title("Destination");
                markerDestination.icon(BitmapDescriptorFactory.fromResource(R.mipmap.flag));
                destinationMarker = googleMap.addMarker(markerDestination);
            } else {
                Toast.makeText(getActivity(), "No pickup geo location found", Toast.LENGTH_SHORT).show();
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
    public void onLocationUpdate(Location location) {
        this.myLocation = location;
        if (location != null) {
            new DatabaseHandler(getActivity()).recordReach(booking_id, location.getLatitude(), location.getLongitude(), "0");
        }
        if (googleMap != null) {

            if (currLocationMarker != null) {
                currLocationMarker.remove();
            }
            latLng = new LatLng(location.getLatitude(), location.getLongitude());
            MarkerOptions markerOptions = new MarkerOptions();
            markerOptions.position(latLng);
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
            googleMap.animateCamera(CameraUpdateFactory.newLatLngBounds(bounds, 80));

            //If you only need one location, unregister the listener
            //LocationServices.FusedLocationApi.removeLocationUpdates(mGoogleApiClient, this);

        }
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        mListener.onFragmentLoad("Location Out", null);
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        switch (requestCode) {
// Check for the integer request code originally supplied to startResolutionForResult().
            case REQUEST_CHECK_SETTINGS:
                switch (resultCode) {
                    case Activity.RESULT_OK:
                        onMapReady(googleMap);
                        break;
                    case Activity.RESULT_CANCELED:
//                        settingRequest();//keep asking if imp or do whatever
                        break;
                }
                break;
        }
    }

    private void tripStatus(final String status) throws Exception {
        if (!ClientConnection.getInstance().isNetworkAvailable(getActivity())) {
            android.widget.Toast.makeText(getActivity(), "Please check your internet connection", Toast.LENGTH_SHORT).show();
            return;
        }
        if (myLocation == null || myLocation.getLatitude() == 0.0) {
            android.widget.Toast.makeText(getActivity(), "Please check your location service", Toast.LENGTH_SHORT).show();
            return;
        }
        ProgressHUD.showDialog(getActivity(), getString(R.string.please_wait), true, true).show();
        SharedPreferenceWriter writer = SharedPreferenceWriter.getInstance(getActivity());
        new TripStatus(this, writer.getString(SPreferenceKey.TOKEN), booking_id, status, myLocation, new TripStatus.OnResponseListener() {
            @Override
            public void onError(Call<SoapResponseEnvelope> call, Throwable t) {
                ProgressHUD.cancelDialog();
            }

            @Override
            public void onSuccess(SoapResponseResult result) {

                if (result.getStatus().equalsIgnoreCase("SUCCESS")
                        && result.getRequestkey().equalsIgnoreCase("UpdateTripStatus")
                        && result.getTripstatus().equalsIgnoreCase("Reached pickup point")) {


                    SharedPreferenceWriter.getInstance(getActivity()).writeStringValue(SPreferenceKey.TRIP_STATUS, "Reached pickup point");
                    SharedPreferenceWriter.getInstance(getActivity()).writeStringValue(SPreferenceKey.OTP, result.getOtp());
                    if (result.getExpireTimeInMinutes() != null && !result.getExpireTimeInMinutes().isEmpty()) {
                        SharedPreferenceWriter.getInstance(getActivity()).writeLongValue(SPreferenceKey.OTP_EXPIRE_TIME, TimeUnit.MINUTES.toMillis(Long.parseLong(result.getExpireTimeInMinutes()))+myLocation.getTime());
                    } else {
                        SharedPreferenceWriter.getInstance(getActivity()).writeLongValue(SPreferenceKey.OTP_EXPIRE_TIME, 0);
                    }


                    requireActivity().getSupportFragmentManager().popBackStack(null, FragmentManager.POP_BACK_STACK_INCLUSIVE);
                    transactFragment(StartTrip.newInstance(reading, booking_id));


                }
                ProgressHUD.cancelDialog();
            }

            @Override
            public void onFailure(SoapResponseResult result) {
                ProgressHUD.cancelDialog();
                transactFragment(StartTrip.newInstance(reading, booking_id));
            }
        });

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
        FragmentManager fm = requireActivity().getSupportFragmentManager();
        FragmentTransaction ft = fm.beginTransaction();
        ft.replace(R.id.container, fragment);
        ft.addToBackStack("from_welcome");
        ft.setTransition(FragmentTransaction.TRANSIT_FRAGMENT_OPEN);
        ft.commitAllowingStateLoss();
    }

}
