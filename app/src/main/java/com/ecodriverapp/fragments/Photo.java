package com.ecodriverapp.fragments;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;
import android.util.Base64;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.Toast;

import com.ecodriverapp.R;
import com.ecodriverapp.callbacks.DrawerLocker;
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
import com.ecodriverapp.utils.TakeImage;
import com.ecodriverapp.utils.UploadImage;

import java.io.ByteArrayOutputStream;
import java.io.File;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;


/**
 * A simple {@link Fragment} subclass.
 * Activities that contain this fragment must implement the
 * {@link Photo} interface
 * to handle interaction events.
 * Use the {@link Photo#newInstance} factory method to
 * create an instance of this fragment.
 */
public class Photo extends Fragment implements View.OnClickListener {
    // TODO: Rename parameter arguments, choose names that match
    // the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";
    private int REQUEST = 1;

    // TODO: Rename and change types of parameters
    private String mParam1;
    private String mParam2;

    private HomeTitleChangeListener mListener;
    private View view;
    private DrawerLocker lockeListener;

    public Photo() {
        // Required empty public constructor
    }

    /**
     * Use this factory method to create a new instance of
     * this fragment using the provided parameters.
     *
     * @param param1 Parameter 1.
     * @param param2 Parameter 2.
     * @return A new instance of fragment Photo.
     */
    // TODO: Rename and change types and number of parameters
    public static Photo newInstance(String param1, String param2) {
        Photo fragment = new Photo();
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
        view = inflater.inflate(R.layout.fragment_photo, container, false);
        view.findViewById(R.id.rl_front_photo).setOnClickListener(this);
        view.findViewById(R.id.rl_right_photo).setOnClickListener(this);
        view.findViewById(R.id.rl_rear_photo).setOnClickListener(this);
        view.findViewById(R.id.rl_left_photo).setOnClickListener(this);
        view.findViewById(R.id.rl_interior_photo).setOnClickListener(this);
        view.findViewById(R.id.rl_self_photo).setOnClickListener(this);
        view.findViewById(R.id.btn_ok).setOnLongClickListener(new View.OnLongClickListener() {
            @Override
            public boolean onLongClick(View view) {
                switch (view.getId()) {
                    case R.id.btn_ok:
                        if (REQUEST >= 3 && mParam2.equalsIgnoreCase("REMAINING_PHOTOS")) {
                            lockeListener.setDrawerEnabled(true);
//                            transactFragment(SpecialInstruction.newInstance(mParam1, mParam2));
                            getActivity().getSupportFragmentManager().popBackStack();
                        } else if (REQUEST >= 3) {
                            lockeListener.setDrawerEnabled(true);
//                            transactFragment(SpecialInstruction.newInstance(mParam1, mParam2));
                            getActivity().getSupportFragmentManager().popBackStack();
                        } else {
                            Toast.makeText(getActivity(), "Please upload all photos first", Toast.LENGTH_SHORT).show();
                        }
//                transactFragment(Amenities.newInstance(mParam1,mParam2));
                        break;
                }
                return false;
            }
        });
        view.findViewById(R.id.btn_skip).setOnClickListener(this);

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
            lockeListener.setDrawerEnabled(false);
        }
    }

    @Override
    public void onDetach() {
        super.onDetach();
        mListener = null;
        lockeListener.setDrawerEnabled(true);
    }

    @Override
    public void onResume() {
        super.onResume();
        mListener.onFragmentLoad("Photos", null);
        if(lockeListener!=null)
        lockeListener.setDrawerEnabled(false);
    }

    @Override
    public void onClick(View v) {
        switch (v.getId()) {
            case R.id.rl_self_photo:
                startCamera(1);
                break;
            case R.id.rl_front_photo:
                if (REQUEST == 2 || REQUEST > 2) {
                    startCamera(2);
                } else {
                    Toast.makeText(getActivity(), "Please upload self photo first", Toast.LENGTH_SHORT).show();
                }
                break;
            case R.id.rl_interior_photo:
                if (REQUEST == 3 || REQUEST > 3) {
                    startCamera(3);
                } else {
                    Toast.makeText(getActivity(), "Please upload front photo first", Toast.LENGTH_SHORT).show();
                }
                break;
//            case R.id.rl_right_photo:
//                if(REQUEST==2 || REQUEST>2){
//                    startCamera(2);
//                }else {
//                    Toast.makeText(getActivity(), "Please upload front photo first", Toast.LENGTH_SHORT).show();
//                }
//                break;
//            case R.id.rl_rear_photo:
//                if(REQUEST==3 || REQUEST>3){
//                    startCamera(3);
//                }else {
//                    Toast.makeText(getActivity(), "Please upload right photo first", Toast.LENGTH_SHORT).show();
//                }
//                break;
//            case R.id.rl_left_photo:
//                if(REQUEST==4 || REQUEST>4){
//                    startCamera(4);
//                }else {
//                    Toast.makeText(getActivity(), "Please upload rear photo first", Toast.LENGTH_SHORT).show();
//                }
//                break;


            case R.id.btn_skip:
                try {
                    callServiceSkip();
                } catch (Exception e) {
                    e.printStackTrace();
                }
                break;
            default:
                break;

        }

    }

    private void callServiceSkip() throws Exception {
        if(!ClientConnection.getInstance().isNetworkAvailable(getActivity())){
            Toast.makeText(getActivity(), "Please check your internet connection", Toast.LENGTH_SHORT).show();
            return;
        }

        ProgressHUD.showDialog(getActivity(), getString(R.string.please_wait), true, true).show();
        SoapEnvelop envelop = new SoapEnvelop();
        SoapBody body = new SoapBody();
        SoapRequestData data = new SoapRequestData();

        data.setToken(SharedPreferenceWriter.getInstance(getActivity()).getString(SPreferenceKey.TOKEN));
        data.setBooking_no(mParam1);

        body.setSkip_Photo(data);
        envelop.setBody(body);

        ClientService service = ClientConnection.getInstance().createService();
        service.requestSkipPhoto(envelop).enqueue(new Callback<SoapResponseEnvelope>() {
            @Override
            public void onResponse(Call<SoapResponseEnvelope> call, Response<SoapResponseEnvelope> response) {

                if (response.isSuccessful() && response.body().getBody().getSkip_PhotoResponse().getSkip_PhotoResult().getRequestkey().equalsIgnoreCase("Skip_Photo") && response.body().getBody().getSkip_PhotoResponse().getSkip_PhotoResult().getStatus().equalsIgnoreCase("SUCCESS")) {

                    Toast.makeText(getActivity(), response.body().getBody().getSkip_PhotoResponse().getSkip_PhotoResult().getMessage(), Toast.LENGTH_SHORT).show();
                    ProgressHUD.cancelDialog();
                    lockeListener.setDrawerEnabled(true);
//                    transactFragment(SpecialInstruction.newInstance(mParam1, mParam2));
                    getActivity().getSupportFragmentManager().popBackStack();
                } else {

                    try {
                        Toast.makeText(getActivity(), response.body().getBody().getSkip_PhotoResponse().getSkip_PhotoResult().getMessage(), Toast.LENGTH_SHORT).show();
                        ProgressHUD.cancelDialog();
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


    private void startCamera(int request_code) {
        Intent intent_cam = new Intent(getActivity(), TakeImage.class);
        intent_cam.putExtra("from", "camera");
        startActivityForResult(intent_cam, request_code);
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (resultCode == Activity.RESULT_OK) {
            if (data.getStringExtra("filePath") != null) {
                File imgFile = new File(data.getStringExtra("filePath"));
                if (imgFile.exists()) {
                    switch (requestCode) {
                        case 1:
                            callServiceWithData("Selfie Uniform", R.id.img_self, data, imgFile);
                            break;
                        case 2:
                            callServiceWithData("Front Photo", R.id.img_front, data, imgFile);
                            break;
                        case 3:
                            callServiceWithData("Interiors with Amenities", R.id.img_interior, data, imgFile);
                            break;
//                        case 4:
//                            callServiceWithData("Left Photo",R.id.img_left,data,imgFile);
//                            break;
//                        case 5:
//                            callServiceWithData("Interiors with Amenities",R.id.img_interior,data,imgFile);
//                            break;
//                        case 6:
//                            callServiceWithData("Selfie Uniform",R.id.img_self,data,imgFile);
//                            break;
                        default:
                            break;
                    }


                }
            }
        }
    }

    private void callServiceWithData(String type, int id, Intent data, File file) {

        UploadImage.getInstance().setImage(file);
        UploadImage.getInstance().setImage_id(id);
        UploadImage.getInstance().setImage_type(type);
        try {
            callServiceUploadPhoto(data.getStringExtra("filePath"), type);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void setGraphic(int id, File file) {
        ((ImageView) view.findViewById(id)).setImageURI(Uri.fromFile(file));
        ((ImageView) view.findViewById(id)).setPadding(0, 0, 0, 0);

        ImageView image = new ImageView(getActivity());
        image.setImageResource(R.drawable.tick1);
        RelativeLayout.LayoutParams layoutParams = new RelativeLayout.LayoutParams(getResources().getDimensionPixelSize(R.dimen.dp_10), getResources().getDimensionPixelSize(R.dimen.dp_10));
        layoutParams.addRule(RelativeLayout.ALIGN_PARENT_RIGHT);
        layoutParams.setMargins(0, 0, 10, 0);
        image.setLayoutParams(layoutParams);
        ((RelativeLayout) ((ImageView) view.findViewById(id)).getParent()).addView(image);
    }

    @Override
    public void onPause() {
        super.onPause();

    }


    private void callServiceUploadPhoto(String path, String type) throws Exception {
        if(!ClientConnection.getInstance().isNetworkAvailable(getActivity())){
            Toast.makeText(getActivity(), "Please check your internet connection", Toast.LENGTH_SHORT).show();
            return;
        }

        ProgressHUD.showDialog(getActivity(), getString(R.string.please_wait), true, true).show();
        Bitmap bMap = BitmapFactory.decodeFile(path);
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        bMap.compress(Bitmap.CompressFormat.JPEG, 20, baos);
        //bMap is the bitmap object
        byte[] b = baos.toByteArray();
        int i = b.length;
        Log.e("the output is", "" + i);
        String IMAGE = Base64.encodeToString(b, Base64.DEFAULT);

        SoapEnvelop envelop = new SoapEnvelop();
        SoapBody body = new SoapBody();
        final SoapRequestData data = new SoapRequestData();
        data.setToken(SharedPreferenceWriter.getInstance(getActivity()).getString(SPreferenceKey.TOKEN));
        data.setBookingNumber(mParam1);
        data.setPhoto_type(type);
        data.setImage(IMAGE);
        body.setImageUploadData(data);
        envelop.setBody(body);

        ClientService service = ClientConnection.getInstance().createService();
        Call<SoapResponseEnvelope> call = service.requestUploadPhoto(envelop);
        call.enqueue(new Callback<SoapResponseEnvelope>() {
            @Override
            public void onResponse(Call<SoapResponseEnvelope> call, Response<SoapResponseEnvelope> response) {
                SoapResponseResult result;
                if (response.isSuccessful() && response.body().getBody() != null && response.body().getBody().getImage_uploadResponseData().getImage_uploadResultData().getStatus().equalsIgnoreCase("SUCCESS") && response.body().getBody().getImage_uploadResponseData().getImage_uploadResultData().getRequestkey().equalsIgnoreCase("Upload_Car_Images")) {
                    result = response.body().getBody().getImage_uploadResponseData().getImage_uploadResultData();
                    Toast.makeText(getActivity(), UploadImage.getInstance().getImage_type() + result.getMessage(), Toast.LENGTH_SHORT).show();
                    setGraphic(UploadImage.getInstance().getImage_id(), UploadImage.getInstance().getImage());
                    if (REQUEST <= 3) {
                        REQUEST++;
                    }

                } else {
                    setGraphic(UploadImage.getInstance().getImage_id(), UploadImage.getInstance().getImage());
                    new DatabaseHandler(getActivity()).uploadPhoto(data);
                    if (REQUEST <= 3) {
                        REQUEST++;
                    }
                }
                ProgressHUD.cancelDialog();
            }

            @Override
            public void onFailure(Call<SoapResponseEnvelope> call, Throwable t) {

                new DatabaseHandler(getActivity()).uploadPhoto(data);
                if (REQUEST <= 3) {
                    REQUEST++;
                }


                ProgressHUD.cancelDialog();
            }
        });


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
}
