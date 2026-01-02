package com.example.qrcodescanner;

import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class ResultActivity extends AppCompatActivity {

    public static final String EXTRA_RESULT = "com.example.qrcodescanner.RESULT";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_result);

        TextView resultTextView = findViewById(R.id.result_textview);
        String result = getIntent().getStringExtra(EXTRA_RESULT);
        resultTextView.setText(result);
    }
}
