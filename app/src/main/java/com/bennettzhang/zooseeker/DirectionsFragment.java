package com.bennettzhang.zooseeker;

import static androidx.constraintlayout.helper.widget.MotionEffect.TAG;

import android.annotation.SuppressLint;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Bundle;
import android.text.Spannable;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.method.ScrollingMovementMethod;
import android.text.style.RelativeSizeSpan;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.common.collect.ImmutableSet;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

public class DirectionsFragment extends Fragment {
    private View view;
    private ZooDataAdapter adapter;
    private ZooDataViewModel viewModel;
    private static ArrayList<Exhibit> exhibits;
    public static TextView directionTextView;
    private List<String> direction;
    private Button next;
    private Button back;
    private Button skip;
    private boolean popupDisplayed = false;
    private int index = 0;
    private String Entrance_Exit;
    private List<String> exhibitOrder = new ArrayList<>();
    private Direction dir = new Direction();
    public static String detailedDirection = "Your plan is currently empty.";
    public static String briefDirection = "Your plan is currently empty.";
    public static boolean brief;
    ArrayList<Exhibit> planList;
    ArrayList<Exhibit> planDetailList;
    public List<Coord> coordList;
    private boolean useLocationServices;
    public static final String EXTRA_USE_LOCATION_SERVICE = "use_location_updated";
    private String[] visitArr;

    private LocationModel model;


    public ArrayList<Exhibit> getPlanDetailList() {
        return planDetailList;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        useLocationServices = getActivity().getIntent().getBooleanExtra(EXTRA_USE_LOCATION_SERVICE, false);

        model = new LocationModel(getActivity().getApplication());

        // If GPS is enabled, then update the model from the Location service.
        if (useLocationServices) {
            LocationManager locationManager = (LocationManager) this.getActivity().getSystemService(Context.LOCATION_SERVICE);
            String provider = LocationManager.GPS_PROVIDER;
            model.addLocationProviderSource(locationManager, provider);
        }


        adapter = new ZooDataAdapter();
        adapter.setHasStableIds(true);
        viewModel = new ViewModelProvider(this).get(ZooDataViewModel.class);
    }

    private void setDirectionData(List<Exhibit> vertexInfoList) {
        adapter.setZooData(vertexInfoList);
        exhibits = adapter.getExhibits();

        planList = new ArrayList<>();
        List<String> idList = new ArrayList<>();
        Entrance_Exit = "";
        for (int i = 0; i < vertexInfoList.size(); i++) {
            if (vertexInfoList.get(i).kind.name().equals("GATE")) {
                Log.e("Entrance_Exit", Entrance_Exit);
                Entrance_Exit = vertexInfoList.get(i).id;
            }
            if (vertexInfoList.get(i).planned) {
                planList.add(vertexInfoList.get(i));
                idList.add(vertexInfoList.get(i).id);
            }
        }

        adapter.setZooData(planList);
        if (planList.size() != 0) {
            dir = new Direction();

            idList.add(Entrance_Exit);

            exhibitOrder = dir.getDirectionOrder(ImmutableSet.copyOf(idList), Entrance_Exit, Entrance_Exit);
            briefDirection = dir.getBriefDirection(exhibitOrder.get(index), exhibitOrder.get(index + 1));
            detailedDirection = dir.getDetailedDirection(exhibitOrder.get(index), exhibitOrder.get(index + 1));

            setDirections();
        }
        coordList = dir.getExhibitCoord();
        // Observe the model
        if (!coordList.isEmpty()) {
            model.getLastKnownCoords().observe(getViewLifecycleOwner(), (coord) -> {
                Log.i(TAG, String.format("Observing location model update to %s", coord));
                double minDistance = getDistance(coord, coordList.get(index));
                int minIndex = index;
                for (int i = index; i < coordList.size() - 1; i++) {
                    double distance = getDistance(coord, coordList.get(i));
                    if (distance < minDistance) {
                        Log.e("location", "Replan popup");
                        minIndex = i;
                        minDistance = distance;
                        showReplanPopup(minIndex);
                    }
                }
            });
        }
    }

