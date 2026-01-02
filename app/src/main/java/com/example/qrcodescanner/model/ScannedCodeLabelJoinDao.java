package com.example.qrcodescanner.model;

import androidx.room.Dao;
import androidx.room.Insert;

@Dao
public interface ScannedCodeLabelJoinDao {
    @Insert
    void insert(ScannedCodeLabelJoin scannedCodeLabelJoin);
}
