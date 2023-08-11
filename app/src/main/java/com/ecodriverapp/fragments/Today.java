package com.ecodriverapp.fragments;

import android.content.Context;
import android.os.Bundle;
import com.google.android.material.tabs.TabLayout;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentStatePagerAdapter;
import androidx.viewpager.widget.PagerAdapter;
import androidx.viewpager.widget.ViewPager;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.Toast;

import com.ecodriverapp.R;
import com.ecodriverapp.callbacks.HomeTitleChangeListener;
import com.ecodriverapp.network.ClientConnection;
import com.ecodriverapp.network.ClientService;
import com.ecodriverapp.request.SoapBody;
import com.ecodriverapp.request.SoapEnvelop;
import com.ecodriverapp.request.SoapRequestData;
import com.ecodriverapp.response.Duty;
import com.ecodriverapp.response.SoapResponseEnvelope;
import com.ecodriverapp.sharedprefrences.SPreferenceKey;
import com.ecodriverapp.sharedprefrences.SharedPreferenceWriter;
import com.ecodriverapp.utils.ProgressHUD;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;


/**
 * A simple {@link Fragment} subclass.
 * Activities that contain this fragment must implement the
 * {@link Today} interface
 * to handle interaction events.
 * Use the {@link Today#newInstance} factory method to
 * create an instance of this fragment.
 */
public class Today extends Fragment implements View.OnLongClickListener {
    // TODO: Rename parameter arguments, choose names that match
    // the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";
    List<BookingServiceListener> listeners = new CopyOnWriteArrayList<BookingServiceListener>();
    Accepted accepted;
    NotAccepted notAccepted;
    Completed completed;
    // TODO: Rename and change types of parameters
    private String mParam1;
    private String mParam2;
    private String sendStatus;
    private HomeTitleChangeListener mListener;
    private ViewPager pager;
    private TabLayout tabs;
    private BookingServiceListener listener;
    private View view;


    public Today() {
        // Required empty public constructor
    }

