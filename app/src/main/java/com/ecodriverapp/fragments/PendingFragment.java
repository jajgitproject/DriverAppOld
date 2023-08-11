package com.ecodriverapp.fragments;

import static com.ecodriverapp.utils.LocationUtils.STOP;

import android.location.Address;
import android.location.Geocoder;
import android.location.Location;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.DefaultItemAnimator;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.ecodriverapp.BuildConfig;
import com.ecodriverapp.R;
import com.ecodriverapp.adapter.PendingDutyAdapter;
import com.ecodriverapp.databaseHandler.DatabaseHandler;
import com.ecodriverapp.network.ClientConnection;
import com.ecodriverapp.network.ClientService;
import com.ecodriverapp.request.EndTrip;
import com.ecodriverapp.request.SoapBody;
import com.ecodriverapp.request.SoapEnvelop;
import com.ecodriverapp.request.SoapRequestData;
import com.ecodriverapp.response.SoapResponseEnvelope;
import com.ecodriverapp.sharedprefrences.SPreferenceKey;
import com.ecodriverapp.sharedprefrences.SharedPreferenceWriter;
import com.ecodriverapp.utils.LocationUtils;
import com.ecodriverapp.utils.ProgressHUD;
import com.google.android.gms.maps.model.LatLng;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;

