package com.smartkarshak.smartkarshakxs.smartkarshakxs;

import android.os.Bundle;
import android.support.v7.app.AppCompatActivity;
import android.widget.TextView;

public class About extends AppCompatActivity {
    TextView txtVver;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_about);
        txtVver = (TextView)findViewById(R.id.txtVver);
        try {
            getSupportActionBar().hide();
        }catch (Exception e)
        {

        }
        try{
            String versionName = getPackageManager().getPackageInfo(getPackageName(), 0).versionName;
            txtVver.setText("Ver : "+versionName);
        }catch (Exception e)
        {
            txtVver.setText("Unknown Version Number");
        }

    }
}
