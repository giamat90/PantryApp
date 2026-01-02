package com.example.qrcodescanner.model;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

@Dao
public interface LabelDao {
    @Query("SELECT * FROM labels")
    List<Label> getAll();

    @Insert
    void insert(Label label);

    @Query("SELECT * FROM labels WHERE label = :label LIMIT 1")
    Label findByLabel(String label);
}