    /**
     * Use this factory method to create a new instance of
     * this fragment using the provided parameters.
     *
     * @param param1 Parameter 1.
     * @param param2 Parameter 2.
     * @return A new instance of fragment Today.
     */
    // TODO: Rename and change types and number of parameters
    public static Today newInstance(String param1, String param2) {
        Today fragment = new Today();
        Bundle args = new Bundle();
        args.putString(ARG_PARAM1, param1);
        args.putString(ARG_PARAM2, param2);
        fragment.setArguments(args);
        return fragment;
    }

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
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            mParam1 = getArguments().getString(ARG_PARAM1);
            mParam2 = getArguments().getString(ARG_PARAM2);
        }
        accepted = Accepted.newInstance("", "");
        notAccepted = NotAccepted.newInstance("", "");
        completed = Completed.newInstance("", "");
    }

    @Override
    public void onResume() {
        super.onResume();
        mListener.onFragmentLoad("Today", null);
        callService(0);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        if (view != null) {
            return view;
        }
        view = inflater.inflate(R.layout.fragment_today, container, false);

        pager = (ViewPager) view.findViewById(R.id.viewpager);
        setupViewPager(pager);
        tabs = (TabLayout) view.findViewById(R.id.tabs);
        setupTabLayout();
        tabs.setupWithViewPager(pager);
        view.findViewById(R.id.btn_go_off_duty).setOnLongClickListener(this);
        setDriverStatus(view);
        view.findViewById(R.id.btn_back).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                getActivity().onBackPressed();
            }
        });

        pager.setOffscreenPageLimit(2);
        pager.addOnPageChangeListener(new ViewPager.OnPageChangeListener() {
            @Override
            public void onPageScrolled(int position, float positionOffset, int positionOffsetPixels) {

            }

            @Override
            public void onPageSelected(int position) {
                if(SharedPreferenceWriter.getInstance(getActivity()).getBoolean(SPreferenceKey.LOCATION_OUT)){
                    Toast.makeText(getActivity(), "Please complete your current duty first.", Toast.LENGTH_SHORT).show();
                    tabs.getTabAt(1).select();
                }
//                callService(position);
            }

            @Override
            public void onPageScrollStateChanged(int state) {

            }
        });

        if(SharedPreferenceWriter.getInstance(getActivity()).getBoolean(SPreferenceKey.LOCATION_OUT)){

            try {
                tabs.getTabAt(1).select();
//                pager.beginFakeDrag();
//                pager.setOnTouchListener(null);

                LinearLayout tabStrip = ((LinearLayout)tabs.getChildAt(0));
                for(int i = 0; i < tabStrip.getChildCount(); i++) {
                    tabStrip.getChildAt(i).setOnTouchListener(new View.OnTouchListener() {
                        @Override
                        public boolean onTouch(View v, MotionEvent event) {
                            return true;
                        }
                    });
                }
            }catch (NullPointerException e){
                e.printStackTrace();
            }

        }
        return view;
    }


    private void callService(int i) {
        if (isDetached() || !isAdded()) {
            return;
        }
        ProgressHUD.showDialog(getActivity(), getString(R.string.please_wait), true, false).show();
        switch (i) {
            case 0:
                try {
                    serviceBooking("Accepted", i);
                } catch (Exception e) {
                    e.printStackTrace();
                }
                break;
            case 1:
                try {
                    serviceBooking("Not Accepted", i);
                } catch (Exception e) {
                    e.printStackTrace();
                }
                break;
            case 2:
                try {
                    serviceBooking("Completed", i);
                } catch (Exception e) {
                    e.printStackTrace();
                }
                break;
        }

    }


    // TODO: Rename method, update argument and hook method into UI event

    @Override
    public void onDetach() {
        super.onDetach();
        mListener = null;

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

    private void setPreference(View view) {
        if (SharedPreferenceWriter.getInstance(getActivity()).getString(SPreferenceKey.DRIVERSTATUS).equalsIgnoreCase("OFF DUTY")) {
            SharedPreferenceWriter.getInstance(getActivity()).writeStringValue(SPreferenceKey.DRIVERSTATUS, "ON DUTY");
        } else {
            SharedPreferenceWriter.getInstance(getActivity()).writeStringValue(SPreferenceKey.DRIVERSTATUS, "OFF DUTY");

        }
        setDriverStatus(view);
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

    @Override
    public boolean onLongClick(View view) {
        switch (view.getId()) {
            case R.id.btn_go_off_duty:
                try {
                    serviceOnGoOffDuty(view.getRootView());
                } catch (Exception e) {
                    e.printStackTrace();
                }
                break;
            default:
                break;

        }
        return false;
    }


    private void setupViewPager(ViewPager viewPager) {
        ViewPagerAdapter adapter = new ViewPagerAdapter(getActivity().getSupportFragmentManager());
        adapter.addFrag(accepted, "Accepted");
        adapter.addFrag(notAccepted, "Not Accepted");
        adapter.addFrag(completed, "Completed");
        viewPager.setAdapter(adapter);
    }

    private void setupTabLayout() {
        tabs.addTab(tabs.newTab().setText("Accepted"), true);
        tabs.addTab(tabs.newTab().setText("NotAccepted"));
        tabs.addTab(tabs.newTab().setText("Completed"));
    }

    public void serviceBooking(final String status, final int i) throws Exception {

        if(!isAdded()||!ClientConnection.getInstance().isNetworkAvailable(getActivity())){
            Toast.makeText(getActivity(), "Please check your internet connection", Toast.LENGTH_SHORT).show();
            ProgressHUD.cancelDialog();
            return;
        }
        SoapEnvelop envelope = new SoapEnvelop();

        SoapBody body = new SoapBody();

        final SoapRequestData data = new SoapRequestData();

        data.setToken(SharedPreferenceWriter.getInstance(getActivity()).getString(SPreferenceKey.TOKEN));
        data.setStatus(status);

        body.setBookingRequestData(data);

        envelope.setBody(body);
        ClientService service = ClientConnection.getInstance().createService(HttpLoggingInterceptor.Level.NONE);


        Call<SoapResponseEnvelope> call = service.requestBooking(envelope);

        call.enqueue(new retrofit2.Callback<SoapResponseEnvelope>() {
            @Override
            public void onResponse(Call<SoapResponseEnvelope> call, final Response<SoapResponseEnvelope> response) {
                if (response.isSuccessful() && response.body().getBody().getBookingResponse().getBookingResultData() != null
                        && response.body().getBody().getBookingResponse().getBookingResultData().getStatus() != null && response.body().getBody().getBookingResponse().getBookingResultData().getRequestkey() != null && response.body().getBody().getBookingResponse().getBookingResultData().getStatus().equalsIgnoreCase("SUCCESS") && response.body().getBody().getBookingResponse().getBookingResultData().getRequestkey().equalsIgnoreCase("Booking_info")) {
                    if (response.body().getBody().getBookingResponse().getBookingResultData().getCurrentDuties() != null) {
                        setResponse(response, i);
                    }

                } else if (response.isSuccessful() && response.body().getBody().getBookingResponse().getBookingResultData().getStatus() != null && response.body().getBody().getBookingResponse().getBookingResultData().getStatus().equalsIgnoreCase("FAILURE")
                        && response.body().getBody().getBookingResponse().getBookingResultData().getRequestkey() != null
                        && response.body().getBody().getBookingResponse().getBookingResultData().getRequestkey().equalsIgnoreCase("Booking_info")) {
                    if(response.body().getBody().getBookingResponse().getBookingResultData().getMessage()!=null && isAdded()){
                        Toast.makeText(getActivity(), response.body().getBody().getBookingResponse().getBookingResultData().getMessage() + " in " + status, Toast.LENGTH_SHORT).show();
                    }
                    setResponse(null, i);
                } else if (isAdded()) {
                    Toast.makeText(getActivity(), "Something went wrong, Please try again", Toast.LENGTH_SHORT).show();
                    setResponse(null, i);
                }
                ProgressHUD.cancelDialog();
            }

            @Override
            public void onFailure(Call<SoapResponseEnvelope> call, Throwable t) {
                ProgressHUD.cancelDialog();
                try {
                    Toast.makeText(getContext(), "Something went wrong, Please try again", Toast.LENGTH_SHORT).show();
                } catch (NullPointerException e) {
                    e.printStackTrace();
                }
                setResponse(null, i);
            }
        });


    }

    void setListener(BookingServiceListener listener) {
        listeners.add(listener);

    }

    private void setResponse(Response<SoapResponseEnvelope> response, int i) {
        if (ProgressHUD.isRunning()) {
            ProgressHUD.cancelDialog();
        }
        if (response == null) {
            if (i == 0) {
                callService(1);
                accepted.acceptedBooking(null);
            } else if (i == 1) {
                callService(2);
                notAccepted.notAcceptedBooking(null);
            } else if (i == 2) {
                completed.completeBooking(null);
            }
            return;
        }

        if (i == 0) {
            callService(1);
            accepted.acceptedBooking(response.body().getBody().getBookingResponse().getBookingResultData().getCurrentDuties());
        } else if (i == 1) {
            callService(2);
            notAccepted.notAcceptedBooking(response.body().getBody().getBookingResponse().getBookingResultData().getCurrentDuties());
        } else if (i == 2) {
            completed.completeBooking(response.body().getBody().getBookingResponse().getBookingResultData().getCurrentDuties());
        }
    }

    interface BookingServiceListener {
        void acceptedBooking(List<Duty> dutyList);

        void notAcceptedBooking(List<Duty> dutyList);

        void completeBooking(List<Duty> dutyList);
    }

    class ViewPagerAdapter extends FragmentStatePagerAdapter {
        private final List<Fragment> mFragmentList = new ArrayList<>();
        private final List<String> mFragmentTitleList = new ArrayList<>();

        ViewPagerAdapter(FragmentManager fm) {
            super(fm);
        }


        @Override
        public Fragment getItem(int position) {
            return mFragmentList.get(position);
        }

        @Override
        public int getItemPosition(Object object) {
            // refresh all fragments when data set changed
            return PagerAdapter.POSITION_NONE;
        }

        @Override
        public int getCount() {
            return mFragmentList.size();
        }

        void addFrag(Fragment fragment, String title) {
            mFragmentList.add(fragment);
            mFragmentTitleList.add(title);
        }



        @Override
        public CharSequence getPageTitle(int position) {
            return mFragmentTitleList.get(position);
        }
    }
}
