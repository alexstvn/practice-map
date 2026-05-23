package com.example.numad26sp_team11_practicemap.database;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import androidx.lifecycle.LiveData;
import androidx.room.Update;

import com.example.numad26sp_team11_practicemap.model.PdfScore;

import java.util.List;


@Dao
public interface PdfScoreDao {

    @Query("SELECT * FROM scores")
    LiveData<List<PdfScore>> getAllScores();

    @Query("SELECT * FROM scores WHERE id = :scoreId")
    LiveData<PdfScore> getScoreById(int scoreId);

    @Insert
    long addPdfScore(PdfScore pdfScore);

    @Update
    void updatePdfScore(PdfScore pdfScore);

    @Query("DELETE FROM scores WHERE id = :scoreId")
    void deleteScore(int scoreId);
}
