package com.ecodriverapp.utils;

import android.content.Context;
import android.os.Build;
import android.os.Handler;

import com.ecodriverapp.callbacks.PhotosResponseListener;

import java.io.File;

/**
 * Created by android on 25/2/17.
 */
public class UploadImage implements PhotosResponseListener {
    private static UploadImage ourInstance = new UploadImage();
    private String image_type;
    private int image_id;
    private File image;
    private Handler responseHandler;
    private PhotoUploadThread uploadThread;
    private String file_path;
    private String amount;

    private UploadImage() {


    }

    public static UploadImage getInstance() {
        return ourInstance;
    }

    public String getFile_path() {
        return file_path;
    }

    public void setFile_path(String file_path) {
        this.file_path = file_path;
    }

    public String getAmount() {
        return amount;
    }

    public void setAmount(String amount) {
        this.amount = amount;
    }

    public String getImage_type() {
        return image_type;
    }

    public void setImage_type(String image_type) {
        this.image_type = image_type;
    }

    public int getImage_id() {
        return image_id;
    }

    public void setImage_id(int image_id) {
        this.image_id = image_id;
    }

    public File getImage() {
        return image;
    }

    public void setImage(File image) {
        this.image = image;
    }

    public void uploadPhotos(String booking_number, Context context) {
        if (booking_number == null) {
            return;
        }
        if (responseHandler == null) {
            responseHandler = new Handler();
        }
        if (uploadThread == null) {
            uploadThread = new PhotoUploadThread(responseHandler, this, context);
            uploadThread.start();
            uploadThread.getLooper();
        }
        if (!uploadThread.isAlive()) {
            uploadThread.uploadPhotos(booking_number);
        }


    }

    @Override
    public void onSuccess(PhotoUploadThread thread) {
        if(responseHandler!=null){
            responseHandler.removeCallbacks(null);
            responseHandler=null;
        }
        if(uploadThread!=null) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR2) {
                uploadThread.quitSafely();
            } else {
                uploadThread.quit();
            }
            uploadThread=null;
        }
    }

    public void removeCallbacks() {
        if(responseHandler!=null){
            responseHandler.removeCallbacks(null);
        }
        if(uploadThread!=null) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR2) {
                uploadThread.quitSafely();
            } else {
                uploadThread.quit();
            }
        }
    }

    @Override
    public void onFailure(PhotoUploadThread thread) {
        if(responseHandler!=null){
            responseHandler.removeCallbacks(null);
        }
        if(uploadThread!=null) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR2) {
                uploadThread.quitSafely();
            } else {
                uploadThread.quit();
            }
        }
    }

}
