package com.bennettzhang.zooseeker;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

public class ZooDataAdapter extends RecyclerView.Adapter<ZooDataAdapter.ViewHolder> {
    private List<ZooData.VertexInfo> zooData = Collections.emptyList();
    private Consumer<ZooData.VertexInfo> onCheckBoxClicked;
    private BiConsumer<ZooData.VertexInfo, String> onTextEditedHandler;
    private Consumer<ZooData.VertexInfo> onDeletedBoxClicked;
    private ArrayList<ZooData.VertexInfo> exhibits;

    public void setZooData(List<ZooData.VertexInfo> newZooData) {
        this.zooData.clear();
        this.zooData = newZooData;
        this.exhibits = new ArrayList<>();

        for (int i = 0; i < this.zooData.size(); i++) {
            ZooData.VertexInfo vertexInfo = this.zooData.get(i);
            if (vertexInfo.kind.toString().equals("EXHIBIT"))
                this.exhibits.add(vertexInfo);
        }

        // I kept getting an annoying warning regarding this line,
        // so I commented it out, and this line
        // appears to be unimportant for now...
        //notifyDataSetChanged();
    }

    public void setOnCheckBoxClickedHandler(Consumer<ZooData.VertexInfo> onCheckBoxClicked) {
        this.onCheckBoxClicked = onCheckBoxClicked;
    }

    public void setOnTextEditedHandler(BiConsumer<ZooData.VertexInfo, String> onTextEdited) {
        this.onTextEditedHandler = onTextEdited;
    }

    public ArrayList<ZooData.VertexInfo> getExhibits() {
        return this.exhibits;
    }

    /*
    public void setOnDeletedBoxClicked(Consumer<TodoListItem> onDeletedBoxClicked) {
        this.onDeletedBoxClicked = onDeletedBoxClicked;
    }
    */

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater
                .from(parent.getContext())
                .inflate(R.layout.plan_view_item, parent, false);

        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.setZooData(zooData.get(position));
    }

    @Override
    public int getItemCount() {
        return zooData.size();
    }

    /*@Override
    public long getItemId(int position) {
        return zooData.get(position).lid;
    }*/

    public class ViewHolder extends RecyclerView.ViewHolder {
        private final TextView textView;
        private ZooData.VertexInfo zooData;
        private final TextView delete_btn;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            this.textView = itemView.findViewById(R.id.planned_exhibit);
            this.delete_btn = itemView.findViewById(R.id.deleteImageView);

            this.delete_btn.setOnClickListener(view -> {
                if (onDeletedBoxClicked == null) return;
                onDeletedBoxClicked.accept(zooData);
            });
        }

        public ZooData.VertexInfo getZooData() { return zooData; }
        public String getZooDataName() { return zooData.name; }
        public ZooData.VertexInfo.Kind getZooDataKind() { return zooData.kind; }

        public void setZooData(ZooData.VertexInfo zooData) {
            this.zooData = zooData;
            this.textView.setText(zooData.name);
            this.delete_btn.setClickable(true);

            //CheckBox checkBox = textView.findViewById(R.id.completed);
            //checkBox.setChecked(todoItem.completed);
        }
    }
}
