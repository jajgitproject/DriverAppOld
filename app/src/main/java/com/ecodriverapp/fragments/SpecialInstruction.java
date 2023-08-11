package com.ecodriverapp.fragments;

import android.content.Context;
import android.os.Bundle;
import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import com.ecodriverapp.R;
import com.ecodriverapp.callbacks.HomeTitleChangeListener;
import com.ecodriverapp.network.ClientConnection;
import com.ecodriverapp.network.ClientService;
import com.ecodriverapp.request.SoapBody;
import com.ecodriverapp.request.SoapEnvelop;
import com.ecodriverapp.request.SoapRequestData;
import com.ecodriverapp.response.SoapResponseEnvelope;
import com.ecodriverapp.sharedprefrences.SPreferenceKey;
import com.ecodriverapp.sharedprefrences.SharedPreferenceWriter;
import com.ecodriverapp.utils.ProgressHUD;
import com.ecodriverapp.utils.UploadImage;

import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * A simple {@link Fragment} subclass.
 * Activities that contain this fragment must implement the
 * {@link SpecialInstruction} interface
 * to handle interaction events.
 * Use the {@link SpecialInstruction#newInstance} factory method to
 * create an instance of this fragment.
 */
public class SpecialInstruction extends Fragment implements View.OnClickListener {
    // TODO: Rename parameter arguments, choose names that match
    // the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";

    // TODO: Rename and change types of parameters
    private String mParam1;
    private String mParam2;

    private HomeTitleChangeListener mListener;

    public SpecialInstruction() {
        // Required empty public constructor
    }

    /**
     * Use this factory method to create a new instance of
     * this fragment using the provided parameters.
     *
     * @param param1 Parameter 1.
     * @param param2 Parameter 2.
     * @return A new instance of fragment SpecialInstruction.
     */
    // TODO: Rename and change types and number of parameters
    public static SpecialInstruction newInstance(String param1, String param2) {
        SpecialInstruction fragment = new SpecialInstruction();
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
        UploadImage.getInstance().uploadPhotos(mParam1, getActivity());
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_special_instrunction, container, false);
        view.findViewById(R.id.btn_ok).setOnClickListener(this);
        try {
            ProgressHUD.showDialog(getActivity(), getString(R.string.please_wait), true, true).show();
            serviceSpecialInstructions(view);
        } catch (Exception e) {
            e.printStackTrace();
        }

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
        mListener.onFragmentLoad("Special Instructions", null);
    }

    private void serviceSpecialInstructions(final View view) throws Exception {
        if(!ClientConnection.getInstance().isNetworkAvailable(getActivity())){
            Toast.makeText(getActivity(), "Please check your internet connection", Toast.LENGTH_SHORT).show();
            return;
        }
        SoapEnvelop envelope = new SoapEnvelop();
        SoapBody body = new SoapBody();
        SoapRequestData data = new SoapRequestData();
        body.setSpecialInstructionData(data);
        envelope.setBody(body);

        data.setToken(SharedPreferenceWriter.getInstance(getActivity()).getString(SPreferenceKey.TOKEN));
        data.setBookingNo(mParam1);
        ClientService service = ClientConnection.getInstance().createService(HttpLoggingInterceptor.Level.NONE);
        service.requestGetSpecialInstruction(envelope).enqueue(new Callback<SoapResponseEnvelope>() {
            @Override
            public void onResponse(Call<SoapResponseEnvelope> call, Response<SoapResponseEnvelope> response) {
                if (response.isSuccessful() && response.body().getBody().getSpecialInstructionResponseData().getSpecialInstructionResultData().getRequestkey().equalsIgnoreCase("Special_Instruction") &&
                        response.body().getBody().getSpecialInstructionResponseData().getSpecialInstructionResultData().getStatus().equalsIgnoreCase("SUCCESS")
                        && response.body().getBody().getSpecialInstructionResponseData().getSpecialInstructionResultData().getSpecialInstruction()!=null) {
                    ((TextView) view.findViewById(R.id.txt_instructions)).setText(response.body().getBody().getSpecialInstructionResponseData().getSpecialInstructionResultData().getSpecialInstruction());
                } else {
                    Toast.makeText(getActivity(), response.body().getBody().getSpecialInstructionResponseData().getSpecialInstructionResultData().getMessage(), Toast.LENGTH_SHORT).show();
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
    public void onClick(View view) {
        switch (view.getId()) {
            case R.id.btn_ok:
                getActivity().getSupportFragmentManager().popBackStack();
                getActivity().getSupportFragmentManager().popBackStack();
//                getActivity().getSupportFragmentManager().popBackStack(null, getActivity().getSupportFragmentManager().getBackStackEntryCount()-3);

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
}
