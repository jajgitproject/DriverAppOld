package com.ecodriverapp.callbacks;

/**
 * Created by android on 12/2/17.
 */

public interface HomeTitleChangeListener {

    void onFragmentLoad(String title, MyLocationListener listener);

    void onTripComplete();

    void onLocationOut(final String booking_id, final int id);
    void onSignatureUpload();
}
