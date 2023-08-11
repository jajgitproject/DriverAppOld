package com.ecodriverapp.fragments;

import android.app.DatePickerDialog;
import android.app.Dialog;
import android.app.TimePickerDialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import androidx.annotation.RequiresApi;
import com.google.android.material.navigation.NavigationView;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.DatePicker;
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
import com.ecodriverapp.response.SoapResponseEnvelope;
import com.ecodriverapp.response.SoapResponseResult;
import com.ecodriverapp.sharedprefrences.SPreferenceKey;
import com.ecodriverapp.sharedprefrences.SharedPreferenceWriter;
import com.ecodriverapp.utils.ProgressHUD;
import com.ecodriverapp.utils.TimePickerDialogs;
import com.ecodriverapp.utils.UploadImage;

import java.util.Calendar;

import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;


/**
 * A simple {@link Fragment} subclass.
 * Activities that contain this fragment must implement the
 * {@link HomeTitleChangeListener} interface
 * to handle interaction events.
 * Use the {@link Bill_copy#newInstance} factory method to
 * create an instance of this fragment.
 */
public class Bill_copy extends Fragment {
    // TODO: Rename parameter arguments, choose names that match
    // the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";

    // TODO: Rename and change types of parameters
    private String reading;
    private String booking_id;

    private HomeTitleChangeListener mListener;
    private String time;
    private String date;

    public Bill_copy() {
        // Required empty public constructor
    }

    /**
     * Use this factory method to create a new instance of
     * this fragment using the provided parameters.
     *
     * @param param1 Parameter 1.
     * @param param2 Parameter 2.
     * @return A new instance of fragment Bill_copy.
     */
    // TODO: Rename and change types and number of parameters
    public static Bill_copy newInstance(String param1, String param2) {
        Bill_copy fragment = new Bill_copy();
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
        }
        UploadImage.getInstance().uploadPhotos(booking_id, getActivity());
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment

        View view = inflater.inflate(R.layout.fragment_bill_copy, container, false);
        try {
            callServiceBill(view);
        } catch (Exception e) {
            e.printStackTrace();
        }

