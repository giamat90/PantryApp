package com.example.qrcodescanner;

import android.annotation.SuppressLint;
import androidx.annotation.NonNull;
import androidx.camera.core.ImageAnalysis;
import androidx.camera.core.ImageProxy;
import com.google.mlkit.vision.barcode.BarcodeScanner;
import com.google.mlkit.vision.barcode.BarcodeScannerOptions;
import com.google.mlkit.vision.barcode.BarcodeScanning;
import com.google.mlkit.vision.barcode.common.Barcode;
import com.google.mlkit.vision.common.InputImage;

public class CodeScannerAnalyzer implements ImageAnalysis.Analyzer {

    public interface CodeListener {
        void onCodeDetected(String result);
    }

    private final CodeListener listener;
    private final BarcodeScanner scanner;
    private long lastAnalyzedTimestamp = 0L;

    public CodeScannerAnalyzer(CodeListener listener) {
        this.listener = listener;
        BarcodeScannerOptions options = new BarcodeScannerOptions.Builder()
                .setBarcodeFormats(Barcode.FORMAT_ALL_FORMATS)
                .build();
        this.scanner = BarcodeScanning.getClient(options);
    }

    @Override
    public void analyze(@NonNull ImageProxy image) {
        long currentTimestamp = System.currentTimeMillis();
        if (currentTimestamp - lastAnalyzedTimestamp >= 1000) {
            @SuppressLint("UnsafeOptInUsageError")
            android.media.Image mediaImage = image.getImage();

            if (mediaImage != null) {
                InputImage inputImage = InputImage.fromMediaImage(
                        mediaImage,
                        image.getImageInfo().getRotationDegrees()
                );

                scanner.process(inputImage)
                        .addOnSuccessListener(barcodes -> {
                            for (Barcode barcode : barcodes) {
                                String rawValue = barcode.getRawValue();
                                if (rawValue != null) {
                                    listener.onCodeDetected(rawValue);
                                }
                            }
                        })
                        .addOnFailureListener(e -> {
                            // Handle error
                        })
                        .addOnCompleteListener(task -> image.close());

                lastAnalyzedTimestamp = currentTimestamp;
            } else {
                image.close();
            }
        } else {
            image.close();
        }
    }
}
