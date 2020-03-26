package com.ecodriverapp.callbacks;

/**
 * Created by mobulous1 on 26/6/17.
 */

public interface UploadResponseListener {

    void onSuccess(String booking);
    void onFailure();
}
