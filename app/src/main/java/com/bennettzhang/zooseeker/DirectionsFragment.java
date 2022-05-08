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
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;


public class DirectionsFragment extends Fragment {

    private View view;
    private ZooDataAdapter adapter;
    private InstantAutoComplete searchBox;
    private ZooDataViewModel viewModel;
    private static ArrayList<ZooData.VertexInfo> exhibits;
    private RecyclerView recyclerView;
    private TextView textView;
    private List<String> direction;
    private Button next;
    private Button back;
    private int step = 0;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        adapter = new ZooDataAdapter();
        adapter.setHasStableIds(true);
        viewModel = new ViewModelProvider(this).get(ZooDataViewModel.class);
//        adapter.setOnDeletedBoxClicked(viewModel::deletePlanned);
    }

    private void setDirectionData(List<ZooData.VertexInfo> vertexInfoList) {
        adapter.setZooData(vertexInfoList);
        exhibits = adapter.getExhibits();

        ArrayList <ZooData.VertexInfo> planList = new ArrayList<>();
        List<String> idList = new ArrayList<>();
        for (int i = 0; i < vertexInfoList.size(); i++) {
            //exhibits.get(i).planned = true;
            Log.e("Planned" , vertexInfoList.get(i).planned + "");
            if (vertexInfoList.get(i).planned) {
                planList.add(vertexInfoList.get(i));
                idList.add(vertexInfoList.get(i).id);
            }
        }

        adapter.setZooData(planList);
        System.out.println(planList);

        Direction dir = new Direction();
        String[] arr = idList.toArray(new String[0]);
        direction = dir.getDirection(arr, "entrance_exit_gate", "entrance_exit_gate");
        textView.setText(direction.get(step));
        System.out.println(direction);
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

        next.setOnClickListener(this::onNextClicker);
        back.setOnClickListener(this::onBackClicker);

;
//        recyclerView = view.findViewById(R.id.plan_items);
//        recyclerView.setLayoutManager(new LinearLayoutManager(this.getContext()));
//        recyclerView.setAdapter(adapter);
        return view;
    }

    void onNextClicker(View view) {
        ++step;
        if (direction.size() <= step) {
            --step;
        } else {

            textView.setText(direction.get(step));
        }

    }

    void onBackClicker(View view) {
        --step;
        if (step < 0) {
            ++step;
        } else {

            textView.setText(direction.get(step));
        }
    }
}