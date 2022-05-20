package com.bennettzhang.zooseeker;

import android.os.Bundle;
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
    private TextView textView;
    private List<String> direction;
    private Button next;
    private Button back;
    private int step = 0;
    ArrayList <ZooData.VertexInfo> planList;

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
        String Entrance_Exit = "";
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
            Direction dir = new Direction();
            String[] arr = idList.toArray(new String[0]);
            direction = dir.getDirection(arr, Entrance_Exit, Entrance_Exit);
            textView.setText(direction.get(step));
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        view = inflater.inflate(R.layout.fragment_directions, container, false);
        viewModel.getZooData().observe(getViewLifecycleOwner(), this::setDirectionData);

        step = 0;
        textView = view.findViewById(R.id.plan_direction);
        next = view.findViewById(R.id.next);
        back = view.findViewById(R.id.back);

        next.setOnClickListener(this::onNextClicked);
        back.setOnClickListener(this::onBackClicked);

        return view;
    }

    private void onNextClicked(View view) {
        if (step == direction.size() - 1 || planList.isEmpty())
            return;

        textView.setText(direction.get(++step));
    }

    private void onBackClicked(View view) {
        if (step == 0)
            return;

        textView.setText(direction.get(--step));
    }
}