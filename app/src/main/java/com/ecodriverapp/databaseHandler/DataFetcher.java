//package com.ecodriverapp.databaseHandler;
//
//import android.app.Activity;
//import android.os.AsyncTask;
//
//import java.util.ArrayList;
//import java.util.HashMap;
//import java.util.List;
//
//import beans.BeanCourse;
//import utils.ProgressHUD;
//
///**
// * Created by mobulous1 on 2/6/16.
// */
//public class DataFetcher extends AsyncTask<Void, Void, DataFetcher.Wrapper> {
//    public static boolean isLoader;
//    Activity activity;
//    String dynamic_id;
//    DataSyncListener listener;
//    ProgressHUD progressDialog;
//    ArrayList<BeanCourse> CourseHeader;
//
//
//    public DataFetcher(Activity activity, String dynamic_id, DataSyncListener listener, final ArrayList<BeanCourse> CourseHeader) {
//        this.listener = listener;
//        this.activity = activity;
//        this.dynamic_id = dynamic_id;
//        this.CourseHeader = CourseHeader;
//
//    }
//
//    @Override
//    protected Wrapper doInBackground(Void... params) {
//        isLoader = true;
//        showProgressDialog();
//        Wrapper w = new Wrapper();
//        DatabaseHandler DBhandler = new DatabaseHandler(activity);
//        int k = 0;
//        final ArrayList<BeanCourse> Courselink = DBhandler.getSubCourseLink(dynamic_id);
//        HashMap<String, List<String>> topics = new HashMap<>();
//        HashMap<String, List<String>> links = new HashMap<>();
//        ArrayList<String> topicHeader = new ArrayList<>();
//        if (Courselink.size() > 0) {
//
//            for (int j = 0; j < CourseHeader.size(); j++) {
//                ArrayList<String> subTitle = new ArrayList<String>();
//                ArrayList<String> link = new ArrayList<String>();
//                for (int i = k; i < Courselink.size(); i++) {
//                    if (Courselink.get(i).getCourse_category_id().equals(String.valueOf(j + 1))) {
//                        subTitle.add(Courselink.get(i).getCourse_sub_category_name());
//                        link.add(Courselink.get(i).getCourse_link());
//
//                        subTitle.size();
//                        k++;
//                    } else {
//                        break;
//                    }
//                }
//                topicHeader.add(CourseHeader.get(j).getCourse_category_name());
////                topics.put(DBhandler.getCourseHeader(dynamic_id).get(j).getCourse_category_name(), subTitle);
//                topics.put(topicHeader.get(j), subTitle);
////                links.put(DBhandler.getCourseHeader(dynamic_id).get(j).getCourse_category_name(), link);
//                links.put(topicHeader.get(j), link);
//            }
//            topics.size();
//            topicHeader.size();
//            links.size();
//            w.map = topics;
//            w.topicsHeader = topicHeader;
//            w.link = links;
//
//        }
//        return w;
//    }
//
//    @Override
//    protected void onPostExecute(Wrapper wrapper) {
//        listener.onDatasync(wrapper.map, wrapper.topicsHeader, wrapper.link);
//        hideProgressDialog();
//        isLoader = false;
//        super.onPostExecute(wrapper);
//    }
//
//    private void showProgressDialog()
//
//    {
//        try {
//            if (isLoader) {
//                progressDialog = ProgressHUD.show(activity, "Loading", true, true);
////
//            }
//            if (!progressDialog.isShowing())
//                progressDialog.show();
//        } catch (Exception illbegalargumentexception) {
//
//        }
//    }
//
//    private void hideProgressDialog() {
//        try {
//            if (progressDialog.isShowing())
//                progressDialog.dismiss();
//        } catch (Exception illbegalargumentexception) {
//
//        }
//    }
//
//    public interface DataSyncListener {
//        void onDatasync(HashMap<String, List<String>> stringListMap, ArrayList<String> listHeader, HashMap<String, List<String>> Links);
//    }
//
//    public class Wrapper {
//        public HashMap<String, List<String>> map;
//        public HashMap<String, List<String>> link;
//        public ArrayList<String> topicsHeader;
//    }
//}
