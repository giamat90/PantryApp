package com.example.qrcodescanner;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.TextView;
import com.example.qrcodescanner.model.Label;
import java.util.List;

public class LabelAdapter extends BaseAdapter {
    private Context context;
    private List<Label> labels;
    private LabelDeleteListener listener;

    public interface LabelDeleteListener {
        void onDeleteLabel(Label label);
    }

    public LabelAdapter(Context context, List<Label> labels, LabelDeleteListener listener) {
        this.context = context;
        this.labels = labels;
        this.listener = listener;
    }

    @Override
    public int getCount() {
        return labels.size();
    }

    @Override
    public Object getItem(int position) {
        return labels.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ViewHolder holder;

        if (convertView == null) {
            convertView = LayoutInflater.from(context).inflate(R.layout.label_list_item, parent, false);
            holder = new ViewHolder();
            holder.labelNameTextView = convertView.findViewById(R.id.label_name_textview);
            holder.deleteButton = convertView.findViewById(R.id.delete_label_button);
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        Label label = labels.get(position);
        holder.labelNameTextView.setText(label.label);

        holder.deleteButton.setOnClickListener(v -> {
            if (listener != null) {
                listener.onDeleteLabel(label);
            }
        });

        return convertView;
    }

    public void updateLabels(List<Label> newLabels) {
        this.labels = newLabels;
        notifyDataSetChanged();
    }

    static class ViewHolder {
        TextView labelNameTextView;
        Button deleteButton;
    }
}
