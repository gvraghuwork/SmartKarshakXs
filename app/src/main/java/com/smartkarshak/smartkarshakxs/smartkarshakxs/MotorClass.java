package com.smartkarshak.smartkarshakxs.smartkarshakxs;

/**
 * Created by Raghavendra on 2/21/2018.
 */

import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.support.design.widget.NavigationView;
import android.support.v4.view.GravityCompat;
import android.support.v4.widget.DrawerLayout;
import android.support.v7.app.ActionBarDrawerToggle;
import android.support.v7.app.AppCompatActivity;
import android.support.v7.widget.Toolbar;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.ImageView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONObject;

import java.util.Locale;
import java.util.Timer;
import java.util.TimerTask;

public class MotorClass extends AppCompatActivity implements TaskDelegate {

    String statusReq;// = "{\"ReqType\" : \"Status\",\"StatPass\" : \"1234\" }";
    String MotorOn; // = "{\"ReqType\" : \"Control\",\"ConPass\" : \"12345\" , \"OnOff\":\"On\" }";
    String MotorOff;// = "{\"ReqType\" : \"Control\",\"ConPass\" : \"12345\", \"OnOff\":\"Off\" }";
    String MotUrl;//   = "srelectronicslab1.ddnsfree.com";
    Integer portnum;
    Integer ColorStart = 0x33b5e5;
    Integer ColorConnect = 0x99cc00;
    Integer ColorNoConnect = 0xcc0000;


    Button btnRefresh;
    ImageView imgview_A,imgview_B,imgview_C;
    Switch swMotor;
    TextView txtVStatus,txtVMotName;
    CheckBox chkBox_AutoEn;

    public ProgressDialog dialog = null;
    SharedPreferences sharedPrefSys,sharedPrefUser;
    TaskDelegate taskDelegate = this;
    Timer activityTimer = new Timer();

    TimerTask activityTimerTask;

