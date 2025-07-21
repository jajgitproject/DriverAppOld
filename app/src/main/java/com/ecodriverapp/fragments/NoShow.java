package com.ecodriverapp.fragments;

import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import com.ecodriverapp.R;
import com.ecodriverapp.callbacks.HomeTitleChangeListener;
import com.ecodriverapp.response.SoapResponseEnvelope;
import com.ecodriverapp.response.SoapResponseResult;
import com.ecodriverapp.sharedprefrences.SPreferenceKey;
import com.ecodriverapp.sharedprefrences.SharedPreferenceWriter;
import com.ecodriverapp.utils.LocationUtils;
import com.ecodriverapp.utils.ProgressHUD;
import com.ecodriverapp.utils.TripStatus;
import com.ecodriverapp.utils.UploadImage;

import retrofit2.Call;

/**
 * A simple {@link Fragment} subclass.
 * Activities that contain this fragment must implement the
 * {@link NoShow} interface
 * to handle interaction events.
 * Use the {@link NoShow#newInstance} factory method to
 * create an instance of this fragment.
 */
public class NoShow extends Fragment implements View.OnLongClickListener {
    // TODO: Rename parameter arguments, choose names that match
    // the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";

    // TODO: Rename and change types of parameters
    private String reading;
    private String booking_id;

    private HomeTitleChangeListener mListener;
    private String reason = null;
    RadioGroup.OnCheckedChangeListener listener = new RadioGroup.OnCheckedChangeListener() {
        @Override
        public void onCheckedChanged(RadioGroup group, int checkedId) {
            switch (checkedId) {
                case R.id.rd_no:
                    reason = null;
                    break;
                case R.id.rd_noo:
                    reason = null;
                    break;
                case R.id.rd_nooo:
                    reason = null;
                    break;
                case R.id.rd_noooo:
                    reason = null;
                    break;
                case R.id.rd_no_other:
                    ((EditText) group.getRootView().findViewById(R.id.edt_no_show)).setVisibility(View.GONE);
                    reason = null;
                    break;
                case R.id.rd_yes:
                    ((RadioButton) group.getRootView().findViewById(R.id.rd_noo)).setChecked(true);
                    ((RadioButton) group.getRootView().findViewById(R.id.rd_nooo)).setChecked(true);
                    ((RadioButton) group.getRootView().findViewById(R.id.rd_noooo)).setChecked(true);
                    ((RadioButton) group.getRootView().findViewById(R.id.rd_no_other)).setChecked(true);
                    ((EditText) group.getRootView().findViewById(R.id.edt_no_show)).setText("");
                    reason = getString(R.string.guest_not_come);
//                    ((RadioButton) group.getRootView().findViewById(R.id.rd_yes_other)).setChecked(false);
                    break;
                case R.id.rd_yess:
                    ((RadioButton) group.getRootView().findViewById(R.id.rd_no)).setChecked(true);
                    ((RadioButton) group.getRootView().findViewById(R.id.rd_nooo)).setChecked(true);
                    ((RadioButton) group.getRootView().findViewById(R.id.rd_noooo)).setChecked(true);
                    ((RadioButton) group.getRootView().findViewById(R.id.rd_no_other)).setChecked(true);
                    ((EditText) group.getRootView().findViewById(R.id.edt_no_show)).setText("");
                    reason = getString(R.string.booking_cancel);

                    break;
                case R.id.rd_yesss:
                    ((RadioButton) group.getRootView().findViewById(R.id.rd_no)).setChecked(true);
                    ((RadioButton) group.getRootView().findViewById(R.id.rd_noo)).setChecked(true);
                    ((RadioButton) group.getRootView().findViewById(R.id.rd_noooo)).setChecked(true);
                    ((RadioButton) group.getRootView().findViewById(R.id.rd_no_other)).setChecked(true);
                    ((EditText) group.getRootView().findViewById(R.id.edt_no_show)).setText("");
                    reason = getString(R.string.go_with_other);
                    break;
                case R.id.rd_yessss:
                    ((RadioButton) group.getRootView().findViewById(R.id.rd_no)).setChecked(true);
                    ((RadioButton) group.getRootView().findViewById(R.id.rd_noo)).setChecked(true);
                    ((RadioButton) group.getRootView().findViewById(R.id.rd_nooo)).setChecked(true);
                    ((RadioButton) group.getRootView().findViewById(R.id.rd_no_other)).setChecked(true);
                    ((EditText) group.getRootView().findViewById(R.id.edt_no_show)).setText("");
                    reason = getString(R.string.late);
                    break;
                case R.id.rd_yes_other:
                    ((EditText) group.getRootView().findViewById(R.id.edt_no_show)).setVisibility(View.VISIBLE);
                    ((RadioButton) group.getRootView().findViewById(R.id.rd_no)).setChecked(true);
                    ((RadioButton) group.getRootView().findViewById(R.id.rd_noo)).setChecked(true);
                    ((RadioButton) group.getRootView().findViewById(R.id.rd_nooo)).setChecked(true);
                    break;
                default:
                    break;
            }
        }
    };

