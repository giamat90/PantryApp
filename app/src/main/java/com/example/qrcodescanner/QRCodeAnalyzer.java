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

public class QRCodeAnalyzer implements ImageAnalysis.Analyzer {
    
    public interface QRCodeListener {
        void onQRCodeDetected(String result);
    }

    private final QRCodeListener listener;
    private final BarcodeScanner scanner;
    private long lastAnalyzedTimestamp = 0L;

    public QRCodeAnalyzer(QRCodeListener listener) {
        this.listener = listener;
        BarcodeScannerOptions options = new BarcodeScannerOptions.Builder()
                .setBarcodeFormats(Barcode.FORMAT_QR_CODE)
                .build();
        this.scanner = BarcodeScanning.getClient(options);
    }

    @Override
    public void analyze(@NonNull ImageProxy image) {
        long currentTimestamp = System.currentTimeMillis();
        // Analyze at most once per second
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
                                    listener.onQRCodeDetected(rawValue);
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
