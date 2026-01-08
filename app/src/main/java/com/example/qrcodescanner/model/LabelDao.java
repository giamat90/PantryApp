package com.example.qrcodescanner.model;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

@Dao
public interface LabelDao {
    @Query("SELECT * FROM labels")
    List<Label> getAll();

    @Query("SELECT * FROM labels WHERE parentId IS NULL ORDER BY label ASC")
    List<Label> getAllSuperlabels();

    @Query("SELECT * FROM labels WHERE parentId = :parentId ORDER BY label ASC")
    List<Label> getSublabels(int parentId);

    @Insert
    long insert(Label label);

    @Query("SELECT * FROM labels WHERE label = :label LIMIT 1")
    Label findByLabel(String label);

    @Query("SELECT * FROM labels WHERE label = :label AND parentId = :parentId LIMIT 1")
    Label findByLabelAndParent(String label, Integer parentId);

    @Query("SELECT * FROM labels WHERE label = :label AND parentId IS NULL LIMIT 1")
    Label findSuperlabelByLabel(String label);

    @Query("SELECT * FROM labels WHERE id = :id LIMIT 1")
    Label findById(int id);

    @Query("SELECT * FROM labels WHERE parentId = :labelId")
    List<Label> getChildLabels(int labelId);

    @Delete
    void delete(Label label);
}
