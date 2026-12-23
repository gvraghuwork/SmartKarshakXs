package com.smartkarshak.smartkarshakxs.smartkarshakxs;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.support.v7.app.AppCompatActivity;
import android.view.MenuItem;
import android.widget.CheckBox;


public class UserSettings extends AppCompatActivity {
    CheckBox chkBox_AutoEn;
    SharedPreferences sharedPref;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_settings);
        this.setTitle("User Settings");
        try {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
            getSupportActionBar().setLogo(R.mipmap.ic_launcher_foreground);
            getSupportActionBar().setDisplayUseLogoEnabled(true);
        }catch (Exception e)
        {

        }
        chkBox_AutoEn = (CheckBox)findViewById(R.id.chkBox_AutoEn);
        sharedPref = getSharedPreferences("UserConf", Context.MODE_PRIVATE);

    }
    public boolean onOptionsItemSelected(MenuItem item)
    {
        finish();
        return true;
    }

}
