package com.example.numad26sp_team11_practicemap.repository;

import android.app.Application;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.numad26sp_team11_practicemap.database.AppDatabase;
import com.example.numad26sp_team11_practicemap.database.ScoreSectionDao;
import com.example.numad26sp_team11_practicemap.model.ScoreSection;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class SectionRepository {
    private final ScoreSectionDao scoreSectionDao;
    private final MutableLiveData<Long> newSectionId = new MutableLiveData<>();
    private long insertedId;

    Handler handler = new Handler(Looper.getMainLooper()) {
        @Override
        public void handleMessage(Message msg) {
            newSectionId.setValue(insertedId);
        }
    };

    public SectionRepository(Application application) {
        AppDatabase db = AppDatabase.getDatabase(application);
        scoreSectionDao = db.scoreSectionDao();
    }

    public void addScoreSection(ScoreSection section) {
        ExecutorService executor = Executors.newSingleThreadExecutor();
        executor.submit(() -> {
            insertedId = scoreSectionDao.addSection(section);
            handler.sendEmptyMessage(0);
        });
        executor.shutdown();
    }

    public LiveData<ScoreSection> getSectionById(int sectionId) {
        return scoreSectionDao.getSectionById(sectionId);
    }

    public LiveData<List<ScoreSection>> getSectionsForScore(int scoreId) {
        return scoreSectionDao.getByScoreId(scoreId);
    }


    public LiveData<Long> getNewSectionId() {
        return newSectionId;
    }

    public void updateSection(ScoreSection section) {
        ExecutorService executor = Executors.newSingleThreadExecutor();
        executor.submit(() -> scoreSectionDao.updateSection(section));
        executor.shutdown();
    }

    public void markAllPracticed(int scoreId, String date) {
        ExecutorService executor = Executors.newSingleThreadExecutor();
        executor.submit(() -> scoreSectionDao.markAllPracticed(scoreId, date));
        executor.shutdown();
    }

    public void clearNewSectionId() {
        newSectionId.postValue(null);
    }

    public void deleteSection(int sectionId) {
        ExecutorService executor = Executors.newSingleThreadExecutor();
        executor.submit(() -> scoreSectionDao.deleteSection(sectionId));
        executor.shutdown();
    }

    public void deleteEmptySections(int scoreId) {
        ExecutorService executor = Executors.newSingleThreadExecutor();
        executor.submit(() -> scoreSectionDao.deleteEmptySections(scoreId));
        executor.shutdown();
    }
}
