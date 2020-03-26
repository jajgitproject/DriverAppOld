package com.ecodriverapp.callbacks;

import com.ecodriverapp.utils.PhotoUploadThread;

/**
 * Created by mobulous1 on 23/5/17.
 */

public interface PhotosResponseListener {
    void onSuccess(PhotoUploadThread thread);

    void onFailure(PhotoUploadThread thread);
}