    String M_SysConf,M_UserConf;
    String MotorNum;        //will get from calling activity
    /*
    public MotorClass(String MotorConf,String UserConf)
    {
        M_SysConf = MotorConf;
        M_UserConf = UserConf;
    } */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_motor);
        InitActivity();
   }

    private void InitActivity()
    {
        btnRefresh = (Button) findViewById(R.id.btnRefresh);
        imgview_A = (ImageView)findViewById(R.id.imgview_PhA) ;
        imgview_B = (ImageView)findViewById(R.id.imgview_PhB);
        imgview_C = (ImageView)findViewById(R.id.imgview_PhC);
        swMotor = (Switch)findViewById(R.id.swMotor);
        txtVMotName = (TextView)findViewById(R.id.txtVMotName);
        txtVStatus = (TextView)findViewById(R.id.txtVStatus);
        chkBox_AutoEn = (CheckBox)findViewById(R.id.chkBox_AutoEn);

        Intent thisactivity = getIntent();
        Bundle bundle = thisactivity.getExtras();
        M_SysConf = bundle.getString("M_SysConf");
        M_UserConf = bundle.getString("M_UserConf");

        Toolbar toolbar = (Toolbar) findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        final DrawerLayout drawer = (DrawerLayout) findViewById(R.id.drawer_layout);
        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this, drawer, toolbar, R.string.navigation_drawer_open, R.string.navigation_drawer_close);
        drawer.addDrawerListener(toggle);
        toggle.syncState();

        NavigationView navigationView = (NavigationView) findViewById(R.id.nav_view);

        //toolbar.setBackgroundColor();
        sharedPrefSys = getSharedPreferences(M_SysConf, Context.MODE_PRIVATE);
        sharedPrefUser = getSharedPreferences(M_UserConf,Context.MODE_PRIVATE);
        if((sharedPrefSys.getString("PrimDomain","").equals(""))||
                (sharedPrefSys.getString("SecDomain","").equals("")))
        {
            Toast.makeText(getApplicationContext(),"Please Configure the app...",Toast.LENGTH_LONG).show();
        }
        txtVMotName.setText(sharedPrefSys.getString("MotorName","Motot Name"));
        CreateDrawerMenu();
        navigationView.setNavigationItemSelectedListener(
                new NavigationView.OnNavigationItemSelectedListener() {
                    @Override
                    public boolean onNavigationItemSelected(MenuItem menuItem) {
                        // set item as selected to persist highlight
                        menuItem.setChecked(true);
                        // close drawer when item is tapped
                        drawer.closeDrawers();
                        if(menuItem.getItemId()==R.id.home)
                        {
                            Intent homeactivity = new Intent(MotorClass.this,MainActivity.class);
                            startActivity(homeactivity);
                            homeactivity.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                        }
                        else {
                            Intent MotorActivity = new Intent(MotorClass.this, MotorClass.class);
                            Bundle extras = new Bundle();
                            int itemnum = menuItem.getItemId() - R.id.motor0;
                            extras.putString("M_SysConf", String.format(Locale.US,"M%d_SysConf", itemnum));
                            extras.putString("M_UserConf", String.format(Locale.US,"M%d_UserConf", itemnum));
                            MotorActivity.putExtras(extras);
                            startActivity(MotorActivity);
                            MotorActivity.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                        }
                        //menuItem.getItemId();
                        return true;
                    }
                });

        //Set tool bar color based on the Motor Selected
        String s = String.format("%s_Color",M_SysConf);
        //first get identifier
        int colorString = this.getResources().getIdentifier(String.format("%s_Color",M_SysConf),"color",this.getPackageName());
        //get color value from identifier
        toolbar.setBackgroundColor(getResources().getColor(colorString));
    }
    private void CreateDrawerMenu()
    {
        int cnt,motorserial;
        NavigationView navigationView = (NavigationView) findViewById(R.id.nav_view);
        SharedPreferences sharedPrefSys;
        motorserial =1;
        for(cnt=0;cnt<10;cnt++) {
            Menu menu = navigationView.getMenu();
            MenuItem menuItem = menu.getItem(cnt+1);
            sharedPrefSys = getSharedPreferences(String.format(Locale.US,"M%d_SysConf",cnt), Context.MODE_PRIVATE);
            if (sharedPrefSys.getBoolean("MotorEn", false)) {
                menuItem.setVisible(true);
                menuItem.setTitle(sharedPrefSys.getString("MotorName", String.format(Locale.US,"Motor %d",cnt)));
                menuItem.setIcon(this.getResources().getIdentifier(String.format(Locale.US,"icon_%d",motorserial),"drawable",this.getPackageName()));
                motorserial++;
            } else {
                menuItem.setVisible(false);
            }
        }
    }

    @Override
    public void onBackPressed() {
        DrawerLayout drawer = (DrawerLayout) findViewById(R.id.drawer_layout);
        if (drawer.isDrawerOpen(GravityCompat.START)) {
            drawer.closeDrawer(GravityCompat.START);
        } else {
            super.onBackPressed();
        }
    }
    @Override
    protected void onResume()
    {
        super.onResume();
        //  activityTimer.schedule(activityTimerTask,1000,10000);
        sharedPrefSys = getSharedPreferences(M_SysConf, Context.MODE_PRIVATE);
        if((!sharedPrefSys.getString("PrimDomain","").equals(""))||(!sharedPrefSys.getString("SecDomain","").equals("")))
            appInit();
        else
            Toast.makeText(getApplicationContext(),"Please configure the system settings..",Toast.LENGTH_LONG).show();

    }

    @Override
    protected void onPause()
    {
        try {
            activityTimerTask.cancel();
            activityTimer.purge();
            activityTimer.cancel();
        }catch (Exception e)
        {

        }
        super.onPause();
    }

    @Override
    protected void onStop()
    {
        try {
            activityTimerTask.cancel();
            activityTimer.purge();
            activityTimer.cancel();
        }catch (Exception e)
        {

        }
        super.onStop();
    }

    @Override
    protected void onDestroy()
    {
        try {
            activityTimerTask.cancel();
            activityTimer.purge();
            activityTimer.cancel();
        }catch (Exception e)
        {

        }
        super.onDestroy();
    }

    public void btnRefresh(View view)
    {
        Client myClient = new Client(MotUrl,portnum,statusReq,this);
        myClient.execute();
        dialog.show();
    }

    public void swOnClick(View view)
    {
        if(swMotor.isChecked())
        {
            dialog.show();
            Client myClient = new Client(MotUrl,portnum,MotorOn,this);
            myClient.execute();
        }
        else if(!swMotor.isChecked())
        {
            dialog.show();
            Client myClient = new Client(MotUrl,portnum,MotorOff,this);
            myClient.execute();
        }
    }

    public void chkBox_AutoEn_OnClick(View v)
    {
        SharedPreferences.Editor UserSettingsEditor = sharedPrefUser.edit();
        if(chkBox_AutoEn.isChecked())
        {
            UserSettingsEditor.putBoolean("AutoEn",true);
            UserSettingsEditor.commit();
            Toast.makeText(getApplicationContext(),"Auto Start Enabled",Toast.LENGTH_LONG).show();
        }
        else
        {
            UserSettingsEditor.putBoolean("AutoEn",false);
            UserSettingsEditor.commit();
            Toast.makeText(getApplicationContext(),"Auto Start Disabled",Toast.LENGTH_LONG).show();
        }
    }

    private void appInit()
    {
        dialog = new ProgressDialog(this);
        dialog.setProgressStyle(ProgressDialog.STYLE_SPINNER);
        dialog.setMessage("Please Wait while connecting....");
        dialog.setIndeterminate(true);
        dialog.setCanceledOnTouchOutside(false);

        MotUrl = sharedPrefSys.getString("SecDomain","");
        MotUrl += ".";
        MotUrl += sharedPrefSys.getString("PrimDomain","");
        portnum = Integer.valueOf(sharedPrefSys.getString("TCPPortNum","8080"));
        try
        {
            JSONObject jsonrefresh = new JSONObject();
            jsonrefresh.put("ReqType","Status");
            jsonrefresh.put("StatPass",sharedPrefSys.getString("StatPass","1234"));
            statusReq = jsonrefresh.toString();
        }catch (Exception e)
        {

        }
        try
        {
            JSONObject jsonMotOn = new JSONObject();
            jsonMotOn.put("ReqType","Control");
            jsonMotOn.put("ConPass",sharedPrefSys.getString("ConPass","12345"));
            jsonMotOn.put("OnOff","On");
            MotorOn = jsonMotOn.toString();
        }catch (Exception e)
        {

        }
        try
        {
            JSONObject jsonMotOff = new JSONObject();
            jsonMotOff.put("ReqType","Control");
            jsonMotOff.put("ConPass",sharedPrefSys.getString("ConPass","12345"));
            jsonMotOff.put("OnOff","Off");
            MotorOff = jsonMotOff.toString();
        }
        catch (Exception e)
        {

        }
        try {
            activityTimer = new Timer();
            activityTimerTask = new TimerTask() {
                @Override
                public void run() {
                    Client myClient = new Client(MotUrl, portnum, statusReq, taskDelegate);
                    myClient.execute();
                }
            };
            activityTimer.scheduleAtFixedRate(activityTimerTask, 100, 10000);
        } catch (Exception e) {
            //   Toast.makeText(getApplicationContext(), e.toString(), Toast.LENGTH_LONG);
        }
 /*
        Intent SmartKarsh;
        SmartKarsh = new Intent(this,SmartKarshak.class);
        if(!isMyServiceRunning(SmartKarshak.class))
            startService(SmartKarsh);
            */
        txtVStatus.setBackgroundColor(Color.GRAY);
        //Set check Box Status read from previous settings.
        chkBox_AutoEn.setEnabled(false);
        if(sharedPrefUser.getBoolean("AutoEn",false)==true)
            chkBox_AutoEn.setChecked(true);
        else
            chkBox_AutoEn.setChecked(false);
        chkBox_AutoEn.setEnabled(true);

    }
    @Override
    public void OnStatusUpdate(String StatusString)
    {
        dialog.cancel();
        try {
            JSONObject SysStatus = new JSONObject(StatusString);
            if((SysStatus.get("ReqResp").equals("Status"))||(SysStatus.get("ReqResp").equals("Control")))
            {
                if(SysStatus.get("MotStatus").equals("On"))
                {
                    swMotor.setChecked(true);
                }
                else if(SysStatus.get("MotStatus").equals("Updating"))
                {
                    btnRefresh(null);
                }
                else {
                    swMotor.setChecked(false);
                }
                if(SysStatus.get("PhA").equals("On"))
                    imgview_A.setImageResource(R.drawable.ledon);
                else
                    imgview_A.setImageResource(R.drawable.ledoff);

                if(SysStatus.get("PhB").equals("On"))
                    imgview_B.setImageResource(R.drawable.ledon);
                else
                    imgview_B.setImageResource(R.drawable.ledoff);

                if(SysStatus.get("PhC").equals("On"))
                    imgview_C.setImageResource(R.drawable.ledon);
                else
                    imgview_C.setImageResource(R.drawable.ledoff);

                txtVStatus.setBackgroundColor(Color.GREEN);
                txtVStatus.setText("Network Connected..");
            }
        }
        catch (Exception e)
        {
            //       Toast.makeText(getApplicationContext(),"Failed to connect Motor...",Toast.LENGTH_SHORT).show();
            txtVStatus.setBackgroundColor(Color.RED);
            txtVStatus.setText("Network/Password Error...");
        }
    }
}

