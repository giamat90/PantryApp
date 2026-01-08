package com.example.qrcodescanner.model;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;

@Entity(tableName = "scanned_code_label_join",
        primaryKeys = {"scannedCodeId", "labelId"},
        foreignKeys = {
                @ForeignKey(entity = ScannedCode.class,
                        parentColumns = "id",
                        childColumns = "scannedCodeId",
                        onDelete = ForeignKey.CASCADE),
                @ForeignKey(entity = Label.class,
                        parentColumns = "id",
                        childColumns = "labelId",
                        onDelete = ForeignKey.CASCADE)
        },
        indices = {@Index("labelId"), @Index("scannedCodeId")})
public class ScannedCodeLabelJoin {
    public int scannedCodeId;
    public int labelId;
}
