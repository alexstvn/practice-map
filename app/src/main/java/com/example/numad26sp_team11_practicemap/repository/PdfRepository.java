package com.example.numad26sp_team11_practicemap.repository;

import android.app.Application;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.numad26sp_team11_practicemap.database.AppDatabase;
import com.example.numad26sp_team11_practicemap.database.PdfScoreDao;
import com.example.numad26sp_team11_practicemap.database.ScoreBlockDao;
import com.example.numad26sp_team11_practicemap.database.ScoreSectionDao;
import com.example.numad26sp_team11_practicemap.model.PdfScore;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class PdfRepository {

    private final LiveData<List<PdfScore>> allScores;
    private final MutableLiveData<Long> newScoreId = new MutableLiveData<>();
    private PdfScoreDao pdfScoreDao;
    private ScoreBlockDao scoreBlockDao;
    private ScoreSectionDao scoreSectionDao;
    private long insertedId;

    Handler handler = new Handler(Looper.getMainLooper()) {
        @Override
        public void handleMessage(Message msg) {
            newScoreId.setValue(insertedId);
        }
    };

    public PdfRepository(Application application) {
        AppDatabase db = AppDatabase.getDatabase(application);
        pdfScoreDao = db.pdfScoreDao();
        scoreBlockDao = db.scoreBlockDao();
        scoreSectionDao = db.scoreSectionDao();
        allScores = pdfScoreDao.getAllScores();
    }

    public LiveData<List<PdfScore>> getAllScores() {
        return allScores;
    }

    public LiveData<Long> getNewScoreId() {
        return newScoreId;
    }

    public LiveData<PdfScore> getScoreById(int scoreId) {
        return pdfScoreDao.getScoreById(scoreId);
    }

    public void addPdfScore(PdfScore pdfScore) {
        ExecutorService executor = Executors.newSingleThreadExecutor();
        executor.submit(() -> {
            insertedId = pdfScoreDao.addPdfScore(pdfScore);
            handler.sendEmptyMessage(0);
        });
        executor.shutdown();
    }

    public void deleteScoreWithData(int scoreId) {
        ExecutorService executor = Executors.newSingleThreadExecutor();
        executor.submit(() -> {
            scoreBlockDao.deleteAllBlocksForScore(scoreId);
            scoreSectionDao.deleteAllSectionsForScore(scoreId);
            pdfScoreDao.deleteScore(scoreId);
        });
        executor.shutdown();
    }

    public void updatePdfScore(PdfScore pdfScore) {
        ExecutorService executor = Executors.newSingleThreadExecutor();
        executor.submit(() -> {
            pdfScoreDao.updatePdfScore(pdfScore);
        });
        executor.shutdown();
    }

}