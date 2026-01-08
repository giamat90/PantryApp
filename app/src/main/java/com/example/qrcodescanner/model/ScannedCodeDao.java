package com.example.qrcodescanner.model;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Transaction;

import java.util.List;

@Dao
public interface ScannedCodeDao {
    @Query("SELECT * FROM scanned_codes")
    List<ScannedCode> getAll();

    @Insert
    long insert(ScannedCode scannedCode);

    @Query("SELECT * FROM scanned_codes WHERE code = :code LIMIT 1")
    ScannedCode findByCode(String code);

    @Query("SELECT * FROM scanned_codes WHERE id = :id LIMIT 1")
    ScannedCode findById(int id);

    @Delete
    void delete(ScannedCode scannedCode);

    @Query("UPDATE scanned_codes SET quantity = :quantity WHERE id = :id")
    void updateQuantity(int id, int quantity);

    @Transaction
    @Query("SELECT * FROM scanned_codes WHERE code = :code")
    ScannedCodeWithLabels getScannedCodeWithLabels(String code);

    @Transaction
    @Query("SELECT * FROM scanned_codes")
    List<ScannedCodeWithLabels> getAllScannedCodesWithLabels();
}
