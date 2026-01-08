package com.example.qrcodescanner;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.TextView;
import androidx.room.Room;
import com.example.qrcodescanner.model.AppDatabase;
import com.example.qrcodescanner.model.Label;
import com.example.qrcodescanner.model.ScannedCodeWithLabels;
import java.util.ArrayList;
import java.util.List;

public class GroupedInventoryAdapter extends BaseAdapter {
    private Context context;
    private List<InventoryItem> items;
    private GroupedInventoryListener listener;
    private int selectedPosition = -1;
    private AppDatabase db;

    public interface GroupedInventoryListener {
        void onItemSelected(ScannedCodeWithLabels item, int position);
        void onItemDeselected();
    }

    public static class InventoryItem {
        public static final int TYPE_HEADER = 0;
        public static final int TYPE_ITEM = 1;

        public int type;
        public String headerText;
        public ScannedCodeWithLabels scannedCodeWithLabels;

        public static InventoryItem createHeader(String headerText) {
            InventoryItem item = new InventoryItem();
            item.type = TYPE_HEADER;
            item.headerText = headerText;
            return item;
        }

        public static InventoryItem createItem(ScannedCodeWithLabels scannedCodeWithLabels) {
            InventoryItem item = new InventoryItem();
            item.type = TYPE_ITEM;
            item.scannedCodeWithLabels = scannedCodeWithLabels;
            return item;
        }
    }

    public GroupedInventoryAdapter(Context context, List<InventoryItem> items, GroupedInventoryListener listener) {
        this.context = context;
        this.items = items;
        this.listener = listener;
        this.db = Room.databaseBuilder(context.getApplicationContext(),
                AppDatabase.class, "database-name")
                .fallbackToDestructiveMigration()
                .allowMainThreadQueries().build();
    }

    @Override
    public int getCount() {
        return items.size();
    }

    @Override
    public Object getItem(int position) {
        return items.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public int getViewTypeCount() {
        return 2; // Header and Item
    }

    @Override
    public int getItemViewType(int position) {
        return items.get(position).type;
    }

    @Override
    public boolean isEnabled(int position) {
        return items.get(position).type == InventoryItem.TYPE_ITEM;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        InventoryItem inventoryItem = items.get(position);

        if (inventoryItem.type == InventoryItem.TYPE_HEADER) {
            return getHeaderView(convertView, parent, inventoryItem);
        } else {
            return getItemView(convertView, parent, inventoryItem);
        }
    }

    private View getHeaderView(View convertView, ViewGroup parent, InventoryItem inventoryItem) {
        if (convertView == null) {
            convertView = LayoutInflater.from(context).inflate(R.layout.inventory_header_item, parent, false);
        }

        TextView headerTextView = convertView.findViewById(R.id.header_textview);
        headerTextView.setText(inventoryItem.headerText);

        return convertView;
    }

    private View getItemView(View convertView, ViewGroup parent, InventoryItem inventoryItem) {
        ViewHolder holder;
        final int position = items.indexOf(inventoryItem);

        if (convertView == null) {
            convertView = LayoutInflater.from(context).inflate(R.layout.inventory_list_item, parent, false);
            holder = new ViewHolder();
            holder.rootLayout = (ViewGroup) convertView;
            holder.labelsTextView = convertView.findViewById(R.id.item_labels_textview);
            holder.codeTextView = convertView.findViewById(R.id.item_code_textview);
            holder.quantityTextView = convertView.findViewById(R.id.item_quantity_textview);
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        ScannedCodeWithLabels item = inventoryItem.scannedCodeWithLabels;

        // Display the most specific (deepest) label as primary information
        if (item.labels != null && !item.labels.isEmpty()) {
            Label deepestLabel = findDeepestLabel(item.labels);
            holder.labelsTextView.setText(deepestLabel.label);
        } else {
            // If no labels, show the code as the primary text
            if (item.scannedCode.code.startsWith("MANUAL_")) {
                holder.labelsTextView.setText("Unlabeled item");
            } else {
                holder.labelsTextView.setText(item.scannedCode.code);
            }
        }

        // Display code as secondary information (only for scanned items)
        if (item.scannedCode.code.startsWith("MANUAL_")) {
            holder.codeTextView.setVisibility(View.GONE);
        } else {
            holder.codeTextView.setVisibility(View.VISIBLE);
            holder.codeTextView.setText("Code: " + item.scannedCode.code);
        }

        holder.quantityTextView.setText("Quantity: " + item.scannedCode.quantity);

        // Highlight selected item
        if (position == selectedPosition) {
            holder.rootLayout.setBackgroundColor(0xFFE3F2FD); // Light blue
        } else {
            holder.rootLayout.setBackgroundColor(0xFFFFFFFF); // White
        }

        // Handle item click for selection
        convertView.setOnClickListener(v -> {
            if (selectedPosition == position) {
                // Deselect if clicking the same item
                selectedPosition = -1;
                if (listener != null) {
                    listener.onItemDeselected();
                }
            } else {
                // Select new item
                selectedPosition = position;
                if (listener != null) {
                    listener.onItemSelected(item, position);
                }
            }
            notifyDataSetChanged();
        });

        return convertView;
    }

    public void updateItems(List<InventoryItem> newItems) {
        this.items = newItems;
        notifyDataSetChanged();
    }

    public void clearSelection() {
        selectedPosition = -1;
        notifyDataSetChanged();
    }

    private Label findDeepestLabel(List<Label> labels) {
        // Find the label with no children (deepest in hierarchy)
        Label deepest = labels.get(0);
        int maxDepth = 0;

        for (Label label : labels) {
            int depth = calculateDepth(label);
            if (depth > maxDepth) {
                maxDepth = depth;
                deepest = label;
            }
        }

        return deepest;
    }

    private int calculateDepth(Label label) {
        int depth = 0;
        Label current = label;

        // Walk up the parent chain to count depth
        while (current.parentId != null) {
            depth++;
            current = db.labelDao().findById(current.parentId);
            if (current == null) break;
        }

        return depth;
    }

    static class ViewHolder {
        ViewGroup rootLayout;
        TextView labelsTextView;
        TextView codeTextView;
        TextView quantityTextView;
    }
}
