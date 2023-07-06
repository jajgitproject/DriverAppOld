package com.ecodriverapp.fragments;

import android.content.Context;
import android.os.Bundle;
import androidx.fragment.app.Fragment;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import com.ecodriverapp.R;
import com.ecodriverapp.callbacks.HomeTitleChangeListener;
import com.ecodriverapp.response.Duty;

/**
 * A simple {@link Fragment} subclass.
 * Activities that contain this fragment must implement the
 * {@link CompletedDuties} interface
 * to handle interaction events.
 * Use the {@link CompletedDuties#newInstance} factory method to
 * create an instance of this fragment.
 */
public class CompletedDuties extends Fragment {
    // TODO: Rename parameter arguments, choose names that match
    // the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";

    // TODO: Rename and change types of parameters
    private String mParam1;
    private String mParam2;
    private Duty duty;
    private int i;
    private HomeTitleChangeListener mListener;


    public CompletedDuties() {
        // Required empty public constructor
    }

    /**
     * Use this factory method to create a new instance of
     * this fragment using the provided parameters.
     *
     * @param param1 Parameter 1.
     * @param param2 Parameter 2.
     * @return A new instance of fragment CompletedDuties.
     */
    // TODO: Rename and change types and number of parameters
    public static CompletedDuties newInstance(Duty param1, int param2) {
        CompletedDuties fragment = new CompletedDuties();
        Bundle args = new Bundle();
        args.putSerializable(ARG_PARAM2, param1);
        args.putInt(ARG_PARAM1, param2);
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
        View view= inflater.inflate(R.layout.fragment_completed, container, false);
        setDetails(view);
        return view;
    }

    // TODO: Rename method, update argument and hook method into UI event

    private void setDetails(View view) {
        ((TextView) view.findViewById(R.id.txt_guest_name)).setText(duty.getGuest_name());
        ((TextView) view.findViewById(R.id.txt_company_name)).setText(duty.getCompany_name());
        ((TextView) view.findViewById(R.id.txt_date_time)).setText(duty.getPickup_date().substring(0, 10) + " " + duty.getPickup_time());
        ((TextView) view.findViewById(R.id.txt_toll)).setText(duty.getToll());
        ((TextView) view.findViewById(R.id.txt_inter_state_tax)).setText(duty.getInterStateTax());
        ((TextView) view.findViewById(R.id.txt_total_km)).setText(duty.getTotal_KM());
        ((TextView) view.findViewById(R.id.txt_total_hrs)).setText(duty.getTotal_HRS());

        view.findViewById(R.id.btn_cancel).setOnLongClickListener(new View.OnLongClickListener() {
            @Override
            public boolean onLongClick(View v) {
                getActivity().getSupportFragmentManager().popBackStack();
                return false;
            }
        });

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
        mListener.onFragmentLoad("Completed Duty", null);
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
