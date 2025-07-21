package com.ecodriverapp.activity;

import static com.ecodriverapp.gpsTracker.LocationUpdatesService.ACTION_BROADCAST;
import static com.ecodriverapp.gpsTracker.LocationUpdatesService.EXTRA_LOCATION;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.Dialog;
import android.app.NotificationManager;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.ServiceConnection;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.location.Location;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.IBinder;
import android.provider.Settings;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.app.ActivityCompat;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import androidx.recyclerview.widget.DefaultItemAnimator;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.ecodriverapp.R;
import com.ecodriverapp.adapter.BookingDetailsAdapter;
import com.ecodriverapp.callbacks.DrawerLocker;
import com.ecodriverapp.callbacks.HomeTitleChangeListener;
import com.ecodriverapp.callbacks.MyLocationListener;
import com.ecodriverapp.callbacks.StatusResponseListener;
import com.ecodriverapp.callbacks.UploadResponseListener;
import com.ecodriverapp.databaseHandler.DatabaseHandler;
import com.ecodriverapp.fab.FloatingActionMenu;
import com.ecodriverapp.fragments.ClientLocation;
import com.ecodriverapp.fragments.Customer_Sign;
import com.ecodriverapp.fragments.HomeMainFragment;
import com.ecodriverapp.fragments.NoShow;
import com.ecodriverapp.fragments.PendingFragment;
import com.ecodriverapp.fragments.RemainingExtras;
import com.ecodriverapp.fragments.Today;
import com.ecodriverapp.fragments.TripOnGoing;
import com.ecodriverapp.gpsTracker.LocationUpdatesService;
import com.ecodriverapp.models.NotificationBean;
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
import com.ecodriverapp.utils.DutyStatusThread;
import com.ecodriverapp.utils.Foreground;
import com.ecodriverapp.utils.LocationUtils;
import com.ecodriverapp.utils.ProgressHUD;
import com.ecodriverapp.utils.SlideToActView;
import com.ecodriverapp.utils.TripStatus;
import com.ecodriverapp.utils.UploadImage;
import com.ecodriverapp.utils.UploadLocationThread;
import com.google.android.material.navigation.NavigationView;
import com.google.firebase.analytics.FirebaseAnalytics;

import java.util.List;
import java.util.Objects;

import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class Home extends AppCompatActivity implements NavigationView.OnNavigationItemSelectedListener, HomeTitleChangeListener, DrawerLocker, UploadResponseListener, Foreground.ForegroundListener, StatusResponseListener {

    public final static int PERM_REQUEST_CODE_DRAW_OVERLAYS = 1234;
    public static final int REQUEST_CHECK_SETTINGS = 56;
    private static final int PERMISSION_REQUEST_CODE = 123;
    private static final int WIFI_ENABLE_REQUEST = 0x1006;
    private static final String TAG = "HomeActivity";
    private static Home home;
    private boolean doubleBackToExitPressedOnce;
    private String camera_problem = "Camera Not Working";
    private String reading;
    private String bookingId;
    private LocationUtils locationUtils;
    private AlertDialog mInternetDialog;
    private SharedPreferenceWriter writer;
    private final BroadcastReceiver mNetworkDetectReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            checkInternetConnection();
        }
    };
    private Location myLocation = null;
    private MyLocationListener listener;
    private String phone;
    private Menu call_menu;
    private DutyStatusThread statusThread;
    private MenuItem item;
    private final BroadcastReceiver message = new BroadcastReceiver() {

        @Override
        public void onReceive(Context context, final Intent intent) {
            if (!isFinishing()) {
                // TODO Auto-generated method stub
                if (intent.getExtras() != null) {

                    NotificationBean bean = (NotificationBean) intent.getSerializableExtra("driver_data");
                    if (bean.getItemId().equalsIgnoreCase("1")) {
                        dialogDutyAccept(bean);
                    } else if (bean.getItemId().equalsIgnoreCase("3")) {
                        dialogDuty(bean);
                    } else {
                        dialogDuty(bean);

                    }
                }
            } else {
                new Handler().postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        if (intent.getExtras() != null) {
                            NotificationBean bean = (NotificationBean) intent.getSerializableExtra("driver_data");
                            if (bean.getItemId().equalsIgnoreCase("1")) {
                                dialogDutyAccept(bean);
                            } else if (bean.getItemId().equalsIgnoreCase("3")) {
                                dialogDuty(bean);
                            } else {
                                dialogDuty(bean);
                            }
                        }
                        Log.e("dTime", System.currentTimeMillis() + "");
                    }
                }, 2000);
            }
        }
    };
    private Fragment fragment;
    private MyReceiver myReceiver;
//    private PowerManager.WakeLock wakeLock;
    private ActionBarDrawerToggle toggle;
    private DrawerLayout drawer;
    private DatabaseHandler db_handler;
    private Handler responseHandler;
    private UploadLocationThread locationThread;
    // A reference to the service used to get location updates.
    private LocationUpdatesService mService = null;
    // Tracks the bound state of the service.
    private boolean mBound = false;
    // Monitors the state of the connection to the service.
    private final ServiceConnection mServiceConnection = new ServiceConnection() {

        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            LocationUpdatesService.LocalBinder binder = (LocationUpdatesService.LocalBinder) service;
            mService = binder.getService();
//            mService.requestLocationUpdates();
            if (SharedPreferenceWriter.getInstance(Home.this).getBoolean(SPreferenceKey.LOCATION_OUT)) {
                mService.requestLocationUpdates();
            }
            mBound = true;
        }

        @Override
        public void onServiceDisconnected(ComponentName name) {
            mService = null;
            mBound = false;
        }
    };

    public static Home getHomeInstance() {
        if (home != null) {
            return home;
        } else {
            return null;
        }

    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        myReceiver = new MyReceiver();
        home = this;
        writer = SharedPreferenceWriter.getInstance(this);
        setContentView(R.layout.activity_home);
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        drawer = findViewById(R.id.drawer_layout);
        toggle = new ActionBarDrawerToggle(
                this, drawer, toolbar, R.string.navigation_drawer_open, R.string.navigation_drawer_close);
        assert drawer != null;
        drawer.addDrawerListener(toggle);
        assert getSupportActionBar() != null;
        getSupportActionBar().setDisplayShowTitleEnabled(false);
        toggle.syncState();
        NavigationView navigationView = findViewById(R.id.nav_view);
        TextView textView = navigationView.findViewById(R.id.txt_app_version);
        try {
            textView.setText(String.format("App version %s", this.getPackageManager().getPackageInfo(getPackageName(), PackageManager.GET_SERVICES).versionName));
        } catch (PackageManager.NameNotFoundException e) {
            e.printStackTrace();
        }
        assert navigationView != null;
        navigationView.setNavigationItemSelectedListener(this);
        final String booking_Id = SharedPreferenceWriter.getInstance(this).getString(SPreferenceKey.BOOKING_ID);
        boolean location_out = SharedPreferenceWriter.getInstance(this).getBoolean(SPreferenceKey.LOCATION_OUT);
        boolean is_running = SharedPreferenceWriter.getInstance(this).getBoolean(SPreferenceKey.IS_TRIP_RUNNING);
        boolean VOID = SharedPreferenceWriter.getInstance(this).getBoolean(SPreferenceKey.VOID);


        if( !writer.getString(SPreferenceKey.FRAGMENT).equals("")) {
            try {
                fragment = (Fragment) Class.forName("com.ecodriverapp.fragments." + writer.getString(SPreferenceKey.FRAGMENT)).newInstance();
//                fragment = (Fragment) Class.forName("com.ecodriverapp.fragments.ClientLocation").newInstance();
            } catch (ClassNotFoundException | InstantiationException | IllegalAccessException e) {
                e.printStackTrace();
            }
        }

        startDutyStatusThread();
        if (location_out && !VOID) {
            new Handler().postDelayed(new Runnable() {
                @Override
                public void run() {
                    statusThread.getStatus(bookingId);
                }
            }, 500);

        } else if (VOID) {
            SharedPreferenceWriter.getInstance(this).writeBooleanValue(SPreferenceKey.VOID, false);
            getSupportFragmentManager().popBackStack(null, FragmentManager.POP_BACK_STACK_INCLUSIVE);
            Log.e("OnDutyVoid", "POP BACK STACK");
        }

        if (is_running && booking_Id != null && !booking_Id.equalsIgnoreCase("") && fragment != null) {
            getSupportFragmentManager().beginTransaction().replace(R.id.container, new HomeMainFragment(), "Main").commitAllowingStateLoss();
            getSupportFragmentManager().beginTransaction().addToBackStack("back").replace(R.id.container, fragment).commitAllowingStateLoss();
        } else if (!isFinishing()) {
            getSupportFragmentManager().beginTransaction().replace(R.id.container, new HomeMainFragment(), "Main").commitAllowingStateLoss();
        }
        LocalBroadcastManager.getInstance(this).registerReceiver(message, new IntentFilter("send"));
        registerReceiver(mNetworkDetectReceiver, new IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION));

        scheduleJob();

        checkPermission();
