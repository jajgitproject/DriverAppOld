package com.ecodriverapp.fragments;

import static android.view.View.GONE;

import android.app.Activity;
import android.app.DatePickerDialog;
import android.app.Dialog;
import android.app.TimePickerDialog;
import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.provider.MediaStore;
import android.util.Base64;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.TimePicker;
import android.widget.Toast;

import androidx.annotation.RequiresApi;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.ecodriverapp.R;
import com.ecodriverapp.adapter.ExtrasListAdapter;
import com.ecodriverapp.callbacks.HomeTitleChangeListener;
import com.ecodriverapp.databaseHandler.DatabaseHandler;
import com.ecodriverapp.network.ClientConnection;
import com.ecodriverapp.network.ClientService;
import com.ecodriverapp.request.SoapBody;
import com.ecodriverapp.request.SoapEnvelop;
import com.ecodriverapp.request.SoapRequestData;
import com.ecodriverapp.response.Duty;
import com.ecodriverapp.response.SoapResponseEnvelope;
import com.ecodriverapp.response.SoapResponseResult;
import com.ecodriverapp.sharedprefrences.SPreferenceKey;
import com.ecodriverapp.sharedprefrences.SharedPreferenceWriter;
import com.ecodriverapp.utils.ProgressHUD;
import com.ecodriverapp.utils.TakeImage;
import com.ecodriverapp.utils.TimePickerDialogs;
import com.ecodriverapp.utils.UploadImage;
import com.google.android.material.navigation.NavigationView;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Locale;
import java.util.Objects;

import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;


/**
 * A simple {@link Fragment} subclass.
 * Activities that contain this fragment must implement the
 * {@link HomeTitleChangeListener} interface
 * to handle interaction events.
 * Use the {@link Extras#newInstance} factory method to
 * create an instance of this fragment.
 */

public class Extras extends Fragment implements View.OnClickListener {
    // TODO: Rename parameter arguments, choose names that match
    // the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";
    private static final String CAMERA="camera";
    private static final String GALLERY="gallery";
    private static String picConst="";


    // TODO: Rename and change types of parameters
    private String reading;
    private String booking_id;

    private EditText edtInterState, edtParking, edtTag, edt_rfid;

    private HomeTitleChangeListener mListener;
    private RecyclerView interStateList;
    private RecyclerView parkingList;
    private RecyclerView tagList;
    private RecyclerView rfidList;
    private RecyclerView slipList;
    private View rootView;

    private ArrayList<Duty> list = new ArrayList<>();
    private ArrayList<Duty> list2 = new ArrayList<>();
    private ArrayList<Duty> list3 = new ArrayList<>();
    private ArrayList<Duty> list4 = new ArrayList<>();
    private ArrayList<Duty> list5 = new ArrayList<>();
    private String file_path;
    private String file_type;
    private String file_amount;
    private boolean uploadOk;
    private String time;
    private String date;


    public Extras() {
        // Required empty public constructor
    }

    /**
     * Use this factory method to create a new instance of
     * this fragment using the provided parameters.
     *
     * @param param1 Parameter 1.
     * @param param2 Parameter 2.
     * @return A new instance of fragment Extras.
     */
    // TODO: Rename and change types and number of parameters
    public static Extras newInstance(String param1, String param2) {
        Extras fragment = new Extras();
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
        } else {
            booking_id = SharedPreferenceWriter.getInstance(getActivity()).getString(SPreferenceKey.BOOKING_ID);
        }
        UploadImage.getInstance().uploadPhotos(booking_id, getActivity());
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        rootView = inflater.inflate(R.layout.fragment_extras, container, false);
        interStateList = (RecyclerView) rootView.findViewById(R.id.inter_state_list);
        parkingList = (RecyclerView) rootView.findViewById(R.id.parking_list);
        tagList = (RecyclerView) rootView.findViewById(R.id.tag_list);
        rfidList = (RecyclerView) rootView.findViewById(R.id.rfid_list);
        slipList = (RecyclerView) rootView.findViewById(R.id.slip_list);
        interStateList.setLayoutManager(new LinearLayoutManager(getActivity(), LinearLayoutManager.HORIZONTAL, false));
        parkingList.setLayoutManager(new LinearLayoutManager(getActivity(), LinearLayoutManager.HORIZONTAL, false));
        tagList.setLayoutManager(new LinearLayoutManager(getActivity(), LinearLayoutManager.HORIZONTAL, false));
        rfidList.setLayoutManager(new LinearLayoutManager(getActivity(), LinearLayoutManager.HORIZONTAL, false));
        slipList.setLayoutManager(new LinearLayoutManager(getActivity(), LinearLayoutManager.HORIZONTAL, false));

