package com.ecodriverapp.fragments;

import android.content.Context;
import android.graphics.Bitmap;
import android.location.Location;
import android.os.Bundle;
import android.os.Environment;
import android.util.Base64;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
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
import com.ecodriverapp.request.CustomerSignature;
import com.ecodriverapp.request.EndTrip;
import com.ecodriverapp.request.SoapBody;
import com.ecodriverapp.request.SoapEnvelop;
import com.ecodriverapp.response.Duty;
import com.ecodriverapp.response.SoapResponseEnvelope;
import com.ecodriverapp.sharedprefrences.SPreferenceKey;
import com.ecodriverapp.sharedprefrences.SharedPreferenceWriter;
import com.ecodriverapp.utils.ProgressHUD;
import com.ecodriverapp.utils.SignatureView;
import com.ecodriverapp.utils.UploadImage;
import com.google.android.gms.maps.model.LatLng;
import com.google.maps.android.PolyUtil;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * A simple {@link Fragment} subclass.
 * Activities that contain this fragment must implement the
 * {@link Customer_Sign} interface
 * to handle interaction events.
 * Use the {@link Customer_Sign#newInstance} factory method to
 * create an instance of this fragment.
 */
public class Customer_Sign extends Fragment implements View.OnLongClickListener, MyLocationListener {
    // TODO: Rename parameter arguments, choose names that match
    // the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";

    // TODO: Rename and change types of parameters
    private String reading;
    private String booking_id;

    private HomeTitleChangeListener mListener;
    private View sign_view;
    private Location myLocation;
    private double distance;
    private Duty duty;

    public Customer_Sign() {
        // Required empty public constructor
    }

    /**
     * Use this factory method to create a new instance of
     * this fragment using the provided parameters.
     *
     * @param param1 Metre Reading.
     * @param param2 Last Reading.
     * @return A new instance of fragment Customer_Sign.
     */
    // TODO: Rename and change types and number of parameters
    public static Customer_Sign newInstance(String param1, String param2) {
        Customer_Sign fragment = new Customer_Sign();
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
        }

        booking_id = SharedPreferenceWriter.getInstance(getActivity()).getString(SPreferenceKey.BOOKING_ID);
        duty = new DatabaseHandler(getActivity()).getDuty(booking_id);


        UploadImage.getInstance().uploadPhotos(booking_id, getActivity());
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        final View root_view = inflater.inflate(R.layout.fragment_customer__sign, container, false);
        LinearLayout layout = (LinearLayout) root_view.findViewById(R.id.sign_layout);
        sign_view = LayoutInflater.from(getActivity()).inflate(R.layout.sign_layout, null);
        View textView = LayoutInflater.from(getActivity()).inflate(R.layout.text_view, null);

        if (SharedPreferenceWriter.getInstance(getActivity()).getBoolean(SPreferenceKey.SKIP)) {
            layout.addView(sign_view);
        } else if (duty.noSignature()) {
            layout.addView(textView);
            root_view.findViewById(R.id.btn_clear).setVisibility(View.INVISIBLE);
        } else {
            layout.addView(sign_view);
        }
        root_view.findViewById(R.id.btn_submit).setOnLongClickListener(this);
        root_view.findViewById(R.id.btn_clear).setOnLongClickListener(this);
        DatabaseHandler databaseHandler = new DatabaseHandler(getActivity());
        distance = databaseHandler.getLastLocation(booking_id).getDistance();
        String actual_Drive = "1";
        if (distance > 1000) {
            double m = distance / 1000;
            long value = Math.round(m);

            if (duty.isAppBased()) {
                value = value + ((value * 10) / 100);
            } else {
                value = value + ((value * 30) / 100);
            }
            actual_Drive = String.valueOf(Math.round(value));
        }

        if (duty.isGarageCustomer()) {
            actual_Drive = actual_Drive + " + Garage Kms";
        }
        long millis = System.currentTimeMillis() - databaseHandler.getLastLocation(booking_id).getMillis();

        String time = String.format(Locale.getDefault(), "%02d:%02d:%02d",
                TimeUnit.MILLISECONDS.toHours(millis),
                TimeUnit.MILLISECONDS.toMinutes(millis) -
                        TimeUnit.HOURS.toMinutes(TimeUnit.MILLISECONDS.toHours(millis)), // The change is in this line
                TimeUnit.MILLISECONDS.toSeconds(millis) -
                        TimeUnit.MINUTES.toSeconds(TimeUnit.MILLISECONDS.toMinutes(millis)));

        try {
//            callTotalTimeKmService(root_view);

//            if (duty.isAppBased()) {
            ((TextView) root_view.findViewById(R.id.txt_total_km)).setText(actual_Drive);
//            } else {
////                int d = SharedPreferenceWriter.getInstance(getActivity()).getInt(SPreferenceKey.METER);
////                String value = String.valueOf(d);
////                ;
////                if (duty.isGarageCustomer()) {
////                    value = value + " + Garage Kms";
////                }
//
//                ((TextView) root_view.findViewById(R.id.txt_total_km)).setText(a);
//            }


            ((TextView) root_view.findViewById(R.id.txt_total_hrs)).setText(time);
        } catch (Exception e) {

            e.printStackTrace();
        }

        ((TextView) root_view.findViewById(R.id.txt_booking_id)).setText(duty.getBooking_number());

        return root_view;
    }

    // TODO: Rename method, update argument and hook method into UI event


    @Override
    public void onResume() {
        mListener.onFragmentLoad("Customer Sign", this);
        super.onResume();
    }

    @Override
    public void onAttach(Context context) {

        if (context instanceof HomeTitleChangeListener) {
            mListener = (HomeTitleChangeListener) context;
        } else {
            throw new RuntimeException(context.toString()
                    + " must implement OnFragmentInteractionListener");
        }
        super.onAttach(context);
    }

    @Override
    public void onDetach() {
        mListener = null;
        super.onDetach();
    }

    @Override
    public void onPause() {
        mListener.onFragmentLoad("Customer Sign", null);
        super.onPause();

        try {
            SharedPreferenceWriter.getInstance(getActivity()).writeStringValue(SPreferenceKey.SIGN, signature());
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private String signature() throws Exception {
        if (SharedPreferenceWriter.getInstance(getActivity()).getBoolean(SPreferenceKey.SKIP)) {
            Bitmap bMap = ((SignatureView) sign_view).getSignatureBitmap();
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            bMap.compress(Bitmap.CompressFormat.JPEG, 20, baos);
            //bMap is the bitmap object
            byte[] b = baos.toByteArray();
            int i = b.length;
            Log.e("the output is", "" + i);
            return Base64.encodeToString(b, Base64.DEFAULT);
        } else if (duty.noSignature()) {
            return "";
        } else {
            Bitmap bMap = ((SignatureView) sign_view).getSignatureBitmap();
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            bMap.compress(Bitmap.CompressFormat.JPEG, 20, baos);
            //bMap is the bitmap object
            byte[] b = baos.toByteArray();
            int i = b.length;
            Log.e("the output is", "" + i);
            return Base64.encodeToString(b, Base64.DEFAULT);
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
        FragmentManager fm = getActivity().getSupportFragmentManager();
        FragmentTransaction ft = fm.beginTransaction();
        ft.replace(R.id.container, fragment);
        ft.addToBackStack("from_welcome");
        ft.setTransition(FragmentTransaction.TRANSIT_FRAGMENT_OPEN);
        ft.commitAllowingStateLoss();
    }

    @Override
    public boolean onLongClick(View view) {
        switch (view.getId()) {
//            case R.id.btn_cancel:
//                getActivity().getSupportFragmentManager().popBackStack();
//                break;
            case R.id.btn_clear:
                SharedPreferenceWriter.getInstance(getActivity()).writeStringValue(SPreferenceKey.SIGN, "");
                ((SignatureView) sign_view).clearCanvas();
                break;
            case R.id.btn_submit:
                if (SharedPreferenceWriter.getInstance(getActivity()).getBoolean(SPreferenceKey.SKIP)) {
                    if (!((SignatureView) sign_view).isSigned()) {
                        Toast.makeText(getActivity(), "Please take Customer Sing", Toast.LENGTH_SHORT).show();
                    } else {
                        try {
                            route();
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }
                } else if (duty.noSignature()) {
                    try {
                        route();
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                } else if (!((SignatureView) sign_view).isSigned()) {
                    Toast.makeText(getActivity(), "Please take Customer Sing", Toast.LENGTH_SHORT).show();
                } else {
                    try {
                        route();
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
                break;
            default:
                break;
        }
        return false;
    }

    private String getTime() {
        // Create a DateFormatter object for displaying date in specified format.
        SimpleDateFormat formatter = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale.getDefault());

        // Create a calendar object that will convert the date and time value in milliseconds to date.
        Calendar calendar = Calendar.getInstance();
        long milliSeconds = SharedPreferenceWriter.getInstance(getActivity()).getLong(SPreferenceKey.END_TRIP_TIME);
        calendar.setTimeInMillis(milliSeconds);
        return formatter.format(calendar.getTime());
    }


    private void serviceEndTripStatus(final int reading, String distance, String map_url, String count) throws Exception {
        double lat = myLocation.getLatitude();
        double lon = myLocation.getLongitude();

        EndTrip trip = new EndTrip();
        trip.setToken(SharedPreferenceWriter.getInstance(getActivity()).getString(SPreferenceKey.TOKEN));
        trip.setBookingNo(booking_id);
        trip.setMeterreading(String.valueOf(reading));
        trip.setFromgaragekm("0");
        trip.setLat(SharedPreferenceWriter.getInstance(getActivity()).getString(SPreferenceKey.LAT));
        trip.setLon(SharedPreferenceWriter.getInstance(getActivity()).getString(SPreferenceKey.LNG));
        trip.setGpsPickUPToEndKM(distance);
        trip.setAddress("XXX000MMM");
        trip.setGarageInTime("0");
        trip.setImage(signature());
        trip.setMap(map_url);
        trip.setGarageLat(duty.getGarageLat());
        trip.setGarageLng(duty.getGarageLon());
        trip.setActual_time(getTime());
        trip.setLog("");
        trip.setRunning_details("");
        boolean recorded = new DatabaseHandler(getActivity()).recordEndTrip(trip);
        SharedPreferenceWriter.getInstance(getActivity()).writeStringValue(SPreferenceKey.TRIP_STATUS, "EndTrip");
        if (recorded) {
            SharedPreferenceWriter.getInstance(getActivity()).writeBooleanValue(SPreferenceKey.PATH_RECORDING, false);
            SharedPreferenceWriter.getInstance(getActivity()).writeBooleanValue(SPreferenceKey.TRACKING_STARTED, false);
            SharedPreferenceWriter.getInstance(getActivity()).writeBooleanValue(SPreferenceKey.IS_LAT_LNG_REQUIRED, false);
            SharedPreferenceWriter.getInstance(getActivity()).writeBooleanValue(SPreferenceKey.LOCATION_OUT, false);
            SharedPreferenceWriter.getInstance(getActivity()).writeStringValue(SPreferenceKey.TNC_BOOKING_NO, "");
            SharedPreferenceWriter.getInstance(getActivity()).writeStringValue(SPreferenceKey.BOOKING_STATUS, "");
            new DatabaseHandler(getActivity()).deleteDuty(booking_id);
            mListener.onTripComplete();
            mListener.onSignatureUpload();
            try {
                ProgressHUD.showDialog(getActivity(), getString(R.string.please_wait), true, false).show();
                sendSignature(distance);
            } catch (Exception e) {
                e.printStackTrace();
            }
        } else {
            Toast.makeText(getActivity(), "Something went wrong, Please try again", Toast.LENGTH_SHORT).show();
        }


    }

    @Override
    public void onLocationUpdate(Location location) {
        myLocation = location;
    }


    private void route() {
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
            return;
        }

        String lat = SharedPreferenceWriter.getInstance(getActivity()).getString(SPreferenceKey.LAT);
        String lng = SharedPreferenceWriter.getInstance(getActivity()).getString(SPreferenceKey.LNG);

        DatabaseHandler databaseHandler = new DatabaseHandler(getActivity());


        List<LatLng> mapPoints = databaseHandler.getRecodedLine(booking_id);
        distance = databaseHandler.getLastLocation(booking_id).getDistance();
        String actual_Drive = "1";
        if (distance > 1000) {
            double m = distance / 1000;
            long value = Math.round(m);

            if (duty.isAppBased()) {
                value = value + ((value * 10) / 100);
            } else {
                value = value + ((value * 30) / 100);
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


        if (reading == null) {
            try {
                serviceEndTripStatus(duty.getMeterReading() + Integer.parseInt(actual_Drive), actual_Drive, STATIC_MAP_API_URL, count);
            } catch (Exception e) {
                e.printStackTrace();
            }
        } else {
            try {
                serviceEndTripStatus(Integer.parseInt(reading), actual_Drive, STATIC_MAP_API_URL, count);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }


    }


    private void sendSignature(String distance) throws Exception {
        SoapEnvelop envelop = new SoapEnvelop();
        SoapBody body = new SoapBody();
        body.setCustomerSignature(new CustomerSignature()
                .setBookingNumber(booking_id)
                .setToken(SharedPreferenceWriter.getInstance(getActivity()).getString(SPreferenceKey.TOKEN))
                .setRating("3")
                .setGpsPickUPToEndKM(distance)
                .setImage(signature())
                .setActual_time(getTime())
        );
        envelop.setBody(body);
        ClientService service = ClientConnection.getInstance().createService(HttpLoggingInterceptor.Level.NONE);
        service.requestCustomerSign(envelop).enqueue(new Callback<SoapResponseEnvelope>() {

            @Override
            public void onResponse(Call<SoapResponseEnvelope> call, Response<SoapResponseEnvelope> response) {
                if (response.isSuccessful() && response != null
                        && response.body() != null
                        && response.body().getBody() != null
                        && response.body().getBody().getSignatureUploadData() != null
                        && response.body().getBody().getSignatureUploadData().getSignatureUploadResultData() != null
                        && response.body().getBody().getSignatureUploadData().getSignatureUploadResultData().getStatus() != null
                        && response.body().getBody().getSignatureUploadData().getSignatureUploadResultData().getStatus().equalsIgnoreCase("SUCCESS")) {
                    ProgressHUD.cancelDialog();
                    SharedPreferenceWriter.getInstance(getActivity()).writeBooleanValue(SPreferenceKey.IS_TRIP_RUNNING, false);
                    SharedPreferenceWriter.getInstance(getActivity()).writeStringValue(SPreferenceKey.BOOKING_ID, "");
                    SharedPreferenceWriter.getInstance(getActivity()).writeStringValue(SPreferenceKey.SIGN, "");
                    transactFragment(Extras.newInstance(String.valueOf(reading), booking_id));
                } else {
                    ProgressHUD.cancelDialog();
                    Toast.makeText(getActivity(), "Please try again!", Toast.LENGTH_SHORT).show();
                }

            }

            @Override
            public void onFailure(Call<SoapResponseEnvelope> call, Throwable t) {
                ProgressHUD.cancelDialog();
                Toast.makeText(getActivity(), "Please try again!", Toast.LENGTH_SHORT).show();
            }
        });

    }


}
