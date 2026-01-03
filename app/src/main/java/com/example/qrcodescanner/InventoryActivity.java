package com.example.qrcodescanner;

import android.os.Bundle;
import android.widget.ListView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.room.Room;
import com.example.qrcodescanner.model.AppDatabase;
import com.example.qrcodescanner.model.ScannedCodeWithLabels;
import java.util.List;

public class InventoryActivity extends AppCompatActivity implements InventoryAdapter.InventoryItemListener {

    private AppDatabase db;
    private InventoryAdapter adapter;
    private ListView inventoryListView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_inventory);

        db = Room.databaseBuilder(getApplicationContext(),
                AppDatabase.class, "database-name")
                .fallbackToDestructiveMigration()
                .allowMainThreadQueries().build();

        inventoryListView = findViewById(R.id.inventory_listview);

        loadInventory();
    }

    private void loadInventory() {
        List<ScannedCodeWithLabels> allScannedCodes = db.scannedCodeDao().getAllScannedCodesWithLabels();

        if (adapter == null) {
            adapter = new InventoryAdapter(this, allScannedCodes, this);
            inventoryListView.setAdapter(adapter);
        } else {
            adapter.updateItems(allScannedCodes);
        }
    }

    @Override
    public void onAddOne(ScannedCodeWithLabels item) {
        int currentQuantity = item.scannedCode.quantity;
        db.scannedCodeDao().updateQuantity(item.scannedCode.id, currentQuantity + 1);
        Toast.makeText(this, "Added 1 item. Total: " + (currentQuantity + 1), Toast.LENGTH_SHORT).show();
        loadInventory();
    }

    @Override
    public void onRemoveOne(ScannedCodeWithLabels item) {
        int currentQuantity = item.scannedCode.quantity;

        if (currentQuantity > 1) {
            // Decrement quantity by 1
            db.scannedCodeDao().updateQuantity(item.scannedCode.id, currentQuantity - 1);
            Toast.makeText(this, "Removed 1 item. Remaining: " + (currentQuantity - 1), Toast.LENGTH_SHORT).show();
        } else {
            // Quantity is 1, so delete the entire item
            db.scannedCodeDao().delete(item.scannedCode);
            Toast.makeText(this, "Item removed from inventory", Toast.LENGTH_SHORT).show();
        }

        loadInventory();
    }

    @Override
    public void onRemoveAll(ScannedCodeWithLabels item) {
        // Show confirmation dialog
        new AlertDialog.Builder(this)
                .setTitle("Remove All")
                .setMessage("Are you sure you want to remove all " + item.scannedCode.quantity + " items of '" + item.scannedCode.code + "'?")
                .setPositiveButton("Yes", (dialog, which) -> {
                    db.scannedCodeDao().delete(item.scannedCode);
                    Toast.makeText(this, "All items removed from inventory", Toast.LENGTH_SHORT).show();
                    loadInventory();
                })
                .setNegativeButton("No", null)
                .show();
    }
}
