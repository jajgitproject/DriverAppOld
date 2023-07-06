package com.ecodriverapp.fragments;

import android.content.Context;
import android.content.pm.ActivityInfo;
import android.graphics.Bitmap;
import android.os.Bundle;
import androidx.fragment.app.Fragment;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.Toast;

import com.ecodriverapp.R;
import com.ecodriverapp.callbacks.SignatureListener;
import com.ecodriverapp.utils.SignatureView;

/**
 * A simple {@link Fragment} subclass.
 * Activities that contain this fragment must implement the
 * {@link SignatureFragment} interface
 * to handle interaction events.
 * Use the {@link SignatureFragment#newInstance} factory method to
 * create an instance of this fragment.
 */
public class SignatureFragment extends Fragment {


    private SignatureListener mListener;
    private View sign_view;

    public SignatureFragment() {
        // Required empty public constructor
    }

    /**
     * Use this factory method to create a new instance of
     * this fragment using the provided parameters.
     * @return A new instance of fragment SignatureFragment.
     */
    // TODO: Rename and change types and number of parameters
    public static SignatureFragment newInstance(SignatureListener mListener) {
        SignatureFragment fragment = new SignatureFragment();
        fragment.mListener=mListener;
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        // Inflate the layout for this fragment
        final View view=inflater.inflate(R.layout.fragment_signature, container, false);
//        LinearLayout.LayoutParams params= new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.MATCH_PARENT);
        LinearLayout layout = (LinearLayout) view.findViewById(R.id.sign_box);
        sign_view = LayoutInflater.from(getActivity()).inflate(R.layout.sign_layout, null);
        sign_view.setPadding(1,1,1,1);

        layout.addView(sign_view);
//        layout.setLayoutParams(params);
        view.findViewById(R.id.btn_submit).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                if (((SignatureView) sign_view).isSigned()) {
                    Bitmap bMap = ((SignatureView) sign_view).getSignatureBitmap();
                    mListener.onSignatureSubmit(bMap);
                    getActivity().getSupportFragmentManager().popBackStack();
                    getActivity().setRequestedOrientation(
                            ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);
                }else {
                    Toast.makeText(getActivity(), "Please take Customer Sing", Toast.LENGTH_SHORT).show();
                }
            }
        });

        view.findViewById(R.id.btn_clear).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                ((SignatureView) sign_view).clearCanvas();
            }
        });

        return view;
    }

    @Override
    public void onAttach(Context context) {
        super.onAttach(context);
    }

    @Override
    public void onDetach() {
        super.onDetach();
        mListener = null;
    }
}
