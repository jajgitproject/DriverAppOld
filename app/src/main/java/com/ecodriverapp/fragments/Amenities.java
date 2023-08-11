package com.ecodriverapp.fragments;

import android.content.Context;
import android.os.Bundle;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.Toast;

import com.ecodriverapp.R;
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
 * {@link Amenities} interface
 * to handle interaction events.
 * Use the {@link Amenities#newInstance} factory method to
 * create an instance of this fragment.
 */
public class Amenities extends Fragment {
    // TODO: Rename parameter arguments, choose names that match
    // the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";

    // TODO: Rename and change types of parameters
    private String mParam1;
    private String mParam2;
    private View view;

    private HomeTitleChangeListener mListener;

    public Amenities() {
        // Required empty public constructor
    }

    /**
     * Use this factory method to create a new instance of
     * this fragment using the provided parameters.
     *
     * @param param1 Parameter 1.
     * @param param2 Parameter 2.
     * @return A new instance of fragment Amenities.
     */
    // TODO: Rename and change types and number of parameters
    public static Amenities newInstance(String param1, String param2) {
        Amenities fragment = new Amenities();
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
        view = inflater.inflate(R.layout.fragment_amenities, container, false);
        // Inflate the layout for this fragment

        view.findViewById(R.id.btn_ok).setOnLongClickListener(new View.OnLongClickListener() {
            @Override
            public boolean onLongClick(View view) {
                try {
                    ProgressHUD.showDialog(getActivity(), getString(R.string.please_wait), true, true).show();
                    serviceAmenitiesStatus();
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
    public void onDetach() {
        super.onDetach();
        mListener = null;
    }

    @Override
    public void onResume() {
        super.onResume();
        mListener.onFragmentLoad("Amenities", null);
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


    private void serviceAmenitiesStatus() throws Exception {
        if(!ClientConnection.getInstance().isNetworkAvailable(getActivity())){
            Toast.makeText(getActivity(), "Please check your internet connection", Toast.LENGTH_SHORT).show();
            return;
        }
        SoapEnvelop envelop = new SoapEnvelop();
        SoapBody body = new SoapBody();
        SoapRequestData data = new SoapRequestData();

        data.setToken(SharedPreferenceWriter.getInstance(getActivity()).getString(SPreferenceKey.TOKEN));
        data.setBookingNo(mParam1);
        data.setWater(checkStatus(R.id.chk_water));
        data.setNewspaper(checkStatus(R.id.chk_news_paper));
        data.setTissue(checkStatus(R.id.chk_tissue));

        body.setAmenitiesData(data);
        envelop.setBody(body);
        ClientService service = ClientConnection.getInstance().createService(HttpLoggingInterceptor.Level.NONE);

        service.requestAmenitiesStatus(envelop).enqueue(new Callback<SoapResponseEnvelope>() {
            @Override
            public void onResponse(Call<SoapResponseEnvelope> call, Response<SoapResponseEnvelope> response) {
                SoapResponseResult result = response.body().getBody().getAmenitiesResponseData().getAmenities_StatusResultData();

                if (response.isSuccessful() && result != null && result.getStatus().equalsIgnoreCase("SUCCESS") && result.getRequestkey().equalsIgnoreCase("Amenities_Status")) {
                    Toast.makeText(getActivity(), result.getMessage(), Toast.LENGTH_SHORT).show();
                    if (mParam2.equalsIgnoreCase("REMAINING_AMENITIES")) {
                        getActivity().getSupportFragmentManager().popBackStack();
                    } else {

                        transactFragment(SpecialInstruction.newInstance(mParam1, mParam2));

                    }

                } else if (response.isSuccessful() && result != null && result.getStatus().equalsIgnoreCase("FAILURE")) {
                    Toast.makeText(getActivity(), result.getMessage(), Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(getActivity(), "Something went wrong, Please try again", Toast.LENGTH_SHORT).show();
                }

                ProgressHUD.cancelDialog();

            }

            @Override
            public void onFailure(Call<SoapResponseEnvelope> call, Throwable t) {
                ProgressHUD.cancelDialog();
            }
        });
    }

    private String checkStatus(int id) {

        if (((CheckBox) view.findViewById(id)).isChecked()) {
            return "Yes";
        }
        return "No";
    }


    private void transactFragment(Fragment fragment) {
        FragmentManager fm = getActivity().getSupportFragmentManager();
        FragmentTransaction ft = fm.beginTransaction();
        ft.replace(R.id.container, fragment);
        ft.addToBackStack("from_amenities");
        ft.setTransition(FragmentTransaction.TRANSIT_FRAGMENT_OPEN);
        ft.commitAllowingStateLoss();
    }
}
