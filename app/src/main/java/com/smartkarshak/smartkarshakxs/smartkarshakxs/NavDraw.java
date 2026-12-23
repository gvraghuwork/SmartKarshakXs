package com.smartkarshak.smartkarshakxs.smartkarshakxs;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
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

import java.util.Locale;

/**
 * Created by Raghavendra on 2/21/2018.
 */

public class NavDraw extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        Toolbar toolbar = (Toolbar) findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        final DrawerLayout drawer = (DrawerLayout) findViewById(R.id.drawer_layout);
        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this, drawer, toolbar, R.string.navigation_drawer_open, R.string.navigation_drawer_close);
        drawer.addDrawerListener(toggle);
        toggle.syncState();

     //   getSupportActionBar().setDisplayShowHomeEnabled(true);
    //    getSupportActionBar().setLogo(R.mipmap.ic_launcher_foreground);
    //    getSupportActionBar().setDisplayUseLogoEnabled(true);
        NavigationView navigationView = (NavigationView) findViewById(R.id.nav_view);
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
                         Intent homeactivity = new Intent(NavDraw.this,MainActivity.class);
                         startActivity(homeactivity);
                         homeactivity.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                        }
                        else {
                            Intent MotorActivity = new Intent(NavDraw.this, MotorClass.class);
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
        CreateDrawerMenu();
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
    public void onResume()
    {
        super.onResume();
        CreateDrawerMenu();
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
    public boolean onCreateOptionsMenu(Menu menu) {
        // Inflate the menu; this adds items to the action bar if it is present.
        getMenuInflater().inflate(R.menu.menu, menu);
        return true;
    }
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        switch(item.getItemId()) {
            case R.id.sysSettings:
                Intent settingsIntent = new Intent(this,SettingsActivitySystem.class);
                startActivity(settingsIntent);
                settingsIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                break;
            case R.id.usrSettings:
                Intent usersettingsIntent = new Intent(this,UserSettings.class);
                startActivity(usersettingsIntent);
                usersettingsIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                break;
            case R.id.about:
                Intent aboutIntent = new Intent(this,About.class);
                startActivity(aboutIntent);
                aboutIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                break;
        }
        return super.onOptionsItemSelected(item);
    }

    public void onNavOptionSelected()
    {
        Intent MotorActivity = new Intent(this,MotorClass.class);
        startActivity(MotorActivity);
    }
}
