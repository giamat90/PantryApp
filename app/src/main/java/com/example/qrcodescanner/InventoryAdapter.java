package com.example.qrcodescanner;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.TextView;
import com.example.qrcodescanner.model.Label;
import com.example.qrcodescanner.model.ScannedCodeWithLabels;
import java.util.List;

public class InventoryAdapter extends BaseAdapter {
    private Context context;
    private List<ScannedCodeWithLabels> items;
    private InventoryItemListener listener;

    public interface InventoryItemListener {
        void onAddOne(ScannedCodeWithLabels item);
        void onRemoveOne(ScannedCodeWithLabels item);
        void onRemoveAll(ScannedCodeWithLabels item);
    }

    public InventoryAdapter(Context context, List<ScannedCodeWithLabels> items, InventoryItemListener listener) {
        this.context = context;
        this.items = items;
        this.listener = listener;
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
    public View getView(int position, View convertView, ViewGroup parent) {
        ViewHolder holder;

        if (convertView == null) {
            convertView = LayoutInflater.from(context).inflate(R.layout.inventory_list_item, parent, false);
            holder = new ViewHolder();
            holder.codeTextView = convertView.findViewById(R.id.item_code_textview);
            holder.labelsTextView = convertView.findViewById(R.id.item_labels_textview);
            holder.quantityTextView = convertView.findViewById(R.id.item_quantity_textview);
            holder.addOneButton = convertView.findViewById(R.id.add_one_button);
            holder.removeOneButton = convertView.findViewById(R.id.remove_one_button);
            holder.removeAllButton = convertView.findViewById(R.id.remove_all_button);
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        ScannedCodeWithLabels item = items.get(position);

        // Display labels as primary information
        StringBuilder labelsText = new StringBuilder();
        if (item.labels != null && !item.labels.isEmpty()) {
            for (int i = 0; i < item.labels.size(); i++) {
                labelsText.append(item.labels.get(i).label);
                if (i < item.labels.size() - 1) {
                    labelsText.append(", ");
                }
            }
            holder.labelsTextView.setText(labelsText.toString());
        } else {
            // If no labels, show the code as the primary text
            holder.labelsTextView.setText(item.scannedCode.code);
        }

        // Display code as secondary information (only for scanned items)
        if (item.scannedCode.code.startsWith("MANUAL_")) {
            holder.codeTextView.setVisibility(View.GONE);
        } else {
            holder.codeTextView.setVisibility(View.VISIBLE);
            holder.codeTextView.setText("Code: " + item.scannedCode.code);
        }

        holder.quantityTextView.setText("Quantity: " + item.scannedCode.quantity);

        holder.addOneButton.setOnClickListener(v -> {
            if (listener != null) {
                listener.onAddOne(item);
            }
        });

        holder.removeOneButton.setOnClickListener(v -> {
            if (listener != null) {
                listener.onRemoveOne(item);
            }
        });

        holder.removeAllButton.setOnClickListener(v -> {
            if (listener != null) {
                listener.onRemoveAll(item);
            }
        });

        return convertView;
    }

    public void updateItems(List<ScannedCodeWithLabels> newItems) {
        this.items = newItems;
        notifyDataSetChanged();
    }

    static class ViewHolder {
        TextView codeTextView;
        TextView labelsTextView;
        TextView quantityTextView;
        Button addOneButton;
        Button removeOneButton;
        Button removeAllButton;
    }
}
