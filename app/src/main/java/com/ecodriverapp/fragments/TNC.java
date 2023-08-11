package com.ecodriverapp.fragments;


import android.app.Dialog;
import android.app.TimePickerDialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.os.Handler;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.appcompat.app.AlertDialog;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.TextView;
import android.widget.TimePicker;
import android.widget.Toast;

import com.ecodriverapp.R;
import com.ecodriverapp.callbacks.HomeTitleChangeListener;
import com.ecodriverapp.databaseHandler.DatabaseHandler;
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
import com.ecodriverapp.utils.ProgressHUD;
import com.ecodriverapp.utils.TimePickerDialogs;

import java.util.Calendar;

import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Call;
import retrofit2.Response;

/**
 * A simple {@link Fragment} subclass.
 */
public class TNC extends Fragment {
    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";
    private Duty duty;
    private String status;
    private HomeTitleChangeListener mListener;
    private AlertDialog mGPSDialog;
    private String time;

    public TNC() {
        // Required empty public constructor
    }

    public static TNC newInstance(Duty duty,String status) {
        TNC fragment = new TNC();
        Bundle args = new Bundle();
        args.putSerializable(ARG_PARAM1, duty);
        args.putString(ARG_PARAM2, status);
        fragment.setArguments(args);
        return fragment;
    }
    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            duty = (Duty) getArguments().getSerializable(ARG_PARAM1);
            status =getArguments().getString(ARG_PARAM2);
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view=inflater.inflate(R.layout.fragment_tnc, container, false);
        // Inflate the layout for this fragment
        view.findViewById(R.id.btn_ok).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view)
            {

                SharedPreferenceWriter.getInstance(getActivity()).writeBooleanValue(SPreferenceKey.LOCATION_OUT, false);
                SharedPreferenceWriter.getInstance(getActivity()).writeBooleanValue(SPreferenceKey.IS_TRIP_RUNNING, false);
                SharedPreferenceWriter.getInstance(getActivity()).writeStringValue(SPreferenceKey.TNC_BOOKING_NO,"");
                SharedPreferenceWriter.getInstance(getActivity()).writeStringValue(SPreferenceKey.BOOKING_STATUS,"");
                SharedPreferenceWriter.getInstance(getActivity()).writeStringValue(SPreferenceKey.BOOKING_ID,"");
                new DatabaseHandler(getActivity()).deleteDuty(duty.getBooking_number());
                getActivity().getSupportFragmentManager().popBackStack(null,FragmentManager.POP_BACK_STACK_INCLUSIVE);

            }
        });
        view.findViewById(R.id.txt_date_time).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

            }
        });
        setDetails(view);
        return view;
    }
    private void setDetails(View view) {
        ((TextView) view.findViewById(R.id.txt_booking_package)).setText(duty.getBooking_number() + "\n" + duty.getPackage());
        ((TextView) view.findViewById(R.id.txt_location_address)).setText(duty.getCity() + " " + duty.getPickup_place());
        ((TextView) view.findViewById(R.id.txt_date_time)).setText(duty.getPickup_date().substring(0, 10) + " " + duty.getPickup_time());
        ((TextView) view.findViewById(R.id.txt_name_company_name)).setText(duty.getGuest_name() + " " + duty.getCompany_name());
        ((TextView) view.findViewById(R.id.txt_instrunctions)).setText(duty.getSpecial_instruction());
        ((TextView) view.findViewById(R.id.txt_route)).setText(duty.getRoute());
        ((TextView) view.findViewById(R.id.txt_booker_name)).setText(duty.getBooker_name());

        if(status.equalsIgnoreCase("no_time")){
            view.findViewById(R.id.ll_time).setBackgroundColor(getResources().getColor(R.color.star_activated));
            showSetTimedDialog();
        }else {
            view.findViewById(R.id.ll_time).setEnabled(false);
        }

    }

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
    public void onDetach() {
        super.onDetach();
        mListener = null;
    }

    @Override
    public void onResume() {
        super.onResume();
        mListener.onFragmentLoad("Next Booking", null);
    }

    private void showSetTimedDialog() {
        final Dialog dialog = new Dialog(getActivity(), R.style.MyDialogTheme);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.dialog_trip);
        ((TextView) dialog.findViewById(R.id.title)).setText("Set Time");
        ((TextView) dialog.findViewById(R.id.message)).setText("No time is set for this booking, Please ask to the customer and update Time");
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.parseColor("#00000000")));
        dialog.setCancelable(false);
        dialog.findViewById(R.id.btn_yes).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                final Calendar calendar = Calendar.getInstance();
                calendar.add(Calendar.YEAR, 0);
                final TimePickerDialogs time_dialog = new TimePickerDialogs(getActivity(), new TimePickerDialog.OnTimeSetListener() {


                    @Override
                    public void onTimeSet(TimePicker timePicker, int i, int i1) {
                        if (i1 % 15 == 0 || i1 % 15 == 1 || i1 % 15 == 2 || i1 % 15 == 3 || i1 % 15 == 4) {
                            dialog.dismiss();
                            time = String.valueOf((new StringBuilder().append(i).append(":")
                                    .append(i1)));
                            try {
                                serviceTimeUpdate();
                            } catch (Exception e) {
                                e.printStackTrace();
                            }
                        } else {
                            Toast.makeText(getActivity(), "Please select time in the multiple of 15", Toast.LENGTH_SHORT).show();
                            new Handler().post(new Runnable() {
                                @Override
                                public void run() {
                                    dialog.dismiss();
                                    Toast.makeText(getActivity(), "Please click on the Date & Time to set the Time Again", Toast.LENGTH_LONG).show();

                                }
                            });
                        }
                    }
                }, calendar.getTime().getHours(), calendar.getTime().getHours(), true);
                time_dialog.show();
            }
        });
        dialog.findViewById(R.id.btn_no).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dialog.dismiss();
            }
        });
        dialog.show();
    }

    private void serviceTimeUpdate() throws Exception {
        if(!ClientConnection.getInstance().isNetworkAvailable(getActivity())){
            Toast.makeText(getActivity(), "Please check your internet connection", Toast.LENGTH_SHORT).show();
            return;
        }
        SoapEnvelop envelope = new SoapEnvelop();

        SoapBody body = new SoapBody();

        final SoapRequestData data = new SoapRequestData();
        data.setBookingNo(duty.getBooking_number());
        data.setPickUpTime(time);
        body.setUpdatePickup(data);

        envelope.setBody(body);
        ClientService service = ClientConnection.getInstance().createService(HttpLoggingInterceptor.Level.NONE);


        Call<SoapResponseEnvelope> call = service.requestUpdateTimeTNC(envelope);

        call.enqueue(new retrofit2.Callback<SoapResponseEnvelope>() {
            @Override
            public void onResponse(Call<SoapResponseEnvelope> call, final Response<SoapResponseEnvelope> response) {
                if(response.isSuccessful() && response.body().getBody().getUpdateTimeResponse()!=null && response.body().getBody().getUpdateTimeResponse().getUpdateTimeResult()!=null) {
                    SoapResponseResult result =response.body().getBody().getUpdateTimeResponse().getUpdateTimeResult();
                    if(result.getBooking_status()!=null && result.getBooking_status().equalsIgnoreCase("SUCCESS")){
                        Toast.makeText(getContext(),result.getMessage()!=null?result.getMessage():"Something went wrong, Please try again", Toast.LENGTH_SHORT).show();
                    }else {
                        Toast.makeText(getContext(),result.getMessage()!=null?result.getMessage():"Something went wrong, Please try again", Toast.LENGTH_SHORT).show();
                    }
                }
                ProgressHUD.cancelDialog();
            }

            @Override
            public void onFailure(Call<SoapResponseEnvelope> call, Throwable t) {
                try {
                    Toast.makeText(getContext(), "Something went wrong, Please try again", Toast.LENGTH_SHORT).show();
                } catch (NullPointerException e) {
                    e.printStackTrace();
                }
                ProgressHUD.cancelDialog();
            }
        });


    }

}

