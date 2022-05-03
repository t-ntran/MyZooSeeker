package com.bennettzhang.zooseeker;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

/**
 * A simple {@link Fragment} subclass.
 * Use the {@link PlanFragment#newInstance} factory method to
 * create an instance of this fragment.
 */
public class PlanFragment extends Fragment {

    // TODO: Rename parameter arguments, choose names that match
    // the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";

    // TODO: Rename and change types of parameters
    private String mParam1;
    private String mParam2;
    private View view;
    private ZooDataAdapter adapter;
    private InstantAutoComplete searchBox;
    private ZooDataViewModel viewModel;
    private static ArrayList<ZooData.VertexInfo> exhibits;
    private RecyclerView recyclerView;

    public PlanFragment() {
        // Required empty public constructor
    }

    /**
     * Use this factory method to create a new instance of
     * this fragment using the provided parameters.
     *
     * @param param1 Parameter 1.
     * @param param2 Parameter 2.
     * @return A new instance of fragment Plan.
     */
    // TODO: Rename and change types and number of parameters
    public static PlanFragment newInstance(String param1, String param2) {
        PlanFragment fragment = new PlanFragment();
        Bundle args = new Bundle();
        args.putString(ARG_PARAM1, param1);
        args.putString(ARG_PARAM2, param2);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            mParam1 = getArguments().getString(ARG_PARAM1);
            mParam2 = getArguments().getString(ARG_PARAM2);
        }

        adapter = new ZooDataAdapter();
        adapter.setHasStableIds(true);

        viewModel = new ViewModelProvider(this).get(ZooDataViewModel.class);
    }

    private void setPlanData(List<ZooData.VertexInfo> vertexInfoList) {
        adapter.setZooData(vertexInfoList);
        exhibits = adapter.getExhibits();

        ArrayList <ZooData.VertexInfo> planList = new ArrayList<>();
        for (int i = 0; i < exhibits.size(); i++) {
            if(exhibits.get(i).planned == true) {
                planList.add(exhibits.get(i));
            }
        }
        adapter.setZooData(planList);
    }
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        view = inflater.inflate(R.layout.fragment_plan, container, false);
        viewModel.getZooData().observe(getViewLifecycleOwner(), this::setPlanData);

        recyclerView = view.findViewById(R.id.plan_items);
        recyclerView.setLayoutManager(new LinearLayoutManager(this.getContext()));
        recyclerView.setAdapter(adapter);
        return view;
    }
}