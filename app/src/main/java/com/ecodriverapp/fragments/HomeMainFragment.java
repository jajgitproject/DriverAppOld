package com.ecodriverapp.fragments;

import android.content.Context;
import android.os.Bundle;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import com.ecodriverapp.R;
import com.ecodriverapp.callbacks.DrawerLocker;
import com.ecodriverapp.callbacks.HomeTitleChangeListener;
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

import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;


/**
 * A simple {@link Fragment} subclass.
 * Activities that contain this fragment must implement the
 * {@link HomeMainFragment} interface
 * to handle interaction events.
 * Use the {@link HomeMainFragment#newInstance} factory method to
 * create an instance of this fragment.
 */
public class HomeMainFragment extends Fragment implements View.OnClickListener, View.OnLongClickListener {
    // TODO: Rename parameter arguments, choose names that match
    // the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";

    // TODO: Rename and change types of parameters
    private SoapResponseResult result;
    private HomeTitleChangeListener mListener;
    private String sendStatus;
    private DrawerLocker lockeListener;

//    private OnFragmentInteractionListener mListener;

    public HomeMainFragment() {
        // Required empty public constructor
    }

    /**
     * Use this factory method to create a new instance of
     * this fragment using the provided parameters.
     *
     * @param result Parameter 1.
     * @return A new instance of fragment HomeMainFragment.
     */
    // TODO: Rename and change types and number of parameters
    public static HomeMainFragment newInstance(SoapResponseResult result) {
        HomeMainFragment fragment = new HomeMainFragment();
        Bundle args = new Bundle();
        args.putSerializable(ARG_PARAM1, result);
        fragment.setArguments(args);
        return fragment;
    }
    public static HomeMainFragment newInstance() {
        HomeMainFragment fragment = new HomeMainFragment();
        Bundle args = new Bundle();
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            result = (SoapResponseResult) getArguments().getSerializable(ARG_PARAM1);
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_home_main_fragment, container, false);
        SharedPreferenceWriter writer = SharedPreferenceWriter.getInstance(getActivity());
        ((TextView) view.findViewById(R.id.txt_cab_no)).setText(writer.getString(SPreferenceKey.CABNUMBER));
        ((TextView) view.findViewById(R.id.txt_cab_type)).setText(writer.getString(SPreferenceKey.CABTYPE));
        ((TextView) view.findViewById(R.id.txt_driver_name)).setText("Driver Name : " + writer.getString(SPreferenceKey.DRIVERNAME));

