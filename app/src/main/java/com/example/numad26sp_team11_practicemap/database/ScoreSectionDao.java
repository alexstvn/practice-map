package com.example.numad26sp_team11_practicemap.database;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.example.numad26sp_team11_practicemap.model.ScoreSection;

import java.util.List;

@Dao
public interface ScoreSectionDao {

    @Query("SELECT * FROM score_sections WHERE scoreId = :scoreId")
    LiveData<List<ScoreSection>> getByScoreId(int scoreId);

    @Query("SELECT * FROM score_sections WHERE id = :sectionId")
    LiveData<ScoreSection> getSectionById(int sectionId);

    @Query("UPDATE score_sections SET lastPracticedDate = :date WHERE scoreId = :scoreId AND isCompleted = 0")
    void markAllPracticed(int scoreId, String date);

    @Insert
    long addSection(ScoreSection scoreBlock);

    @Update
    void updateSection(ScoreSection section);

    @Query("DELETE FROM score_sections WHERE id = :sectionId")
    void deleteSection(int sectionId);

    @Query("DELETE FROM score_sections WHERE scoreId = :scoreId")
    void deleteAllSectionsForScore(int scoreId);

    @Query("DELETE FROM score_sections WHERE scoreId = :scoreId AND id NOT IN (SELECT DISTINCT sectionId FROM score_blocks WHERE scoreId = :scoreId)")
    void deleteEmptySections(int scoreId);
}
