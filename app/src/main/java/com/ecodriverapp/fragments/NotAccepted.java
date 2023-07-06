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

import com.ecodriverapp.R;
import com.ecodriverapp.adapter.BookingDetailsAdapter;
import com.ecodriverapp.adapter.PendingDutyAdapter;
import com.ecodriverapp.response.Duty;
import com.ecodriverapp.sharedprefrences.SPreferenceKey;
import com.ecodriverapp.sharedprefrences.SharedPreferenceWriter;

import java.util.ArrayList;
import java.util.List;

/**
 * A simple {@link Fragment} subclass.
 * Activities that contain this fragment must implement the
 * {@link NotAccepted} interface
 * to handle interaction events.
 * Use the {@link NotAccepted#newInstance} factory method to
 * create an instance of this fragment.
 */
public class NotAccepted extends Fragment implements Today.BookingServiceListener {
    // TODO: Rename parameter arguments, choose names that match
    // the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";

    // TODO: Rename and change types of parameters
    private String mParam1;
    private String mParam2;
    private List<Duty> dutyList;
    private BookingDetailsAdapter mAdapter;
    private SharedPreferenceWriter writer;


    public NotAccepted() {
        // Required empty public constructor
    }

    /**
     * Use this factory method to create a new instance of
     * this fragment using the provided parameters.
     *
     * @param param1 Parameter 1.
     * @param param2 Parameter 2.
     * @return A new instance of fragment NotAccepted.
     */
    // TODO: Rename and change types and number of parameters
    public static NotAccepted newInstance(String param1, String param2) {
        NotAccepted fragment = new NotAccepted();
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
        View view = inflater.inflate(R.layout.fragment_duties, container, false);
        dutyList = new ArrayList<>();
        RecyclerView duty_list_view = (RecyclerView) view.findViewById(R.id.duty_list);
        writer = SharedPreferenceWriter.getInstance(getActivity());
        if (writer.getString(SPreferenceKey.NOT_ACCEPTED_POSITION).equalsIgnoreCase("")) {
            mAdapter = new BookingDetailsAdapter(dutyList, -1);
        } else {
            mAdapter = new BookingDetailsAdapter(dutyList, Integer.parseInt(writer.getString(SPreferenceKey.NOT_ACCEPTED_POSITION)));
        }
        RecyclerView.LayoutManager mLayoutManager = new LinearLayoutManager(getActivity().getApplicationContext());
        duty_list_view.setLayoutManager(mLayoutManager);
        duty_list_view.setItemAnimator(new DefaultItemAnimator());
        duty_list_view.setAdapter(mAdapter);

        mAdapter.setOnItemClickListener(new BookingDetailsAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(View view, View previous_view, int position) {

                transactFragment(DutyDetails.newInstance(dutyList.get(position), 1));

                if (previous_view != null) {
                    previous_view.setSelected(false);
                }
                view.setSelected(true);
                writer.writeStringValue(SPreferenceKey.NOT_ACCEPTED_POSITION, String.valueOf(position));
            }
        });
        return view;
    }

    // TODO: Rename method, update argument and hook method into UI event

    @Override
    public void onAttach(Context context) {
        super.onAttach(context);

    }

    @Override
    public void onDetach() {
        super.onDetach();
    }

    @Override
    public void acceptedBooking(List<Duty> dutyList) {

    }

    @Override
    public void notAcceptedBooking(List<Duty> dutyLists) {
        if (dutyLists == null) {
            dutyList.clear();
            mAdapter.notifyDataSetChanged();
            return;
        }
        dutyList.clear();
        dutyList.addAll(dutyLists);
        mAdapter.notifyDataSetChanged();
    }

    @Override
    public void completeBooking(List<Duty> dutyList) {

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


    @Override
    public void onResume() {
        super.onResume();
    }

    private void transactFragment(Fragment fragment) {
        FragmentManager fm = getActivity().getSupportFragmentManager();
        FragmentTransaction ft = fm.beginTransaction();
        ft.replace(R.id.container, fragment);
        ft.addToBackStack("NotAccepted");
        ft.setTransition(FragmentTransaction.TRANSIT_FRAGMENT_OPEN);
        ft.commitAllowingStateLoss();
    }
}
