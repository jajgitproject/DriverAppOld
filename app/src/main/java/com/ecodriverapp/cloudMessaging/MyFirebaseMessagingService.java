package com.ecodriverapp.cloudMessaging;

import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import androidx.core.app.NotificationCompat;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import android.util.Log;

import com.ecodriverapp.R;
import com.ecodriverapp.activity.Home;
import com.ecodriverapp.activity.Login;
import com.ecodriverapp.databaseHandler.DatabaseHandler;
import com.ecodriverapp.models.NotificationBean;
import com.ecodriverapp.sharedprefrences.SPreferenceKey;
import com.ecodriverapp.sharedprefrences.SharedPreferenceWriter;
import com.google.firebase.messaging.FirebaseMessagingService;
import com.google.firebase.messaging.RemoteMessage;

import org.json.JSONException;
import org.json.JSONObject;

/**
 * Created by android on 25/3/17.
 */

public class MyFirebaseMessagingService extends FirebaseMessagingService {

    private static final String TAG = "MyFirebaseMsgService";
    static int i;


    @Override
    public void onNewToken(String token) {
        Log.d(TAG, "Refreshed token: " + token);

        // If you want to send messages to this application instance or
        // manage this apps subscriptions on the server side, send the
        // Instance ID token to your app server.
            // TODO: Implement this method to send token to your app server.
            SharedPreferenceWriter.getInstance(getApplicationContext()).writeStringValue(SPreferenceKey.DEVICETOKEN, token);
    }


    /**
     * Called when message is received.
     *
     * @param remoteMessage Object representing the message received from Firebase Cloud Messaging.
     */
    // [START receive_message]
    @Override
    public void onMessageReceived(RemoteMessage remoteMessage) {
        // [START_EXCLUDE]
        // There are two types of messages data messages and notification messages. Data messages are handled
        // here in onMessageReceived whether the app is in the foreground or background. Data messages are the type
        // traditionally used with GCM. Notification messages are only received here in onMessageReceived when the app
        // is in the foreground. When the app is in the background an automatically generated notification is displayed.
        // When the user taps on the notification they are returned to the app. Messages containing both notification
        // and data payloads are treated as notification messages. The Firebase console always sends notification
        // messages. For more see: https://firebase.google.com/docs/cloud-messaging/concept-options
        // [END_EXCLUDE]

        // TODO(developer): Handle FCM messages here.
        // Not getting messages here? See why this may be: https://goo.gl/39bRNJ
        Log.d(TAG, "From: " + remoteMessage.getFrom());

        // Check if message contains a data payload.
        if (remoteMessage.getData().size() > 0 && remoteMessage.getData().get("message") != null) {
            Log.d(TAG, "Message data payload: " + remoteMessage.getData());
            i++;
            String s = remoteMessage.getData().values().iterator().next();
            try {
                JSONObject object;
                object = new JSONObject(s);
                final NotificationBean bean = new NotificationBean();
                bean.setPushId(i);
                if (!object.isNull("corporateName")) {
                    bean.setCorporateName(object.getString("corporateName"));
                }
                if (!object.isNull("pickupTime")) {
                    bean.setPickupTime(object.getString("pickupTime"));
                }
                if (!object.isNull("Message")) {
                    bean.setMessage(object.getString("Message"));
                }
                if (!object.isNull("dispatchRemark")) {
                    bean.setDispatchRemark(object.getString("dispatchRemark"));
                }
                if (!object.isNull("typeofService")) {
                    bean.setTypeofService(object.getString("typeofService"));
                }
                if (!object.isNull("pickupLocation")) {
                    bean.setPickupLocation(object.getString("pickupLocation"));
                }
                if (!object.isNull("time")) {
                    bean.setTime(object.getString("time"));
                }
                if (!object.isNull("type")) {
                    bean.setType(object.getString("type"));
                }
                if (!object.isNull("ItemId")) {
                    bean.setItemId(object.getString("ItemId"));
                }
                if (!object.isNull("bookingID")) {
                    bean.setBookingID(object.getString("bookingID"));
                }
                if (!object.isNull("driver_name")) {
                    bean.setDriver_name(object.getString("driver_name"));
                }
                if (!object.isNull("car_name")) {
                    bean.setCar_name(object.getString("car_name"));
                }
                if (!object.isNull("car_number")) {
                    bean.setCar_number(object.getString("car_number"));
                }
                if (!object.isNull("car_type")) {
                    bean.setCar_type(object.getString("car_type"));
                }


                if (SharedPreferenceWriter.getInstance(this).getBoolean(SPreferenceKey.LOGGEDIN)) {
                    Intent intent = new Intent(this, Home.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                    startActivity(intent);
                    sendNotification(object.getString("Message"), bean);
                    new Handler(Looper.getMainLooper()).postDelayed(new Runnable() {
                        @Override
                        public void run() {
                            scheduleJob(bean);
                        }
                    }, 1500);
                } else {
                    if (!object.isNull("Message")) {
                        sendNotification(object.getString("Message"), bean);
                        new DatabaseHandler(this).assignDuty(bean);
                        SharedPreferenceWriter.getInstance(this).writeIntValue(SPreferenceKey.PUSH_ID, i);
                    }

                }

            } catch (JSONException e) {
                e.printStackTrace();
                handleNow();
            }

        } else {
            // Handle message within 10 seconds
            handleNow();
        }

        // Check if message contains a notification payload.
        if (remoteMessage.getNotification() != null) {
            Log.d(TAG, "Message Notification Body: " + remoteMessage.getNotification().getBody());
        }

        // Also if you intend on generating your own notifications as a result of a received FCM
        // message, here is where that should be initiated. See sendNotification method below.
    }
    // [END receive_message]

    /**
     * Schedule a job using FirebaseJobDispatcher.
     */
    private void scheduleJob(NotificationBean bean) {
        Log.d("sender", "Broadcasting message");
        Intent intent = new Intent("send");
        intent.putExtra("driver_data", bean);
        LocalBroadcastManager.getInstance(this).sendBroadcast(intent);
    }

    /**
     * Handle time allotted to BroadcastReceivers.
     */
    private void handleNow() {
        Log.d(TAG, "Short lived task is done.");
        sendNotification("Test", new NotificationBean());
    }

    /**
     * Create and show a simple notification containing the received FCM message.
     *
     * @param messageBody FCM message body received.
     */
    private void sendNotification(String messageBody, NotificationBean bean) {
        PendingIntent pendingIntent;
        if (SharedPreferenceWriter.getInstance(this).getBoolean(SPreferenceKey.LOGGEDIN)) {
            pendingIntent = PendingIntent.getActivity(this, i /* Request code */, new Intent(),
                    PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);

        } else {
            Intent intent = new Intent(this, Login.class);
            intent.putExtra("driver_data", bean);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            pendingIntent = PendingIntent.getActivity(this, i /* Request code */, intent,
                    PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_ONE_SHOT);
        }


        Uri defaultSoundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION);
        NotificationCompat.Builder notificationBuilder = new NotificationCompat.Builder(this)
                .setSmallIcon(R.drawable.push_car).setColor(Color.RED)
                .setContentTitle("Hello " + SharedPreferenceWriter.getInstance(this).getString(SPreferenceKey.DRIVERNAME))
                .setContentText(messageBody)
                .setAutoCancel(true)
                .setSound(defaultSoundUri)
                .setContentIntent(pendingIntent);

        NotificationManager notificationManager =
                (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);

        notificationManager.notify(i /* ID of notification */, notificationBuilder.build());
    }
}
