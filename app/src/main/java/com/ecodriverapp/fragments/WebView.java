//package com.ecodriverapp.fragments;
//
//import android.app.Activity;
//import android.app.ProgressDialog;
//import android.content.Context;
//import android.content.Intent;
//import android.content.SharedPreferences;
//import android.os.Bundle;
//import android.os.Handler;
//import android.preference.PreferenceManager;
//import android.support.v7.app.AppCompatActivity;
//import android.view.Gravity;
//import android.view.KeyEvent;
//import android.view.LayoutInflater;
//import android.view.View;
//import android.view.WindowManager;
//import android.webkit.WebResourceResponse;
//import android.widget.Toast;
//
//import com.google.android.gms.analytics.HitBuilders;
//import com.google.android.gms.analytics.Tracker;
//
//import org.xwalk.core.XWalkResourceClient;
//import org.xwalk.core.XWalkSettings;
//import org.xwalk.core.XWalkUIClient;
//import org.xwalk.core.XWalkView;
//
///**
// * Created by Tantransha-Android on 12/24/2016.
// */
//
//public class WebView extends AppCompatActivity {
//    XWalkView mXwalkView;
//    private Tracker mTracker;
//    ProgressDialog progressDialog;
//    private static int TIME_OUT = 60000;
//    String checkuser;
//    long endTime;
//    long startTime;
//    SharedPreferences preferences;
// //   SharedPreferences.Editor editor;
//    long totalTime;
//    Handler handler;
//    int minut;
//    int k;
//    SharedPreferences.Editor editor;
//    String randomStr;
//    String randomStrPaid;
//    class MyResourceClient extends XWalkResourceClient {
//        MyResourceClient(XWalkView view) {
//            super(view);
//        }
//
//        @Override
//        public WebResourceResponse shouldInterceptLoadRequest(XWalkView view, String url) {
//            // Handle it here.
//            return super.shouldInterceptLoadRequest(view, url);
//        }
//
//   /*     public void onReceivedLoadError(XWalkView view,
//                                        int errorCode,
//                                        String description,
//                                        String failingUrl){
//            Intent i13 = new Intent(getApplicationContext(),Purchase_FullVersion.class);
//            startActivity(i13);
//            Toast.makeText(getApplicationContext(), "Errrrrrrrr", Toast.LENGTH_SHORT).show();
//
//        }*/
//    }
//    class ResourceClient extends XWalkResourceClient {
//
//        public ResourceClient(XWalkView xwalkView) {
//            super(xwalkView);
//        }
//
//        public void onLoadStarted(XWalkView view, String url) {
//
//            super.onLoadStarted(view, url);
//
//        }
//        public void onLoadFinished(XWalkView view, String url) {
//
//            super.onLoadFinished(view, url);
//            progressDialog.dismiss();
//          //  Log.d(TAG, "Load Finished:" + url);
//        }
//        public void onReceivedLoadError(XWalkView view, int errorCode, String description,
//                                        String failingUrl) {
//         //   Log.d(TAG, "Load Failed:" + description);
//           // Toast.makeText(getApplicationContext(), "Please check the IP address and port number.Also, make sure that on your windows PC app is running and specified port is allowed in firewall settings.. ", Toast.LENGTH_SHORT).show();
//            Intent i13 = new Intent(getApplicationContext(),Error.class);
//            startActivity(i13);
//            super.onReceivedLoadError(view, errorCode, description, failingUrl);
//        }
//     /*   public XWalkWebResourceResponse shouldInterceptLoadRequest(
//                XWalkView view, XWalkWebResourceRequest request) {
//           // Log.d(TAG, "Intercept load request by XWalkWebResourceRequest");
//            return super.shouldInterceptLoadRequest(view, request);
//        }*/
//    }
//    class MyUIClient extends XWalkUIClient {
//        MyUIClient(XWalkView view) {
//            super(view);
//        }
//
//
//        void onFullscreenToggled(XWalkView view, String url) {
//
//        }
//    }
//    @Override
//    protected void onCreate(Bundle savedInstanceState) {
//        super.onCreate(savedInstanceState);
//        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,
//                WindowManager.LayoutParams.FLAG_FULLSCREEN);
//        showProgressDialogWithTitle();
//        mXwalkView = new XWalkView(this);
//        GoogleAnalytics_VRMYPC application = (GoogleAnalytics_VRMYPC) getApplication();
//        mTracker = application.getDefaultTracker();
//        Tracker t = ((GoogleAnalytics_VRMYPC) getApplication()).getDefaultTracker();
//        t.enableAdvertisingIdCollection(true);
//        setContentView(mXwalkView);
//       // setContentView(R.layout.webview);
//        Bundle extras = getIntent().getExtras();
//        String ip = extras.getString("IP");
//       // String port = extras.getString("Port");
//        checkuser = extras.getString("User");
//        minut = extras.getInt("Minute")*60*1000;
//
//
//        Toast.makeText(getApplicationContext(), "Milisecond"+minut, Toast.LENGTH_SHORT).show();
//     //   Toast.makeText(getApplicationContext(), "Please  "+checkuser, Toast.LENGTH_SHORT).show();
//    /*    if(checkuser != null && checkuser.equals("Paid123")) {
//            checkuser="free";
//         //   Toast.makeText(getApplicationContext(), "User Paid  ", Toast.LENGTH_SHORT).show();
//            String[] array = getResources().getStringArray(R.array.paiduser);
//            randomStr = array[new Random().nextInt(array.length)];
//        }
//        else{
//          //  Toast.makeText(getApplicationContext(), "User Free ", Toast.LENGTH_SHORT).show();
//            String[] array = getResources().getStringArray(R.array.secure);
//            randomStr = array[new Random().nextInt(array.length)];
//        }*/
//      //  xWalkWebView=(XWalkView)findViewById(R.id.xwalkview);
//     //  xWalkWebView.load("http://192.168.1.3:7777", null);
//      //xWalkWebView.load("http://"+ip+":"+port+"?key="+randomStr, null);
//        JavaScriptInterface jsInterface = new JavaScriptInterface(this);
//        mXwalkView.getSettings().setJavaScriptEnabled(true);
//        mXwalkView.addJavascriptInterface(jsInterface, "callFunction");
//        mXwalkView.getSettings().setUseWideViewPort(true);
//        mXwalkView.getSettings().setLoadWithOverviewMode(true);
//        mXwalkView.getSettings().setCacheMode(XWalkSettings.LOAD_CACHE_ELSE_NETWORK);
//        mXwalkView.setResourceClient(new ResourceClient(mXwalkView));
//        mXwalkView.load("https://tantravr.azurewebsites.net/vr-camera/client.html?roomid="+ip, null);
//
//
//    }
//    private void showProgressDialogWithTitle() {
//        progressDialog = new ProgressDialog(this);
//        progressDialog.setProgressStyle(ProgressDialog.STYLE_SPINNER);
//        progressDialog.setCancelable(false);
//        progressDialog.setTitle("Please Wait..");
//        progressDialog.setMessage("Connecting ...");
//        progressDialog.show();
//
//        // To Dismiss progress dialog
//        //progressDialog.dismiss();
//    }
//    public class JavaScriptInterface {
//        private Activity activity;
//        //   Log.i("myApp", "no network");
//        public JavaScriptInterface(Activity activity) {
//            this.activity = activity;
//        }
//        @org.xwalk.core.JavascriptInterface
//        public void connect() {
//         //   Toast.makeText(getApplicationContext(), "Javascript ", Toast.LENGTH_SHORT).show();
//            if (checkuser.equals("Unersubscribed") && minut==0) {
//                mTracker.send(new HitBuilders.EventBuilder()
//                        .setCategory("Session Time Out")
//                        .setAction("Session Time Out")
//                        .build());
//            //    Toast.makeText(getApplicationContext(), "Connected............. ", Toast.LENGTH_SHORT).show();
//               handler = new Handler();
//
//                handler.postDelayed(new Runnable() {
//                    public void run() {
//                        // TODO: Your application init goes here.
//
//                        Intent mInHome = new Intent(WebView.this, MainActivity.class);
//                        mInHome.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
//                        startActivity(mInHome);
//
//                    }
//                },60000);
//            }
//            else{
//                if(checkuser.equals("Sersubscribed")){
//                   // Toast.makeText(getApplicationContext(), "Welcome you are suscribed", Toast.LENGTH_SHORT).show();
//                }
//                else{
//                    k=11;
//                  startTime = System.currentTimeMillis();
//                    Toast.makeText(getApplicationContext(), "Left your minut"+minut, Toast.LENGTH_SHORT).show();
//                    final Handler handler1 = new Handler();
//
//                    handler1.postDelayed(new Runnable() {
//                        public void run() {
//                            // TODO: Your application init goes here.
//
//                            Context context=getApplicationContext();
//                            LayoutInflater inflater=getLayoutInflater();
//
//                            View customToastroot =inflater.inflate(R.layout.custom_toast, null);
//
//                            Toast customtoast=new Toast(context);
//
//                            customtoast.setView(customToastroot);
//                            customtoast.setGravity(Gravity.CENTER_HORIZONTAL | Gravity.CENTER_VERTICAL, 0, 0);
//                            customtoast.setDuration(Toast.LENGTH_LONG);
//                            customtoast.show();
//
//                            Toast.makeText(getApplicationContext(), "Your purchase minut is finish", Toast.LENGTH_SHORT).show();
//                            Intent mInHome = new Intent(WebView.this, MainActivity.class);
//                            startActivity(mInHome);
//                            finish();
//                        }
//                    }, minut);
//                }
//            }
//        }
//    }
//
//    @Override
//    public boolean onKeyDown(int keyCode, KeyEvent event)
//    {
//        if ((keyCode == KeyEvent.KEYCODE_BACK))
//        {
//            Thread.interrupted();
//           // finish();
//        //    System.exit(0);
//
//            Intent mInHome = new Intent(WebView.this, MainActivity.class);
//            mInHome.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
//            startActivity(mInHome);
//           /* Intent z = new Intent(getApplicationContext(), MainActivity.class);
//
//            startActivity(z);*/
//        }
//
//       // finish();
//       /* Intent z = new Intent(getApplicationContext(), MainActivity.class);
//
//        startActivity(z);*/
//        return super.onKeyDown(keyCode, event);
//    }
//    @Override
//    protected void onPause() {
//        super.onPause();
//
//        if (mXwalkView != null) {
//            mXwalkView.pauseTimers();
//            mXwalkView.onHide();
//        }
//
//    }
//
//    @Override
//    protected void onResume() {
//        mTracker.setScreenName("Other Activity");
//        mTracker.send(new HitBuilders.ScreenViewBuilder().build());
//        super.onResume();
//        if (mXwalkView != null) {
//            mXwalkView.resumeTimers();
//            mXwalkView.onShow();
//        }
//    }
//
//    @Override
//    protected void onDestroy() {
//        super.onDestroy();
//      //  Toast.makeText(getApplicationContext(), "Destroy.....", Toast.LENGTH_SHORT).show();
//       if(k==11) {
//            k=0;
//            endTime = System.currentTimeMillis();
//            totalTime = (endTime - startTime);
//           long LeftMinut=(totalTime-minut)/60000;
//           final SharedPreferences mSharedPreference= PreferenceManager.getDefaultSharedPreferences(getBaseContext());
//           int value=(mSharedPreference.getInt("Minute", (int) totalTime));
//           // editor.putInt("Minute", (int) LeftMinut);
//          // editor.apply();
//          // int name = preferences.getInt("Minute", 0);
//           Toast.makeText(getApplicationContext(), "Total Time "+totalTime, Toast.LENGTH_SHORT).show();
//            Toast.makeText(getApplicationContext(), "Left Time"+LeftMinut, Toast.LENGTH_SHORT).show();
//          // System.exit(0);
//        }
//
//        if (mXwalkView != null) {
//            mXwalkView.onDestroy();
//         //   System.exit(0);
//        }
//
//        handler.removeCallbacks(null);
//    }
//
////    @Override
////    protected void onStop() {
////        super.onStop();
////        handler.removeCallbacks(null);
////    }
//
//    @Override
//    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
//        if (mXwalkView != null) {
//            mXwalkView.onActivityResult(requestCode, resultCode, data);
//        }
//    }
//
//    @Override
//    protected void onNewIntent(Intent intent) {
//        if (mXwalkView != null) {
//            mXwalkView.onNewIntent(intent);
//        }
//    }
//
//    public  int calculateMilliseconds(int value){
//        int totalMilliseconds;
//        totalMilliseconds=value*6000;
//        return totalMilliseconds;
//    }
//    public  int calculateMinutes(int value){
//        int totalMinutes;
//        totalMinutes=value/6000;
//        return totalMinutes;
//    }
//
//}
