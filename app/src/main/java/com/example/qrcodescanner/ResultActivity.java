package com.example.qrcodescanner;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.room.Room;
import com.example.qrcodescanner.model.AppDatabase;
import com.example.qrcodescanner.model.Label;
import com.example.qrcodescanner.model.ScannedCode;
import com.example.qrcodescanner.model.ScannedCodeWithLabels;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class ResultActivity extends AppCompatActivity {

    public static final String EXTRA_RESULT = "com.example.qrcodescanner.RESULT";
    private AppDatabase db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_result);

        db = Room.databaseBuilder(getApplicationContext(),
                AppDatabase.class, "database-name")
                .fallbackToDestructiveMigration()
                .allowMainThreadQueries().build();

        Button homeButton = findViewById(R.id.home_button);
        TextView itemSummaryTextView = findViewById(R.id.item_summary_textview);
        TextView codeTextView = findViewById(R.id.code_textview);
        TextView quantityTextView = findViewById(R.id.quantity_textview);
        ListView labelsListView = findViewById(R.id.labels_listview);
        Button removeButton = findViewById(R.id.remove_button);
        Button scanNewCodeButton = findViewById(R.id.scan_new_code_button);

        String result = getIntent().getStringExtra(EXTRA_RESULT);

        Log.d("ResultActivity", "onCreate started, code: " + result);
        Log.d("ResultActivity", "itemSummaryTextView found: " + (itemSummaryTextView != null));

        // Home button click listener
        homeButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(ResultActivity.this, StartActivity.class));
                finish();
            }
        });

        // Scan new code button click listener
        scanNewCodeButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(ResultActivity.this, MainActivity.class);
                intent.putExtra("MODE", "ADD");
                startActivity(intent);
                finish();
            }
        });

        ScannedCodeWithLabels scannedCodeWithLabels = db.scannedCodeDao().getScannedCodeWithLabels(result);

        Log.d("ResultActivity", "scannedCodeWithLabels: " + (scannedCodeWithLabels != null));
        if (scannedCodeWithLabels != null) {
            Log.d("ResultActivity", "labels count: " + (scannedCodeWithLabels.labels != null ? scannedCodeWithLabels.labels.size() : 0));
        }

        // Display the item summary
        // For manual items with labels: hide summary (name is already in tree)
        // For manual items without labels: show "Unlabeled item"
        // For scanned items: always show summary (deepest label or barcode)
        if (result.startsWith("MANUAL_")) {
            // Manual item
            if (scannedCodeWithLabels != null && scannedCodeWithLabels.labels != null && !scannedCodeWithLabels.labels.isEmpty()) {
                // Has labels - hide summary since it's redundant with tree
                Log.d("ResultActivity", "Manual item with labels - hiding summary");
                itemSummaryTextView.setVisibility(View.GONE);
            } else {
                // No labels - show "Unlabeled item"
                Log.d("ResultActivity", "Manual item without labels - showing 'Unlabeled item'");
                itemSummaryTextView.setText("Unlabeled item");
                itemSummaryTextView.setVisibility(View.VISIBLE);
            }
        } else {
            // Scanned item - always show summary
            if (scannedCodeWithLabels != null && scannedCodeWithLabels.labels != null && !scannedCodeWithLabels.labels.isEmpty()) {
                Label deepestLabel = findDeepestLabel(scannedCodeWithLabels.labels);
                String summaryText = deepestLabel.label;
                Log.d("ResultActivity", "Scanned item with labels - showing: " + summaryText);
                itemSummaryTextView.setText(summaryText);
                itemSummaryTextView.setVisibility(View.VISIBLE);
            } else {
                // No labels - show barcode
                Log.d("ResultActivity", "Scanned item without labels - showing barcode");
                itemSummaryTextView.setText(result);
                itemSummaryTextView.setVisibility(View.VISIBLE);
            }
        }

        // Display code as secondary information (only for scanned items)
        if (result.startsWith("MANUAL_")) {
            codeTextView.setVisibility(View.GONE);
        } else {
            codeTextView.setVisibility(View.VISIBLE);
            codeTextView.setText("Code: " + result);
        }

        // Display quantity
        if (scannedCodeWithLabels != null) {
            quantityTextView.setText("Quantity: " + scannedCodeWithLabels.scannedCode.quantity);
        } else {
            quantityTextView.setText("Quantity: 1");
        }

        // Build and display label hierarchy
        if (scannedCodeWithLabels != null && scannedCodeWithLabels.labels != null && !scannedCodeWithLabels.labels.isEmpty()) {
            List<LabelTreeItem> treeItems = buildLabelTree(scannedCodeWithLabels.labels);
            LabelTreeAdapter adapter = new LabelTreeAdapter(this, treeItems);
            labelsListView.setAdapter(adapter);
        } else {
            // No labels
            List<LabelTreeItem> emptyList = new ArrayList<>();
            LabelTreeItem noLabelsItem = new LabelTreeItem("No labels assigned", 0);
            emptyList.add(noLabelsItem);
            LabelTreeAdapter adapter = new LabelTreeAdapter(this, emptyList);
            labelsListView.setAdapter(adapter);
        }

        removeButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ScannedCode scannedCode = db.scannedCodeDao().findByCode(result);
                if (scannedCode != null) {
                    if (scannedCode.quantity > 1) {
                        // Decrement quantity by 1
                        int newQuantity = scannedCode.quantity - 1;
                        db.scannedCodeDao().updateQuantity(scannedCode.id, newQuantity);

                        // Refresh the activity to show updated quantity
                        Intent intent = new Intent(ResultActivity.this, ResultActivity.class);
                        intent.putExtra(EXTRA_RESULT, result);
                        startActivity(intent);
                        finish();
                    } else {
                        // Quantity is 1, delete the entire item
                        db.scannedCodeDao().delete(scannedCode);

                        // Return to start screen
                        startActivity(new Intent(ResultActivity.this, StartActivity.class));
                        finish();
                    }
                }
            }
        });
    }

    private List<LabelTreeItem> buildLabelTree(List<Label> labels) {
        List<LabelTreeItem> treeItems = new ArrayList<>();

        // First, find all root labels (labels that are in our list and have no parent in the list)
        Set<Integer> labelIds = new HashSet<>();
        for (Label label : labels) {
            labelIds.add(label.id);
        }

        // Build the full path for each label and collect all ancestors
        Set<Label> allLabelsToShow = new HashSet<>();
        for (Label label : labels) {
            // Add the label itself
            allLabelsToShow.add(label);

            // Walk up the parent chain and add all ancestors
            Label current = label;
            while (current.parentId != null) {
                Label parent = db.labelDao().findById(current.parentId);
                if (parent != null) {
                    allLabelsToShow.add(parent);
                    current = parent;
                } else {
                    break;
                }
            }
        }

        // Convert to list and organize by hierarchy
        List<Label> allLabelsList = new ArrayList<>(allLabelsToShow);

        // Find root labels (those with no parent)
        List<Label> rootLabels = new ArrayList<>();
        for (Label label : allLabelsList) {
            if (label.parentId == null) {
                rootLabels.add(label);
            }
        }

        // Build tree recursively for each root
        for (Label root : rootLabels) {
            addLabelToTree(root, 0, allLabelsList, treeItems, labelIds);
        }

        return treeItems;
    }

    private void addLabelToTree(Label label, int level, List<Label> allLabels, List<LabelTreeItem> treeItems, Set<Integer> selectedLabelIds) {
        // Add current label
        String displayText = label.label;

        // Mark if this label was directly assigned to the item
        if (selectedLabelIds.contains(label.id)) {
            displayText += " ✓";
        }

        treeItems.add(new LabelTreeItem(displayText, level));

        // Find and add children
        for (Label potentialChild : allLabels) {
            if (potentialChild.parentId != null && potentialChild.parentId.equals(label.id)) {
                addLabelToTree(potentialChild, level + 1, allLabels, treeItems, selectedLabelIds);
            }
        }
    }

    private Label findDeepestLabel(List<Label> labels) {
        // Find the label with the greatest depth (deepest in hierarchy)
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

    // Simple data class to hold label tree items
    private static class LabelTreeItem {
        String text;
        int level;

        LabelTreeItem(String text, int level) {
            this.text = text;
            this.level = level;
        }
    }

    // Simple adapter for displaying the label tree
    private static class LabelTreeAdapter extends BaseAdapter {
        private Context context;
        private List<LabelTreeItem> items;

        LabelTreeAdapter(Context context, List<LabelTreeItem> items) {
            this.context = context;
            this.items = items;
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
            if (convertView == null) {
                convertView = LayoutInflater.from(context).inflate(R.layout.result_label_item, parent, false);
            }

            TextView textView = convertView.findViewById(R.id.label_name_textview);
            LabelTreeItem item = items.get(position);

            // Add indentation based on level
            StringBuilder displayText = new StringBuilder();
            for (int i = 0; i < item.level; i++) {
                displayText.append("    ");
            }
            if (item.level > 0) {
                displayText.append("→ ");
            }
            displayText.append(item.text);

            textView.setText(displayText.toString());

            return convertView;
        }
    }
}
