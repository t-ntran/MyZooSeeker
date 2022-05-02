package com.example.zooseeker;

import android.content.Context;
import android.text.Spannable;
import android.text.SpannableString;
import android.text.style.ForegroundColorSpan;
import android.text.style.StyleSpan;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.CheckBox;
import android.widget.Filter;
import android.widget.TextView;

import androidx.core.content.ContextCompat;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import static android.graphics.Typeface.BOLD;

public class AutoCompleteAdapter extends ArrayAdapter<String> {
    private ArrayList<String> dataList;
    private final int itemLayout;
    private final ListFilter listFilter = new ListFilter();
    private List<String> dataListAllItems;
    private final LayoutInflater inflater;
    private String searchLowerCase = "";

    public AutoCompleteAdapter(Context context, int resource, ArrayList<String> storeDataLst) {
        super(context, resource, storeDataLst);
        dataList = storeDataLst;
        itemLayout = resource;
        inflater = LayoutInflater.from(context);
    }

    @Override
    public int getCount() {
        return dataList.size();
    }

    @Override
    public String getItem(int position) {
        return dataList.get(position);
    }

    @Override
    public Filter getFilter() {
        return listFilter;
    }

    @Override
    public View getView(int position, View view, ViewGroup parent) {
        if (view == null)
            view = inflater.inflate(itemLayout, parent, false);

        TextView textView = view.findViewById(R.id.autocomplete_text);
        textView.setText(highlight(getItem(position)));

        CheckBox checkBox = view.findViewById(R.id.autocomplete_checkbox);

        view.setOnClickListener((View v) -> checkBox.toggle());

        return view;
    }

    /*private void onClickListener(View view) {
        checkBox.setChecked(true);
    }*/

    public CharSequence highlight(String originalText) {
        // Ignore case and accents
        String normalizedText = Normalizer
                .normalize(originalText, Normalizer.Form.NFD)
                .replaceAll("\\p{InCombiningDiacriticalMarks}+", "")
                .toLowerCase(Locale.ENGLISH);

        int start = normalizedText.indexOf(searchLowerCase);

        if (start < 0)
            return originalText;
        else {
            // Highlight each appearance in the original text
            Spannable highlighted = new SpannableString(originalText);

            int spanStart = Math.min(start, originalText.length());
            int spanEnd = Math.min(start + searchLowerCase.length(), originalText.length());

            highlighted.setSpan(new StyleSpan(BOLD),
                    spanStart, spanEnd, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);

            highlighted.setSpan(new ForegroundColorSpan(ContextCompat.getColor(getContext(), R.color.dark_sky)),
                    spanStart, spanEnd, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);

            return highlighted;
        }
    }

    public class ListFilter extends Filter {
        private final Object lock = new Object();

        @Override
        protected FilterResults performFiltering(CharSequence search) {
            FilterResults results = new FilterResults();
            if (dataListAllItems == null) {
                synchronized (lock) {
                    dataListAllItems = new ArrayList<>(dataList);
                }
            }
            if (search == null || search.length() == 0) {
                synchronized (lock) {
                    searchLowerCase = "";
                    results.values = dataListAllItems;
                    results.count = dataListAllItems.size();
                }
            } else {
                searchLowerCase = search.toString().toLowerCase(Locale.ENGLISH);
                ArrayList<String> matchValuesStart = new ArrayList<>();
                ArrayList<String> matchValuesContain = new ArrayList<>();

                for (String dataItem : dataListAllItems) {
                    final String dataLowerCase = dataItem.toLowerCase(Locale.ENGLISH);
                    if (dataLowerCase.startsWith(searchLowerCase))
                        matchValuesStart.add(dataItem);
                    else if (dataLowerCase.contains(searchLowerCase))
                        matchValuesContain.add(dataItem);
                }

                matchValuesStart.addAll(matchValuesContain);
                results.values = matchValuesStart;
                results.count = matchValuesStart.size();
            }
            return results;
        }

        @SuppressWarnings("unchecked")
        @Override
        protected void publishResults(CharSequence constraint, FilterResults results) {
            if (results.values != null)
                dataList = (ArrayList<String>) results.values;
            else
                dataList = null;

            if (results.count > 0)
                notifyDataSetChanged();
            else
                notifyDataSetInvalidated();
        }
    }
}