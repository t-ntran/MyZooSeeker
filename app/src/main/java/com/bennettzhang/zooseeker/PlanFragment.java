package com.bennettzhang.zooseeker;

import android.os.Bundle;
import android.os.TestLooperManager;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class PlanFragment extends Fragment {

    private View view;
    private ZooDataAdapter adapter;
    private InstantAutoComplete searchBox;
    private ZooDataViewModel viewModel;
    private static ArrayList<ZooData.VertexInfo> exhibits;
    private RecyclerView recyclerView;
    private TextView textView;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        adapter = new ZooDataAdapter();
        adapter.setHasStableIds(true);
        viewModel = new ViewModelProvider(this).get(ZooDataViewModel.class);
        adapter.setOnDeletedBoxClicked(viewModel::deletePlanned);
    }

    private void setPlanData(List<ZooData.VertexInfo> vertexInfoList) {
        adapter.setZooData(vertexInfoList);
        exhibits = adapter.getExhibits();

        ArrayList <ZooData.VertexInfo> planList = new ArrayList<>();
        for (int i = 0; i < vertexInfoList.size(); i++) {
            //exhibits.get(i).planned = true;
            Log.e("Planned" , vertexInfoList.get(i).planned + "");
            if (vertexInfoList.get(i).planned) {
                planList.add(vertexInfoList.get(i));
            }
        }
        textView.setText("Number of Exhibits Planned: " +planList.size()+"");
        adapter.setZooData(planList);
    }
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        view = inflater.inflate(R.layout.fragment_plan, container, false);
        viewModel.getZooData().observe(getViewLifecycleOwner(), this::setPlanData);


        textView = view.findViewById(R.id.plan_counter);
//        textView.setText(exhibits.size());

        recyclerView = view.findViewById(R.id.plan_items);
        recyclerView.setLayoutManager(new LinearLayoutManager(this.getContext()));
        recyclerView.setAdapter(adapter);
        return view;
    }
}