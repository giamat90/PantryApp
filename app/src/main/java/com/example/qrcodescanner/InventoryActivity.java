package com.example.qrcodescanner;

import android.os.Bundle;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.room.Room;
import com.example.qrcodescanner.model.AppDatabase;
import com.example.qrcodescanner.model.Label;
import com.example.qrcodescanner.model.ScannedCodeWithLabels;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class InventoryActivity extends AppCompatActivity implements GroupedInventoryAdapter.GroupedInventoryListener {

    private AppDatabase db;
    private GroupedInventoryAdapter adapter;
    private ListView inventoryListView;
    private TextView selectedItemTextView;
    private Button addOneButton;
    private Button removeOneButton;
    private Button removeAllButton;
    private ScannedCodeWithLabels selectedItem;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_inventory);

        db = Room.databaseBuilder(getApplicationContext(),
                AppDatabase.class, "database-name")
                .fallbackToDestructiveMigration()
                .allowMainThreadQueries().build();

        inventoryListView = findViewById(R.id.inventory_listview);
        selectedItemTextView = findViewById(R.id.selected_item_textview);
        addOneButton = findViewById(R.id.add_one_button);
        removeOneButton = findViewById(R.id.remove_one_button);
        removeAllButton = findViewById(R.id.remove_all_button);

        // Setup button click listeners
        addOneButton.setOnClickListener(v -> {
            if (selectedItem != null) {
                onAddOne(selectedItem);
            }
        });

        removeOneButton.setOnClickListener(v -> {
            if (selectedItem != null) {
                onRemoveOne(selectedItem);
            }
        });

        removeAllButton.setOnClickListener(v -> {
            if (selectedItem != null) {
                onRemoveAll(selectedItem);
            }
        });

        loadInventory();
    }

    private void loadInventory() {
        List<ScannedCodeWithLabels> allScannedCodes = db.scannedCodeDao().getAllScannedCodesWithLabels();
        List<Label> superlabels = db.labelDao().getAllSuperlabels();

        // Group items by superlabel
        Map<Integer, List<ScannedCodeWithLabels>> groupedBySuperlabel = new HashMap<>();
        List<ScannedCodeWithLabels> itemsWithoutSuperlabel = new ArrayList<>();

        for (ScannedCodeWithLabels item : allScannedCodes) {
            boolean addedToGroup = false;

            if (item.labels != null && !item.labels.isEmpty()) {
                for (Label label : item.labels) {
                    // Find the root superlabel by walking up the parent chain
                    Label rootLabel = findRootLabel(label);

                    if (rootLabel != null) {
                        if (!groupedBySuperlabel.containsKey(rootLabel.id)) {
                            groupedBySuperlabel.put(rootLabel.id, new ArrayList<>());
                        }
                        groupedBySuperlabel.get(rootLabel.id).add(item);
                        addedToGroup = true;
                        break; // Only add to first superlabel group
                    }
                }
            }

            if (!addedToGroup) {
                itemsWithoutSuperlabel.add(item);
            }
        }

        // Build the display list with headers and items
        List<GroupedInventoryAdapter.InventoryItem> displayItems = new ArrayList<>();

        for (Label superlabel : superlabels) {
            List<ScannedCodeWithLabels> items = groupedBySuperlabel.get(superlabel.id);
            if (items != null && !items.isEmpty()) {
                displayItems.add(GroupedInventoryAdapter.InventoryItem.createHeader(superlabel.label));
                for (ScannedCodeWithLabels item : items) {
                    displayItems.add(GroupedInventoryAdapter.InventoryItem.createItem(item));
                }
            }
        }

        // Add items without superlabel at the end
        if (!itemsWithoutSuperlabel.isEmpty()) {
            displayItems.add(GroupedInventoryAdapter.InventoryItem.createHeader("Uncategorized"));
            for (ScannedCodeWithLabels item : itemsWithoutSuperlabel) {
                displayItems.add(GroupedInventoryAdapter.InventoryItem.createItem(item));
            }
        }

        if (adapter == null) {
            adapter = new GroupedInventoryAdapter(this, displayItems, this);
            inventoryListView.setAdapter(adapter);
        } else {
            adapter.updateItems(displayItems);
        }
    }

    private Label findRootLabel(Label label) {
        Label current = label;
        while (current.parentId != null) {
            current = db.labelDao().findById(current.parentId);
            if (current == null) {
                return label; // Return original if parent not found
            }
        }
        return current;
    }

    @Override
    public void onItemSelected(ScannedCodeWithLabels item, int position) {
        selectedItem = item;
        updateActionButtons();
    }

    @Override
    public void onItemDeselected() {
        selectedItem = null;
        updateActionButtons();
    }

    private void updateActionButtons() {
        if (selectedItem != null) {
            // Enable buttons and show selected item info
            addOneButton.setEnabled(true);
            removeOneButton.setEnabled(true);
            removeAllButton.setEnabled(true);

            // Show the deepest (most specific) label
            String displayName;
            if (selectedItem.labels != null && !selectedItem.labels.isEmpty()) {
                Label deepestLabel = findDeepestLabel(selectedItem.labels);
                displayName = deepestLabel.label;
            } else {
                if (selectedItem.scannedCode.code.startsWith("MANUAL_")) {
                    displayName = "Unlabeled item";
                } else {
                    displayName = selectedItem.scannedCode.code;
                }
            }

            selectedItemTextView.setText("Selected: " + displayName + " (Qty: " + selectedItem.scannedCode.quantity + ")");
        } else {
            // Disable buttons and show default message
            addOneButton.setEnabled(false);
            removeOneButton.setEnabled(false);
            removeAllButton.setEnabled(false);
            selectedItemTextView.setText("Select an item to perform actions");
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

    private void onAddOne(ScannedCodeWithLabels item) {
        int currentQuantity = item.scannedCode.quantity;
        int newQuantity = currentQuantity + 1;

        // Update database
        db.scannedCodeDao().updateQuantity(item.scannedCode.id, newQuantity);

        // Update UI immediately
        item.scannedCode.quantity = newQuantity;
        updateActionButtons();
        if (adapter != null) {
            adapter.notifyDataSetChanged();
        }

        Toast.makeText(this, "Added 1. Total: " + newQuantity, Toast.LENGTH_SHORT).show();
    }

    private void onRemoveOne(ScannedCodeWithLabels item) {
        int currentQuantity = item.scannedCode.quantity;

        if (currentQuantity > 1) {
            int newQuantity = currentQuantity - 1;

            // Update database
            db.scannedCodeDao().updateQuantity(item.scannedCode.id, newQuantity);

            // Update UI immediately
            item.scannedCode.quantity = newQuantity;
            updateActionButtons();
            if (adapter != null) {
                adapter.notifyDataSetChanged();
            }

            Toast.makeText(this, "Removed 1. Remaining: " + newQuantity, Toast.LENGTH_SHORT).show();
        } else {
            // Quantity is 1, so delete the entire item
            db.scannedCodeDao().delete(item.scannedCode);
            Toast.makeText(this, "Item removed from inventory", Toast.LENGTH_SHORT).show();
            selectedItem = null;
            if (adapter != null) {
                adapter.clearSelection();
            }
            loadInventory();
        }
    }

    private void onRemoveAll(ScannedCodeWithLabels item) {
        // Get display name - use deepest label
        String displayName;
        if (item.labels != null && !item.labels.isEmpty()) {
            Label deepestLabel = findDeepestLabel(item.labels);
            displayName = deepestLabel.label;
        } else {
            if (item.scannedCode.code.startsWith("MANUAL_")) {
                displayName = "Unlabeled item";
            } else {
                displayName = item.scannedCode.code;
            }
        }

        // Show confirmation dialog
        new AlertDialog.Builder(this)
                .setTitle("Remove All")
                .setMessage("Are you sure you want to remove all " + item.scannedCode.quantity + " items of '" + displayName + "'?")
                .setPositiveButton("Yes", (dialog, which) -> {
                    db.scannedCodeDao().delete(item.scannedCode);
                    Toast.makeText(this, "All items removed from inventory", Toast.LENGTH_SHORT).show();
                    selectedItem = null;
                    if (adapter != null) {
                        adapter.clearSelection();
                    }
                    loadInventory();
                })
                .setNegativeButton("No", null)
                .show();
    }
}