        view.findViewById(R.id.btn_go_off_duty).setOnLongClickListener(this);
        view.findViewById(R.id.btn_next_duty).setOnClickListener(this);
        setDriverStatus(view);
        lockeListener.setDrawerEnabled(true);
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
        if(context instanceof DrawerLocker){
            lockeListener= (DrawerLocker) context;
            lockeListener.setDrawerEnabled(true);
        }
    }

    @Override
    public void onDetach() {
        super.onDetach();
//        mListener = null;
    }

    @Override
    public void onResume() {
        super.onResume();
        mListener.onFragmentLoad("Home", null);
    }

    @Override
    public void onClick(View v) {

        switch (v.getId()) {
            case R.id.btn_next_duty:
                transactFragment(new Today());
                break;
            default:
                break;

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
        FragmentManager fm = getActivity().getSupportFragmentManager();
        FragmentTransaction ft = fm.beginTransaction();
        ft.replace(R.id.container, fragment);
        ft.addToBackStack("from_welcome");
        ft.setTransition(FragmentTransaction.TRANSIT_FRAGMENT_OPEN);
        ft.commitAllowingStateLoss();
    }


    private void serviceOnGoOffDuty(final View view) throws Exception {
        if(!ClientConnection.getInstance().isNetworkAvailable(getActivity())){
            Toast.makeText(getActivity(), "Please check your internet connection", Toast.LENGTH_SHORT).show();
            return;
        }
        SoapEnvelop envelop = new SoapEnvelop();
        SoapBody body = new SoapBody();
        SoapRequestData data = new SoapRequestData();
        data.setToken(SharedPreferenceWriter.getInstance(getActivity()).getString(SPreferenceKey.TOKEN));
        data.setStatus(sendStatus);
        body.setDriverStatusData(data);
        envelop.setBody(body);

        ClientService service = ClientConnection.getInstance().createService(HttpLoggingInterceptor.Level.NONE);
        service.requestDriverStatus(envelop).enqueue(new Callback<SoapResponseEnvelope>() {
            @Override
            public void onResponse(Call<SoapResponseEnvelope> call, Response<SoapResponseEnvelope> response) {
                if (response.isSuccessful() && response.body().getBody().getDriverStatusData().getDriverStatusResultData().getRequestkey().equalsIgnoreCase("Update_Driver_Status")) {
                    Toast.makeText(getActivity(), response.body().getBody().getDriverStatusData().getDriverStatusResultData().getMessage(), Toast.LENGTH_SHORT).show();
//                    startActivity(new Intent(Home.this, Login.class).setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK));
//                    overridePendingTransition(R.anim.pull_in_left, R.anim.push_out_right);
//                    finish();
                    setPreference(view);
                }
                ProgressHUD.cancelDialog();
            }

            @Override
            public void onFailure(Call<SoapResponseEnvelope> call, Throwable t) {
                ProgressHUD.cancelDialog();
            }
        });
    }


    private void setDriverStatus(View view) {

        if (!SharedPreferenceWriter.getInstance(getActivity()).getString(SPreferenceKey.DRIVERSTATUS).equalsIgnoreCase("")
                && SharedPreferenceWriter.getInstance(getActivity()).getString(SPreferenceKey.DRIVERSTATUS).equalsIgnoreCase("OFF DUTY")) {
            view.findViewById(R.id.btn_go_off_duty).setBackgroundResource(R.color.green_btn_color);
            ((Button) view.findViewById(R.id.btn_go_off_duty)).setText("Go On Duty");
            sendStatus = "ON DUTY";
        } else if (!SharedPreferenceWriter.getInstance(getActivity()).getString(SPreferenceKey.DRIVERSTATUS).equalsIgnoreCase("")
                && SharedPreferenceWriter.getInstance(getActivity()).getString(SPreferenceKey.DRIVERSTATUS).equalsIgnoreCase("ON DUTY")) {
            view.findViewById(R.id.btn_go_off_duty).setBackgroundResource(R.color.black_btn_color);
            ((Button) view.findViewById(R.id.btn_go_off_duty)).setText("Go Off Duty");
            sendStatus = "OFF DUTY";
        } else {
            view.findViewById(R.id.btn_go_off_duty).setBackgroundResource(R.color.black_btn_color);
            SharedPreferenceWriter.getInstance(getActivity()).writeStringValue(SPreferenceKey.DRIVERSTATUS, "ON DUTY");
        }
    }

    private void setPreference(View view) {
        if (SharedPreferenceWriter.getInstance(getActivity()).getString(SPreferenceKey.DRIVERSTATUS).equalsIgnoreCase("OFF DUTY")) {
            SharedPreferenceWriter.getInstance(getActivity()).writeStringValue(SPreferenceKey.DRIVERSTATUS, "ON DUTY");
        } else {
            SharedPreferenceWriter.getInstance(getActivity()).writeStringValue(SPreferenceKey.DRIVERSTATUS, "OFF DUTY");

        }
        setDriverStatus(view);
    }

    @Override
    public boolean onLongClick(View view) {
        switch (view.getId()) {
            case R.id.btn_go_off_duty:
//                mListener.onOffDuty();
                try {
                    ProgressHUD.showDialog(getActivity(), getString(R.string.please_wait), true, true).show();
                    serviceOnGoOffDuty(view.getRootView());
                } catch (Exception e) {
                    e.printStackTrace();
                }
                break;
        }
        return false;
    }
}