        view.findViewById(R.id.btn_close).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                ProgressHUD.showDialog(getActivity(), getString(R.string.please_wait), true, true).show();
                UploadImage.getInstance().removeCallbacks();
                showItem();
                try {
                    serviceCallTNC();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });
        return view;
    }

    private void showItem() {
        NavigationView navigationView = (NavigationView) getActivity().findViewById(R.id.nav_view);
        Menu nav_Menu = navigationView.getMenu();
        nav_Menu.findItem(R.id.logout).setVisible(true);
//        nav_Menu.findItem(R.id.amenities).setVisible(true);
        nav_Menu.findItem(R.id.photos).setVisible(true);
        nav_Menu.findItem(R.id.extras).setVisible(true);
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


    private void callServiceBill(final View view) throws Exception {
        if(!ClientConnection.getInstance().isNetworkAvailable(getActivity())){
            Toast.makeText(getActivity(), "Please check your internet connection", Toast.LENGTH_SHORT).show();
            return;
        }
        ProgressHUD.showDialog(getActivity(), getString(R.string.please_wait), true, true).show();
        SoapEnvelop envelop = new SoapEnvelop();
        SoapBody body = new SoapBody();
        SoapRequestData data = new SoapRequestData();

        data.setUser_token(SharedPreferenceWriter.getInstance(getActivity()).getString(SPreferenceKey.TOKEN));
        data.setBooking_no(booking_id);

        body.setGet_Customer_Bill(data);
        envelop.setBody(body);


        ClientService service = ClientConnection.getInstance().createService(HttpLoggingInterceptor.Level.NONE);
        service.requestBill(envelop).enqueue(new Callback<SoapResponseEnvelope>() {
            @Override
            public void onResponse(Call<SoapResponseEnvelope> call, Response<SoapResponseEnvelope> response) {

                if (response.isSuccessful() &&
                        response.body().getBody().getGet_Customer_BillResponse().getGet_Customer_BillResult().getRequestkey().equalsIgnoreCase("Get_Customer_Bill")
                        && response.body().getBody().getGet_Customer_BillResponse().getGet_Customer_BillResult().getStatus().equalsIgnoreCase("SUCCESS")) {
                    Toast.makeText(getActivity(), response.body().getBody().getGet_Customer_BillResponse().getGet_Customer_BillResult().getMessage(), Toast.LENGTH_SHORT).show();
                    SoapResponseResult result = response.body().getBody().getGet_Customer_BillResponse().getGet_Customer_BillResult();
                    ((TextView) view.findViewById(R.id.txt_booking_id)).setText(result.getBooking_no());
                    ((TextView) view.findViewById(R.id.txt_date)).setText(result.getDate());
                    ((TextView) view.findViewById(R.id.txt_toll)).setText(result.getToll_Parking());
                    ((TextView) view.findViewById(R.id.txt_inter_state)).setText(result.getInter_state_tax());
                    ((TextView) view.findViewById(R.id.txt_service_tax)).setText(result.getService_tax());
                    ((TextView) view.findViewById(R.id.txt_amount)).setText("INR "+result.getTotal_Amount());
                    ((TextView) view.findViewById(R.id.txt_basic_rate)).setText(result.getBasic_Rate());
                    ((TextView) view.findViewById(R.id.txt_basic_amount)).setText(result.getBasic_total_amount());
                    ((TextView) view.findViewById(R.id.txt_extra_hrs_rate)).setText(result.getExtra_Hrs_Rate());
                    ((TextView) view.findViewById(R.id.txt_extra_hrs_amount)).setText(result.getExtra_Hrs_total());
                    ((TextView) view.findViewById(R.id.txt_extra_kms_rate)).setText(result.getExtra_Kms_Rate());
                    ((TextView) view.findViewById(R.id.txt_extra_kms_amount)).setText(result.getExtra_Kms_total());
                    ((TextView) view.findViewById(R.id.txt_others_rate)).setText(result.getOthers());
                    ProgressHUD.cancelDialog();

                } else {
                    try {
                        ProgressHUD.cancelDialog();
                        Toast.makeText(getActivity(), response.body().getBody().getGet_Customer_BillResponse().getGet_Customer_BillResult().getMessage(), Toast.LENGTH_SHORT).show();
                    } catch (NullPointerException e) {
                        e.printStackTrace();
                    }
                }


            }

            @Override
            public void onFailure(Call<SoapResponseEnvelope> call, Throwable t) {
                ProgressHUD.cancelDialog();
            }
        });


    }

    @Override
    public void onDetach() {
        super.onDetach();
        mListener = null;
    }

    @Override
    public void onResume() {
        super.onResume();
        mListener.onFragmentLoad("Approx Bill Amount", null);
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


    public void serviceCallTNC() throws Exception {
        if(!ClientConnection.getInstance().isNetworkAvailable(getActivity())){
            Toast.makeText(getActivity(), "Please check your internet connection", Toast.LENGTH_SHORT).show();
            return;
        }
        SoapEnvelop envelope = new SoapEnvelop();
        SoapBody body = new SoapBody();
        final SoapRequestData data = new SoapRequestData();
        data.setBookingNo(booking_id);
        body.setTncStatus(data);
        envelope.setBody(body);
        ClientService service = ClientConnection.getInstance().createService(HttpLoggingInterceptor.Level.NONE);


        Call<SoapResponseEnvelope> call = service.requestCheckTNC(envelope);

        call.enqueue(new retrofit2.Callback<SoapResponseEnvelope>() {
            @Override
            public void onResponse(Call<SoapResponseEnvelope> call, final Response<SoapResponseEnvelope> response) {
                if(response.isSuccessful() && response.body().getBody().getTncStatusResponse()!=null && response.body().getBody().getTncStatusResponse().getTncStatusResult()!=null) {
                    SoapResponseResult result =response.body().getBody().getTncStatusResponse().getTncStatusResult();
                    DatabaseHandler handler= new DatabaseHandler(getActivity());
                    if(result.getStatus()!=null && result.getRequestkey()!=null&& result.getStatus().equalsIgnoreCase("SUCCESS") && result.getRequestkey().equalsIgnoreCase("TNC_Status")){
                        if(result.getBooking_status()!=null && result.getBooking_status().equalsIgnoreCase("available") && result.getCurrentDuties().size()>0){
                            transactFragment(TNC.newInstance(result.getCurrentDuties().get(0),"available"));
                            SharedPreferenceWriter.getInstance(getActivity()).writeStringValue(SPreferenceKey.BOOKING_STATUS,"available");
                            SharedPreferenceWriter.getInstance(getActivity()).writeStringValue(SPreferenceKey.TNC_BOOKING_NO,result.getCurrentDuties().get(0).getBooking_number());
                            handler.addDuties(result.getCurrentDuties().get(0));
                        }else if(result.getBooking_status()!=null && result.getBooking_status().equalsIgnoreCase("no_time") && result.getCurrentDuties().size()>0){
                            transactFragment(TNC.newInstance(result.getCurrentDuties().get(0),"no_time"));
                            SharedPreferenceWriter.getInstance(getActivity()).writeStringValue(SPreferenceKey.TNC_BOOKING_NO,result.getCurrentDuties().get(0).getBooking_number());
                            handler.addDuties(result.getCurrentDuties().get(0));
                            SharedPreferenceWriter.getInstance(getActivity()).writeStringValue(SPreferenceKey.BOOKING_STATUS,"no_time");
                        }else if(result.getBooking_status()!=null && result.getBooking_status().equalsIgnoreCase("no_booking")){
                            SharedPreferenceWriter.getInstance(getActivity()).writeStringValue(SPreferenceKey.BOOKING_STATUS,"no_booking");
                            showSetTimedDialog();
                        }else {
                            Toast.makeText(getContext(), "Something went wrong, Please try again", Toast.LENGTH_SHORT).show();
                        }
                    }else{
                        Toast.makeText(getActivity(), result.getMessage()!=null?result.getMessage():"Something went wrong, Please try again", Toast.LENGTH_SHORT).show();
                    }
                    ProgressHUD.cancelDialog();
                }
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

    private void transactFragment(Fragment fragment) {
        FragmentManager fm = getActivity().getSupportFragmentManager();
        FragmentTransaction ft = fm.beginTransaction();
        ft.replace(R.id.container, fragment);
        ft.addToBackStack("Bill_copy");
        ft.setTransition(FragmentTransaction.TRANSIT_FRAGMENT_OPEN);
        ft.commitAllowingStateLoss();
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
                    time = String.valueOf((new StringBuilder().append(i).append(":").append(i1==0?"00":i1)));
                    try {
                        ProgressHUD.showDialog(getActivity(), getString(R.string.please_wait), true, true).show();
                        serviceNextBooking();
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
        }, calendar.getTime().getHours(), calendar.getTime().getHours(), true);

        DatePickerDialog dialog = new DatePickerDialog(getActivity(), new DatePickerDialog.OnDateSetListener() {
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

    private void serviceNextBooking() throws Exception {
        if(!ClientConnection.getInstance().isNetworkAvailable(getActivity())){
            Toast.makeText(getActivity(), "Please check your internet connection", Toast.LENGTH_SHORT).show();
            return;
        }
        SoapEnvelop envelope = new SoapEnvelop();

        SoapBody body = new SoapBody();

        final SoapRequestData data = new SoapRequestData();
        data.setToken(SharedPreferenceWriter.getInstance(getActivity()).getString(SPreferenceKey.TOKEN));
        data.setBookingNo(booking_id);
        data.setPickupdate(date);
        data.setPickuptime(time);
        body.setTncCreateBooking(data);

        envelope.setBody(body);
        ClientService service = ClientConnection.getInstance().createService(HttpLoggingInterceptor.Level.NONE);
        Call<SoapResponseEnvelope> call = service.requestUpdateTimeDateTNC(envelope);

        call.enqueue(new retrofit2.Callback<SoapResponseEnvelope>() {
            @Override
            public void onResponse(Call<SoapResponseEnvelope> call, final Response<SoapResponseEnvelope> response) {
                if(response.isSuccessful() && response.body().getBody().getTncCreateBookingResponse()!=null && response.body().getBody().getTncCreateBookingResponse().getTncCreateBookingResult()!=null) {
                    SoapResponseResult result =response.body().getBody().getTncCreateBookingResponse().getTncCreateBookingResult();
                    if(result.getStatus()!=null && result.getStatus().equalsIgnoreCase("SUCCESS")){
                        Toast.makeText(getContext(),result.getMessage()!=null?result.getMessage():"Something went wrong, Please try again", Toast.LENGTH_SHORT).show();
                        try {
                            serviceCallTNC();
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }else {
                        Toast.makeText(getContext(),result.getMessage()!=null?result.getMessage():"Something went wrong, Please try again", Toast.LENGTH_SHORT).show();
                    }

                    ProgressHUD.cancelDialog();
                }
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

    private void showSetTimedDialog() {
        final Dialog dialog = new Dialog(getActivity(), R.style.MyDialogTheme);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.dialog_trip);
        ((TextView) dialog.findViewById(R.id.title)).setText("Set Time");
        ((TextView) dialog.findViewById(R.id.message)).setText("No next booking available, Please ask to the customer for next booking");
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.parseColor("#00000000")));
        dialog.setCancelable(false);
        dialog.findViewById(R.id.btn_yes).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dialog.dismiss();
                datePicker();
            }
        });

        dialog.findViewById(R.id.btn_no).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dialog.dismiss();
                SharedPreferenceWriter.getInstance(getActivity()).writeBooleanValue(SPreferenceKey.LOCATION_OUT,false);
                SharedPreferenceWriter.getInstance(getActivity()).writeBooleanValue(SPreferenceKey.IS_TRIP_RUNNING,false);
                SharedPreferenceWriter.getInstance(getActivity()).writeStringValue(SPreferenceKey.TNC_BOOKING_NO,"");
                SharedPreferenceWriter.getInstance(getActivity()).writeStringValue(SPreferenceKey.BOOKING_STATUS,"");
                SharedPreferenceWriter.getInstance(getActivity()).writeStringValue(SPreferenceKey.BOOKING_ID,"");
                getActivity().getSupportFragmentManager().popBackStack(null,FragmentManager.POP_BACK_STACK_INCLUSIVE);
            }
        });
        dialog.show();
    }

}
