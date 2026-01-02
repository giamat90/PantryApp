package com.example.qrcodescanner;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.room.Room;
import com.example.qrcodescanner.model.AppDatabase;
import com.example.qrcodescanner.model.Label;
import com.example.qrcodescanner.model.ScannedCodeWithLabels;
import java.util.ArrayList;
import java.util.List;

public class InventoryActivity extends AppCompatActivity {

    private AppDatabase db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_inventory);

        db = Room.databaseBuilder(getApplicationContext(),
                AppDatabase.class, "database-name")
                .fallbackToDestructiveMigration()
                .allowMainThreadQueries().build();

        ListView inventoryListView = findViewById(R.id.inventory_listview);

        List<ScannedCodeWithLabels> allScannedCodes = db.scannedCodeDao().getAllScannedCodesWithLabels();
        List<String> inventoryItems = new ArrayList<>();
        for (ScannedCodeWithLabels codeWithLabels : allScannedCodes) {
            StringBuilder itemString = new StringBuilder();
            itemString.append(codeWithLabels.scannedCode.code).append(" - ");
            for (Label label : codeWithLabels.labels) {
                itemString.append(label.label).append(", ");
            }
            inventoryItems.add(itemString.toString());
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, inventoryItems);
        inventoryListView.setAdapter(adapter);
    }
}
