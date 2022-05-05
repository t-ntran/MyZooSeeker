package com.bennettzhang.zooseeker;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import java.util.ArrayList;
import java.util.List;

public class AddExhibitFragment extends Fragment {
    private AutoCompleteAdapter autoCompleteAdapter;
    private View view;
    private ZooDataAdapter adapter;
    private InstantAutoComplete searchBox;
    private ZooDataViewModel viewModel;
    private static ArrayList<ZooData.VertexInfo> exhibits;

    public AddExhibitFragment() {
        // Required empty public constructor
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        adapter = new ZooDataAdapter();
        adapter.setHasStableIds(true);

        viewModel = new ViewModelProvider(this).get(ZooDataViewModel.class);

    }

    private void setZooData(List<ZooData.VertexInfo> vertexInfoList) {
        adapter.setZooData(vertexInfoList);
        exhibits = adapter.getExhibits();

        ArrayList<String> namesList = new ArrayList<>();
        ArrayList<ZooData.VertexInfo> vertexList = new ArrayList<>();

        for (int i = 0; i < exhibits.size(); i++) {
            namesList.add(exhibits.get(i).name);
            vertexList.add(exhibits.get(i));
        }

        autoCompleteAdapter = new AutoCompleteAdapter(getContext(),
                R.layout.layout_item_autocomplete, exhibits, namesList, vertexList);
        searchBox = view.findViewById(R.id.search_box);
        searchBox.setAdapter(autoCompleteAdapter);

        searchBox.setOnFocusChangeListener((View view, boolean focused) -> {
            if (focused)
                searchBox.showDropDown();
        });
        searchBox.setOnClickListener((View view) -> searchBox.showDropDown());

        autoCompleteAdapter.setOnCheckBoxClickedHandler(viewModel::togglePlanned);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        view = inflater.inflate(R.layout.fragment_add_exhibit, container, false);
        viewModel.getZooData().observe(getViewLifecycleOwner(), this::setZooData);
        return view;
    }
}