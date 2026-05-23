package com.example.numad26sp_team11_practicemap.model;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "score_blocks")
public class ScoreBlock {
    @PrimaryKey(autoGenerate = true)
    public int id;

    public int scoreId; // links to PdfScore

    public int sectionId; // links to Sections
    public int pageNumber;

    // coordinates of rectangle
    public float left;
    public float top;
    public float right;
    public float bottom;

    public ScoreBlock() {};

    // Pending block - sectionId will be assigned by Activity after Section is created
    public ScoreBlock(int scoreId, int pageNumber, float left, float top, float right, float bottom) {
        this.scoreId = scoreId;
        this.pageNumber = pageNumber;
        this.left = left;
        this.top = top;
        this.right = right;
        this.bottom = bottom;
    }

    public ScoreBlock(int scoreId, int pageNumber, int sectionId, float left, float top, float right, float bottom) {
        this.scoreId = scoreId;
        this.pageNumber = pageNumber;
        this.sectionId = sectionId;
        this.left = left;
        this.top = top;
        this.right = right;
        this.bottom = bottom;
    }


    @Override
    @NonNull
    public String toString() {
        return "Id: " + id + " - Page: " + pageNumber + " - Top" + top + " - Bottom" + bottom + "\n";
    }
}
