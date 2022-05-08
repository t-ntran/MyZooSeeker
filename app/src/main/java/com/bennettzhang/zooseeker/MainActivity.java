package com.bennettzhang.zooseeker;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.fragment.app.FragmentManager;

import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.Map;

public class MainActivity extends AppCompatActivity {
    Toolbar toolbar;
    BottomNavigationView bottomNavigationView;
    FragmentManager fragmentManager;
    AddExhibitFragment addExhibitFragment;
    PlanFragment planFragment;
    DirectionsFragment directionsFragment;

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

        bottomNavigationView.setOnItemSelectedListener(item -> {
            int id = item.getItemId();

            if (id == R.id.add_exhibit) {
                fragmentManager.beginTransaction().replace(R.id.container, addExhibitFragment).commit();
                setTitle(R.string.add_exhibit_title);
                return true;
            } else if (id == R.id.plan) {
                fragmentManager.beginTransaction().replace(R.id.container, planFragment).commit();
                setTitle(R.string.plan_title);
                return true;
            } else if (id == R.id.directions) {
                fragmentManager.beginTransaction().replace(R.id.container, directionsFragment).commit();
                setTitle(R.string.directions_title);
                return true;
            }

            return false;
        });


        bottomNavigationView.setSelectedItemId(R.id.add_exhibit);
    }
}