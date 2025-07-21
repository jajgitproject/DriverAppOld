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
    private static final String ARG_PARAM3 = "param3";

    // TODO: Rename and change types of parameters
    private String reading;
    private String booking_id;
    private String time;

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
    public static Customer_Sign newInstance(String param1, String param2, String param3) {
        Customer_Sign fragment = new Customer_Sign();
        Bundle args = new Bundle();
        args.putString(ARG_PARAM1, param1);
        args.putString(ARG_PARAM2, param2);
        args.putString(ARG_PARAM3, param3);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (getArguments() != null) {
            reading = getArguments().getString(ARG_PARAM1);
            time = getArguments().getString(ARG_PARAM3);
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
                value = value + ((value * 15) / 100);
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
                            sendSignature(String.valueOf(distance));
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }
                } else if (duty.noSignature()) {
                    try {
                        sendSignature(String.valueOf(distance));
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                } else if (!((SignatureView) sign_view).isSigned()) {
                    Toast.makeText(getActivity(), "Please take Customer Sing", Toast.LENGTH_SHORT).show();
                } else {
                    try {
                        sendSignature(String.valueOf(distance));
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

    @Override
    public void onLocationUpdate(Location location) {
        myLocation = location;
    }

    private void sendSignature(String distance) throws Exception {
        if(!ClientConnection.getInstance().isNetworkAvailable(getActivity())){
            Toast.makeText(getActivity(), "Please check your internet connection", Toast.LENGTH_SHORT).show();
            return;
        }
        ProgressHUD.showDialog(getActivity(), getString(R.string.please_wait), true, false).show();
        SoapEnvelop envelop = new SoapEnvelop();
        SoapBody body = new SoapBody();
        body.setCustomerSignature(new CustomerSignature()
                .setBookingNumber(booking_id)
                .setToken(SharedPreferenceWriter.getInstance(getActivity()).getString(SPreferenceKey.TOKEN))
                .setRating("3")
                .setGpsPickUPToEndKM(distance)
                .setImage(signature())
                .setActual_time(time)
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
                    DatabaseHandler handler = new DatabaseHandler(getActivity());
                    handler.deleteDuty(booking_id);
                    handler.close();
                    SharedPreferenceWriter.getInstance(getActivity()).writeBooleanValue(SPreferenceKey.IS_TRIP_RUNNING, false);
                    SharedPreferenceWriter.getInstance(getActivity()).writeStringValue(SPreferenceKey.BOOKING_ID, "");
                    SharedPreferenceWriter.getInstance(getActivity()).writeStringValue(SPreferenceKey.SIGN, "");
                    EndTrip trip1 = new DatabaseHandler(getActivity()).getEndTrip();
                    if (trip1.getBookingNo() == null && !SharedPreferenceWriter.getInstance(getActivity()).getBoolean(SPreferenceKey.LOCATION_OUT)) {
                        mListener.onTripComplete();
                    }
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
