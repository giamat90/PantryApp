package com.example.qrcodescanner.model;

import androidx.room.Entity;
import androidx.room.ForeignKey;

@Entity(tableName = "scanned_code_label_join",
        primaryKeys = {"scannedCodeId", "labelId"},
        foreignKeys = {
                @ForeignKey(entity = ScannedCode.class,
                        parentColumns = "id",
                        childColumns = "scannedCodeId"),
                @ForeignKey(entity = Label.class,
                        parentColumns = "id",
                        childColumns = "labelId")
        })
public class ScannedCodeLabelJoin {
    public int scannedCodeId;
    public int labelId;
}
