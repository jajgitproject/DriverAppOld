package com.ecodriverapp.fragments;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import com.ecodriverapp.R;
import com.ecodriverapp.activity.Home;
import com.ecodriverapp.callbacks.HomeTitleChangeListener;
import com.ecodriverapp.network.ClientConnection;
import com.ecodriverapp.network.ClientService;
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
import com.ecodriverapp.utils.TripStatus;

import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * A simple {@link Fragment} subclass.
 * Activities that contain this fragment must implement the
 * {@link DutyDetails} interface
 * to handle interaction events.
 * Use the {@link DutyDetails#newInstance} factory method to
 * create an instance of this fragment.
 */
public class DutyDetails extends Fragment implements View.OnLongClickListener {
    // TODO: Rename parameter arguments, choose names that match
    // the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";
    private String status = "";

    // TODO: Rename and change types of parameters
    private Duty duty;
    private int i;

    private HomeTitleChangeListener mListener;

    public DutyDetails() {
        // Required empty public constructor
    }

    /**
     * Use this factory method to create a new instance of
     * this fragment using the provided parameters.
     *
     * @param param1 Parameter 1.
     * @return A new instance of fragment DutyDetails.
     */
    // TODO: Rename and change types and number of parameters
    public static DutyDetails newInstance(Duty param1, int i) {
        DutyDetails fragment = new DutyDetails();
        Bundle args = new Bundle();
        args.putSerializable(ARG_PARAM2, param1);
        args.putInt(ARG_PARAM1, i);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            duty = (Duty) getArguments().getSerializable(ARG_PARAM2);
            i = getArguments().getInt(ARG_PARAM1);
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_duty_details, container, false);
        setDetails(view);
        setButtonPreference(view, i);
        view.findViewById(R.id.btn_accept).setOnLongClickListener(this);
        view.findViewById(R.id.btn_problem).setOnLongClickListener(this);
        view.findViewById(R.id.btn_cancel).setOnLongClickListener(this);
        view.findViewById(R.id.btn_location_out).setEnabled(false);
        view.findViewById(R.id.btn_location_out).setOnLongClickListener(this);
        view.findViewById(R.id.ll_mobile).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(Intent.ACTION_DIAL).setData(Uri.parse("tel:01140794079")));
            }
        });
        return view;
    }


    private void setButtonPreference(View view, int i) {
        switch (i) {
            case 0:
                view.findViewById(R.id.btn_location_out).setVisibility(View.VISIBLE);
                ProgressHUD.showDialog(getActivity(), getString(R.string.please_wait), true, false).show();
                try {
                    serviceLocationOut(view);
                } catch (Exception e) {
                    e.printStackTrace();
                }
                break;
            case 1:
                view.findViewById(R.id.btn_accept).setVisibility(View.VISIBLE);
                break;
            case 2:
                view.findViewById(R.id.btn_problem).setVisibility(View.GONE);
                break;
            default:
                break;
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
                    + " must implement OnFragmentInteractionListener");
        }
    }

    @Override
    public void onResume() {
        mListener.onFragmentLoad("Next Booking", null);
        super.onResume();
    }

    @Override
    public void onPause() {
        super.onPause();
    }


    @Override
    public void onDetach() {
        super.onDetach();
    }

    private void serviceOnGoOffDuty() throws Exception {
        if (!ClientConnection.getInstance().isNetworkAvailable(getActivity())) {
            Toast.makeText(getActivity(), "Please check your internet connection", Toast.LENGTH_SHORT).show();
            return;
        }
        SoapEnvelop envelop = new SoapEnvelop();
        SoapBody body = new SoapBody();
        SoapRequestData data = new SoapRequestData();
        data.setToken(SharedPreferenceWriter.getInstance(getActivity()).getString(SPreferenceKey.TOKEN));
        data.setStatus("ON DUTY");
        body.setDriverStatusData(data);
        envelop.setBody(body);

        ClientService service = ClientConnection.getInstance().createService(HttpLoggingInterceptor.Level.NONE);
        service.requestDriverStatus(envelop).enqueue(new Callback<SoapResponseEnvelope>() {
            @Override
            public void onResponse(Call<SoapResponseEnvelope> call, Response<SoapResponseEnvelope> response) {
                if (response.isSuccessful() && response.body().getBody().getDriverStatusData().getDriverStatusResultData().getRequestkey().equalsIgnoreCase("Update_Driver_Status")) {
                    SharedPreferenceWriter.getInstance(getActivity()).writeStringValue(SPreferenceKey.DRIVERSTATUS, "ON DUTY");
                    try {
                        tripStatus("Driver Accept Duty");
                    } catch (Exception e) {
                        ProgressHUD.cancelDialog();
                        e.printStackTrace();
                    }
                }
                ProgressHUD.cancelDialog();
            }

            @Override
            public void onFailure(Call<SoapResponseEnvelope> call, Throwable t) {
                ProgressHUD.cancelDialog();
            }
        });
    }

    private void tripStatus(final String status) throws Exception {
        if (!ClientConnection.getInstance().isNetworkAvailable(getActivity())) {
            android.widget.Toast.makeText(getActivity(), "Please check your internet connection", Toast.LENGTH_SHORT).show();
            return;
        }
        if (LocationUtils.getContext().getLocation() == null || LocationUtils.getContext().getLocation().getLatitude() == 0.0) {
            android.widget.Toast.makeText(getActivity(), "Please check your location service", Toast.LENGTH_SHORT).show();
            return;
        }
        this.status = status;
        SharedPreferenceWriter writer = SharedPreferenceWriter.getInstance(getActivity());
        new TripStatus(this, writer.getString(SPreferenceKey.TOKEN), duty.getBooking_number(), status, LocationUtils.getContext().getLocation(), new TripStatus.OnResponseListener() {
            @Override
            public void onError(Call<SoapResponseEnvelope> call, Throwable t) {
                Toast.makeText(getActivity(), "Please check your GPS setting", Toast.LENGTH_SHORT).show();
                ProgressHUD.cancelDialog();
            }

            @Override
            public void onSuccess(SoapResponseResult result) {

                if (result.getStatus().equalsIgnoreCase("SUCCESS") && result.getRequestkey().equalsIgnoreCase("UpdateTripStatus")) {

                    if (result.getTripstatus().equalsIgnoreCase("Driver Accept Duty")) {
                        SharedPreferenceWriter.getInstance(getActivity()).writeBooleanValue(SPreferenceKey.DUTYACCEPTED, true);
                        getActivity().getSupportFragmentManager().popBackStack();
//                        transactFragment(Photo.newInstance(duty.getBooking_number(),duty.getPickup_place()));
                        SharedPreferenceWriter.getInstance(getActivity()).writeStringValue(SPreferenceKey.PICKUP, duty.getPickup_place());
//                        SharedPreferenceWriter.getInstance(getActivity()).writeStringValue(SPreferenceKey.BOOKING_NO,duty.getBooking_number());
                    } else if (result.getTripstatus().equalsIgnoreCase("Driver Cancel Duty")) {
                        SharedPreferenceWriter.getInstance(getActivity()).writeBooleanValue(SPreferenceKey.DUTYACCEPTED, false);
                        getActivity().getSupportFragmentManager().popBackStack();

                    } else if (result.getTripstatus().equalsIgnoreCase("Driver Have A Problem")) {
                        SharedPreferenceWriter.getInstance(getActivity()).writeBooleanValue(SPreferenceKey.DUTYACCEPTED, false);
                        getActivity().getSupportFragmentManager().popBackStack();

                    }

                } else {
                    Toast.makeText(getActivity(), result.getMessage(), Toast.LENGTH_SHORT).show();
                }

                ProgressHUD.cancelDialog();

            }

            @Override
            public void onFailure(SoapResponseResult result) {

                ProgressHUD.cancelDialog();
            }
        });

    }

    private void transactFragment(Fragment fragment) {
        FragmentManager fm = getActivity().getSupportFragmentManager();
        FragmentTransaction ft = fm.beginTransaction();
        ft.replace(R.id.container, fragment);
        ft.addToBackStack("from_welcome");
        ft.setTransition(FragmentTransaction.TRANSIT_FRAGMENT_OPEN);
        ft.commitAllowingStateLoss();
    }

    private void setDetails(View view) {
        ((TextView) view.findViewById(R.id.txt_booking_package)).setText(duty.getBooking_number() + "\n" + duty.getPackage());
        ((TextView) view.findViewById(R.id.txt_slip_no)).setText(duty.getDsNo());
        ((TextView) view.findViewById(R.id.txt_guest_mobile)).setText(duty.getGuest_mobile());
        ((TextView) view.findViewById(R.id.txt_location_address)).setText(duty.getCity() + " " + duty.getPickup_place());
        ((TextView) view.findViewById(R.id.txt_date_time)).setText(duty.getPickup_date().substring(0, 10) + " " + duty.getPickup_time());
        ((TextView) view.findViewById(R.id.txt_name_company_name)).setText(duty.getGuest_name() + " " + duty.getCompany_name());
        ((TextView) view.findViewById(R.id.txt_instrunctions)).setText(duty.getSpecial_instruction());
        ((TextView) view.findViewById(R.id.txt_route)).setText(duty.getRoute());
        ((TextView) view.findViewById(R.id.txt_booker_name)).setText(duty.getBooker_name());
        ((TextView) view.findViewById(R.id.txt_location_out_time)).setText(duty.getLocatiot_out_time());
    }

    @Override
    public boolean onLongClick(View v) {
        switch (v.getId()) {


            case R.id.btn_problem:
                ProgressHUD.showDialog(getActivity(), getString(R.string.please_wait), true, false).show();
                try {
                    tripStatus("Driver Have A Problem");
                } catch (Exception e) {
                    e.printStackTrace();
                }
                break;
            case R.id.btn_accept:

                ProgressHUD.showDialog(getActivity(), getString(R.string.please_wait), true, false).show();
                try {
                    serviceOnGoOffDuty();
//                    tripStatus("Driver Accept Duty");
                } catch (Exception e) {
                    e.printStackTrace();
                }
                break;
            case R.id.btn_cancel:
                getActivity().getSupportFragmentManager().popBackStack();
//                try {
//                    tripStatus("Driver Cancel Duty");
//                } catch (Exception e) {
//                    e.printStackTrace();
//                }
                break;
            case R.id.btn_location_out:
                ProgressHUD.showDialog(getActivity(), getString(R.string.please_wait), true, true).show();
                try {
                    callServicePhotosUploaded();
                } catch (Exception e) {
                    ProgressHUD.cancelDialog();
                    e.printStackTrace();
                }
                break;
            default:
                break;
        }
        return false;
    }


    private void serviceLocationOut(final View view) throws Exception {
        if (!ClientConnection.getInstance().isNetworkAvailable(getActivity())) {
            Toast.makeText(getActivity(), "Please check your internet connection", Toast.LENGTH_SHORT).show();
            return;
        }

        SoapEnvelop envelope = new SoapEnvelop();
        SoapBody body = new SoapBody();
        SoapRequestData data = new SoapRequestData();
        data.setToken(SharedPreferenceWriter.getInstance(getActivity()).getString(SPreferenceKey.TOKEN));
        data.setBookink_no(duty.getBooking_number());
        body.setLocationOutTwoHour(data);
        envelope.setBody(body);
        ClientService service = ClientConnection.getInstance().createService(HttpLoggingInterceptor.Level.NONE);


        service.requestCheckLocationOut(envelope).enqueue(new Callback<SoapResponseEnvelope>() {
            @Override
            public void onResponse(Call<SoapResponseEnvelope> call, Response<SoapResponseEnvelope> response) {
                if (response.isSuccessful()) {
                    if (response.body().getBody().getLocationOutStatusResponse() != null && response.body().getBody().getLocationOutStatusResponse().getLocationOutStatusResult() != null) {
                        SoapResponseResult result = response.body().getBody().getLocationOutStatusResponse().getLocationOutStatusResult();
                        if (result.getStatus() != null && result.getStatus().equalsIgnoreCase("SUCCESS")) {
                            if (duty.isSelectable()) {
                                view.findViewById(R.id.btn_location_out).setEnabled(true);
                            } else {
                                if (!getActivity().isFinishing())
                                    Toast.makeText(getActivity(), "Please start with first duty.", Toast.LENGTH_SHORT).show();
                            }
                        } else {
                            String msg = response.body().getBody().getLocationOutStatusResponse().getLocationOutStatusResult().getMessage();
                            Toast.makeText(getActivity(), msg != null ? msg : "Something went wrong, please try again", Toast.LENGTH_SHORT).show();
                        }

                    }
                }
                ProgressHUD.cancelDialog();
            }

            @Override
            public void onFailure(Call<SoapResponseEnvelope> call, Throwable t) {
                ProgressHUD.cancelDialog();

            }
        });


    }

    private void callServicePhotosUploaded() throws Exception {
        if (!ClientConnection.getInstance().isNetworkAvailable(getActivity())) {
            Toast.makeText(getActivity(), "Please check your internet connection", Toast.LENGTH_SHORT).show();
            ProgressHUD.cancelDialog();
            return;
        }


        SoapEnvelop envelope = new SoapEnvelop();
        SoapBody body = new SoapBody();
        SoapRequestData data = new SoapRequestData();
        data.setBookingNo(duty.getBooking_number());
        body.setPhotosCheck(data);
        envelope.setBody(body);
        ClientService service = ClientConnection.getInstance().createService(HttpLoggingInterceptor.Level.NONE);


        service.requestCheckPhoto(envelope).enqueue(new Callback<SoapResponseEnvelope>() {
            @Override
            public void onResponse(Call<SoapResponseEnvelope> call, Response<SoapResponseEnvelope> response) {
                if (response.isSuccessful()) {
                    if (response.body() != null && response.body().getBody() != null && response.body().getBody().getCheckPhotosUploadResponse() != null && response.body().getBody().getCheckPhotosUploadResponse().getCheckPhotosUploadResult() != null) {
                        if (response.body().getBody().getCheckPhotosUploadResponse().getCheckPhotosUploadResult().getStatus().equalsIgnoreCase("SUCCESS")
                                && duty != null && duty.getBooking_number() != null && SharedPreferenceWriter.getInstance(getActivity()).getInt(SPreferenceKey.PHOTO_UPLOADED) >= 6) {
                            mListener.onLocationOut(duty.getBooking_number(), 1);
                        } else if (response.body().getBody().getCheckPhotosUploadResponse().getCheckPhotosUploadResult().getStatus() != null
                                && response.body().getBody().getCheckPhotosUploadResponse().getCheckPhotosUploadResult().getStatus().equalsIgnoreCase("FAILURE")
                                && duty != null && duty.getBooking_number() != null) {
                            String msg = response.body().getBody().getCheckPhotosUploadResponse().getCheckPhotosUploadResult().getMessage();
                            Toast.makeText(getActivity(), msg != null ? msg : "Something went wrong, please try again", Toast.LENGTH_SHORT).show();
                            transactFragment(Photo.newInstance(duty.getBooking_number(), ""));
                        } else if (SharedPreferenceWriter.getInstance(getActivity()).getInt(SPreferenceKey.PHOTO_UPLOADED) != 6) {
                            Toast.makeText(getActivity(), "Please upload all photos, body temperature & self declaration !", Toast.LENGTH_SHORT).show();
                            transactFragment(Photo.newInstance(duty.getBooking_number(), ""));
                        } else {
                            String msg = response.body().getBody().getCheckPhotosUploadResponse().getCheckPhotosUploadResult().getMessage();
                            Toast.makeText(getActivity(), msg != null ? msg : "Something went wrong, please try again", Toast.LENGTH_SHORT).show();
                        }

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


    private void serviceGTrack(final String status) throws Exception {


    }
}
