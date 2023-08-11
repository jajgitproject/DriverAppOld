package com.ecodriverapp.activity;

import android.os.Bundle;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import android.view.MenuItem;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;

import com.ecodriverapp.R;
import com.ecodriverapp.network.ClientConnection;
import com.ecodriverapp.network.ClientService;
import com.ecodriverapp.request.SoapBody;
import com.ecodriverapp.request.SoapEnvelop;
import com.ecodriverapp.request.SoapRequestData;
import com.ecodriverapp.response.SoapResponseEnvelope;
import com.ecodriverapp.utils.ProgressHUD;

import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;


public class ForgotPassword extends AppCompatActivity {

    private EditText contact_no;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_forgot_password);

        setSupportActionBar((Toolbar) findViewById(R.id.forgot_toolbar));
        ActionBar actionBar = getSupportActionBar();
        actionBar.setDisplayShowTitleEnabled(false);
        actionBar.setDisplayHomeAsUpEnabled(true);
        actionBar.setDefaultDisplayHomeAsUpEnabled(true);
        contact_no = (EditText) findViewById(R.id.edt_contact_no);


        findViewById(R.id.btn_send).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (contact_no.getText().toString().trim().length() < 10) {
                    Toast.makeText(ForgotPassword.this, "Please enter your valid Mobile No.", Toast.LENGTH_SHORT).show();
                } else if (!contact_no.getText().toString().trim().isEmpty()) {
                    try {
                        ProgressHUD.showDialog(ForgotPassword.this, getString(R.string.please_wait), true, true).show();
                        serviceForgotPassword(contact_no.getText().toString().trim());
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                } else {
                    Toast.makeText(ForgotPassword.this, "Please enter your Registered Mobile No.", Toast.LENGTH_SHORT).show();
                }
            }

        });

    }

    private void serviceForgotPassword(String contact_no) throws Exception {
        if(!ClientConnection.getInstance().isNetworkAvailable(this)){
            Toast.makeText(this, "Please check your internet connection", Toast.LENGTH_SHORT).show();
            return;
        }
        SoapEnvelop envelop = new SoapEnvelop();
        SoapBody body = new SoapBody();
        SoapRequestData data = new SoapRequestData();
        data.setReg_Phone(contact_no);
        body.setForgotPasswordData(data);
        envelop.setBody(body);


        ClientService service = ClientConnection.getInstance().createService(HttpLoggingInterceptor.Level.NONE);
        service.requestForgetPassword(envelop).enqueue(new Callback<SoapResponseEnvelope>() {
            @Override
            public void onResponse(Call<SoapResponseEnvelope> call, Response<SoapResponseEnvelope> response) {
                if (response.isSuccessful() && response.body().getBody().
                        getForgotPasswordResponseData().getForgotPasswordResultData().
                        getRequestkey().equalsIgnoreCase("Forgot_Password") && response.body().getBody().
                        getForgotPasswordResponseData().getForgotPasswordResultData().getStatus().equalsIgnoreCase("SUCCESS")) {
                    Toast.makeText(ForgotPassword.this, response.body().getBody().
                            getForgotPasswordResponseData().getForgotPasswordResultData().getMessage(), Toast.LENGTH_SHORT).show();
                    onBackPressed();
                    overridePendingTransition(R.anim.pull_in_left, R.anim.push_out_right);
                    finish();
                } else {
                    Toast.makeText(ForgotPassword.this, response.body().getBody().
                            getForgotPasswordResponseData().getForgotPasswordResultData().getMessage(), Toast.LENGTH_SHORT).show();
                }
                ProgressHUD.cancelDialog();
            }

            @Override
            public void onFailure(Call<SoapResponseEnvelope> call, Throwable t) {
                ProgressHUD.cancelDialog();
            }
        });

    }

    @Override
    public boolean onOptionsItemSelected(MenuItem menuItem) {

        switch (menuItem.getItemId()) {
            case android.R.id.home:
                onBackPressed();
                overridePendingTransition(R.anim.pull_in_left, R.anim.push_out_right);
                break;
            default:
                break;
        }
        return super.onOptionsItemSelected(menuItem);
    }
}
