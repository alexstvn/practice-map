package com.example.numad26sp_team11_practicemap.database;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import com.example.numad26sp_team11_practicemap.model.ScoreBlock;

import java.util.List;

@Dao
public interface ScoreBlockDao {

    @Query("SELECT * FROM score_blocks WHERE scoreId = :scoreId")
    LiveData<List<ScoreBlock>> getByScoreId(int scoreId);

    @Query("SELECT * FROM score_blocks WHERE scoreId = :scoreId AND pageNumber = :pageNumber")
    LiveData<List<ScoreBlock>> getByScoreIdAndPage(int scoreId, int pageNumber);

    @Query("SELECT * FROM score_blocks WHERE id = :blockId")
    ScoreBlock getBlockById(int blockId);

    @Query("SELECT * FROM score_blocks WHERE scoreId = :scoreId AND sectionId = :sectionId")
    LiveData<List<ScoreBlock>> getBlocksForSection(int scoreId, int sectionId);

    @Insert
    long addScoreBlock(ScoreBlock scoreBlock);

    @Query("DELETE FROM score_blocks WHERE id = :blockId")
    void deleteBlock(int blockId);

    @Query("DELETE FROM score_blocks WHERE scoreId = :scoreId")
    void deleteAllBlocksForScore(int scoreId);
}