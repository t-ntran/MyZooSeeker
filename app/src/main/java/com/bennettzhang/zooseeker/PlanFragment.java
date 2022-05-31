package com.bennettzhang.zooseeker;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.fragment.app.Fragment;

public class PlanFragment extends Fragment {
    private View view;
    private TextView summaryTextView;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        view = inflater.inflate(R.layout.fragment_plan, container, false);
        summaryTextView = view.findViewById(R.id.summary_text_view);

        Direction direction = new Direction();
        summaryTextView.setText(direction.getSummary());

        return view;
    }
}
