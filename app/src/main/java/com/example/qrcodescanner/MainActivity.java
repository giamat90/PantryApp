package com.example.qrcodescanner;

import android.Manifest;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.util.SparseBooleanArray;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.camera.core.Camera;
import androidx.camera.core.CameraSelector;
import androidx.camera.core.ImageAnalysis;
import androidx.camera.core.Preview;
import androidx.camera.lifecycle.ProcessCameraProvider;
import androidx.camera.view.PreviewView;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.room.Room;
import com.example.qrcodescanner.model.AppDatabase;
import com.example.qrcodescanner.model.Label;
import com.example.qrcodescanner.model.ScannedCode;
import com.example.qrcodescanner.model.ScannedCodeLabelJoin;
import com.google.common.util.concurrent.ListenableFuture;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends AppCompatActivity {
    private static final int CAMERA_PERMISSION_REQUEST_CODE = 100;
    private PreviewView previewView;
    private ExecutorService cameraExecutor;
    private Camera camera;
    private AppDatabase db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        previewView = findViewById(R.id.previewView);
        cameraExecutor = Executors.newSingleThreadExecutor();

        db = Room.databaseBuilder(getApplicationContext(),
                AppDatabase.class, "database-name")
                .fallbackToDestructiveMigration()
                .allowMainThreadQueries().build();

        if (checkCameraPermission()) {
            startCamera();
        } else {
            requestCameraPermission();
        }
    }

    private boolean checkCameraPermission() {
        return ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                == PackageManager.PERMISSION_GRANTED;
    }

    private void requestCameraPermission() {
        ActivityCompat.requestPermissions(this,
                new String[]{Manifest.permission.CAMERA},
                CAMERA_PERMISSION_REQUEST_CODE);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                          @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == CAMERA_PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                startCamera();
            } else {
                Toast.makeText(this, "Camera permission is required to scan codes",
                        Toast.LENGTH_LONG).show();
                finish();
            }
        }
    }

    private void startCamera() {
        ListenableFuture<ProcessCameraProvider> cameraProviderFuture =
                ProcessCameraProvider.getInstance(this);

        cameraProviderFuture.addListener(() -> {
            try {
                ProcessCameraProvider cameraProvider = cameraProviderFuture.get();
                bindCameraPreview(cameraProvider);
            } catch (ExecutionException | InterruptedException e) {
                Toast.makeText(this, "Error starting camera: " + e.getMessage(),
                        Toast.LENGTH_SHORT).show();
            }
        }, ContextCompat.getMainExecutor(this));
    }

    private void bindCameraPreview(ProcessCameraProvider cameraProvider) {
        Preview preview = new Preview.Builder().build();
        CameraSelector cameraSelector = new CameraSelector.Builder()
                .requireLensFacing(CameraSelector.LENS_FACING_BACK)
                .build();

        preview.setSurfaceProvider(previewView.getSurfaceProvider());

        ImageAnalysis imageAnalysis = new ImageAnalysis.Builder()
                .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                .build();

        CodeScannerAnalyzer codeScannerAnalyzer = new CodeScannerAnalyzer(result -> {
            runOnUiThread(() -> {
                ScannedCode existingCode = db.scannedCodeDao().findByCode(result);
                if (existingCode == null) {
                    showAddLabelDialog(result);
                } else {
                    Intent intent = new Intent(MainActivity.this, ResultActivity.class);
                    intent.putExtra(ResultActivity.EXTRA_RESULT, result);
                    startActivity(intent);
                    finish();
                }
            });
        });

        imageAnalysis.setAnalyzer(cameraExecutor, codeScannerAnalyzer);

        cameraProvider.unbindAll();
        camera = cameraProvider.bindToLifecycle(this, cameraSelector, preview, imageAnalysis);
    }

    private void showAddLabelDialog(String code) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Add Details");

        View view = LayoutInflater.from(this).inflate(R.layout.dialog_add_label, null);
        builder.setView(view);

        final EditText quantityEditText = view.findViewById(R.id.quantity_edittext);
        final ListView labelListView = view.findViewById(R.id.label_listview);
        final Button addLabelButton = view.findViewById(R.id.add_label_button);

        List<Label> allLabels = db.labelDao().getAll();
        List<String> labelNames = new ArrayList<>();
        for (Label label : allLabels) {
            labelNames.add(label.label);
        }
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_multiple_choice, labelNames);
        labelListView.setAdapter(adapter);
        labelListView.setChoiceMode(ListView.CHOICE_MODE_MULTIPLE);

        addLabelButton.setOnClickListener(v -> showAddNewLabelDialog(code));

        builder.setPositiveButton("Save", (dialog, which) -> {
            String quantityStr = quantityEditText.getText().toString();
            int quantity = 1;
            if (!quantityStr.isEmpty()) {
                quantity = Integer.parseInt(quantityStr);
            }

            SparseBooleanArray checked = labelListView.getCheckedItemPositions();
            List<String> selectedLabels = new ArrayList<>();
            for (int i = 0; i < adapter.getCount(); i++) {
                if (checked.get(i)) {
                    selectedLabels.add(adapter.getItem(i));
                }
            }
            saveScannedCode(code, selectedLabels, quantity);
        });

        builder.setNegativeButton("Cancel", (dialog, which) -> {
            dialog.cancel();
            finish();
        });

        builder.show();
    }

    private void showAddNewLabelDialog(String code) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Add New Label");

        View view = LayoutInflater.from(this).inflate(R.layout.dialog_new_label, null);
        builder.setView(view);

        final EditText newLabelEditText = view.findViewById(R.id.new_label_edittext);

        builder.setPositiveButton("Save", (dialog, which) -> {
            String newLabel = newLabelEditText.getText().toString();
            if (!newLabel.isEmpty()) {
                Label existingLabel = db.labelDao().findByLabel(newLabel);
                if (existingLabel == null) {
                    Label label = new Label();
                    label.label = newLabel;
                    db.labelDao().insert(label);
                }
                showAddLabelDialog(code);
            }
        });

        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.cancel());

        builder.show();
    }

    private void saveScannedCode(String code, List<String> labels, int quantity) {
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

        Intent intent = new Intent(MainActivity.this, ResultActivity.class);
        intent.putExtra(ResultActivity.EXTRA_RESULT, code);
        startActivity(intent);
        finish();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        cameraExecutor.shutdown();
    }
}
