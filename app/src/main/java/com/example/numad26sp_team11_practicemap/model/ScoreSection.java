package com.example.numad26sp_team11_practicemap.model;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

/**
 * A ScoreSection is a section that may or may not contain multiple score blocks (for multi-lines/repeated passages)
 * such that it is considered one unit when practicing.
 * It calculates the color of the blocks based on frequency of practice.
 */
@Entity(tableName = "score_sections")
public class ScoreSection {
    @PrimaryKey(autoGenerate = true)
    public int id;

    public int scoreId;

    public Integer practiceInterval; // null means "use score default"

    public String lastPracticedDate; // null = not practiced yet
    public boolean isCompleted = false;
    public String notes;

    public ScoreSection() {};

    public ScoreSection(int scoreId) {
        this.scoreId = scoreId;
    }

    public ScoreSection(int scoreId, Integer practiceInterval) {
        this.scoreId = scoreId;
        this.practiceInterval = practiceInterval;
    }

    @Override
    @NonNull
    public String toString() {
        return "Id: " + id + " - Score Id: " + scoreId + " - Practice Frequency: " + practiceInterval;
    }
}
