package com.bennettzhang.zooseeker;

import android.os.Bundle;
import android.text.method.ScrollingMovementMethod;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import java.util.ArrayList;
import java.util.List;

public class DirectionsFragment extends Fragment {
    private View view;
    private ZooDataAdapter adapter;
    private ZooDataViewModel viewModel;
    private static ArrayList<ZooData.VertexInfo> exhibits;
    public static TextView directionTextView;
    private List<String> direction;
    private Button next;
    private Button back;
    private Button skip;
    private int index = 0;
    private String Entrance_Exit;
    private List<String> exhibitOrder;
    private Direction dir;
    public static String detailedDirection;
    public static String briefDirection;
    public static boolean brief;
    ArrayList <ZooData.VertexInfo> planList;
    ArrayList <ZooData.VertexInfo> planDetailList;



    public ArrayList<ZooData.VertexInfo> getPlanDetailList() {
        return planDetailList;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        adapter = new ZooDataAdapter();
        adapter.setHasStableIds(true);
        viewModel = new ViewModelProvider(this).get(ZooDataViewModel.class);
    }

    private void setDirectionData(List<ZooData.VertexInfo> vertexInfoList) {
        adapter.setZooData(vertexInfoList);
        exhibits = adapter.getExhibits();

        planList = new ArrayList<>();
        List<String> idList = new ArrayList<>();
        Entrance_Exit = "";
        for (int i = 0; i < vertexInfoList.size(); i++) {
            if(vertexInfoList.get(i).kind.name().equals("GATE")){
                Log.e("Entrance_Exit", Entrance_Exit);
                Entrance_Exit = vertexInfoList.get(i).id;
            }
            if (vertexInfoList.get(i).planned) {
                planList.add(vertexInfoList.get(i));
                idList.add(vertexInfoList.get(i).id);
            }
        }

        adapter.setZooData(planList);
        if(planList.size() != 0) {
            dir = new Direction();
            String[] arr = idList.toArray(new String[0]);
            exhibitOrder = dir.getDirectionOrder(arr, Entrance_Exit, Entrance_Exit);
            briefDirection = dir.getBriefDirection(exhibitOrder.get(index), exhibitOrder.get(index+1));
            detailedDirection = dir.getDetailedDirection(exhibitOrder.get(index), exhibitOrder.get(index+1));
            index++;
            if (brief == true) {
                directionTextView.setText(briefDirection);
            }
            else {
                directionTextView.setText(detailedDirection);
            }
        }

    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        view = inflater.inflate(R.layout.fragment_directions, container, false);
        viewModel.getZooData().observe(getViewLifecycleOwner(), this::setDirectionData);

        index = 0;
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
        briefDirection = dir.getBriefDirection(exhibitOrder.get(index), exhibitOrder.get(index+1));
        detailedDirection = dir.getDetailedDirection(exhibitOrder.get(index), exhibitOrder.get(index+1));
        if (brief == true) {
            directionTextView.setText(briefDirection);
        }
        else {
            directionTextView.setText(detailedDirection);
        }
        index++;
    }

    private void onBackClicked(View view) {
        if (index == 0)
            return;
        briefDirection = dir.getBriefDirection(exhibitOrder.get(index), exhibitOrder.get(index-1));
        detailedDirection = dir.getDetailedDirection(exhibitOrder.get(index), exhibitOrder.get(index-1));
        if (brief == true) {
            directionTextView.setText(briefDirection);
        }
        else {
            directionTextView.setText(detailedDirection);
        }
        index--;
    }

    //Must update Database (planned boolean)
    private void onSkipClicked(View view) {
        if (index == exhibitOrder.size() - 1 || planList.isEmpty())
            return;
        String current = exhibitOrder.get(index);
        List<String> newExhibitOrder = new ArrayList<String>();
        newExhibitOrder.add(exhibitOrder.get(index));
        for (int i = index + 2; i < exhibitOrder.size(); i++ ){
            newExhibitOrder.add(exhibitOrder.get(i));
        }

        String[] arr = newExhibitOrder.toArray(new String[0]);
        exhibitOrder = dir.getDirectionOrder(arr, current, Entrance_Exit);
        index = 0;

        exhibitOrder = dir.getDirectionOrder(arr, Entrance_Exit, Entrance_Exit);
        briefDirection = dir.getBriefDirection(exhibitOrder.get(index), exhibitOrder.get(index+1));
        detailedDirection = dir.getDetailedDirection(exhibitOrder.get(index), exhibitOrder.get(index+1));
        index++;
        if (brief == true) {
            directionTextView.setText(briefDirection);
        }
        else {
            directionTextView.setText(detailedDirection);
        }
    }
}