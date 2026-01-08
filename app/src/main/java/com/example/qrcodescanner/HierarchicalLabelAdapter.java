package com.example.qrcodescanner;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.TextView;
import com.example.qrcodescanner.model.Label;
import java.util.ArrayList;
import java.util.List;

public class HierarchicalLabelAdapter extends BaseAdapter {
    private Context context;
    private List<LabelItem> labelItems;
    private HierarchicalLabelListener listener;

    public interface HierarchicalLabelListener {
        void onDeleteLabel(Label label);
        void onAddSublabel(Label parentLabel);
    }

    public static class LabelItem {
        public Label label;
        public int level; // 0 for root, 1 for first level sublabel, 2 for second level, etc.
        public String fullPath; // Full hierarchy path like "Kitchen → Fruit → Apple"

        public LabelItem(Label label, int level, String fullPath) {
            this.label = label;
            this.level = level;
            this.fullPath = fullPath;
        }
    }

    public HierarchicalLabelAdapter(Context context, List<LabelItem> labelItems, HierarchicalLabelListener listener) {
        this.context = context;
        this.labelItems = labelItems;
        this.listener = listener;
    }

    @Override
    public int getCount() {
        return labelItems.size();
    }

    @Override
    public Object getItem(int position) {
        return labelItems.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ViewHolder holder;

        if (convertView == null) {
            convertView = LayoutInflater.from(context).inflate(R.layout.hierarchical_label_item, parent, false);
            holder = new ViewHolder();
            holder.labelNameTextView = convertView.findViewById(R.id.label_name_textview);
            holder.deleteButton = convertView.findViewById(R.id.delete_label_button);
            holder.addSublabelButton = convertView.findViewById(R.id.add_sublabel_button);
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        LabelItem item = labelItems.get(position);
        Label label = item.label;

        // Add indentation based on level
        StringBuilder displayText = new StringBuilder();
        for (int i = 0; i < item.level; i++) {
            displayText.append("    ");
        }
        if (item.level > 0) {
            displayText.append("→ ");
        }
        displayText.append(label.label);
        holder.labelNameTextView.setText(displayText.toString());

        // Show "Add Sublabel" button for all labels
        holder.addSublabelButton.setVisibility(View.VISIBLE);
        holder.addSublabelButton.setOnClickListener(v -> {
            if (listener != null) {
                listener.onAddSublabel(label);
            }
        });

        holder.deleteButton.setOnClickListener(v -> {
            if (listener != null) {
                listener.onDeleteLabel(label);
            }
        });

        return convertView;
    }

    public void updateLabels(List<LabelItem> newLabelItems) {
        this.labelItems = newLabelItems;
        notifyDataSetChanged();
    }

    static class ViewHolder {
        TextView labelNameTextView;
        Button deleteButton;
        Button addSublabelButton;
    }
}
