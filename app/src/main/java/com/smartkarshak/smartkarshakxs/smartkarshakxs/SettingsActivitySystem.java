package com.smartkarshak.smartkarshakxs.smartkarshakxs;

import android.app.ProgressDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.support.v7.app.AppCompatActivity;
import android.view.MenuItem;
import android.view.View;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Toast;

import org.json.JSONObject;

import java.util.Locale;

public class SettingsActivitySystem extends AppCompatActivity {
    EditText etxtMotName,etxtStatPass,etxtConPass,etxtPrimDomain,etxtSecDomain;
    CheckBox chkbox_en;
    SharedPreferences sharedPref;
   // String UpdateUrl  = "192.168.1.1";
    String ddnsuser;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings_system);

        UpdateScreen();
        this.setTitle("System Settings");
        try {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
            getSupportActionBar().setLogo(R.mipmap.ic_launcher_foreground);
            getSupportActionBar().setDisplayUseLogoEnabled(true);
        }catch (Exception e)
            {

            }
        }

    public boolean onOptionsItemSelected(MenuItem item)
    {
        finish();
        return true;
    }
    public void btnSave_OnClick(View v)
    {
        int cnt;
        cnt = (v.getId() - R.id.M0_btnSave)/12; //To get which relative layout it is triggered

        sharedPref = getSharedPreferences(String.format(Locale.US,"M%d_SysConf",cnt),Context.MODE_PRIVATE);
        //get handles for all EditText Objects
        etxtMotName             = (EditText)findViewById(R.id.M0_etxtMotName+(cnt*12));
        etxtStatPass            = (EditText)findViewById(R.id.M0_etxtStatPass+(cnt*12));
        etxtConPass             = (EditText)findViewById(R.id.M0_etxtConPass+(cnt*12));
        etxtPrimDomain          = (EditText)findViewById(R.id.M0_etxtPrimDomain+(cnt*12));
        etxtSecDomain           = (EditText)findViewById(R.id.M0_etxtSecDomain+(cnt*12));
        chkbox_en               = (CheckBox)findViewById(R.id.M0_chkBoxEn+(cnt*12));

        SharedPreferences.Editor editor = sharedPref.edit();
        editor.putString("MotorName",etxtMotName.getText().toString());
        editor.putString("StatPass",etxtStatPass.getText().toString());
        editor.putString("ConPass",etxtConPass.getText().toString());
        editor.putString("SecDomain",etxtSecDomain.getText().toString());
        editor.putString("PrimDomain",etxtPrimDomain.getText().toString());
        editor.putBoolean("MotorEn",chkbox_en.isChecked());
        editor.commit();

        Toast.makeText(getApplicationContext(),"Settings successfully Saved",Toast.LENGTH_LONG).show();
    }

    private void UpdateScreen()
    {
        int cnt;

        for(cnt=0;cnt<10;cnt++)
        {
            sharedPref = getSharedPreferences(String.format(Locale.US,"M%d_SysConf",cnt),Context.MODE_PRIVATE);
                //for example for first Motor the xml file would be M1_SysConf
            etxtMotName             = (EditText)findViewById(R.id.M0_etxtMotName+(cnt*12));
            etxtStatPass            = (EditText)findViewById(R.id.M0_etxtStatPass+(cnt*12));
            etxtConPass             = (EditText)findViewById(R.id.M0_etxtConPass+(cnt*12));
            etxtPrimDomain          = (EditText)findViewById(R.id.M0_etxtPrimDomain+(cnt*12));
            etxtSecDomain           = (EditText)findViewById(R.id.M0_etxtSecDomain+(cnt*12));
            chkbox_en               = (CheckBox)findViewById(R.id.M0_chkBoxEn+(cnt*12));

            etxtMotName.setText(sharedPref.getString("MotorName",String.format(Locale.US,"Motor %d",cnt)));
            etxtConPass.setText(sharedPref.getString("ConPass","12345"));
            etxtStatPass.setText(sharedPref.getString("StatPass","1234"));
            etxtPrimDomain.setText(sharedPref.getString("PrimDomain","smartkarshak.com"));
            etxtSecDomain.setText(sharedPref.getString("SecDomain",""));
            chkbox_en.setChecked(sharedPref.getBoolean("MotorEn",false));
        }
   /*     //Read Saved values of the Objects
        etxtStatPass.setText(sharedPref.getString("StatPass","1234"));
        etxtConPass.setText(sharedPref.getString("ConPass","12345"));
        etxtPrimDomain.setText(sharedPref.getString("PrimDomain","smartkarshak.com"));
        etxtSecDomain.setText(sharedPref.getString("SecDomain",""));
        */
    }
}