        rootView.findViewById(R.id.img_inter_state).setOnClickListener(this);
        rootView.findViewById(R.id.img_inter_state_gl).setOnClickListener(this);
        rootView.findViewById(R.id.img_parking).setOnClickListener(this);
        rootView.findViewById(R.id.img_parking_gl).setOnClickListener(this);
        rootView.findViewById(R.id.img_tag).setOnClickListener(this);
        rootView.findViewById(R.id.img_tag_gl).setOnClickListener(this);
        rootView.findViewById(R.id.img_rfid).setOnClickListener(this);
        rootView.findViewById(R.id.img_rfid_gl).setOnClickListener(this);
        rootView.findViewById(R.id.img_slip).setOnClickListener(this);
        rootView.findViewById(R.id.img_slip_gl).setOnClickListener(this);
        ((TextView) rootView.findViewById(R.id.txt_guest_name)).setText(new DatabaseHandler(getActivity()).getDuty(booking_id).getGuest_name());

        edtInterState = (EditText) rootView.findViewById(R.id.edt_inter_state);
        edtParking = (EditText) rootView.findViewById(R.id.edt_parking);
        edtTag = (EditText) rootView.findViewById(R.id.edt_tag);
        edt_rfid = (EditText) rootView.findViewById(R.id.edt_rfid);
        ((TextView) rootView.findViewById(R.id.txt_last_reading)).setText(String.format(Locale.getDefault(), "Last meter reading %d", new DatabaseHandler(getActivity()).getDuty(booking_id).getMeterReading()));

        interStateList.setAdapter(new ExtrasListAdapter(list));
        parkingList.setAdapter(new ExtrasListAdapter(list2));
        tagList.setAdapter(new ExtrasListAdapter(list3));
        rfidList.setAdapter(new ExtrasListAdapter(list4));
        slipList.setAdapter(new ExtrasListAdapter(list5));
        rootView.findViewById(R.id.btn_submit).setOnLongClickListener(new View.OnLongClickListener() {
            @Override
            public boolean onLongClick(View view) {
                switch (view.getId()) {
                    case R.id.btn_submit:
                        if (reading != null && reading.equalsIgnoreCase("REMAINING_EXTRAS")
                                && uploadOk
                                && edtParking.getText().toString().trim().isEmpty()
                                && edtInterState.getText().toString().trim().isEmpty()
                                && edt_rfid.getText().toString().trim().isEmpty()
                                && edtTag.getText().toString().trim().isEmpty()) {
                            getActivity().getSupportFragmentManager().popBackStack();
                        } else if (uploadOk
                                && edtParking.getText().toString().trim().isEmpty()
                                && edtInterState.getText().toString().trim().isEmpty()
                                && edt_rfid.getText().toString().trim().isEmpty()
                                && edtTag.getText().toString().trim().isEmpty()) {
//                            transactFragment(Bill_copy.newInstance(reading, booking_id));
                            recalls();
                        } else if (!edtParking.getText().toString().trim().isEmpty() || !edtInterState.getText().toString().trim().isEmpty() || !edtTag.getText().toString().trim().isEmpty() || !edt_rfid.getText().toString().trim().isEmpty()) {
                            Toast.makeText(getActivity(), "Please click Photos to upload data on the Server or clear the amount", Toast.LENGTH_LONG).show();
                        } else {
                            dialogWindow(rootView);
                        }
                        break;
                }
                return false;
            }
        });