import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * A simple {@link Fragment} subclass.
 * Use the {@link PendingFragment#newInstance} factory method to
 * create an instance of this fragment.
 */
public class PendingFragment extends Fragment {

    // TODO: Rename parameter arguments, choose names that match
    // the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";

    // TODO: Rename and change types of parameters
    private String mParam1;
    private String mParam2;
    private PendingDutyAdapter mAdapter;

    public PendingFragment() {
        // Required empty public constructor
    }

    /**
     * Use this factory method to create a new instance of
     * this fragment using the provided parameters.
     *
     * @param param1 Parameter 1.
     * @param param2 Parameter 2.
     * @return A new instance of fragment PendingFragment.
     */
    // TODO: Rename and change types and number of parameters
    public static PendingFragment newInstance(String param1, String param2) {
        PendingFragment fragment = new PendingFragment();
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
        View view = inflater.inflate(R.layout.fragment_pending, container, false);

        ArrayList<EndTrip> trip = new DatabaseHandler(getActivity()).getAllEndTrip();
        RecyclerView duty_list_view = (RecyclerView) view.findViewById(R.id.pending_duty_list);
        mAdapter = new PendingDutyAdapter(trip);
        RecyclerView.LayoutManager mLayoutManager = new LinearLayoutManager(getActivity().getApplicationContext());
        duty_list_view.setLayoutManager(mLayoutManager);
        duty_list_view.setItemAnimator(new DefaultItemAnimator());
        duty_list_view.setAdapter(mAdapter);
        mAdapter.setOnItemClickListener(new PendingDutyAdapter.OnPendingItemClickListener() {
            @Override
            public void onItemClick(EndTrip trip1) {
                sendEndTripData(trip1);
            }
        });
        return view;
    }

    private void sendEndTripData(EndTrip trip) {
        if (trip.getBookingNo() != null && ClientConnection.getInstance().isNetworkAvailable(getActivity())) {
            trip.setToken(SharedPreferenceWriter.getInstance(getActivity()).getString(SPreferenceKey.TOKEN));
            if (trip.hasRunningDetails()) {
               if(trip.hasData()){
                   try {
                       ProgressHUD.showDialog(getActivity(), getString(R.string.please_wait), true, false).show();
                       serviceEndTripStatus(trip);
                   } catch (Exception e) {
                       ProgressHUD.cancelDialog();
                       e.printStackTrace();
                   }
               }else {
                   ProgressHUD.showDialog(getActivity(), getString(R.string.please_wait), true, false).show();
                   int count =new DatabaseHandler(getActivity()).getRecodedWayPoints(trip.getBookingNo()).size();
                   getDistance(trip,trip.getRunning_details(),String.valueOf(count));
               }
            } else {
                getAddresses(trip);
            }
        }
    }

    private void getAddresses(EndTrip trip){
        String isFromStop="";
        StringBuilder running_details = new StringBuilder();
        DatabaseHandler db =new DatabaseHandler(getActivity());
        List<Location> way_points = db.getRecodedWayPoints(trip.getBookingNo());
        List<Location> stops = new ArrayList<>();
        int size = way_points.size();
        String count = String.valueOf(size);

        if (size > 15) {
            for (int i = 2; i <= 15; i++) {
                float value = 17f / i;
                int index = Math.round(size / value);
                if (index == size) {
                    index = index - 1;
                }
                stops.add( way_points.get(index));
            }
        } else {
            stops.addAll(way_points);
        }


        HashSet<Location> hashSet = new HashSet<>(stops);
        stops.clear();
        stops.addAll(hashSet);
        List<Location> stopList = db.getStops(trip.getBookingNo());
        stops.addAll(stopList);

        Collections.sort(stops, new Comparator<Location>() {
            @Override
            public int compare(Location o1, Location o2) {
                return (int) (o1.getTime()-o2.getTime());
            }
        });

        Geocoder geocoder = new Geocoder(getActivity());

        for (int i = 1; i <= (stops.size()-1); i++) {
            Location stop =stops.get(i);
            String address;
            String dateTime;
            List<Address> addresses= new ArrayList<>();
            try {
                addresses = geocoder.getFromLocation(stop.getLatitude(), stop.getLongitude(), 1);
            }catch (Exception e){
                e.printStackTrace();
            }
            if (addresses!=null && addresses.size()>0){
                address= addresses.get(0).getAddressLine(0).replaceAll(",", "");
            }else {
                address= LocationUtils.getAddress(stop);
            }

            if(stop.getProvider().equals(STOP)){
                isFromStop="*";
            }else {
                isFromStop="";
            }
            dateTime=LocationUtils.getDateTime(stop.getTime());




            if (i == 1) {
                running_details = new StringBuilder(LocationUtils.getSymbol(i)+": "+dateTime+"- "+isFromStop+address);
            } else {
                running_details.append(",\n").append(LocationUtils.getSymbol(i)).append(": ").append(dateTime).append("- ").append(isFromStop).append(address);
            }
//            String marker_waypoint = "color:blue|label:"+ LocationUtils.getSymbol(i) +"|" + stop.getLatitude() + "," + stop.getLongitude();
            String marker_stop = "color:yellow|label:"+ LocationUtils.getSymbol(i) +"|" + stop.getLatitude() + "," + stop.getLongitude();
            String marker= isFromStop.equals("") ? "": marker_stop;
            trip.setMap(trip.getMap()+"&markers=" +marker);

            if (i>=62){
                break;
            }
        }
        db.close();
        getDistance(trip, running_details.toString(), count);
    }

    private void getDistance(EndTrip trip, String running_details, String data_count) {


        Thread thread = new Thread(new Runnable() {
            @Override
            public void run() {
                try {

                    URL url = new URL("https://maps.googleapis.com/maps/api/distancematrix/json?units=metric&origins=" + trip.getLat() + "," + trip.getLon() + "&destinations=" + trip.getGarageLat() + "," + trip.getGarageLng() + "&key=" + BuildConfig.MAP_KEY);
                    final HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                    conn.setRequestMethod("POST");

                    BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8));

                    StringBuilder result = new StringBuilder();


                    String str;
                    while ((str = br.readLine()) != null) {
                        result.append(str);
                    }

                    JSONObject jsonObject = new JSONObject(result.toString());
                    JSONArray array_destination = jsonObject.getJSONArray("destination_addresses");
                    JSONArray array_origins = jsonObject.getJSONArray("origin_addresses");
                    JSONArray rows = jsonObject.getJSONArray("rows");
                    JSONArray elements = rows.getJSONObject(0).getJSONArray("elements");
                    JSONObject distance = elements.getJSONObject(0).getJSONObject("distance");
                    JSONObject duration = elements.getJSONObject(0).getJSONObject("duration");
                    String total_distance = "1";
                    String total_duration = "1";
                    String address = "1";

                    if (distance.getInt("value") > 1000) {
                        total_distance = String.valueOf(distance.getInt("value") / 1000);
                    }
                    address = array_origins.getString(0);
                    total_duration = String.valueOf(duration.getInt("value") / 60);
                    trip.setFromgaragekm(total_distance);
                    trip.setGarageInTime(total_duration);
                    trip.setAddress(address);
                    trip.setRunning_details(running_details);
                    trip.setCount(data_count);
                    DatabaseHandler databaseHandler = new DatabaseHandler(getActivity());
                    databaseHandler.deleteEndTrip(trip.getBookingNo());
                    databaseHandler.recordEndTrip(trip);
                    databaseHandler.close();
                    SharedPreferenceWriter.getInstance(getActivity()).writeStringValue(SPreferenceKey.ADDRESS, "");
                    serviceEndTripStatus(trip);

                } catch (Exception e) {
                    ProgressHUD.cancelDialog();
                    e.printStackTrace();
                }
            }
        });
        thread.start();
        try {
            thread.join();
        } catch (InterruptedException e) {
            ProgressHUD.cancelDialog();
            e.printStackTrace();
        }
    }

    private void serviceEndTripStatus(EndTrip trip) throws Exception {
        SoapEnvelop envelop = new SoapEnvelop();
        SoapBody body = new SoapBody();
        body.setEndTrip(trip);
        envelop.setBody(body);
        ClientService service = ClientConnection.getInstance().createService(HttpLoggingInterceptor.Level.BODY);
        service.endTheTrip(envelop).enqueue(new Callback<SoapResponseEnvelope>() {
            @Override
            public void onResponse(Call<SoapResponseEnvelope> call, Response<SoapResponseEnvelope> response) {
                if (response.isSuccessful() && response != null
                        && response.body() != null
                        && response.body().getBody() != null
                        && response.body().getBody().getEndTripReadingResponse() != null
                        && response.body().getBody().getEndTripReadingResponse().getEndTripReadingResult() != null
                        && response.body().getBody().getEndTripReadingResponse().getEndTripReadingResult().getStatus() != null
                        && response.body().getBody().getEndTripReadingResponse().getEndTripReadingResult().getStatus().equalsIgnoreCase("SUCCESS")) {

                    new DatabaseHandler(getActivity()).deleteEndTrip(trip.getBookingNo());
                    new DatabaseHandler(getActivity()).deleteRecordedPath(trip.getBookingNo());
                    new DatabaseHandler(getActivity()).deleteStops(trip.getBookingNo());

                    try {
                        callGTrackService(trip.getBookingNo());
                    } catch (Exception e) {
                        ProgressHUD.cancelDialog();
                        e.printStackTrace();
                    }

                }
                ProgressHUD.cancelDialog();

            }

            @Override
            public void onFailure(Call<SoapResponseEnvelope> call, Throwable t) {
                ProgressHUD.cancelDialog();
            }
        });

    }

    private void callGTrackService(String booking_no) throws Exception {
        SoapEnvelop envelope = new SoapEnvelop();
        SoapBody body = new SoapBody();
        SoapRequestData data = new SoapRequestData();
        data.setToken(SharedPreferenceWriter.getInstance(getActivity()).getString(SPreferenceKey.TOKEN));
        data.setBookingNo(booking_no);
        data.setTripstatus(getString(R.string.end_the_trip));
        body.setSendData(data);
        envelope.setBody(body);
        ClientService service = ClientConnection.getInstance().createService(HttpLoggingInterceptor.Level.NONE);


        service.gTrack(envelope).enqueue(new Callback<SoapResponseEnvelope>() {
            @Override
            public void onResponse(Call<SoapResponseEnvelope> call, Response<SoapResponseEnvelope> response) {
                ProgressHUD.cancelDialog();
            }

            @Override
            public void onFailure(Call<SoapResponseEnvelope> call, Throwable t) {

                ProgressHUD.cancelDialog();
            }
        });
    }
}