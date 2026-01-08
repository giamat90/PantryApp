package com.example.qrcodescanner;

import android.content.Intent;
import android.os.Bundle;
import android.util.SparseBooleanArray;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.room.Room;
import com.example.qrcodescanner.model.AppDatabase;
import com.example.qrcodescanner.model.Label;
import com.example.qrcodescanner.model.ScannedCode;
import com.example.qrcodescanner.model.ScannedCodeLabelJoin;
import java.util.ArrayList;
import java.util.List;

public class StartActivity extends AppCompatActivity implements HierarchicalLabelAdapter.HierarchicalLabelListener {

    private AppDatabase db;
    private HierarchicalLabelAdapter labelAdapter;
    private AlertDialog manageLabelsDialog;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_start);

        db = Room.databaseBuilder(getApplicationContext(),
                AppDatabase.class, "database-name")
                .fallbackToDestructiveMigration()
                .allowMainThreadQueries().build();

        Button scanButton = findViewById(R.id.scan_button);
        scanButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(StartActivity.this, MainActivity.class);
                intent.putExtra("MODE", "ADD");
                startActivity(intent);
            }
        });

        Button removeScanButton = findViewById(R.id.remove_scan_button);
        removeScanButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(StartActivity.this, MainActivity.class);
                intent.putExtra("MODE", "REMOVE");
                startActivity(intent);
            }
        });

        Button inventoryButton = findViewById(R.id.inventory_button);
        inventoryButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(StartActivity.this, InventoryActivity.class));
            }
        });

        Button manageLabelsButton = findViewById(R.id.manage_labels_button);
        manageLabelsButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showManageLabelsDialog();
            }
        });

        Button addItemButton = findViewById(R.id.add_item_button);
        addItemButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showAddItemManuallyDialog();
            }
        });
    }

    private void showManageLabelsDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_manage_labels, null);
        builder.setView(dialogView);

        ListView labelsListView = dialogView.findViewById(R.id.labels_listview);
        TextView emptyLabelsTextView = dialogView.findViewById(R.id.empty_labels_textview);
        Button addNewLabelButton = dialogView.findViewById(R.id.add_new_label_button);

        loadLabels(labelsListView, emptyLabelsTextView);

        addNewLabelButton.setOnClickListener(v -> showAddSuperlabelDialog());

        builder.setPositiveButton("Close", (dialog, which) -> dialog.dismiss());

        manageLabelsDialog = builder.create();
        manageLabelsDialog.show();
    }

    private void loadLabels(ListView labelsListView, TextView emptyLabelsTextView) {
        List<Label> rootLabels = db.labelDao().getAllSuperlabels();
        List<HierarchicalLabelAdapter.LabelItem> labelItems = new ArrayList<>();

        // Build hierarchical list recursively
        for (Label rootLabel : rootLabels) {
            buildLabelHierarchy(rootLabel, 0, rootLabel.label, labelItems);
        }

        if (labelItems.isEmpty()) {
            labelsListView.setVisibility(View.GONE);
            emptyLabelsTextView.setVisibility(View.VISIBLE);
        } else {
            labelsListView.setVisibility(View.VISIBLE);
            emptyLabelsTextView.setVisibility(View.GONE);

            if (labelAdapter == null) {
                labelAdapter = new HierarchicalLabelAdapter(this, labelItems, this);
                labelsListView.setAdapter(labelAdapter);
            } else {
                labelAdapter.updateLabels(labelItems);
            }
        }
    }

    private void buildLabelHierarchy(Label label, int level, String path, List<HierarchicalLabelAdapter.LabelItem> labelItems) {
        labelItems.add(new HierarchicalLabelAdapter.LabelItem(label, level, path));

        // Recursively add children
        List<Label> children = db.labelDao().getSublabels(label.id);
        for (Label child : children) {
            String childPath = path + " → " + child.label;
            buildLabelHierarchy(child, level + 1, childPath, labelItems);
        }
    }

    private void showAddSuperlabelDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Add New Superlabel");

        View view = LayoutInflater.from(this).inflate(R.layout.dialog_new_label, null);
        builder.setView(view);

        final EditText newLabelEditText = view.findViewById(R.id.new_label_edittext);

        builder.setPositiveButton("Add", (dialog, which) -> {
            String newLabelText = newLabelEditText.getText().toString().trim();
            if (!newLabelText.isEmpty()) {
                Label existingLabel = db.labelDao().findSuperlabelByLabel(newLabelText);
                if (existingLabel == null) {
                    Label label = new Label();
                    label.label = newLabelText;
                    label.parentId = null; // Superlabel has no parent
                    db.labelDao().insert(label);
                    Toast.makeText(this, "Superlabel added: " + newLabelText, Toast.LENGTH_SHORT).show();
                    refreshManageLabelsDialog();
                } else {
                    Toast.makeText(this, "Superlabel already exists", Toast.LENGTH_SHORT).show();
                }
            } else {
                Toast.makeText(this, "Label cannot be empty", Toast.LENGTH_SHORT).show();
            }
        });

        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.cancel());

        builder.show();
    }

    @Override
    public void onAddSublabel(Label parentLabel) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Add Sublabel to: " + parentLabel.label);

        View view = LayoutInflater.from(this).inflate(R.layout.dialog_new_label, null);
        builder.setView(view);

        final EditText newLabelEditText = view.findViewById(R.id.new_label_edittext);

        builder.setPositiveButton("Add", (dialog, which) -> {
            String newLabelText = newLabelEditText.getText().toString().trim();
            if (!newLabelText.isEmpty()) {
                Label existingLabel = db.labelDao().findByLabelAndParent(newLabelText, parentLabel.id);
                if (existingLabel == null) {
                    Label label = new Label();
                    label.label = newLabelText;
                    label.parentId = parentLabel.id;
                    db.labelDao().insert(label);
                    Toast.makeText(this, "Sublabel added: " + newLabelText, Toast.LENGTH_SHORT).show();
                    refreshManageLabelsDialog();
                } else {
                    Toast.makeText(this, "Sublabel already exists under this superlabel", Toast.LENGTH_SHORT).show();
                }
            } else {
                Toast.makeText(this, "Label cannot be empty", Toast.LENGTH_SHORT).show();
            }
        });

        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.cancel());

        builder.show();
    }

    private void refreshManageLabelsDialog() {
        if (manageLabelsDialog != null && manageLabelsDialog.isShowing()) {
            View dialogView = manageLabelsDialog.findViewById(R.id.labels_listview).getRootView();
            ListView labelsListView = dialogView.findViewById(R.id.labels_listview);
            TextView emptyLabelsTextView = dialogView.findViewById(R.id.empty_labels_textview);
            loadLabels(labelsListView, emptyLabelsTextView);
        }
    }

    private void showAddItemManuallyDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Add Item Manually");

        View view = LayoutInflater.from(this).inflate(R.layout.dialog_add_item_manually, null);
        builder.setView(view);

        final EditText quantityEditText = view.findViewById(R.id.quantity_edittext);
        final ListView labelListView = view.findViewById(R.id.label_listview);
        final Button addLabelButton = view.findViewById(R.id.add_label_button);

        List<Label> allLabels = db.labelDao().getAll();
        List<String> labelNames = new ArrayList<>();
        for (Label label : allLabels) {
            String displayName;
            if (label.parentId != null) {
                Label parent = db.labelDao().findById(label.parentId);
                displayName = parent != null ? parent.label + " → " + label.label : label.label;
            } else {
                displayName = label.label;
            }
            labelNames.add(displayName);
        }
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_multiple_choice, labelNames);
        labelListView.setAdapter(adapter);
        labelListView.setChoiceMode(ListView.CHOICE_MODE_MULTIPLE);

        addLabelButton.setOnClickListener(v -> showAddNewLabelForManualItem());

        builder.setPositiveButton("Save", (dialog, which) -> {
            String quantityStr = quantityEditText.getText().toString();
            int quantity = 1;
            if (!quantityStr.isEmpty()) {
                try {
                    quantity = Integer.parseInt(quantityStr);
                    if (quantity <= 0) {
                        Toast.makeText(this, "Quantity must be greater than 0", Toast.LENGTH_SHORT).show();
                        return;
                    }
                } catch (NumberFormatException e) {
                    Toast.makeText(this, "Invalid quantity", Toast.LENGTH_SHORT).show();
                    return;
                }
            }

            SparseBooleanArray checked = labelListView.getCheckedItemPositions();
            List<String> selectedLabels = new ArrayList<>();
            for (int i = 0; i < adapter.getCount(); i++) {
                if (checked.get(i)) {
                    selectedLabels.add(adapter.getItem(i));
                }
            }

            // Auto-generate unique code for manual items
            String autoCode = "MANUAL_" + System.currentTimeMillis();
            saveManualItem(autoCode, selectedLabels, quantity);
        });

        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.cancel());

        builder.show();
    }

    private void showAddNewLabelForManualItem() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Add New Label");

        View view = LayoutInflater.from(this).inflate(R.layout.dialog_new_label, null);
        builder.setView(view);

        final EditText newLabelEditText = view.findViewById(R.id.new_label_edittext);

        builder.setPositiveButton("Save", (dialog, which) -> {
            String newLabel = newLabelEditText.getText().toString().trim();
            if (!newLabel.isEmpty()) {
                Label existingLabel = db.labelDao().findByLabel(newLabel);
                if (existingLabel == null) {
                    Label label = new Label();
                    label.label = newLabel;
                    db.labelDao().insert(label);
                    Toast.makeText(this, "Label added: " + newLabel, Toast.LENGTH_SHORT).show();
                    showAddItemManuallyDialog();
                } else {
                    Toast.makeText(this, "Label already exists", Toast.LENGTH_SHORT).show();
                }
            }
        });

        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.cancel());

        builder.show();
    }

    private void saveManualItem(String code, List<String> labels, int quantity) {
        ScannedCode scannedCode = new ScannedCode();
        scannedCode.code = code;
        scannedCode.quantity = quantity;
        long scannedCodeId = db.scannedCodeDao().insert(scannedCode);

        for (String labelName : labels) {
            Label label = db.labelDao().findByLabel(labelName);
            if (label != null) {
                ScannedCodeLabelJoin join = new ScannedCodeLabelJoin();
                join.scannedCodeId = (int) scannedCodeId;
                join.labelId = label.id;
                db.scannedCodeLabelJoinDao().insert(join);
            }
        }

        // Show success message with label names instead of code
        String displayName;
        if (!labels.isEmpty()) {
            displayName = String.join(", ", labels);
        } else {
            displayName = "Unlabeled item";
        }
        Toast.makeText(this, "Added to inventory: " + displayName + " (Qty: " + quantity + ")", Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onDeleteLabel(Label label) {
        // Check if this label has children
        List<Label> childLabels = db.labelDao().getChildLabels(label.id);

        // Get items that have this label
        List<Integer> affectedItemIds = db.scannedCodeLabelJoinDao().getScannedCodeIdsForLabel(label.id);

        // Count items that will become orphaned (only have this one label)
        int orphanedCount = 0;
        for (Integer itemId : affectedItemIds) {
            int labelCount = db.scannedCodeLabelJoinDao().getLabelCountForScannedCode(itemId);
            if (labelCount == 1) {
                orphanedCount++;
            }
        }

        StringBuilder message = new StringBuilder();
        message.append("Are you sure you want to delete '").append(label.label).append("'?\n\n");

        if (!childLabels.isEmpty()) {
            message.append("⚠ This will also delete ").append(childLabels.size()).append(" sublabel(s).\n");
        }

        if (!affectedItemIds.isEmpty()) {
            message.append("• ").append(affectedItemIds.size()).append(" item(s) have this label.\n");
        }

        if (orphanedCount > 0) {
            message.append("• ").append(orphanedCount).append(" item(s) will have no labels after deletion.");
        }

        new AlertDialog.Builder(this)
                .setTitle("Delete Label")
                .setMessage(message.toString())
                .setPositiveButton("Delete Label Only", (dialog, which) -> {
                    db.labelDao().delete(label);
                    Toast.makeText(this, "Label deleted", Toast.LENGTH_SHORT).show();
                    refreshManageLabelsDialog();
                })
                .setNeutralButton("Delete Label & Items", (dialog, which) -> {
                    // Delete items that have this label
                    for (Integer itemId : affectedItemIds) {
                        ScannedCode item = db.scannedCodeDao().findById(itemId);
                        if (item != null) {
                            db.scannedCodeDao().delete(item);
                        }
                    }
                    db.labelDao().delete(label);
                    Toast.makeText(this, "Label and " + affectedItemIds.size() + " item(s) deleted", Toast.LENGTH_SHORT).show();
                    refreshManageLabelsDialog();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
