package com.example.numad26sp_team11_practicemap.database;

import android.content.Context;

import androidx.room.AutoMigration;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import com.example.numad26sp_team11_practicemap.model.PdfScore;
import com.example.numad26sp_team11_practicemap.model.ScoreBlock;
import com.example.numad26sp_team11_practicemap.model.ScoreSection;

@Database(entities = {PdfScore.class, ScoreBlock.class, ScoreSection.class}, version = 7)
public abstract class AppDatabase extends RoomDatabase {

    private static volatile AppDatabase INSTANCE;

    public abstract PdfScoreDao pdfScoreDao();
    public abstract ScoreBlockDao scoreBlockDao();
    public abstract ScoreSectionDao scoreSectionDao();

    public static AppDatabase getDatabase(final Context context) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(
                            context.getApplicationContext(),
                            AppDatabase.class,
                            "app_database"
                    ).build();
                }
            }
        }
        return INSTANCE;
    }
}

