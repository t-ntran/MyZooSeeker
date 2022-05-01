package com.example.zooseeker;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AutoCompleteTextView;

import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import java.util.ArrayList;
import java.util.List;

public class AddExhibitFragment extends Fragment {
    private AutoCompleteAdapter autoCompleteAdapter;
    private View view;
    private ZooDataAdapter adapter;
    private AutoCompleteTextView searchBox;
    private ZooDataViewModel viewModel;
    private static ArrayList<String> ANIMALS;

    public AddExhibitFragment() {
        // Required empty public constructor
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        adapter = new ZooDataAdapter();
        adapter.setHasStableIds(true);

        viewModel = new ViewModelProvider(this)
                .get(ZooDataViewModel.class);
    }

    private void setZooData(List<ZooData.VertexInfo> vertexInfoList) {
        adapter.setZooData(vertexInfoList);
        ANIMALS = adapter.getAnimals();
        autoCompleteAdapter = new AutoCompleteAdapter(getContext(), R.layout.layout_item_autocomplete, ANIMALS);
        searchBox = view.findViewById(R.id.search_box);
        searchBox.setAdapter(autoCompleteAdapter);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        view = inflater.inflate(R.layout.fragment_add_exhibit, container, false);
        viewModel.getZooData().observe(getViewLifecycleOwner(), this::setZooData);
        return view;
    }
}