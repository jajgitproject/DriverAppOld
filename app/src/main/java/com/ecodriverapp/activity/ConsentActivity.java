package com.ecodriverapp.activity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.ecodriverapp.R;

import org.w3c.dom.Text;

public class ConsentActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_consent);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        inti();
    }

    void inti(){
        TextView consent = findViewById(R.id.txt_consent);
        consent.setText(R.string.consent);

        TextView title = findViewById(R.id.consent_title);
        title.setText(R.string.disclosure);


        Button accept= findViewById(R.id.btn_consent_accept);
        accept.setOnClickListener(view -> {
            startActivity(new Intent(ConsentActivity.this, Login.class).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK));
            overridePendingTransition(R.anim.pull_in_left, R.anim.push_out_right);
        });
    }
}