package com.example.qrcodescanner.model;

import androidx.room.Database;
import androidx.room.RoomDatabase;

@Database(entities = {ScannedCode.class, Label.class, ScannedCodeLabelJoin.class}, version = 6, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {
    public abstract ScannedCodeDao scannedCodeDao();
    public abstract LabelDao labelDao();
    public abstract ScannedCodeLabelJoinDao scannedCodeLabelJoinDao();
}
