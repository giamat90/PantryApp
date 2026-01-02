package com.example.qrcodescanner.model;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "labels")
public class Label {
    @PrimaryKey(autoGenerate = true)
    public int id;
    public String label;
}
