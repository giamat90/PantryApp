package com.example.qrcodescanner;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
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
import java.util.List;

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

        TextView codeTextView = findViewById(R.id.code_textview);
        ListView labelsListView = findViewById(R.id.labels_listview);
        Button removeButton = findViewById(R.id.remove_button);

        String result = getIntent().getStringExtra(EXTRA_RESULT);
        codeTextView.setText(result);

        ScannedCodeWithLabels scannedCodeWithLabels = db.scannedCodeDao().getScannedCodeWithLabels(result);
        List<String> labelNames = new ArrayList<>();
        if (scannedCodeWithLabels != null) {
            for (Label label : scannedCodeWithLabels.labels) {
                labelNames.add(label.label);
            }
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, labelNames);
        labelsListView.setAdapter(adapter);

        removeButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ScannedCode scannedCode = db.scannedCodeDao().findByCode(result);
                if (scannedCode != null) {
                    db.scannedCodeDao().delete(scannedCode);
                }
                startActivity(new Intent(ResultActivity.this, StartActivity.class));
                finish();
            }
        });
    }
}