    public void showReplanPopup(int newIndex) {
        if(!popupDisplayed) {
            popupDisplayed = true;
            new AlertDialog.Builder(getContext())
                    .setTitle("Off track. Replan?")
                    .setMessage("Replan to visit " + exhibitOrder.get(newIndex) + " next?")
                    .setPositiveButton("Confirm", new DialogInterface.OnClickListener() {
                        public void onClick(DialogInterface dialog, int which) {
                            // continue with delete
                            Log.e("confirm button","confirm button pressed");
                            exhibitOrder = dir.getReplan(index, exhibitOrder.get(newIndex), Entrance_Exit);
                            briefDirection = dir.getBriefDirection(exhibitOrder.get(index), exhibitOrder.get(index + 1));
                            detailedDirection = dir.getDetailedDirection(exhibitOrder.get(index), exhibitOrder.get(index + 1));

                            setDirections();
                            Log.e("confirm button end","reached the end of confirm button");
                        }
                    })
                    .setNegativeButton("Cancel", new DialogInterface.OnClickListener() {
                        public void onClick(DialogInterface dialog, int which) {
                            // do nothing
                        }
                    })
                    .setIcon(android.R.drawable.ic_dialog_alert)
                    .show();
        }
    }


    // IMPORTANT!!! CALL THIS HELPER FUNCTION INSTEAD OF setText DIRECTLY!!!
    public static void setDirections() {
        String directions = brief ? briefDirection : detailedDirection;

        directions = directions.replace("\n", "\n\0");
        Spannable spannable = new SpannableString(directions);

        for (int i = 0; i < directions.length() - 1; i++) {
            if (directions.charAt(i) == '\n') {
                spannable.setSpan(new RelativeSizeSpan(1.6f), i + 1, i + 2, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            }
        }

        directionTextView.setText(spannable, TextView.BufferType.SPANNABLE);

    }

    @SuppressLint("MissingPermission")
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        view = inflater.inflate(R.layout.fragment_directions, container, false);

        viewModel.getZooData().observe(getViewLifecycleOwner(), this::setDirectionData);




        List<Coord> route = Coords
                .interpolate(Coords.ENTRANCE_EXIT_GATE, Coords.KOI_FISH, 20)
                .collect(Collectors.toList());


        if (!useLocationServices) {
            model.mockRoute(route, 500, TimeUnit.MILLISECONDS);
            System.err.println("location services are off");
        }

        directionTextView = view.findViewById(R.id.plan_direction);
        directionTextView.setMovementMethod(new ScrollingMovementMethod());
        next = view.findViewById(R.id.next);
        back = view.findViewById(R.id.back);
        skip = view.findViewById(R.id.skip);

        next.setOnClickListener(this::onNextClicked);
        back.setOnClickListener(this::onBackClicked);
        skip.setOnClickListener(this::onSkipClicked);

        return view;
    }

    private void onNextClicked(View view) {
        if (index == exhibitOrder.size() - 1 || planList.isEmpty())
            return;
        briefDirection = dir.getBriefDirection(exhibitOrder.get(index), exhibitOrder.get(index + 1));
        detailedDirection = dir.getDetailedDirection(exhibitOrder.get(index), exhibitOrder.get(index + 1));
        popupDisplayed = false;
        setDirections();
        index++;
    }

    private void onBackClicked(View view) {
        if (index == 0)
            return;
        briefDirection = dir.getBriefDirection(exhibitOrder.get(index), exhibitOrder.get(index - 1));
        detailedDirection = dir.getDetailedDirection(exhibitOrder.get(index), exhibitOrder.get(index - 1));
        popupDisplayed = false;
        setDirections();
        index--;
    }

    //Must update Database (planned boolean)
    private void onSkipClicked(View view) {
        if (index == exhibitOrder.size() - 2 || planList.isEmpty() || index == exhibitOrder.size() - 1 || exhibitOrder.size() <= 3)
            return;

        /*
        String current = exhibitOrder.get(index);
        List<String> newExhibitOrder = new ArrayList<String>();
        newExhibitOrder.add(exhibitOrder.get(index));
        for (int i = index + 2; i < exhibitOrder.size(); i++) {
            newExhibitOrder.add(exhibitOrder.get(i));
        }

        String[] arr = newExhibitOrder.toArray(new String[0]);
        exhibitOrder = dir.getDirectionOrder(arr, current, Entrance_Exit);
        index = 0;

         */


        exhibitOrder = dir.getReplanSkip(index, exhibitOrder.get(index+2), Entrance_Exit);
        briefDirection = dir.getBriefDirection(exhibitOrder.get(index), exhibitOrder.get(index + 1));
        detailedDirection = dir.getDetailedDirection(exhibitOrder.get(index), exhibitOrder.get(index + 1));
        //index = index+1;
        dir.exhibitOrder = exhibitOrder;
//        dir.setExhibitOrder(exhibitOrder);

        setDirections();
    }

    private double getDistance(Coord c1, Coord c2) {
        double latitude = Math.pow((c1.lat - c2.lat), 2);
        double longitude = Math.pow((c1.lng - c2.lng), 2);
        return Math.sqrt(latitude + longitude);
    }
}