        return rootView;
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
        mListener.onFragmentLoad("Extras", null);
    }

    @Override
    public void onClick(View view) {

        switch (view.getId()) {
            case R.id.img_inter_state:
                if (!edtInterState.getText().toString().trim().isEmpty()) {
                    startCamera(1);
                } else {
                    Toast.makeText(getActivity(), "Please enter Inter State Tax amount", Toast.LENGTH_SHORT).show();
                }
                break;
            case R.id.img_inter_state_gl:
                if (!edtInterState.getText().toString().trim().isEmpty()) {
                    openGallery(1);
                } else {
                    Toast.makeText(getActivity(), "Please enter Inter State Tax amount", Toast.LENGTH_SHORT).show();
                }
                break;
            case R.id.img_parking:
                if (!edtParking.getText().toString().trim().isEmpty()) {
                    startCamera(2);
                } else {
                    Toast.makeText(getActivity(), "Please enter Parking Tax amount", Toast.LENGTH_SHORT).show();
                }
                break;
            case R.id.img_parking_gl:
                if (!edtParking.getText().toString().trim().isEmpty()) {
                    openGallery(2);
                } else {
                    Toast.makeText(getActivity(), "Please enter Parking Tax amount", Toast.LENGTH_SHORT).show();
                }
                break;
            case R.id.img_tag:
                if (!edtTag.getText().toString().trim().isEmpty()) {
                    startCamera(3);
                } else {
                    Toast.makeText(getActivity(), "Please enter the FAST TAG amount", Toast.LENGTH_SHORT).show();
                }
                break;
            case R.id.img_tag_gl:
                if (!edtTag.getText().toString().trim().isEmpty()) {
                    openGallery(3);
                } else {
                    Toast.makeText(getActivity(), "Please enter the FAST TAG amount", Toast.LENGTH_SHORT).show();
                }
                break;
            case R.id.img_rfid:
                if (!edt_rfid.getText().toString().trim().isEmpty()) {
                    startCamera(4);
                } else {
                    Toast.makeText(getActivity(), "Please enter the RFID amount", Toast.LENGTH_SHORT).show();
                }
                break;
            case R.id.img_rfid_gl:
                if (!edt_rfid.getText().toString().trim().isEmpty()) {
                    openGallery(4);
                } else {
                    Toast.makeText(getActivity(), "Please enter the RFID amount", Toast.LENGTH_SHORT).show();
                }
                break;
            case R.id.img_slip:
                startCamera(5);
                break;

            case R.id.img_slip_gl:
                openGallery(5);
                break;
            default:
                break;

        }

    }


    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (resultCode == Activity.RESULT_OK && picConst.equals(CAMERA)) {
            if (data.getStringExtra("filePath") != null) {
                File imgFile = new File(data.getStringExtra("filePath"));
                if (imgFile.exists()) {
                    switch (requestCode) {
                        case 1:
                            callServiceWithData("InterState", R.id.img_inter_state, data.getStringExtra("filePath"), imgFile, edtInterState.getText().toString());
                            edtInterState.setText("");
                            break;
                        case 2:
                            callServiceWithData("Toll & Parking", R.id.img_parking, data.getStringExtra("filePath"), imgFile, edtParking.getText().toString());
                            edtParking.setText("");
                            break;
                        case 3:
                            callServiceWithData("Fast Tag", R.id.img_tag, data.getStringExtra("filePath"), imgFile, edtTag.getText().toString());
                            edtTag.setText("");
                            break;
                        case 4:
                            callServiceWithData("RFID", R.id.img_rfid, data.getStringExtra("filePath"), imgFile, edt_rfid.getText().toString());
                            edt_rfid.setText("");
                            break;
                        case 5:
                            callServiceWithData("DutySlip", R.id.img_slip, data.getStringExtra("filePath"), imgFile, "0");
                            break;
                        default:
                            break;
                    }


                }
            }
        }

        if (resultCode == Activity.RESULT_OK && picConst.equals(GALLERY)) {

            Uri selectedImage = data.getData();
            String[] filePath = {MediaStore.Images.Media.DATA};
            Cursor c = getActivity().getContentResolver().query(selectedImage, filePath, null, null, null);
            c.moveToFirst();
            int columnIndex = c.getColumnIndex(filePath[0]);
            String picturePath = c.getString(columnIndex);
            c.close();


            if (picturePath != null) {
                File imgFile = new File(picturePath);
                if (imgFile.exists()) {
                    switch (requestCode) {
                        case 1:
                            callServiceWithData("InterState", R.id.img_inter_state, picturePath, imgFile, edtInterState.getText().toString());
                            edtInterState.setText("");
                            break;
                        case 2:
                            callServiceWithData("Toll & Parking", R.id.img_parking, picturePath, imgFile, edtParking.getText().toString());
                            edtParking.setText("");
                            break;
                        case 3:
                            callServiceWithData("Fast Tag", R.id.img_tag, picturePath, imgFile, edtTag.getText().toString());
                            edtTag.setText("");
                            break;
                        case 4:
                            callServiceWithData("RFID", R.id.img_rfid, picturePath, imgFile, edt_rfid.getText().toString());
                            edt_rfid.setText("");
                            break;
                        case 5:
                            callServiceWithData("DutySlip", R.id.img_slip, picturePath, imgFile, "0");
                            break;
                        default:
                            break;
                    }


                }
            }
        }
    }


    public void dialogWindow(final View rootView) {

        final Dialog dialog = new Dialog(getActivity(), R.style.MyDialogTheme);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.dialog_trip);
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.parseColor("#00000000")));
        dialog.setCancelable(false);
        ((TextView) dialog.findViewById(R.id.message)).setText(R.string.no_upload);
        ((TextView) dialog.findViewById(R.id.title)).setText(R.string.to_upload);
        dialog.findViewById(R.id.btn_no).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
            }
        });
        dialog.findViewById(R.id.btn_yes).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                try {

//                    transactFragment(Bill_copy.newInstance(reading, booking_id));
                    recalls();

                    dialog.dismiss();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });

        dialog.show();
    }

    private void callServiceWithData(String type, int id, String path, File file, String amount) {

        UploadImage.getInstance().setImage(file);
        UploadImage.getInstance().setImage_id(id);
        UploadImage.getInstance().setImage_type(type);
        UploadImage.getInstance().setAmount(amount);
        UploadImage.getInstance().setFile_path(file.getPath());
        try {
            callServiceUploadExtras(path, type, amount, false);
            this.file_path = path;
            this.file_type = type;
            this.file_amount = amount;
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void updateList(int id, String amount, File file, String filePath) {
        switch (id) {
            case R.id.img_inter_state:
                setDataToList(interStateList, filePath, amount, list);
//                rootView.findViewById(R.id.inter_state_layout).setVisibility(GONE);
                break;
            case R.id.img_parking:
//                rootView.findViewById(id).setVisibility(GONE);
//                edtParking.setVisibility(GONE);
//                rootView.findViewById(R.id.parking_layout).setVisibility(GONE);
                setDataToList(parkingList, filePath, amount, list2);
                break;
            case R.id.img_tag:
                edtTag.setVisibility(GONE);
                rootView.findViewById(id).setVisibility(GONE);
                rootView.findViewById(R.id.tag_layout).setVisibility(GONE);
                setDataToList(tagList, filePath, amount, list3);
                break;
            case R.id.img_rfid:
                edt_rfid.setVisibility(GONE);
                rootView.findViewById(id).setVisibility(GONE);
                rootView.findViewById(R.id.rfid_layout).setVisibility(GONE);
                setDataToList(rfidList, filePath, amount, list4);
                break;
            case R.id.img_slip:
                rootView.findViewById(R.id.txt_slip).setVisibility(GONE);
                rootView.findViewById(id).setVisibility(GONE);
                rootView.findViewById(R.id.slip_layout).setVisibility(GONE);
                setDataToList(slipList, filePath, amount, list5);
                break;
            default:
                break;
        }

    }


    private void setDataToList(RecyclerView recyclerView, String filePath, String amount, ArrayList<Duty> list) {
        Duty parkingDuty = new Duty();
        parkingDuty.setPackage(filePath);
        parkingDuty.setRate(amount);
        list.add(parkingDuty);
        if (recyclerView.getVisibility() == GONE) {
            recyclerView.setVisibility(View.VISIBLE);
        }
        Objects.requireNonNull(recyclerView.getAdapter()).notifyDataSetChanged();
        uploadOk = true;
    }

    private void callServiceUploadExtras(String filePath, String type, String amount, final boolean text) throws Exception {

        if (!ClientConnection.getInstance().isNetworkAvailable(getActivity())) {
            Toast.makeText(getActivity(), "Please check your internet connection", Toast.LENGTH_SHORT).show();
            return;
        }
        ProgressHUD.showDialog(getActivity(), getString(R.string.please_wait), true, true).show();
        Bitmap bMap = BitmapFactory.decodeFile(filePath);
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        bMap.compress(Bitmap.CompressFormat.JPEG, 80, baos);
        //bMap is the bitmap object
        byte[] b = baos.toByteArray();
        int i = b.length;
        Log.e("the output is", "" + i);
        String IMAGE = Base64.encodeToString(b, Base64.DEFAULT);

        SoapEnvelop envelop = new SoapEnvelop();
        SoapBody body = new SoapBody();
        SoapRequestData data = new SoapRequestData();
        data.setToken(SharedPreferenceWriter.getInstance(getActivity()).getString(SPreferenceKey.TOKEN));
        data.setBookingNumber(booking_id);
        data.setType(type);
        if (text) {
            data.setImage("");
        } else {
            data.setImage(IMAGE);
        }
        data.setAmount(amount);
        body.setExtras_Upload(data);
        envelop.setBody(body);

        ClientService service = null;

        service = ClientConnection.getInstance().createService(HttpLoggingInterceptor.Level.NONE);

        Call<SoapResponseEnvelope> call = service.requestExtras(envelop);
        call.enqueue(new Callback<SoapResponseEnvelope>() {
            @Override
            public void onResponse(Call<SoapResponseEnvelope> call, Response<SoapResponseEnvelope> response) {

                if (response.isSuccessful() && response.body().getBody().getExtras_UploadData().getExtrasUploadResult() != null) {
                    if (response.isSuccessful() && response.body().getBody().getExtras_UploadData() != null && response.body().getBody().getExtras_UploadData().getExtrasUploadResult() != null) {

                        SoapResponseResult result = response.body().getBody().getExtras_UploadData().getExtrasUploadResult();
                        if (result.getStatus() != null && result.getStatus().equalsIgnoreCase("SUCCESS") && result.getRequestkey() != null && result.getRequestkey().equalsIgnoreCase("Extras_Upload")) {
                            updateList(UploadImage.getInstance().getImage_id(), UploadImage.getInstance().getAmount(), UploadImage.getInstance().getImage(), UploadImage.getInstance().getFile_path());
                        } else if (!text) {
                            try {
                                callServiceUploadExtras(file_path, file_type, file_amount, true);
                            } catch (Exception e) {
                                e.printStackTrace();
                            }
                        }

                    } else if (!text) {
                        try {
                            callServiceUploadExtras(file_path, file_type, file_amount, true);
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }
                    ProgressHUD.cancelDialog();

                } else {
                    if (!text) {
                        try {
                            callServiceUploadExtras(file_path, file_type, file_amount, true);
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }
//                    updateList(UploadImage.getInstance().getImage_id(), UploadImage.getInstance().getAmount(), UploadImage.getInstance().getImage(), UploadImage.getInstance().getFile_path());
                    ProgressHUD.cancelDialog();
                }
            }

            @Override
            public void onFailure(Call<SoapResponseEnvelope> call, Throwable t) {
                ProgressHUD.cancelDialog();
                if (!text) {
                    try {
                        callServiceUploadExtras(file_path, file_type, file_amount, true);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            }
        });


    }

    private void transactFragment(Fragment fragment) {
        FragmentManager fm = getActivity().getSupportFragmentManager();
        FragmentTransaction ft = fm.beginTransaction();
        ft.replace(R.id.container, fragment);
        ft.addToBackStack("from_welcome");
        ft.setTransition(FragmentTransaction.TRANSIT_FRAGMENT_OPEN);
        ft.commitAllowingStateLoss();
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

    private void startCamera(int request_code) {
        picConst=CAMERA;
        Intent intent_cam = new Intent(getActivity(), TakeImage.class);
        intent_cam.putExtra("from", "camera");
        startActivityForResult(intent_cam, request_code);
    }

    private void openGallery(int request_code) {
        picConst=GALLERY;
        Intent pickPhoto = new Intent(Intent.ACTION_PICK, android.provider.MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        startActivityForResult(pickPhoto, request_code);
    }

    private void recalls() {
        UploadImage.getInstance().removeCallbacks();
        showItem();
        getActivity().getSupportFragmentManager().popBackStack(null, FragmentManager.POP_BACK_STACK_INCLUSIVE);
    }

    private void showItem() {
        NavigationView navigationView = (NavigationView) getActivity().findViewById(R.id.nav_view);
        Menu nav_Menu = navigationView.getMenu();
        nav_Menu.findItem(R.id.logout).setVisible(true);
//        nav_Menu.findItem(R.id.amenities).setVisible(true);
        nav_Menu.findItem(R.id.photos).setVisible(true);
        nav_Menu.findItem(R.id.extras).setVisible(true);
    }

    public void serviceCallTNC() throws Exception {
        if (!ClientConnection.getInstance().isNetworkAvailable(getActivity())) {
            Toast.makeText(getActivity(), "Please check your internet connection", Toast.LENGTH_SHORT).show();
            return;
        }
        SoapEnvelop envelope = new SoapEnvelop();
        SoapBody body = new SoapBody();
        final SoapRequestData data = new SoapRequestData();
        data.setBookingNo(booking_id);
//        data.setToken(SharedPreferenceWriter.getInstance(getActivity()).getString(SPreferenceKey.TOKEN));
//        data.setMeterreading(edt_reading.getText().toString());
        body.setTncStatus(data);
        envelope.setBody(body);
        ClientService service = ClientConnection.getInstance().createService(HttpLoggingInterceptor.Level.NONE);


        Call<SoapResponseEnvelope> call = service.requestCheckTNC(envelope);

        call.enqueue(new retrofit2.Callback<SoapResponseEnvelope>() {
            @Override
            public void onResponse(Call<SoapResponseEnvelope> call, final Response<SoapResponseEnvelope> response) {
                if (response.isSuccessful() && response.body().getBody().getTncStatusResponse() != null && response.body().getBody().getTncStatusResponse().getTncStatusResult() != null) {
                    SoapResponseResult result = response.body().getBody().getTncStatusResponse().getTncStatusResult();
                    DatabaseHandler handler = new DatabaseHandler(getActivity());
                    if (result.getStatus() != null && result.getRequestkey() != null && result.getStatus().equalsIgnoreCase("SUCCESS") && result.getRequestkey().equalsIgnoreCase("TNC_Status")) {
                        if (result.getBooking_status() != null && result.getBooking_status().equalsIgnoreCase("available") && result.getCurrentDuties().size() > 0) {
                            transactFragment(TNC.newInstance(result.getCurrentDuties().get(0), "available"));
                            SharedPreferenceWriter.getInstance(getActivity()).writeStringValue(SPreferenceKey.BOOKING_STATUS, "available");
                            SharedPreferenceWriter.getInstance(getActivity()).writeStringValue(SPreferenceKey.TNC_BOOKING_NO, result.getCurrentDuties().get(0).getBooking_number());
                            handler.addDuties(result.getCurrentDuties().get(0));
                        } else if (result.getBooking_status() != null && result.getBooking_status().equalsIgnoreCase("no_time") && result.getCurrentDuties().size() > 0) {
                            transactFragment(TNC.newInstance(result.getCurrentDuties().get(0), "no_time"));
                            SharedPreferenceWriter.getInstance(getActivity()).writeStringValue(SPreferenceKey.TNC_BOOKING_NO, result.getCurrentDuties().get(0).getBooking_number());
                            handler.addDuties(result.getCurrentDuties().get(0));
                            SharedPreferenceWriter.getInstance(getActivity()).writeStringValue(SPreferenceKey.BOOKING_STATUS, "no_time");
                        } else if (result.getBooking_status() != null && result.getBooking_status().equalsIgnoreCase("no_booking")) {
                            SharedPreferenceWriter.getInstance(getActivity()).writeStringValue(SPreferenceKey.BOOKING_STATUS, "no_booking");
                            showSetTimedDialog();
                        } else {
                            Toast.makeText(getContext(), "Something went wrong, Please try again", Toast.LENGTH_SHORT).show();
                        }
                    } else {
                        Toast.makeText(getActivity(), result.getMessage() != null ? result.getMessage() : "Something went wrong, Please try again", Toast.LENGTH_SHORT).show();
                    }
                    ProgressHUD.cancelDialog();
                }
            }

            @Override
            public void onFailure(Call<SoapResponseEnvelope> call, Throwable t) {
                try {
                    Toast.makeText(getContext(), "Something went wrong, Please try again", Toast.LENGTH_SHORT).show();
                } catch (NullPointerException e) {
                    e.printStackTrace();
                }
                ProgressHUD.cancelDialog();
            }
        });


    }

    private void showSetTimedDialog() {
        final Dialog dialog = new Dialog(getActivity(), R.style.MyDialogTheme);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.dialog_trip);
        ((TextView) dialog.findViewById(R.id.title)).setText("Set Time");
        ((TextView) dialog.findViewById(R.id.message)).setText("No next booking available, Please ask to the customer for next booking");
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.parseColor("#00000000")));
        dialog.setCancelable(false);
        dialog.findViewById(R.id.btn_yes).setOnClickListener(new View.OnClickListener() {
            @RequiresApi(api = Build.VERSION_CODES.LOLLIPOP)
            @Override
            public void onClick(View view) {
                dialog.dismiss();
                datePicker();
            }
        });

        dialog.findViewById(R.id.btn_no).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dialog.dismiss();
                SharedPreferenceWriter.getInstance(getActivity()).writeBooleanValue(SPreferenceKey.LOCATION_OUT, false);
                SharedPreferenceWriter.getInstance(getActivity()).writeBooleanValue(SPreferenceKey.IS_TRIP_RUNNING, false);
                SharedPreferenceWriter.getInstance(getActivity()).writeStringValue(SPreferenceKey.TNC_BOOKING_NO, "");
                SharedPreferenceWriter.getInstance(getActivity()).writeStringValue(SPreferenceKey.BOOKING_STATUS, "");
                SharedPreferenceWriter.getInstance(getActivity()).writeStringValue(SPreferenceKey.BOOKING_ID, "");
                getActivity().getSupportFragmentManager().popBackStack(null, FragmentManager.POP_BACK_STACK_INCLUSIVE);
            }
        });
        dialog.show();
    }

    @RequiresApi(api = Build.VERSION_CODES.LOLLIPOP)
    private void datePicker() {
        final Calendar calendar = Calendar.getInstance();
        calendar.add(Calendar.YEAR, 0);
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);
        final TimePickerDialogs time_dialog = new TimePickerDialogs(getActivity(), new TimePickerDialog.OnTimeSetListener() {


            @Override
            public void onTimeSet(TimePicker timePicker, int i, int i1) {
                if (i1 % 15 == 0 || i1 % 15 == 1 || i1 % 15 == 2 || i1 % 15 == 3 || i1 % 15 == 4) {
                    time = String.valueOf((new StringBuilder().append(i).append(":").append(i1 == 0 ? "00" : i1)));
                    try {
                        ProgressHUD.showDialog(getActivity(), getString(R.string.please_wait), true, true).show();
                        serviceNextBooking();
                    } catch (Exception e) {
                        e.printStackTrace();
                    }

                } else {
                    Toast.makeText(getActivity(), "Please select time in the multiple of 15", Toast.LENGTH_LONG).show();
                    new Handler().post(new Runnable() {
                        @Override
                        public void run() {
                            datePicker();
                        }
                    });
                }
            }
        }, calendar.getTime().getHours(), calendar.getTime().getHours(), true);

        DatePickerDialog dialog = new DatePickerDialog(getActivity(), new DatePickerDialog.OnDateSetListener() {
            @Override
            public void onDateSet(DatePicker datePicker, final int i, final int i1, final int i2) {
                new Handler().post(new Runnable() {
                    @Override
                    public void run() {
                        final String[] MONTHS = {"01", "02", "03", "04", "05", "06", "07", "08", "09", "10", "11", "12"};
                        date = String.valueOf((new StringBuilder().append(i2).append("/")
                                .append(MONTHS[i1]).append("/").append(i)));
                        time_dialog.show();
                    }
                });

            }
        }, year, month, day);
        dialog.getDatePicker().setMinDate(calendar.getTime().getTime());
        dialog.show();
    }

    private void serviceNextBooking() throws Exception {
        if (!ClientConnection.getInstance().isNetworkAvailable(getActivity())) {
            Toast.makeText(getActivity(), "Please check your internet connection", Toast.LENGTH_SHORT).show();
            return;
        }
        SoapEnvelop envelope = new SoapEnvelop();

        SoapBody body = new SoapBody();

        final SoapRequestData data = new SoapRequestData();
        data.setToken(SharedPreferenceWriter.getInstance(getActivity()).getString(SPreferenceKey.TOKEN));
        data.setBookingNo(booking_id);
        data.setPickupdate(date);
        data.setPickuptime(time);
        body.setTncCreateBooking(data);

        envelope.setBody(body);
        ClientService service = ClientConnection.getInstance().createService(HttpLoggingInterceptor.Level.NONE);
        Call<SoapResponseEnvelope> call = service.requestUpdateTimeDateTNC(envelope);

        call.enqueue(new retrofit2.Callback<SoapResponseEnvelope>() {
            @Override
            public void onResponse(Call<SoapResponseEnvelope> call, final Response<SoapResponseEnvelope> response) {
                if (response.isSuccessful() && response.body().getBody().getTncCreateBookingResponse() != null && response.body().getBody().getTncCreateBookingResponse().getTncCreateBookingResult() != null) {
                    SoapResponseResult result = response.body().getBody().getTncCreateBookingResponse().getTncCreateBookingResult();
                    if (result.getStatus() != null && result.getStatus().equalsIgnoreCase("SUCCESS")) {
                        Toast.makeText(getContext(), result.getMessage() != null ? result.getMessage() : "Something went wrong, Please try again", Toast.LENGTH_SHORT).show();
                        try {
                            serviceCallTNC();
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    } else {
                        Toast.makeText(getContext(), result.getMessage() != null ? result.getMessage() : "Something went wrong, Please try again", Toast.LENGTH_SHORT).show();
                    }

                    ProgressHUD.cancelDialog();
                }
            }

            @Override
            public void onFailure(Call<SoapResponseEnvelope> call, Throwable t) {
                try {
                    Toast.makeText(getContext(), "Something went wrong, Please try again", Toast.LENGTH_SHORT).show();
                } catch (NullPointerException e) {
                    e.printStackTrace();
                }
                ProgressHUD.cancelDialog();
            }
        });
    }
}
