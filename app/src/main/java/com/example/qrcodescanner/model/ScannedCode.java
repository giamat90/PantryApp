package com.example.qrcodescanner.model;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "scanned_codes")
public class ScannedCode {
    @PrimaryKey(autoGenerate = true)
    public int id;
    public String code;
    public int quantity;
}
