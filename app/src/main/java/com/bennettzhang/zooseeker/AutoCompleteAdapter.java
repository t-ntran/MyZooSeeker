package com.bennettzhang.zooseeker;

import android.content.Context;
import android.text.Spannable;
import android.text.SpannableString;
import android.text.Spanned;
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
import java.util.function.Consumer;

import static android.graphics.Typeface.BOLD;
import static android.graphics.Typeface.ITALIC;

import com.bennettzhang.zooseeker.ZooData.VertexInfo;

public class AutoCompleteAdapter extends ArrayAdapter<String> {
    private final ArrayList<VertexInfo> dataList;
    private ArrayList<String> namesList;
    private final int itemLayout;
    private final ListFilter listFilter = new ListFilter();
    private List<String> namesListAllItems;
    private final LayoutInflater inflater;
    private String searchLowerCase = "";
    private Consumer<VertexInfo> onCheckBoxClicked;
    private ArrayList<VertexInfo> vertexList;

    public AutoCompleteAdapter(Context context, int resource, ArrayList<VertexInfo> storeDataLst,
                               ArrayList<String> namesLst,
                               ArrayList<ZooData.VertexInfo> vertexLst ) {
        super(context, resource, namesLst);
        dataList = storeDataLst;
        namesList = namesLst;
        itemLayout = resource;
        inflater = LayoutInflater.from(context);
        vertexList = vertexLst;
    }

    @Override
    public int getCount() {
        return namesList.size();
    }

    @Override
    public String getItem(int position) {
        return namesList.get(position);
    }

    public ZooData.VertexInfo getVertex(String name) {
        for (int i = 0; i < vertexList.size(); i++) {
            if (vertexList.get(i).name.equals(name))
                return vertexList.get(i);
        }
        return null;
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
        String name = getItem(position);
        textView.setText(highlight(name));

        CheckBox checkBox = view.findViewById(R.id.autocomplete_checkbox);

        VertexInfo vertex = getVertex(name);
        if (vertex != null)
            checkBox.setChecked(vertex.planned);

        checkBox.setOnClickListener(v -> {
            if (onCheckBoxClicked == null) return;
            onCheckBoxClicked.accept(getVertex(name));
        });

        //view.setOnClickListener((View v) -> checkBox.toggle());

        return view;
    }

    public void setOnCheckBoxClickedHandler(Consumer<ZooData.VertexInfo> onCheckBoxClicked) {
        this.onCheckBoxClicked = onCheckBoxClicked;
    }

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

            start = normalizedText.indexOf("(");
            spanEnd = normalizedText.indexOf(")");

            if (start >= 0 && spanEnd >= 0) {
                spanStart = Math.min(start, originalText.length());
                spanEnd = Math.min(spanEnd, originalText.length());

                highlighted.setSpan(new StyleSpan(ITALIC),
                        spanStart, spanEnd, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            }

            return highlighted;
        }
    }

    public class ListFilter extends Filter {
        private final Object lock = new Object();

        @Override
        protected FilterResults performFiltering(CharSequence search) {
            System.out.println("FILTERING");

            FilterResults results = new FilterResults();
            if (namesListAllItems == null) {
                synchronized (lock) {
                    namesListAllItems = new ArrayList<>(namesList);
                }
            }
            if (search == null || search.length() == 0) {
                synchronized (lock) {
                    searchLowerCase = "";
                    results.values = namesListAllItems;
                    results.count = namesListAllItems.size();
                }
            } else {
                searchLowerCase = search.toString().toLowerCase(Locale.ENGLISH);
                ArrayList<String> matchValuesStart = new ArrayList<>();
                ArrayList<String> matchTagsStart = new ArrayList<>();
                ArrayList<String> matchValuesContain = new ArrayList<>();
                ArrayList<String> matchTagsContain = new ArrayList<>();

                for (int i = 0; i < namesListAllItems.size(); i++) {
                    String name = namesListAllItems.get(i);
                    List<String> tags = dataList.get(i).tags;

                    final String nameLowerCase = name.toLowerCase(Locale.ENGLISH);
                    if (nameLowerCase.startsWith(searchLowerCase))
                        matchValuesStart.add(name);
                    else if (nameLowerCase.contains(searchLowerCase))
                        matchValuesContain.add(name);
                    else {
                        String matchTagStart = "";
                        String matchTagContain = "";

                        for (String tag : tags) {
                            String tagLowerCase = tag.toLowerCase();
                            String tagProperCase = tag.substring(0, 1).toUpperCase() + tag.substring(1);

                            if (tagLowerCase.startsWith(searchLowerCase)) {
                                matchTagStart = name + ", (" + tagProperCase + ")";
                                break;
                            }
                            else if (tagLowerCase.contains(searchLowerCase) && matchTagContain.isEmpty())
                                matchTagContain = name + ", (" + tagProperCase + ")";
                        }

                        if (!matchTagStart.isEmpty())
                            matchTagsStart.add(matchTagStart);
                        else if (!matchTagContain.isEmpty())
                            matchTagsContain.add(matchTagContain);
                    }
                }

                //matchValuesStart.addAll(matchTagsStart);
                matchValuesStart.addAll(matchValuesContain);
                //matchValuesStart.addAll(matchTagsContain);
                results.values = matchValuesStart;
                results.count = matchValuesStart.size();
            }
            return results;
        }

        @SuppressWarnings("unchecked")
        @Override
        protected void publishResults(CharSequence constraint, FilterResults results) {
            if (results.values != null)
                namesList = (ArrayList<String>) results.values;
            else
                namesList = null;

            if (results.count > 0)
                notifyDataSetChanged();
            else
                notifyDataSetInvalidated();
        }
    }
}