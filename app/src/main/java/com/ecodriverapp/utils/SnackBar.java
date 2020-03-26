//package com.ecodriverapp.utils;
//
//import android.app.Application;
//import android.content.Context;
//import android.graphics.Color;
//import android.support.design.widget.Snackbar;
//import android.view.Gravity;
//import android.view.LayoutInflater;
//import android.view.View;
//import android.widget.TextView;
//import android.widget.Toast;
//
//import com.ecodriverapp.R;
//
///**
// * Created by mobulous1 on 30/8/16.
// */
//public class SnackBar {
//    public static SnackBar snackBar;
//    private static Snackbar snackbar;
//    private SnackBarClickListener listener;
//    private Toast toast;
//
//    public static SnackBar getSnackBar() {
//        if (snackBar == null) {
//            snackBar = new SnackBar();
//        }
//        return snackBar;
//    }
//
//    public void showSnackBar(View view, String message, int length) {
////        snackbar=Snackbar.make(view,message,length);
//        // Changing action button text color
////        changeTextColor();
//        showCustomAlert(view.getContext(), message, Toast.LENGTH_SHORT);
////        snackbar.show();
//    }
//
//    public void showBar(Context context, String message, int length) {
////        snackbar=Snackbar.make(view,message,length);
//        // Changing action button text color
////        changeTextColor();
//        showCustomAlert(context, message, Toast.LENGTH_SHORT);
////        snackbar.show();
//    }
//
//    public void actionSnackBar(View view, String message, int length, final SnackBarClickListener listener) {
//        this.listener = listener;
//        snackbar = snackbar.make(view, message, Snackbar.LENGTH_LONG).setAction("RETRY", new View.OnClickListener() {
//            @Override
//            public void onClick(View view) {
//                listener.onSnackBarClick();
//            }
//        });
//
//// Changing message text color
//        snackbar.setActionTextColor(Color.RED);
//
//// Changing action button text color
//        changeTextColor();
//        snackbar.show();
//    }
//
//    private void changeTextColor() {
//        View sbView = snackbar.getView();
//        TextView textView = (TextView) sbView.findViewById(android.support.design.R.id.snackbar_text);
//        textView.setTextColor(Color.GREEN);
//    }
//
//    public void showCustomAlert(Context context, String message, int length) {
//
//        Context appContext = Application.getAppContext();
//        // Create layout inflator object to inflate toast.xml file
////        LayoutInflater inflater = view.getContext().get.getLayoutInflater();
//        LayoutInflater inflater = LayoutInflater.from(context);
//
//        // Call toast.xml file for toast layout
//        View toastRoot = inflater.inflate(R.layout.toast_layout, null);
//
//        if (toast == null) {
//            toast = new Toast(appContext);
//        }
//
//        // Set layout to toast
//        toast.setView(toastRoot);
//        toast.setGravity(Gravity.CENTER_HORIZONTAL | Gravity.CENTER_VERTICAL, 0, 0);
//        toast.setDuration(Toast.LENGTH_SHORT);
//        TextView t = (TextView) toastRoot.findViewById(R.id.txt_toast);
//        t.setText(message);
//        toast.show();
//
//    }
//
//    public interface SnackBarClickListener {
//        void onSnackBarClick();
//    }
//
//}
