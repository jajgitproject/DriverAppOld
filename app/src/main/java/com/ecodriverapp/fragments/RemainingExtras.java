package com.ecodriverapp.fragments;

import android.content.Context;
import android.os.Bundle;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;
import androidx.recyclerview.widget.DefaultItemAnimator;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import com.ecodriverapp.R;
import com.ecodriverapp.adapter.BookingDetailsAdapter;
import com.ecodriverapp.adapter.PendingDutyAdapter;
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

import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Call;
import retrofit2.Response;

/**
 * A simple {@link Fragment} subclass.
 * Activities that contain this fragment must implement the
 * {@link RemainingExtras} interface
 * to handle interaction events.
 * Use the {@link RemainingExtras#newInstance} factory method to
 * create an instance of this fragment.
 */
public class RemainingExtras extends Fragment {
    // TODO: Rename parameter arguments, choose names that match
    // the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";

    // TODO: Rename and change types of parameters
    private String mParam1;
    private String mParam2;

    private HomeTitleChangeListener mListener;
    private ArrayList<Duty> dutyList;
    private BookingDetailsAdapter mAdapter;
    private View view;

    public RemainingExtras() {
        // Required empty public constructor
    }

    /**
     * Use this factory method to create a new instance of
     * this fragment using the provided parameters.
     *
     * @param param1 Parameter 1.
     * @param param2 Parameter 2.
     * @return A new instance of fragment RemainingExtras.
     */
    // TODO: Rename and change types and number of parameters
    public static RemainingExtras newInstance(String param1, String param2) {
        RemainingExtras fragment = new RemainingExtras();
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
            mParam1 = getArguments().getString(ARG_PARAM1);
            mParam2 = getArguments().getString(ARG_PARAM2);
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        view = inflater.inflate(R.layout.fragment_remaining_extras, container, false);

//        try {
//            ProgressHUD.showDialog(getActivity(),getString(R.string.please_wait),true,true).show();
//            serviceBooking(view);
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
        dutyList = new ArrayList<>();

        RecyclerView duty_list_view = (RecyclerView) view.findViewById(R.id.duty_list);
        mAdapter = new BookingDetailsAdapter(dutyList);
        RecyclerView.LayoutManager mLayoutManager = new LinearLayoutManager(getActivity().getApplicationContext());
        duty_list_view.setLayoutManager(mLayoutManager);
        duty_list_view.setItemAnimator(new DefaultItemAnimator());
        duty_list_view.setAdapter(mAdapter);
        mAdapter.setOnItemClickListener(new BookingDetailsAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(View view, View previous_view, int position) {
                if (mParam1.equalsIgnoreCase("Extras")) {
                    transactFragment(Extras.newInstance("REMAINING_EXTRAS", dutyList.get(position).getBooking_number()));
                } else if (mParam1.equalsIgnoreCase("Amenities")) {
                    transactFragment(Amenities.newInstance(dutyList.get(position).getBooking_number(), "REMAINING_AMENITIES"));
                } else if (mParam1.equalsIgnoreCase("Photos")) {
                    transactFragment(Photo.newInstance(dutyList.get(position).getBooking_number(), "REMAINING_PHOTOS"));
                }
                if (previous_view != null) {
                    previous_view.setSelected(false);
                }
                view.setSelected(true);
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
                    + " must implement HomeTitleChangeListener");
        }
    }

    private void transactFragment(Fragment fragment) {
        FragmentManager fm = getActivity().getSupportFragmentManager();
        FragmentTransaction ft = fm.beginTransaction();
        ft.replace(R.id.container, fragment);
        ft.addToBackStack("from_welcome");
        ft.setTransition(FragmentTransaction.TRANSIT_FRAGMENT_OPEN);
        ft.commitAllowingStateLoss();
    }

    @Override
    public void onDetach() {
        super.onDetach();
        mListener = null;

    }

