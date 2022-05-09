package com.bennettzhang.zooseeker;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.SearchView;

import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import java.util.List;
import java.util.stream.Collectors;

public class AddExhibitFragment extends Fragment {
    private AutoCompleteAdapter autoCompleteAdapter;
    private View view;
    private InstantAutoComplete searchBox;
    private ZooDataViewModel viewModel;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        viewModel = new ViewModelProvider(this).get(ZooDataViewModel.class);
    }

    private void setZooData(List<ZooData.VertexInfo> exhibits) {
        searchBox = view.findViewById(R.id.search_box);

        exhibits = exhibits.stream()
                .filter(e -> e.kind.toString().equals("EXHIBIT"))
                .collect(Collectors.toList());

        //if (autoCompleteAdapter == null) {
            autoCompleteAdapter = new AutoCompleteAdapter(getContext(),
                    R.layout.layout_item_autocomplete, exhibits,
                    exhibits.stream().map(e -> e.name).collect(Collectors.toList()),
                    searchBox.getText().toString());
        //}

        searchBox.setAdapter(autoCompleteAdapter);

        searchBox.setOnFocusChangeListener((View view, boolean focused) -> {
            if (focused)
                searchBox.showDropDown();
        });
        searchBox.setOnClickListener((View view) -> searchBox.showDropDown());

        autoCompleteAdapter.setOnCheckBoxClicked(viewModel::togglePlanned);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        view = inflater.inflate(R.layout.fragment_add_exhibit, container, false);
        viewModel.getZooData().observe(getViewLifecycleOwner(), this::setZooData);
        return view;
    }
}