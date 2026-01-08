package com.example.qrcodescanner.model;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import java.util.List;

@Dao
public interface ScannedCodeLabelJoinDao {
    @Insert
    void insert(ScannedCodeLabelJoin scannedCodeLabelJoin);

    @Query("SELECT scannedCodeId FROM scanned_code_label_join WHERE labelId = :labelId")
    List<Integer> getScannedCodeIdsForLabel(int labelId);

    @Query("SELECT COUNT(*) FROM scanned_code_label_join WHERE scannedCodeId = :scannedCodeId")
    int getLabelCountForScannedCode(int scannedCodeId);
}