    @Override
    public void onResume() {
        super.onResume();
        ProgressHUD.showDialog(getActivity(), getString(R.string.please_wait), true, true).show();
        if (!SharedPreferenceWriter.getInstance(getActivity()).getString(SPreferenceKey.LAST_REMAINING).equalsIgnoreCase("")) {
            mParam1 = SharedPreferenceWriter.getInstance(getActivity()).getString(SPreferenceKey.LAST_REMAINING);
            mListener.onFragmentLoad(mParam1, null);
            try {
                serviceBooking(view);
            } catch (Exception e) {
                e.printStackTrace();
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


    public void serviceBooking(final View view) throws Exception {
        if(!ClientConnection.getInstance().isNetworkAvailable(getActivity())){
            Toast.makeText(getActivity(), "Please check your internet connection", Toast.LENGTH_SHORT).show();
            return;
        }
        SoapEnvelop envelope = new SoapEnvelop();

        SoapBody body = new SoapBody();

        final SoapRequestData data = new SoapRequestData();

        data.setToken(SharedPreferenceWriter.getInstance(getActivity()).getString(SPreferenceKey.TOKEN));

        if (mParam1.equalsIgnoreCase("Extras")) {
            body.setBookingRequestData(data);
        } else if (mParam1.equalsIgnoreCase("Amenities")) {
            body.setRequestRemainingAmenities(data);
        } else if (mParam1.equalsIgnoreCase("Photos")) {
            body.setRequestRemainingPhotos(data);
        }

        envelope.setBody(body);
        ClientService service = ClientConnection.getInstance().createService(HttpLoggingInterceptor.Level.NONE);


        Call<SoapResponseEnvelope> call = null;
        if (mParam1.equalsIgnoreCase("Extras")) {
            call = service.requestRemainingExtras(envelope);
        } else if (mParam1.equalsIgnoreCase("Amenities")) {
            call = service.requestRemainingAmenities(envelope);
        } else if (mParam1.equalsIgnoreCase("Photos")) {
            call = service.requestRemainingPhotos(envelope);
        }


        assert call != null;
        call.enqueue(new retrofit2.Callback<SoapResponseEnvelope>() {
            @Override
            public void onResponse(Call<SoapResponseEnvelope> call, final Response<SoapResponseEnvelope> response) {
                dutyList.clear();
                if (response.isSuccessful() && response.body().getBody().getBookingResponse() != null
                        && response.body().getBody().getBookingResponse().getBookingResultData().getStatus().equalsIgnoreCase("SUCCESS")
                        && response.body().getBody().getBookingResponse().getBookingResultData().getStatus()!=null
                        && response.body().getBody().getBookingResponse().getBookingResultData().getRequestkey()!=null
                        && response.body().getBody().getBookingResponse().getBookingResultData().getRequestkey().equalsIgnoreCase("Booking_info")) {
                    if (response.body().getBody().getBookingResponse().getBookingResultData().getCurrentDuties() != null) {
                        dutyList.addAll(response.body().getBody().getBookingResponse().getBookingResultData().getCurrentDuties());
                        mAdapter.notifyDataSetChanged();
                    }


                } else if (response.isSuccessful() && response.body().getBody().getNoAmenitiesBookingResponse() != null
                        && response.body().getBody().getNoAmenitiesBookingResponse().getNoAmenitiesBookingResult().getStatus().equalsIgnoreCase("SUCCESS")
                        && response.body().getBody().getNoAmenitiesBookingResponse().getNoAmenitiesBookingResult().getStatus()!=null
                        && response.body().getBody().getNoAmenitiesBookingResponse().getNoAmenitiesBookingResult().getRequestkey()!=null
                        && response.body().getBody().getNoAmenitiesBookingResponse().getNoAmenitiesBookingResult().getRequestkey().equalsIgnoreCase("No_Amenities_Booking")) {
                    if (response.body().getBody().getNoAmenitiesBookingResponse().getNoAmenitiesBookingResult().getCurrentDuties() != null) {
                        dutyList.addAll(response.body().getBody().getNoAmenitiesBookingResponse().getNoAmenitiesBookingResult().getCurrentDuties());
                        mAdapter.notifyDataSetChanged();
                    }


                } else if (response.isSuccessful() && response.body().getBody().getNoPicBookinginfoResponse() != null
                        && response.body().getBody().getNoPicBookinginfoResponse().getNoPicBookinginfoResult().getStatus()!=null
                        && response.body().getBody().getNoPicBookinginfoResponse().getNoPicBookinginfoResult().getRequestkey()!=null
                        && response.body().getBody().getNoPicBookinginfoResponse().getNoPicBookinginfoResult().getStatus().equalsIgnoreCase("SUCCESS")
                        && response.body().getBody().getNoPicBookinginfoResponse().getNoPicBookinginfoResult().getRequestkey().equalsIgnoreCase("No_Pic_Booking_info")) {
                    if (response.body().getBody().getNoPicBookinginfoResponse().getNoPicBookinginfoResult().getCurrentDuties() != null) {
                        dutyList.addAll(response.body().getBody().getNoPicBookinginfoResponse().getNoPicBookinginfoResult().getCurrentDuties());
                        mAdapter.notifyDataSetChanged();

                    }
                } else if (response.isSuccessful() && response.body().getBody().getBookingResponse() != null
                        && response.body().getBody().getBookingResponse().getBookingResultData().getStatus()!=null
                        && response.body().getBody().getBookingResponse().getBookingResultData().getRequestkey()!=null
                        && response.body().getBody().getBookingResponse().getBookingResultData().getStatus().equalsIgnoreCase("FAILURE")
                        && response.body().getBody().getBookingResponse().getBookingResultData().getRequestkey().equalsIgnoreCase("Booking_info")) {
                    Toast.makeText(getActivity(), response.body().getBody().getBookingResponse().getBookingResultData().getMessage(), Toast.LENGTH_SHORT).show();

                } else if (response.isSuccessful() && response.body().getBody().getNoAmenitiesBookingResponse() != null
                        && response.body().getBody().getNoAmenitiesBookingResponse().getNoAmenitiesBookingResult().getStatus()!=null
                        && response.body().getBody().getNoAmenitiesBookingResponse().getNoAmenitiesBookingResult().getRequestkey()!=null
                        && response.body().getBody().getNoAmenitiesBookingResponse().getNoAmenitiesBookingResult().getStatus().equalsIgnoreCase("FAILURE")
                        && response.body().getBody().getNoAmenitiesBookingResponse().getNoAmenitiesBookingResult().getRequestkey().equalsIgnoreCase("No_Amenities_Booking")) {
                    Toast.makeText(getActivity(), response.body().getBody().getNoAmenitiesBookingResponse().getNoAmenitiesBookingResult().getMessage(), Toast.LENGTH_SHORT).show();

                } else if (response.isSuccessful() && response.body().getBody().getNoPicBookinginfoResponse() != null
                        && response.body().getBody().getNoPicBookinginfoResponse().getNoPicBookinginfoResult().getStatus()!=null
                        && response.body().getBody().getNoPicBookinginfoResponse().getNoPicBookinginfoResult().getRequestkey()!=null
                        && response.body().getBody().getNoPicBookinginfoResponse().getNoPicBookinginfoResult().getStatus().equalsIgnoreCase("FAILURE")
                        && response.body().getBody().getNoPicBookinginfoResponse().getNoPicBookinginfoResult().getRequestkey().equalsIgnoreCase("No_Pic_Booking_info")) {
                    Toast.makeText(getActivity(), response.body().getBody().getNoPicBookinginfoResponse().getNoPicBookinginfoResult().getMessage(), Toast.LENGTH_SHORT).show();

                }else {
                    Toast.makeText(getActivity(), "Something went wrong, Please try again !", Toast.LENGTH_SHORT).show();
                }
                ProgressHUD.cancelDialog();
            }

            @Override
            public void onFailure(Call<SoapResponseEnvelope> call, Throwable t) {

                Toast.makeText(getActivity(), "Something went wrong, Please try again !", Toast.LENGTH_SHORT).show();


                ProgressHUD.cancelDialog();
            }
        });


    }
}
