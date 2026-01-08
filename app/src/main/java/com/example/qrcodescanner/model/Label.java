package com.example.qrcodescanner.model;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(tableName = "labels",
        foreignKeys = @ForeignKey(
                entity = Label.class,
                parentColumns = "id",
                childColumns = "parentId",
                onDelete = ForeignKey.CASCADE
        ),
        indices = {@Index("parentId")})
public class Label {
    @PrimaryKey(autoGenerate = true)
    public int id;
    public String label;
    public Integer parentId; // null for superlabels, id of parent for sublabels
}
