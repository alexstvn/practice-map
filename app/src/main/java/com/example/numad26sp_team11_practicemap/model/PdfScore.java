package com.example.numad26sp_team11_practicemap.model;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

import java.io.Serializable;

@Entity(tableName = "scores")
public class PdfScore implements Serializable {
    @PrimaryKey(autoGenerate = true)
    public int id;

    public String scoreName;

    public int practiceInterval;

    public String fileUri;

    public PdfScore() {};

    public PdfScore(@NonNull String scoreName, int practiceInterval, @NonNull String fileUri) {
        this.scoreName = scoreName;
        this.practiceInterval = practiceInterval;
        this.fileUri = fileUri;
    }

    @Override
    @NonNull
    public String toString() {
        return "Id: " + id + " - Name: " + scoreName + " - PracticeInterval: " + practiceInterval + " - Uri: " + fileUri + "\n";
    }
}