    public NoShow() {
        // Required empty public constructor
    }

    /**
     * Use this factory method to create a new instance of
     * this fragment using the provided parameters.
     *
     * @param param1 Parameter 1.
     * @param param2 Parameter 2.
     * @return A new instance of fragment NoShow.
     */
    // TODO: Rename and change types and number of parameters
    public static NoShow newInstance(String param1, String param2) {
        NoShow fragment = new NoShow();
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

        View rootView = inflater.inflate(R.layout.fragment_no_show, container, false);
        rootView.findViewById(R.id.btn_no_show).setOnLongClickListener(this);
        RadioGroup radioGroup = (RadioGroup) rootView.findViewById(R.id.radio_no_show);
        RadioGroup radioGroupp = (RadioGroup) rootView.findViewById(R.id.radio_no_showw);
        RadioGroup radioGrouppp = (RadioGroup) rootView.findViewById(R.id.radio_no_showww);
        RadioGroup radioGroupppp = (RadioGroup) rootView.findViewById(R.id.radio_no_showwww);
        RadioGroup radioGroupOther = (RadioGroup) rootView.findViewById(R.id.radio_no_other);
        radioGroup.setOnCheckedChangeListener(listener);
        radioGroupp.setOnCheckedChangeListener(listener);
        radioGrouppp.setOnCheckedChangeListener(listener);
        radioGroupppp.setOnCheckedChangeListener(listener);
        radioGroupOther.setOnCheckedChangeListener(listener);
        return rootView;
    }

    // TODO: Rename method, update argument and hook method into UI event

    @Override
    public void onResume() {
        super.onResume();
        mListener.onFragmentLoad("No Show", null);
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

    public void dialogWindow(final View rootView) {
        final Dialog dialog = new Dialog(getActivity(), R.style.MyDialogTheme);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.dialog_trip);
        ((TextView) dialog.findViewById(R.id.title)).setText("No Show");
        ((TextView) dialog.findViewById(R.id.message)).setText("Are you sure?");
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.parseColor("#00000000")));
        dialog.setCancelable(false);
        dialog.findViewById(R.id.btn_no).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
                getActivity().getSupportFragmentManager().popBackStack();

            }
        });
        dialog.findViewById(R.id.btn_yes).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                try {
                    ProgressHUD.showDialog(getActivity(), getString(R.string.please_wait), true, true).show();
                    SharedPreferenceWriter writer = SharedPreferenceWriter.getInstance(getActivity());
                    new TripStatus(getActivity(), writer.getString(SPreferenceKey.TOKEN), booking_id, "No Show", LocationUtils.getContext().getLocation(), new TripStatus.OnResponseListener() {

                        @Override
                        public void onError(Call<SoapResponseEnvelope> call, Throwable t) {

                        }

                        @Override
                        public void onSuccess(SoapResponseResult result) {

                            if (result.getStatus().equalsIgnoreCase("SUCCESS") && result.getRequestkey().equalsIgnoreCase("UpdateTripStatus")) {

                                if (result.getTripstatus().equalsIgnoreCase("No Show")) {
                                    SharedPreferenceWriter.getInstance(getActivity()).writeBooleanValue(SPreferenceKey.DUTYACCEPTED, false);
//                                    getActivity().getSupportFragmentManager().popBackStack(getFragmentManager().getBackStackEntryCount()-(getFragmentManager().getBackStackEntryCount()-2),FragmentManager.POP_BACK_STACK_INCLUSIVE);
                                    getActivity().getSupportFragmentManager().popBackStack(null, FragmentManager.POP_BACK_STACK_INCLUSIVE);
                                }

                            } else {
                                Toast.makeText(getActivity(), result.getMessage(), Toast.LENGTH_SHORT).show();
                            }

                        }

                        @Override
                        public void onFailure(SoapResponseResult result) {

                        }
                    });
                } catch (Exception e) {
                    e.printStackTrace();
                }

                dialog.dismiss();
            }
        });

        dialog.show();
    }

    @Override
    public boolean onLongClick(View v) {

        switch (v.getId()) {
            case R.id.btn_no_show:
                if (reason != null && !((RadioButton) (v.getRootView()).findViewById(R.id.rd_yes_other)).isChecked()) {
                    dialogWindow(v.getRootView());
                } else if (((RadioButton) (v.getRootView()).findViewById(R.id.rd_yes_other)).isChecked() && !((EditText) v.getRootView().findViewById(R.id.edt_no_show)).getText().toString().isEmpty()) {
                    dialogWindow(v.getRootView());
                    reason = ((EditText) v.getRootView().findViewById(R.id.edt_no_show)).getText().toString();
                } else if (((RadioButton) (v.getRootView()).findViewById(R.id.rd_yes_other)).isChecked()) {
                    Toast.makeText(getActivity(), "Please enter your reason", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(getActivity(), "Please select reason", Toast.LENGTH_SHORT).show();
                }
                break;
            default:
                break;

        }
        return false;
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
