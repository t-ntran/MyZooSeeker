package com.example.zooseeker;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;

import androidx.fragment.app.Fragment;

import java.util.ArrayList;
import java.util.Arrays;

public class AddExhibitFragment extends Fragment {
    ArrayAdapter<String> adapter;
    AutoCompleteTextView searchBox;


    private static final ArrayList<String> ANIMALS = new ArrayList<> (
        Arrays.asList("Baboon", "Badger", "Bat", "Bear", "Beetle", "Black bear", "Orangutan", "Polar bear")
    );

    public AddExhibitFragment() {
        // Required empty public constructor
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_add_exhibit, container, false);

        adapter = new ArrayAdapter<>(view.getContext(), R.layout.layout_item_autocomplete, R.id.autocomplete_text, ANIMALS);
        AutoCompleteAdapter adapter = new AutoCompleteAdapter(getContext(), R.layout.layout_item_autocomplete, ANIMALS);
        searchBox = view.findViewById(R.id.search_box);
        searchBox.setAdapter(adapter);

        return view;
    }
}