//        checkCallPermission();
        startUploadLocationThread();


        Foreground.get().addListener(this);

//        NotificationBean b= new NotificationBean();
//        b.setBookingID("11125.325");
//        b.setCar_name("Honda");
//        b.setCar_number("789456");
//        b.setCar_type("Long");
//        b.setCorporateName("Hello");
//        b.setDispatchRemark("x");
//        b.setDriver_name("xyz");
//        b.setItemId("1");
//        b.setMessage("HELLO");
//        b.setPickupLocation("kjhhhhhhhhhhhhhhhhhhhhhhhhhhhk");
//        b.setPickupTime("11:45AM");
//        b.setType("xbcvb");
//        b.setTypeofService("sdmhgfjsd");
//        b.setTime("11");
//        b.setPushId(1);
//        dialogDuty(b);

//        PowerManager pm = (PowerManager) getSystemService(Context.POWER_SERVICE);
//        wakeLock = pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "My wakelook");
// This will make the screen and power stay on
// This will release the wakelook after 1000 ms

        findViewById(R.id.fab_call_guest).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (!ClientConnection.getInstance().isNetworkAvailable(Home.this)) {
                    android.widget.Toast.makeText(Home.this, "Please check your internet connection", Toast.LENGTH_SHORT).show();
                    return;
                }
                if (myLocation==null || myLocation.getLatitude()==0.0) {
                    android.widget.Toast.makeText(Home.this, "Please check your location service", Toast.LENGTH_SHORT).show();
                    return;
                }
                    ProgressHUD.showDialog(Home.this, getString(R.string.please_wait), true, true).show();

                try {
                    new TripStatus(Home.this, writer.getString(SPreferenceKey.TOKEN), bookingId, "CallGuest", LocationUtils.getContext().getLocation(), new TripStatus.OnResponseListener() {
                        @Override
                        public void onError(Call<SoapResponseEnvelope> call, Throwable t) {
                            ((FloatingActionMenu) findViewById(R.id.call_fab_menu)).close(true);
                        }

                        @Override
                        public void onSuccess(SoapResponseResult result) {

                            if (result.getStatus().equalsIgnoreCase("SUCCESS") && result.getRequestkey().equalsIgnoreCase("UpdateTripStatus")) {

                                Toast.makeText(Home.this, result.getMessage(), Toast.LENGTH_SHORT).show();


                            } else {
                                Toast.makeText(Home.this, result.getMessage(), Toast.LENGTH_SHORT).show();
                            }

                            ((FloatingActionMenu) findViewById(R.id.call_fab_menu)).close(true);

                        }

                        @Override
                        public void onFailure(SoapResponseResult result) {
                            Toast.makeText(Home.this, "Please try again!", Toast.LENGTH_SHORT).show();
                            ((FloatingActionMenu) findViewById(R.id.call_fab_menu)).close(true);
                        }
                    });
                } catch (Exception e) {
                    e.printStackTrace();
                }


            }
        });

        findViewById(R.id.fab_call_tpt).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                if (!ClientConnection.getInstance().isNetworkAvailable(Home.this)) {
                    android.widget.Toast.makeText(Home.this, "Please check your internet connection", Toast.LENGTH_SHORT).show();
                    return;
                }
                if (myLocation==null || myLocation.getLatitude()==0.0) {
                    android.widget.Toast.makeText(Home.this, "Please check your location service", Toast.LENGTH_SHORT).show();
                    return;
                }

                ProgressHUD.showDialog(Home.this, getString(R.string.please_wait), true, true).show();

                try {
                    new TripStatus(Home.this, writer.getString(SPreferenceKey.TOKEN), bookingId, "CallTPT", LocationUtils.getContext().getLocation(), new TripStatus.OnResponseListener() {
                        @Override
                        public void onError(Call<SoapResponseEnvelope> call, Throwable t) {
                            ((FloatingActionMenu) findViewById(R.id.call_fab_menu)).close(true);

                        }

                        @Override
                        public void onSuccess(SoapResponseResult result) {

                            if (result.getStatus().equalsIgnoreCase("SUCCESS") && result.getRequestkey().equalsIgnoreCase("UpdateTripStatus")) {

                                Toast.makeText(Home.this, result.getMessage(), Toast.LENGTH_SHORT).show();


                            } else {
                                Toast.makeText(Home.this, result.getMessage(), Toast.LENGTH_SHORT).show();
                            }

                            ((FloatingActionMenu) findViewById(R.id.call_fab_menu)).close(true);

                        }

                        @Override
                        public void onFailure(SoapResponseResult result) {
                            Toast.makeText(Home.this, "Please try again!", Toast.LENGTH_SHORT).show();
                            ((FloatingActionMenu) findViewById(R.id.call_fab_menu)).close(true);


                        }
                    });
                } catch (Exception e) {
                    e.printStackTrace();
                }

            }
        });


    }

    private void scheduleJob() {

        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                if (!isFinishing()) {
                    if (getIntent().getSerializableExtra("driver_data") != null) {
                        NotificationBean bean = (NotificationBean) getIntent().getSerializableExtra("driver_data");
                        if (bean.getItemId() != null && bean.getItemId().equalsIgnoreCase("1")) {
                            dialogDutyAccept(bean);
                        } else if (bean.getItemId() != null && bean.getItemId().equalsIgnoreCase("3")) {
                            dialogDuty(bean);
                        } else if (bean.getItemId() != null) {
                            dialogDuty(bean);
                        }

                    } else {
                        DatabaseHandler db = new DatabaseHandler(Home.this);
                        if (db.getAssignment(String.valueOf(SharedPreferenceWriter.getInstance(Home.this).getInt(SPreferenceKey.PUSH_ID))) != null) {
                            NotificationBean b = db.getAssignment(String.valueOf(SharedPreferenceWriter.getInstance(Home.this).getInt(SPreferenceKey.PUSH_ID)));

                            if (b.getItemId() != null && b.getItemId().equalsIgnoreCase("1")) {
                                dialogDutyAccept(b);
                            } else if (b.getItemId() != null && b.getItemId().equalsIgnoreCase("3")) {
//                                dialogWindow(b.getBookingID(), b.getPushId());
                                dialogDuty(b);
                            } else if (b.getItemId() != null) {
                                dialogDuty(b);
                            }

                        }
                    }
                } else {
                    scheduleJob();
                }
            }
        }, 100);
    }

    @Override
    public void onBackPressed() {
        DrawerLayout drawer = findViewById(R.id.drawer_layout);
        Fragment fragment = getSupportFragmentManager().findFragmentById(R.id.container);
        if (drawer != null && drawer.isDrawerOpen(GravityCompat.START)) {
            drawer.closeDrawer(GravityCompat.START);
        } else if (doubleBackToExitPressedOnce) {
            if (android.os.Build.VERSION.SDK_INT >= 21) {
                finishAndRemoveTask();
            } else {
                finish();
            }
            super.onBackPressed();
        } else if (fragment instanceof HomeMainFragment) {

            this.doubleBackToExitPressedOnce = true;
            Toast.makeText(this, "Please click BACK again to exit", Toast.LENGTH_SHORT).show();

            new Handler().postDelayed(new Runnable() {

                @Override
                public void run() {
                    doubleBackToExitPressedOnce = false;
                }
            }, 2000);

        } else if (fragment instanceof RemainingExtras) {
            getSupportFragmentManager().popBackStack();
        } else if (fragment instanceof Today) {
            getSupportFragmentManager().popBackStack();
        } else if (fragment instanceof NoShow) {
            getSupportFragmentManager().popBackStack();
        }
    }

    @Override
    protected void onDestroy() {
        // closing Entire Application
//        android.os.Process.killProcess(android.os.Process.myPid());
        unregisterReceiver(mNetworkDetectReceiver);
        locationUtils.disconnect();
        UploadImage.getInstance().removeCallbacks();
        if (db_handler != null) {
            db_handler.close();
        }
        locationThread.quitSafely();

        statusThread.quitSafely();
        responseHandler.removeCallbacks(null);
        super.onDestroy();
    }

    public void startUploadLocationThread() {
        responseHandler = new Handler();
        locationThread = new UploadLocationThread(responseHandler, this);
        locationThread.start();
        locationThread.getLooper();

    }

    public void startDutyStatusThread() {
        responseHandler = new Handler();
        statusThread = new DutyStatusThread(responseHandler, this, this);
        statusThread.start();
        statusThread.getLooper();
    }

    @Override
    protected void onStart() {

        // Bind to the service. If the service is in foreground mode, this signals to the service
        // that since this activity is in the foreground, the service can exit foreground mode.
        bindService(new Intent(this, LocationUpdatesService.class), mServiceConnection,
                Context.BIND_AUTO_CREATE);
        super.onStart();
    }

    @Override
    protected void onStop() {
        if (mBound) {
            // Unbind from the service. This signals to the service that this activity is no longer
            // in the foreground, and the service can respond by promoting itself to a foreground
            // service.
            unbindService(mServiceConnection);
            mBound = false;
        }
        super.onStop();
    }

    private void checkInternetConnection() {
        ConnectivityManager manager = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
        NetworkInfo ni = manager.getActiveNetworkInfo();

        if (ni != null && ni.getState() == NetworkInfo.State.DISCONNECTED) {
            new Handler().post(new Runnable() {
                @Override
                public void run() {
                    showNoInternetDialog();
                }
            });

        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        // Inflate the menu; this adds items to the action bar if it is present.
        getMenuInflater().inflate(R.menu.home, menu);
        NavigationView navigationView = findViewById(R.id.nav_view);
        if (navigationView != null) {
            call_menu = navigationView.getMenu();

            if (SharedPreferenceWriter.getInstance(this).getBoolean(SPreferenceKey.LOCATION_OUT) && SharedPreferenceWriter.getInstance(this).getString(SPreferenceKey.BOOKING_ID) != null && !SharedPreferenceWriter.getInstance(this).getString(SPreferenceKey.BOOKING_ID).equalsIgnoreCase("")) {
                phone = new DatabaseHandler(this).getDuty(SharedPreferenceWriter.getInstance(this).getString(SPreferenceKey.BOOKING_ID)).getGuest_mobile().trim();
                if (phone != null && !phone.equalsIgnoreCase("")) {
                    call_menu.findItem(R.id.call).setVisible(true);
                }

                call_menu.findItem(R.id.amenities).setVisible(false);
                call_menu.findItem(R.id.photos).setVisible(false);
                call_menu.findItem(R.id.extras).setVisible(false);
            }

        }
        MenuItem item = menu.findItem(R.id.trip);
        item.setVisible(false);

        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        // Handle action bar item clicks here. The action bar will
        // automatically handle clicks on the Home/Up button, so long
        // as you specify a parent activity in AndroidManifest.xml.
        int id = item.getItemId();

        //noinspection SimplifiableIfStatement
        if (id == R.id.trip) {
            try {
                serviceBooking();
            } catch (Exception e) {
                e.printStackTrace();
            }
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    @SuppressWarnings("StatementWithEmptyBody")
    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        // Handle navigation view item clicks here.
        int id = item.getItemId();

        if (id == R.id.amenities) {
            // Handle the camera action
            getSupportFragmentManager().popBackStack(null, FragmentManager.POP_BACK_STACK_INCLUSIVE);
            SharedPreferenceWriter.getInstance(this).writeStringValue(SPreferenceKey.LAST_REMAINING, "Amenities");
            transactFragment(RemainingExtras.newInstance("Amenities", ""));
        } else if (id == R.id.photos) {
            getSupportFragmentManager().popBackStack(null, FragmentManager.POP_BACK_STACK_INCLUSIVE);
            SharedPreferenceWriter.getInstance(this).writeStringValue(SPreferenceKey.LAST_REMAINING, "Photos");
            transactFragment(RemainingExtras.newInstance("Photos", ""));
        } else if (id == R.id.duties) {
            Fragment fragment1 = getSupportFragmentManager().findFragmentById(R.id.container);
            if (!(fragment1 instanceof Today)) {
                transactFragment(new Today());
            }
        } else if (id == R.id.home_location) {
            ProgressHUD.showDialog(this, "Please wait...", true, true).show();
            new Handler().postDelayed(new Runnable() {
                @Override
                public void run() {
                    try {
                        serviceSaveHomeLocation();
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            }, 300);


        } else if (id == R.id.extras) {
            getSupportFragmentManager().popBackStack(null, FragmentManager.POP_BACK_STACK_INCLUSIVE);
            SharedPreferenceWriter.getInstance(this).writeStringValue(SPreferenceKey.LAST_REMAINING, "Extras");
            transactFragment(RemainingExtras.newInstance("Extras", ""));

        } else if (id == R.id.feedback) {

        } else if (id == R.id.camera_problem) {
            try {
                callServiceCameraProb(camera_problem, item);
            } catch (Exception e) {
                e.printStackTrace();
            }

        } else if (id == R.id.call) {
            if (phone != null && !phone.equalsIgnoreCase("")) {
                if (checkPermission()) {
                    callCustomer(phone);
                }
            } else {
                Toast.makeText(this, "Something went wrong", Toast.LENGTH_SHORT).show();
            }

        } else if (id == R.id.call_me) {
            try {
                serviceCallME();
            } catch (Exception e) {
                e.printStackTrace();
            }
        } else if (id == R.id.pending) {
            getSupportFragmentManager().popBackStack(null, FragmentManager.POP_BACK_STACK_INCLUSIVE);
            SharedPreferenceWriter.getInstance(this).writeStringValue(SPreferenceKey.LAST_REMAINING, "Pending Duties");
            transactFragment(PendingFragment.newInstance("Pending Duties", ""));
        } else if (id == R.id.logout) {


//            Crashlytics.getInstance().crash();
            new Handler().postDelayed(new Runnable() {
                @Override
                public void run() {

                    ProgressHUD.showDialog(Home.this, "Please wait...", true, true).show();


                    try {
                        serviceOnGoOffDuty();
                    } catch (Exception e) {

                        e.printStackTrace();

                    }
                }
            }, 100);


        }

        DrawerLayout drawer = findViewById(R.id.drawer_layout);
        assert drawer != null;
        drawer.closeDrawer(GravityCompat.START);
        return true;
    }

    private void transactFragment(Fragment fragment) {
        SharedPreferenceWriter.getInstance(this).writeStringValue(SPreferenceKey.FRAGMENT, fragment.getClass().getSimpleName());
        FragmentManager fm = getSupportFragmentManager();
        FragmentTransaction ft = fm.beginTransaction();
        ft.replace(R.id.container, fragment);
        ft.addToBackStack("from_welcome");
        ft.setTransition(FragmentTransaction.TRANSIT_FRAGMENT_OPEN);
        ft.commitAllowingStateLoss();
    }

    @Override
    public void onFragmentLoad(String title, MyLocationListener listener) {
        if (listener != null) {
            this.listener = listener;
        }
        try {
            ((TextView) findViewById(R.id.home_title)).setText(title);
            if (listener instanceof TripOnGoing) {
                writer.writeBooleanValue(SPreferenceKey.PATH_RECORDING, true);
            }

        } catch (NullPointerException e) {
            Toast.makeText(home, "Please try again", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onTripComplete() {
        mService.removeLocationUpdates();
        try {
            call_menu.findItem(R.id.call).setVisible(false);
            db_handler.updateCallButton("No", bookingId);
            findViewById(R.id.call_fab_menu).setVisibility(db_handler.getDuty(bookingId).isCallButton());

        } catch (NullPointerException e) {
            Toast.makeText(home, "Please try again", Toast.LENGTH_SHORT).show();
        }
        setDrawerEnabled(true);
    }

    @Override
    public void onSignatureUpload() {

    }

    @Override
    public void onLocationOut(final String booking_id, final int id) {
        this.bookingId = booking_id;
        try {
            SharedPreferenceWriter.getInstance(this).writeStringValue(SPreferenceKey.BOOKING_ID, booking_id);
            SharedPreferenceWriter.getInstance(this).writeIntValue(SPreferenceKey.PHOTO_UPLOADED, 0);

//            dialogWindow(booking_id, id);

            if (!new DatabaseHandler(Home.this).isDutyAccepted(booking_id)) {
                Toast.makeText(Home.this, "This booking not accepted by you, Please Accept Duty first", Toast.LENGTH_SHORT).show();
            } else if (myLocation == null || myLocation.getLatitude() == 0.0 || myLocation.getLongitude() == 0.0) {
                Toast.makeText(Home.this, "Please check your GPS setting", Toast.LENGTH_SHORT).show();
                checkPermission();
            } else {
                ProgressHUD.showDialog(Home.this, getString(R.string.please_wait), true, true).show();
                serviceLocationOut(booking_id);
            }
        } catch (NullPointerException e) {
            Toast.makeText(home, "Please try again", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void serviceOnGoOffDuty() throws Exception {
        if (!ClientConnection.getInstance().isNetworkAvailable(this)) {
            Toast.makeText(this, "Please check your internet connection", Toast.LENGTH_SHORT).show();
            return;
        }
        SoapEnvelop envelop = new SoapEnvelop();
        SoapBody body = new SoapBody();
        SoapRequestData data = new SoapRequestData();
        data.setToken(SharedPreferenceWriter.getInstance(this).getString(SPreferenceKey.TOKEN));
        data.setStatus("OFF DUTY");
        body.setDriverStatusData(data);
        envelop.setBody(body);

        ClientService service = ClientConnection.getInstance().createService(HttpLoggingInterceptor.Level.NONE);
        service.requestDriverStatus(envelop).enqueue(new Callback<SoapResponseEnvelope>() {
            @Override
            public void onResponse(Call<SoapResponseEnvelope> call, Response<SoapResponseEnvelope> response) {
                if (response.isSuccessful() && response.body()!=null &&  response.body().getBody() !=null &&response.body().getBody().getDriverStatusData()!=null && response.body().getBody().getDriverStatusData().getDriverStatusResultData().getRequestkey().equalsIgnoreCase("Update_Driver_Status")) {
                    SharedPreferenceWriter.getInstance(Home.this).writeStringValue(SPreferenceKey.DRIVERSTATUS, "OFF DUTY");
                    try {
                        serviceLogout();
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

    public void serviceLogout() throws Exception {
        if (!ClientConnection.getInstance().isNetworkAvailable(this)) {
            Toast.makeText(this, "Please check your internet connection", Toast.LENGTH_SHORT).show();
            return;
        }

        SoapEnvelop envelop = new SoapEnvelop();
        SoapBody body = new SoapBody();
        SoapRequestData data = new SoapRequestData();
        data.setToken(SharedPreferenceWriter.getInstance(this).getString(SPreferenceKey.TOKEN));
        body.setLogOutData(data);
        envelop.setBody(body);
        ClientService service = ClientConnection.getInstance().createService(HttpLoggingInterceptor.Level.NONE);
        service.requestLogout(envelop).enqueue(new Callback<SoapResponseEnvelope>() {
            @Override
            public void onResponse(Call<SoapResponseEnvelope> call, Response<SoapResponseEnvelope> response) {
                if (response != null && response.isSuccessful() && response.body() != null && response.body().getBody() != null && response.body().getBody().getLogOutResponseData() != null && response.body().getBody().getLogOutResponseData().getLog_outResultData() != null) {

                    if (response.isSuccessful() && response.body().getBody().getLogOutResponseData().getLog_outResultData().getStatus().equalsIgnoreCase("SUCCESS") && response.body().getBody().getLogOutResponseData().getLog_outResultData().getRequestkey().equalsIgnoreCase("Log_out")) {
                        SharedPreferenceWriter.getInstance(Home.this).writeBooleanValue(SPreferenceKey.LOGGEDIN, false);
                        Toast.makeText(Home.this, response.body().getBody().getLogOutResponseData().getLog_outResultData().getMessage(), Toast.LENGTH_SHORT).show();
                        startActivity(new Intent(Home.this, Login.class).setFlags(Intent.FLAG_ACTIVITY_NEW_TASK & Intent.FLAG_ACTIVITY_CLEAR_TASK));
                        overridePendingTransition(R.anim.pull_in_left, R.anim.push_out_right);
                        finish();
                        ProgressHUD.cancelDialog();
                    } else if (response.body().getBody().getLogOutResponseData().getLog_outResultData().getRequestkey().equalsIgnoreCase("Log_out") && response.body().getBody().getLogOutResponseData().getLog_outResultData().getStatus().equalsIgnoreCase("FAILURE") &&
                            response.body().getBody().getLogOutResponseData().getLog_outResultData().getMessage().equalsIgnoreCase("Invalid Token Number.")) {
                        SharedPreferenceWriter.getInstance(Home.this).writeBooleanValue(SPreferenceKey.LOGGEDIN, false);
                        Toast.makeText(Home.this, response.body().getBody().getLogOutResponseData().getLog_outResultData().getMessage(), Toast.LENGTH_SHORT).show();
                        startActivity(new Intent(Home.this, Login.class).setFlags(Intent.FLAG_ACTIVITY_NEW_TASK & Intent.FLAG_ACTIVITY_CLEAR_TASK));
                        overridePendingTransition(R.anim.pull_in_left, R.anim.push_out_right);
                        finish();
                        ProgressHUD.cancelDialog();
                    } else {
                        Toast.makeText(Home.this, response.body().getBody().getLogOutResponseData().getLog_outResultData().getMessage(), Toast.LENGTH_SHORT).show();
                        ProgressHUD.cancelDialog();
                    }
                } else {
                    Toast.makeText(Home.this, "Something went wrong, Please try again", Toast.LENGTH_SHORT).show();

                }
            }

            @Override
            public void onFailure(Call<SoapResponseEnvelope> call, Throwable t) {
                ProgressHUD.cancelDialog();
                Toast.makeText(Home.this, "Something went wrong, Please try again", Toast.LENGTH_SHORT).show();

            }
        });
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        if (requestCode == WIFI_ENABLE_REQUEST) {
            checkInternetConnection();

        } else {
            super.onActivityResult(requestCode, resultCode, data);
        }

        // Check for the integer request code originally supplied to startResolutionForResult().
        if (requestCode == REQUEST_CHECK_SETTINGS) {
            switch (resultCode) {
                case Activity.RESULT_OK:

                    break;
                case Activity.RESULT_CANCELED:
                    if (LocationUtils.getContext() != null) {
                        LocationUtils.getContext().settingRequest();
                    }
                    break;
            }
        }

        if (requestCode == PERM_REQUEST_CODE_DRAW_OVERLAYS) {
            if (android.os.Build.VERSION.SDK_INT >= 23) {   //Android M Or Over
                if (!Settings.canDrawOverlays(this)) {
                    Toast.makeText(this, "Please check your connection setting!", Toast.LENGTH_SHORT).show();
                    // ADD UI FOR USER TO KNOW THAT UI for SYSTEM_ALERT_WINDOW permission was not granted earlier...
                }
            }
        }
    }

    @SuppressLint({"MissingPermission", "HardwareIds"})
    private String getDeviceDetails() {
        return Settings.Secure.getString(getContentResolver(), Settings.Secure.ANDROID_ID);
    }

    private void serviceLocationOut(final String booking_id) throws Exception {

        if (!ClientConnection.getInstance().isNetworkAvailable(this)) {
            Toast.makeText(this, "Please check your internet connection", Toast.LENGTH_SHORT).show();
            ProgressHUD.cancelDialog();
            return;
        }

        SoapEnvelop envelop = new SoapEnvelop();
        SoapBody body = new SoapBody();
        SoapRequestData data = new SoapRequestData();

        data.setToken(SharedPreferenceWriter.getInstance(this).getString(SPreferenceKey.TOKEN));
        data.setBookingNo(booking_id);
        data.setMeterreading("0");
        data.setLocation_out_lat(String.valueOf(myLocation.getLatitude()));
        data.setLocation_out_lon(String.valueOf(myLocation.getLongitude()));
        data.setAddress("");
        data.setDevice_Id(getDeviceDetails());
        data.setAppVersion(this.getPackageManager().getPackageInfo(getPackageName(), PackageManager.GET_SERVICES).versionName);
        data.setGpsKM("");


        body.setLocationOutData(data);
        envelop.setBody(body);

        ClientService service = ClientConnection.getInstance().createService(HttpLoggingInterceptor.Level.NONE);
        service.requestLocationOut(envelop).enqueue(new Callback<SoapResponseEnvelope>() {
            @Override
            public void onResponse(Call<SoapResponseEnvelope> call, Response<SoapResponseEnvelope> response) {
                if (response != null && response.isSuccessful() && response.body() != null && response.body().getBody() != null && response.body().getBody().getUpdateLocationOutStatusResponseData() != null && response.body().getBody().getUpdateLocationOutStatusResponseData().getUpdateLocationOutStatusResultData() != null && response.body().getBody().getUpdateLocationOutStatusResponseData().getUpdateLocationOutStatusResultData().getRequestkey() != null && response.body().getBody().getUpdateLocationOutStatusResponseData().getUpdateLocationOutStatusResultData().getRequestkey().equalsIgnoreCase("UpdateLocationOutStatus") && response.body().getBody().getUpdateLocationOutStatusResponseData().getUpdateLocationOutStatusResultData().getStatus().equalsIgnoreCase("SUCCESS")) {
                    Duty d = new DatabaseHandler(Home.this).getDuty(booking_id);
                    SharedPreferenceWriter.getInstance(Home.this).writeStringValue(SPreferenceKey.TRIP_STATUS, "LocationOut");

                    SharedPreferenceWriter.getInstance(Home.this).writeBooleanValue(SPreferenceKey.LOCATION_OUT, true);
                    SharedPreferenceWriter.getInstance(Home.this).writeBooleanValue(SPreferenceKey.IS_TRIP_RUNNING, true);
                    SharedPreferenceWriter.getInstance(Home.this).writeBooleanValue(SPreferenceKey.TRACKING_STARTED, true);
                    SharedPreferenceWriter.getInstance(Home.this).writeBooleanValue(SPreferenceKey.PICK_UP_IN, false);
                    SharedPreferenceWriter.getInstance(Home.this).writeBooleanValue(SPreferenceKey.PICK_UP_OUT, false);
                    SharedPreferenceWriter.getInstance(Home.this).writeBooleanValue(SPreferenceKey.DROP_UP_IN, false);
                    SharedPreferenceWriter.getInstance(Home.this).writeBooleanValue(SPreferenceKey.DROP_UP_OUT, false);
                    SharedPreferenceWriter.getInstance(Home.this).writeBooleanValue(SPreferenceKey.SKIP, false);
                    SharedPreferenceWriter.getInstance(Home.this).writeStringValue(SPreferenceKey.SIGN, "");

                    mService.requestLocationUpdates();
                    setDrawerEnabled(false);


                    SharedPreferenceWriter.getInstance(Home.this).writeBooleanValue(SPreferenceKey.IS_LAT_LNG_REQUIRED, d.isLatLongRequired());
                    SharedPreferenceWriter.getInstance(Home.this).writeBooleanValue(SPreferenceKey.IS_RUNNING_DETAILS_REQUIRED, d.isRunningDetailsRequired());
                    phone = d.getGuest_mobile().trim();
                    if (phone != null && !phone.equalsIgnoreCase("")) {
                        call_menu.findItem(R.id.call).setVisible(true);
                    }


                    call_menu.findItem(R.id.amenities).setVisible(false);
                    call_menu.findItem(R.id.photos).setVisible(false);
                    call_menu.findItem(R.id.extras).setVisible(false);
                    findViewById(R.id.call_fab_menu).setVisibility(d.isCallButton());
                    Toast.makeText(Home.this, response.body().getBody().getUpdateLocationOutStatusResponseData().getUpdateLocationOutStatusResultData().getMessage(), Toast.LENGTH_SHORT).show();
                    FirebaseAnalytics mFirebaseAnalytics = FirebaseAnalytics.getInstance(Home.this);
                    Bundle fBundle = new Bundle();
                    fBundle.putString(FirebaseAnalytics.Param.ITEM_ID, "locationOut");
                    fBundle.putString(FirebaseAnalytics.Param.ITEM_NAME, booking_id);
                    fBundle.putString(FirebaseAnalytics.Param.CONTENT_TYPE, "text");
                    mFirebaseAnalytics.logEvent(FirebaseAnalytics.Event.SELECT_CONTENT, fBundle);
                    try {
                        callGTrackService(booking_id);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                    new DatabaseHandler(Home.this).updateMeterReading(reading, booking_id);
                    getSupportFragmentManager().popBackStack(null, FragmentManager.POP_BACK_STACK_INCLUSIVE);
                    transactFragment(ClientLocation.newInstance(reading, booking_id));
                } else if (response != null && response.body() != null && response.isSuccessful() && response.body().getBody() != null && response.body().getBody().getUpdateLocationOutStatusResponseData() != null && response.body().getBody().getUpdateLocationOutStatusResponseData().getUpdateLocationOutStatusResultData() != null && response.body().getBody().getUpdateLocationOutStatusResponseData().getUpdateLocationOutStatusResultData().getMessage() != null) {
                    Toast.makeText(Home.this, response.body().getBody().getUpdateLocationOutStatusResponseData().getUpdateLocationOutStatusResultData().getMessage(), Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(Home.this, "Something went wrong, Please try again", Toast.LENGTH_SHORT).show();

                }

                ProgressHUD.cancelDialog();

            }

            @Override
            public void onFailure(Call<SoapResponseEnvelope> call, Throwable t) {
                ProgressHUD.cancelDialog();
            }
        });
    }

    @SuppressLint("MissingPermission")
    private void callCustomer(String phone) {
        Intent callIntent = new Intent(Intent.ACTION_CALL);
        callIntent.setData(Uri.parse("tel:" + phone));
        startActivity(callIntent);
    }

    @SuppressLint("NewApi")
    private boolean checkPermission() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED
                && ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED
                || ActivityCompat.checkSelfPermission(this, Manifest.permission.CALL_PHONE) != PackageManager.PERMISSION_GRANTED
                || ActivityCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED
                && ActivityCompat.checkSelfPermission(this, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
            // TODO: Consider calling
            //    ActivityCompat#requestPermissions
            // here to request the missing permissions, and then overriding
            //   public void onRequestPermissionsResult(int requestCode, String[] permissions,
            //                                          int[] grantResults)
            // to handle the case where the user grants the permission. See the documentation
            // for ActivityCompat#requestPermissions for more details.
            requestPermissions(new String[]{Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION, Manifest.permission.CALL_PHONE, Manifest.permission.CAMERA, Manifest.permission.WRITE_EXTERNAL_STORAGE}, PERMISSION_REQUEST_CODE);
            return false;
        } else {
            return true;
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (grantResults.length > 0) {
            if (grantResults[0] != PackageManager.PERMISSION_GRANTED) {
                checkPermission();
            }
        }
    }

    @Override
    protected void onResume() {
        locationUtils = new LocationUtils(this);

        LocalBroadcastManager.getInstance(this).registerReceiver(myReceiver, new IntentFilter(ACTION_BROADCAST));
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        if (db_handler == null) {
            db_handler = new DatabaseHandler(this);
        }
        if (writer != null && !writer.getString(SPreferenceKey.BOOKING_ID).equalsIgnoreCase("") && writer.getString(SPreferenceKey.BOOKING_ID) != null) {
            bookingId = writer.getString(SPreferenceKey.BOOKING_ID);
        }
        if (writer != null && writer.getBoolean(SPreferenceKey.LOCATION_OUT)) {
            setDrawerEnabled(false);
            findViewById(R.id.call_fab_menu).setVisibility(db_handler.getDuty(bookingId).isCallButton());

        }
        Log.e("rTime", System.currentTimeMillis() + "");
        super.onResume();
    }

    @Override
    protected void onPause() {
        getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        LocalBroadcastManager.getInstance(this).unregisterReceiver(myReceiver);
        locationUtils.disconnect();
        super.onPause();
    }

    public void dialogDutyAccept(final NotificationBean bean) {

        final Dialog dialog = new Dialog(this, R.style.MyDialogTheme);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.notification_dialog);
        assert dialog.getWindow() != null;
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.parseColor("#00000000")));
        dialog.setCancelable(false);
        final int i = SharedPreferenceWriter.getInstance(Home.this).getInt(SPreferenceKey.PUSH_ID);
        ((TextView) dialog.findViewById(R.id.txt_booking_id)).setText(bean.getBookingID());
        ((TextView) dialog.findViewById(R.id.txt_company_name)).setText(bean.getCorporateName());
        ((TextView) dialog.findViewById(R.id.txt_location)).setText(bean.getPickupLocation());
        ((TextView) dialog.findViewById(R.id.txt_time)).setText(bean.getTime());
        ((TextView) dialog.findViewById(R.id.txt_service)).setText(bean.getTypeofService());
        ((TextView) dialog.findViewById(R.id.txt_package)).setText("N/A");
        ((TextView) dialog.findViewById(R.id.title)).setText(bean.getMessage());
        ((SlideToActView) dialog.findViewById(R.id.notification_ok)).setOnSlideCompleteListener(new SlideToActView.OnSlideCompleteListener() {
            @Override
            public void onSlideComplete(@NonNull SlideToActView view) {
                if (bean.getItemId().equalsIgnoreCase("1")) {

                    if (i > 0) {
                        new DatabaseHandler(Home.this).deleteRecord(String.valueOf(i));
                    }
                    try {
                        tripStatus("Driver Accept Duty", bean, view, dialog);
                    } catch (Exception e) {
                        view.resetSlider();
                        e.printStackTrace();
                    }
                    clearNotification(bean.getPushId());
                }
            }
        });

        ((SlideToActView) dialog.findViewById(R.id.notification_cancel)).setOnSlideCompleteListener(new SlideToActView.OnSlideCompleteListener() {
            @Override
            public void onSlideComplete(@NonNull SlideToActView view) {
                if (i > 0) {
                    new DatabaseHandler(Home.this).deleteRecord(String.valueOf(i));
                }
                dialog.dismiss();
                clearNotification(bean.getPushId());
            }
        });

        try {
            dialog.show();
        } catch (WindowManager.BadTokenException e) {
            e.printStackTrace();
        }
    }

    private void tripStatus(final String status, NotificationBean bean, SlideToActView view, Dialog dialog) throws Exception {
        if (!ClientConnection.getInstance().isNetworkAvailable(Home.this)) {
            android.widget.Toast.makeText(Home.this, "Please check your internet connection", Toast.LENGTH_SHORT).show();
            return;
        }
        if (myLocation==null || myLocation.getLatitude()==0.0) {
            android.widget.Toast.makeText(Home.this, "Please check your location service", Toast.LENGTH_SHORT).show();
            return;
        }
        SharedPreferenceWriter writer = SharedPreferenceWriter.getInstance(Home.this);
        new TripStatus(this, writer.getString(SPreferenceKey.TOKEN), bean.getBookingID(), status, LocationUtils.getContext().getLocation(), new TripStatus.OnResponseListener() {
            @Override
            public void onError(Call<SoapResponseEnvelope> call, Throwable t) {
                Toast.makeText(Home.this, "Please check your GPS setting", Toast.LENGTH_SHORT).show();
                ProgressHUD.cancelDialog();
                view.resetSlider();
            }

            @Override
            public void onSuccess(SoapResponseResult result) {

                if (result.getStatus().equalsIgnoreCase("SUCCESS") && result.getRequestkey().equalsIgnoreCase("UpdateTripStatus")) {

                    if (result.getTripstatus().equalsIgnoreCase("Driver Accept Duty")) {
                        SharedPreferenceWriter.getInstance(Home.this).writeBooleanValue(SPreferenceKey.DUTYACCEPTED, true);
                    }

                } else {
                    Toast.makeText(Home.this, result.getMessage(), Toast.LENGTH_SHORT).show();
                }

                dialog.dismiss();
                ProgressHUD.cancelDialog();

            }

            @Override
            public void onFailure(SoapResponseResult result) {

                ProgressHUD.cancelDialog();
                view.resetSlider();
            }
        });

    }

    public void dialogDuty(final NotificationBean bean) {

        final Dialog dialog = new Dialog(this, R.style.MyDialogTheme);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.dialog_duty_allotted);
        assert dialog.getWindow() != null;
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.parseColor("#00000000")));
        dialog.setCancelable(false);
        final int i = SharedPreferenceWriter.getInstance(Home.this).getInt(SPreferenceKey.PUSH_ID);
        dialog.findViewById(R.id.ll_booking_id).setVisibility(bean.getItemId().equalsIgnoreCase("6") || bean.getItemId().equalsIgnoreCase("7") ? View.GONE : View.VISIBLE);
        dialog.findViewById(R.id.ll_company_name).setVisibility(bean.getItemId().equalsIgnoreCase("6") || bean.getItemId().equalsIgnoreCase("7") ? View.GONE : View.VISIBLE);
        dialog.findViewById(R.id.ll_location).setVisibility(bean.getItemId().equalsIgnoreCase("6") || bean.getItemId().equalsIgnoreCase("7") ? View.GONE : View.VISIBLE);
        dialog.findViewById(R.id.ll_time).setVisibility(bean.getItemId().equalsIgnoreCase("6") || bean.getItemId().equalsIgnoreCase("7") ? View.GONE : View.VISIBLE);
        dialog.findViewById(R.id.ll_service).setVisibility(bean.getItemId().equalsIgnoreCase("6") || bean.getItemId().equalsIgnoreCase("7") ? View.GONE : View.VISIBLE);
        dialog.findViewById(R.id.ll_driver).setVisibility(bean.getItemId().equalsIgnoreCase("6") || bean.getItemId().equalsIgnoreCase("7") ? View.VISIBLE : View.GONE);
        dialog.findViewById(R.id.ll_car_name).setVisibility(bean.getItemId().equalsIgnoreCase("6") || bean.getItemId().equalsIgnoreCase("7") ? View.VISIBLE : View.GONE);
        dialog.findViewById(R.id.ll_car_number).setVisibility(bean.getItemId().equalsIgnoreCase("6") || bean.getItemId().equalsIgnoreCase("7") ? View.VISIBLE : View.GONE);
        dialog.findViewById(R.id.ll_type).setVisibility(bean.getItemId().equalsIgnoreCase("6") || bean.getItemId().equalsIgnoreCase("7") ? View.VISIBLE : View.GONE);
        dialog.findViewById(R.id.ll_car_type).setVisibility(bean.getItemId().equalsIgnoreCase("6") || bean.getItemId().equalsIgnoreCase("7") ? View.VISIBLE : View.GONE);
        ((TextView) dialog.findViewById(R.id.txt_booking_id)).setText(bean.getBookingID());
        ((TextView) dialog.findViewById(R.id.txt_company_name)).setText(bean.getCorporateName());
        ((TextView) dialog.findViewById(R.id.txt_location)).setText(bean.getPickupLocation());
        ((TextView) dialog.findViewById(R.id.txt_time)).setText(bean.getTime());
        ((TextView) dialog.findViewById(R.id.txt_service)).setText(bean.getTypeofService());
        ((TextView) dialog.findViewById(R.id.txt_package)).setText("N/A");
        ((TextView) dialog.findViewById(R.id.title)).setText(bean.getMessage());
        ((TextView) dialog.findViewById(R.id.txt_driver_name)).setText(bean.getDriver_name());
        ((TextView) dialog.findViewById(R.id.txt_car_name)).setText(bean.getCar_name());
        ((TextView) dialog.findViewById(R.id.txt_car_number)).setText(bean.getCar_number());
        ((TextView) dialog.findViewById(R.id.txt_type)).setText(bean.getType());
        ((TextView) dialog.findViewById(R.id.txt_car_type)).setText(bean.getCar_type());
        dialog.findViewById(R.id.btn_confirm).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (bean.getItemId().equalsIgnoreCase("1")) {

                    if (i > 0) {
                        new DatabaseHandler(Home.this).deleteRecord(String.valueOf(i));
//                        SharedPreferenceWriter.getInstance(Home.this).writeIntValue(SPreferenceKey.PUSH_ID,0);
                    }
                    dialog.dismiss();
                } else if (bean.getItemId().equalsIgnoreCase("2")) {
                    if (i > 0) {
                        new DatabaseHandler(Home.this).deleteRecord(String.valueOf(i));
//                        SharedPreferenceWriter.getInstance(Home.this).writeIntValue(SPreferenceKey.PUSH_ID,0);
                    }

                    dialog.dismiss();
//                    getSupportFragmentManager().popBackStack(null, FragmentManager.POP_BACK_STACK_INCLUSIVE);
//                    new Handler().postDelayed(new Runnable() {
//                        @Override
//                        public void run() {
//                            transactFragment(Photo.newInstance(bean.getBookingID(), bean.getPickupLocation()));
//                        }
//                    }, 500);
                } else if (bean.getItemId().trim().equalsIgnoreCase("10") && bean.getBookingID().equalsIgnoreCase(bookingId)) {
                    dialog.dismiss();
                    ProgressHUD.showDialog(Home.this, getString(R.string.please_wait), true, true).show();
                    new Handler().postDelayed(new Runnable() {
                        @Override
                        public void run() {
                            onDutyStatusChange();
                        }
                    }, 1000);

                } else if (bean.getItemId().trim().equalsIgnoreCase("6")) {
                    try {
                        serviceRefreshLogin();
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                    dialog.dismiss();
                } else {
                    dialog.dismiss();
                }

                clearNotification(bean.getPushId());
            }
        });

        try {
            dialog.show();
        } catch (WindowManager.BadTokenException e) {
            e.printStackTrace();
        }
    }

    private void callServiceCameraProb(String status, final MenuItem item) throws Exception {
        if (!ClientConnection.getInstance().isNetworkAvailable(this)) {
            Toast.makeText(this, "Please check your internet connection", Toast.LENGTH_SHORT).show();
            return;
        }
        SoapEnvelop envelop = new SoapEnvelop();
        SoapBody body = new SoapBody();
        SoapRequestData data = new SoapRequestData();
        data.setToken(SharedPreferenceWriter.getInstance(this).getString(SPreferenceKey.TOKEN));
        data.setCamera_status(status);
        body.setRequestCameraProblem(data);
        envelop.setBody(body);
        ClientService service = ClientConnection.getInstance().createService(HttpLoggingInterceptor.Level.NONE);
        service.requestCameraProblem(envelop).enqueue(new Callback<SoapResponseEnvelope>() {
            @Override
            public void onResponse(Call<SoapResponseEnvelope> call, Response<SoapResponseEnvelope> response) {
                if (response.isSuccessful()
                        && Objects.requireNonNull(response.body()).getBody().getDriverCameraProb() != null
                        && response.body().getBody().getDriverCameraProb().getDriver_Camera_ProbResult() != null
                        && response.body().getBody().getDriverCameraProb().getDriver_Camera_ProbResult().getStatus().equalsIgnoreCase("SUCCESS")
                        && response.body().getBody().getDriverCameraProb().getDriver_Camera_ProbResult().getRequestkey().equalsIgnoreCase("Driver_Camera_Prob")) {
                    if (camera_problem.equalsIgnoreCase("Camera Not Working")) {
                        camera_problem = "Camera Working Now";
                        item.setIcon(R.drawable.enabled);
                        item.setTitle("Camera Working");
                    } else {
                        camera_problem = "Camera Not Working";
                        item.setIcon(R.drawable.disabled);
                        item.setTitle("Camera Problem");
                    }
                    Toast.makeText(Home.this, response.body().getBody().getDriverCameraProb().getDriver_Camera_ProbResult().getMessage(), Toast.LENGTH_SHORT).show();


                } else if (response.isSuccessful()
                        && response.body().getBody().getDriverCameraProb() != null
                        && response.body().getBody().getDriverCameraProb().getDriver_Camera_ProbResult() != null
                        && response.body().getBody().getDriverCameraProb().getDriver_Camera_ProbResult().getStatus().equalsIgnoreCase("FAILURE")
                        && response.body().getBody().getDriverCameraProb().getDriver_Camera_ProbResult().getRequestkey().equalsIgnoreCase("Driver_Camera_Prob")) {
                    Toast.makeText(Home.this, response.body().getBody().getDriverCameraProb().getDriver_Camera_ProbResult().getMessage(), Toast.LENGTH_SHORT).show();

                } else {
                    Toast.makeText(Home.this, "Something went wrong, Please try again", Toast.LENGTH_SHORT).show();

                }

            }

            @Override
            public void onFailure(Call<SoapResponseEnvelope> call, Throwable t) {

            }
        });


    }

    private void clearNotification(int id) {
        NotificationManager manager = (NotificationManager) getApplicationContext().getSystemService(Context.NOTIFICATION_SERVICE);
        if (manager != null)
            manager.cancel(id);
    }

    private void showNoInternetDialog() {

        if (mInternetDialog != null && mInternetDialog.isShowing()) {
            return;
        }
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Internet Disabled!");
        builder.setMessage("No active Internet connection found.");
        builder.setPositiveButton("Turn On", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                Intent gpsOptionsIntent = new Intent(Settings.ACTION_SETTINGS);
                startActivityForResult(gpsOptionsIntent, WIFI_ENABLE_REQUEST);
            }
        }).setNegativeButton("No, Just Exit", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                checkInternetConnection();
            }
        });
        mInternetDialog = builder.create();
        mInternetDialog.show();


    }

    private void serviceCallME() throws Exception {
        if (!ClientConnection.getInstance().isNetworkAvailable(this)) {
            Toast.makeText(this, "Please check your internet connection", Toast.LENGTH_SHORT).show();
            return;
        }
        SoapEnvelop envelop = new SoapEnvelop();
        SoapBody body = new SoapBody();
        SoapRequestData data = new SoapRequestData();
        data.setToken(SharedPreferenceWriter.getInstance(this).getString(SPreferenceKey.TOKEN));
        data.setCall_status("Call Me");
        body.setCallMe(data);
        envelop.setBody(body);
        ClientService service = ClientConnection.getInstance().createService(HttpLoggingInterceptor.Level.NONE);
        service.requestCallME(envelop).enqueue(new Callback<SoapResponseEnvelope>() {
            @Override
            public void onResponse(Call<SoapResponseEnvelope> call, Response<SoapResponseEnvelope> response) {
                if (Objects.requireNonNull(response.body()).getBody().getCallMe_StatusResponse() != null && response.body().getBody().getCallMe_StatusResponse().getCallMe_StatusResult() != null) {
                    SoapResponseResult result = response.body().getBody().getCallMe_StatusResponse().getCallMe_StatusResult();
                    if (result.getStatus() != null && result.getStatus().equalsIgnoreCase("SUCCESS")) {
                        Toast.makeText(Home.this, result.getMessage() != null ? result.getMessage() : "Something went wrong, Please try again", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(Home.this, result.getMessage() != null ? result.getMessage() : "Something went wrong, please try again", Toast.LENGTH_SHORT).show();
                    }

                }
            }

            @Override
            public void onFailure(Call<SoapResponseEnvelope> call, Throwable t) {

            }
        });
    }

    private void serviceRefreshLogin() throws Exception {
        if (!ClientConnection.getInstance().isNetworkAvailable(this)) {
            Toast.makeText(this, "Please check your internet connection", Toast.LENGTH_SHORT).show();
            return;
        }

        SoapEnvelop envelop = new SoapEnvelop();
        SoapBody body = new SoapBody();
        SoapRequestData data = new SoapRequestData();
        data.setUser_token(SharedPreferenceWriter.getInstance(this).getString(SPreferenceKey.TOKEN));
        data.setAppVersion(this.getPackageManager().getPackageInfo(getPackageName(), PackageManager.GET_SERVICES).versionName);
//        data.setCall_status("Call Me");
        body.setRefreshLogin(data);
        envelop.setBody(body);
        ClientService service = ClientConnection.getInstance().createService(HttpLoggingInterceptor.Level.NONE);
        service.refreshLogin(envelop).enqueue(new Callback<SoapResponseEnvelope>() {
            @Override
            public void onResponse(Call<SoapResponseEnvelope> call, Response<SoapResponseEnvelope> response) {
                if (response.isSuccessful() && response.body() != null && response.body().getBody() != null
                        && response.body().getBody().getRefreshLoginResponse() != null
                        && response.body().getBody().getRefreshLoginResponse().getDriverCarValidateResult() != null
                        && response.body().getBody().getRefreshLoginResponse().getDriverCarValidateResult().getStatus() != null
                        && response.body().getBody().getRefreshLoginResponse().getDriverCarValidateResult().getStatus().equalsIgnoreCase("SUCCESS")) {

                    SharedPreferenceWriter.getInstance(Home.this).writeStringValue(SPreferenceKey.TOKEN, response.body().getBody().getRefreshLoginResponse().getDriverCarValidateResult().getToken());
                    SharedPreferenceWriter.getInstance(Home.this).writeStringValue(SPreferenceKey.CABNUMBER, response.body().getBody().getRefreshLoginResponse().getDriverCarValidateResult().getCab_Number());
                    SharedPreferenceWriter.getInstance(Home.this).writeStringValue(SPreferenceKey.CABTYPE, response.body().getBody().getRefreshLoginResponse().getDriverCarValidateResult().getCab_Type());
                    SharedPreferenceWriter.getInstance(Home.this).writeStringValue(SPreferenceKey.DRIVERNAME, response.body().getBody().getRefreshLoginResponse().getDriverCarValidateResult().getDriver_Name());

                    Fragment currentFragment = getSupportFragmentManager().findFragmentByTag("Main");
                    FragmentTransaction fragmentTransaction = getSupportFragmentManager().beginTransaction();
                    if (currentFragment != null) {
                        fragmentTransaction.detach(currentFragment);
                        fragmentTransaction.attach(currentFragment);
                        fragmentTransaction.commitAllowingStateLoss();
                    }

                }
            }

            @Override
            public void onFailure(Call<SoapResponseEnvelope> call, Throwable t) {

            }
        });
    }

    @Override
    public void onSuccess(String booking) {

    }

    @Override
    public void onFailure() {

    }

    @Override
    public void setDrawerEnabled(boolean enabled) {
        if (drawer != null) {
            try {

                int lockMode = enabled ? DrawerLayout.LOCK_MODE_UNLOCKED :
                        DrawerLayout.LOCK_MODE_LOCKED_CLOSED;
                drawer.setDrawerLockMode(lockMode);
                toggle.setDrawerIndicatorEnabled(enabled);
            } catch (RuntimeException e) {
                e.printStackTrace();
            }
        }
    }

    public synchronized void onLocationUpdate(final Location location) {
        this.myLocation = location;
        if (SharedPreferenceWriter.getInstance(this).getBoolean(SPreferenceKey.PATH_RECORDING) && location.getAccuracy() < 30.0f) {


//            db_handler.tempRecordPath(SharedPreferenceWriter.getInstance(this).getString(SPreferenceKey.BOOKING_ID), location.getLatitude(), location.getLongitude(), "0");
            Log.e(TAG, "From Home :" + location.getAccuracy());


        }
        if (listener != null) {
            listener.onLocationUpdate(location);
        }
    }

    private void serviceSaveHomeLocation() throws Exception {


        if (!ClientConnection.getInstance().isNetworkAvailable(this)) {
            Toast.makeText(this, "Please check your internet connection", Toast.LENGTH_SHORT).show();
            return;
        }

        if (myLocation == null || myLocation.getLatitude() == 0.0 || myLocation.getLongitude() == 0.0) {
            Toast.makeText(Home.this, "Please check your GPS setting", Toast.LENGTH_SHORT).show();

            checkPermission();
            return;
        }
        String address = null;
        if (LocationUtils.getContext() != null) {
            address = LocationUtils.getContext().getCurrentAddress();
        }
        if (address == null || address.equalsIgnoreCase("0")) {
            Toast.makeText(home, "Address Not Found, Please try again", Toast.LENGTH_SHORT).show();
            return;
        }
        SoapEnvelop envelop = new SoapEnvelop();
        SoapBody body = new SoapBody();
        SoapRequestData data = new SoapRequestData();
        data.setToken(SharedPreferenceWriter.getInstance(this).getString(SPreferenceKey.TOKEN));
        data.setHomeLocation(address);
        body.setSaveHomeRequest(data);
        envelop.setBody(body);
        ClientService service = ClientConnection.getInstance().createService(HttpLoggingInterceptor.Level.NONE);
        service.requestHomeLocation(envelop).enqueue(new Callback<SoapResponseEnvelope>() {
            @Override
            public void onResponse(Call<SoapResponseEnvelope> call, Response<SoapResponseEnvelope> response) {
                if (response.isSuccessful() && response.body() != null && response.body().getBody() != null
                        && response.body().getBody().getSaveDriverHomeResponse() != null && response.body().getBody().getSaveDriverHomeResponse().getSaveDriverHomeResult() != null) {
                    if (response.body().getBody().getSaveDriverHomeResponse().getSaveDriverHomeResult().getStatus().equalsIgnoreCase("SUCCESS")) {
                        Toast.makeText(Home.this, "Home location saved successfully", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(Home.this, "Something went wrong, Please try again", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(Home.this, "Something went wrong, Please try again", Toast.LENGTH_SHORT).show();
                }
                ProgressHUD.cancelDialog();
            }

            @Override
            public void onFailure(Call<SoapResponseEnvelope> call, Throwable t) {
                Toast.makeText(Home.this, "Something went wrong, Please try again", Toast.LENGTH_SHORT).show();
                ProgressHUD.cancelDialog();
            }
        });

    }

    @Override
    public void onBecameForeground() {
        if (SharedPreferenceWriter.getInstance(this).getBoolean(SPreferenceKey.LOCATION_OUT)) {
            Log.e("ON_BECOME_FOREGROUND", "still foreground");
            statusThread.getStatus(bookingId);
        }
    }

    @Override
    public void onBecameBackground() {

    }

    @Override
    public void onDutyStatusChange() {
        Log.e("onDutyStatusChange", "status changed");

        new DatabaseHandler(this).updateMeterReading(reading, bookingId);
        SharedPreferenceWriter.getInstance(this).writeBooleanValue(SPreferenceKey.PATH_RECORDING, false);
        SharedPreferenceWriter.getInstance(this).writeBooleanValue(SPreferenceKey.TRACKING_STARTED, false);
        SharedPreferenceWriter.getInstance(this).writeBooleanValue(SPreferenceKey.LOCATION_OUT, false);
        SharedPreferenceWriter.getInstance(this).writeBooleanValue(SPreferenceKey.IS_TRIP_RUNNING, false);
        SharedPreferenceWriter.getInstance(this).writeStringValue(SPreferenceKey.TNC_BOOKING_NO, "");
        SharedPreferenceWriter.getInstance(this).writeStringValue(SPreferenceKey.BOOKING_STATUS, "");
        SharedPreferenceWriter.getInstance(this).writeStringValue(SPreferenceKey.BOOKING_ID, "");
        DatabaseHandler db = new DatabaseHandler(this);
        db.deleteRecordedPath(bookingId);
        db.deleteStops(bookingId);
        db.deleteDuty(bookingId);
        db.close();
        bookingId = null;
        if (ProgressHUD.isRunning()) {
            ProgressHUD.cancelDialog();
        }
        if (Foreground.get().isForeground()) {
            SharedPreferenceWriter.getInstance(this).writeBooleanValue(SPreferenceKey.VOID, false);
            getSupportFragmentManager().popBackStack(null, FragmentManager.POP_BACK_STACK_INCLUSIVE);
            Log.e("OnDutyVoid", "POP BACK STACK");
        } else {
            SharedPreferenceWriter.getInstance(this).writeBooleanValue(SPreferenceKey.VOID, true);
            Log.e("OnDutyVoid", "VOID");
        }

    }

    private void callGTrackService(String booking_no) throws Exception {
        SoapEnvelop envelope = new SoapEnvelop();
        SoapBody body = new SoapBody();
        SoapRequestData data = new SoapRequestData();
        data.setToken(SharedPreferenceWriter.getInstance(this).getString(SPreferenceKey.TOKEN));
        data.setBookingNo(booking_no);
        data.setTripstatus("LocationOut");
        body.setSendData(data);
        envelope.setBody(body);
        ClientService service = ClientConnection.getInstance().createService(HttpLoggingInterceptor.Level.NONE);


        service.gTrack(envelope).enqueue(new Callback<SoapResponseEnvelope>() {
            @Override
            public void onResponse(Call<SoapResponseEnvelope> call, Response<SoapResponseEnvelope> response) {


            }

            @Override
            public void onFailure(Call<SoapResponseEnvelope> call, Throwable t) {


            }
        });
    }

    public void serviceBooking() throws Exception {
        ProgressHUD.showDialog(Home.this, getString(R.string.please_wait), true, true).show();
        if (!ClientConnection.getInstance().isNetworkAvailable(this)) {
            Toast.makeText(this, "Please check your internet connection", Toast.LENGTH_SHORT).show();
            ProgressHUD.cancelDialog();
            return;
        }
        SoapEnvelop envelope = new SoapEnvelop();

        SoapBody body = new SoapBody();

        final SoapRequestData data = new SoapRequestData();

        data.setToken(SharedPreferenceWriter.getInstance(this).getString(SPreferenceKey.TOKEN));
        data.setStatus("Accepted");

        body.setBookingRequestData(data);

        envelope.setBody(body);
        ClientService service = ClientConnection.getInstance().createService(HttpLoggingInterceptor.Level.NONE);


        Call<SoapResponseEnvelope> call = service.requestBooking(envelope);

        call.enqueue(new retrofit2.Callback<SoapResponseEnvelope>() {
            @Override
            public void onResponse(Call<SoapResponseEnvelope> call, final Response<SoapResponseEnvelope> response) {
                if (response.isSuccessful() && response.body().getBody().getBookingResponse().getBookingResultData() != null
                        && response.body().getBody().getBookingResponse().getBookingResultData().getStatus() != null && response.body().getBody().getBookingResponse().getBookingResultData().getRequestkey() != null && response.body().getBody().getBookingResponse().getBookingResultData().getStatus().equalsIgnoreCase("SUCCESS") && response.body().getBody().getBookingResponse().getBookingResultData().getRequestkey().equalsIgnoreCase("Booking_info")) {
                    if (response.body().getBody().getBookingResponse().getBookingResultData().getCurrentDuties() != null) {
                        dialogAcceptedTrips(response.body().getBody().getBookingResponse().getBookingResultData().getCurrentDuties());
                    }

                }
                ProgressHUD.cancelDialog();
            }

            @Override
            public void onFailure(Call<SoapResponseEnvelope> call, Throwable t) {
                ProgressHUD.cancelDialog();
                try {
                    Toast.makeText(Home.this, "Something went wrong, Please try again", Toast.LENGTH_SHORT).show();
                } catch (NullPointerException e) {
                    e.printStackTrace();
                }
            }
        });


    }

    public void dialogAcceptedTrips(List<Duty> dutyList) {

        final Dialog dialog = new Dialog(this, R.style.MyDialogTheme);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.dialog_trips);
        assert dialog.getWindow() != null;
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.parseColor("#00000000")));
        dialog.setCancelable(false);
        RecyclerView duty_list_view = dialog.findViewById(R.id.dialog_duty_list);
        writer = SharedPreferenceWriter.getInstance(this);

        BookingDetailsAdapter mAdapter = new BookingDetailsAdapter(dutyList);
        RecyclerView.LayoutManager mLayoutManager = new LinearLayoutManager(this);
        duty_list_view.setLayoutManager(mLayoutManager);
        duty_list_view.setItemAnimator(new DefaultItemAnimator());
        duty_list_view.setAdapter(mAdapter);
        dialog.findViewById(R.id.dialog_btn_back).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
            }
        });
        dialog.show();
    }

    /**
     * Receiver for broadcasts sent by {@link LocationUpdatesService}.
     */
    private class MyReceiver extends BroadcastReceiver {
        @Override
        public void onReceive(Context context, Intent intent) {
            Location location = intent.getParcelableExtra(EXTRA_LOCATION);
            if (location != null) {
                onLocationUpdate(location);
            }
        }
    }

}
