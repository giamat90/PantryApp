package com.example.qrcodescanner.model;

import androidx.room.Embedded;
import androidx.room.Junction;
import androidx.room.Relation;

import java.util.List;

public class ScannedCodeWithLabels {
    @Embedded
    public ScannedCode scannedCode;

    @Relation(
            parentColumn = "id",
            entity = Label.class,
            entityColumn = "id",
            associateBy = @Junction(
                    value = ScannedCodeLabelJoin.class,
                    parentColumn = "scannedCodeId",
                    entityColumn = "labelId"
            )
    )
    public List<Label> labels;
}
