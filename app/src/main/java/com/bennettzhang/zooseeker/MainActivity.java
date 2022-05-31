package com.bennettzhang.zooseeker;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.Context;
import android.content.pm.PackageManager;
import android.location.GnssAntennaInfo;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Switch;

import androidx.activity.result.ActivityResultLauncher;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SwitchCompat;
import androidx.appcompat.widget.Toolbar;
import androidx.core.app.ActivityCompat;
import androidx.fragment.app.FragmentManager;

import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class MainActivity extends AppCompatActivity {
    Toolbar toolbar;
    BottomNavigationView bottomNavigationView;
    FragmentManager fragmentManager;
    AddExhibitFragment addExhibitFragment;
    PlanFragment planFragment;
    DirectionsFragment directionsFragment;
    SwitchCompat directionToggle;
    LocationPermissionChecker locationPermissionChecker;

    final private int REQUEST_CODE_ASK_PERMISSIONS = 123;

    @SuppressLint("MissingPermission")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        bottomNavigationView = findViewById(R.id.bottom_navigation_view);
        fragmentManager = getSupportFragmentManager();
        addExhibitFragment = new AddExhibitFragment();
        planFragment = new PlanFragment();
        directionsFragment = new DirectionsFragment();
        directionToggle = findViewById(R.id.DirectionToggle);

        directionToggle.setOnClickListener((View view) -> {
            DirectionsFragment.brief = directionToggle.isChecked();
            DirectionsFragment.setDirections();
        });

        bottomNavigationView.setOnItemSelectedListener(item -> {
            int id = item.getItemId();

            if (id == R.id.add_exhibit) {
                fragmentManager.beginTransaction().replace(R.id.container, addExhibitFragment).commit();
                setTitle(R.string.add_exhibit_title);
                directionToggle.setVisibility(View.GONE);
                return true;
            } else if (id == R.id.plan) {
                fragmentManager.beginTransaction().replace(R.id.container, planFragment).commit();
                setTitle(R.string.plan_title);
                directionToggle.setVisibility(View.GONE);
                return true;
            } else if (id == R.id.directions) {
                fragmentManager.beginTransaction().replace(R.id.container, directionsFragment).commit();
                setTitle(R.string.directions_title);
                directionToggle.setVisibility(View.VISIBLE);
                return true;
            }

            return false;
        });


        bottomNavigationView.setSelectedItemId(R.id.add_exhibit);
        LocationPermissionChecker permissionChecker = new LocationPermissionChecker(this);
        permissionChecker.ensurePermissions();
    }
}