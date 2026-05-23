package com.example.numad26sp_team11_practicemap.repository;

import android.app.Application;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.numad26sp_team11_practicemap.database.AppDatabase;
import com.example.numad26sp_team11_practicemap.database.ScoreBlockDao;
import com.example.numad26sp_team11_practicemap.model.ScoreBlock;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class BlockRepository {
    private final ScoreBlockDao scoreBlockDao;
    private final MutableLiveData<Long> newBlockId = new MutableLiveData<>();
    private long insertedBlockId;

    Handler handler = new Handler(Looper.getMainLooper()) {
        @Override
        public void handleMessage(Message msg) {
            newBlockId.setValue(insertedBlockId);
        }
    };

    public BlockRepository(Application application) {
        AppDatabase db;
        db = AppDatabase.getDatabase(application);
        scoreBlockDao = db.scoreBlockDao();
    }

    public void addScoreBlock(ScoreBlock scoreBlock) {
        ExecutorService executor = Executors.newSingleThreadExecutor();
        executor.submit(() -> {
            long id = scoreBlockDao.addScoreBlock(scoreBlock);
            newBlockId.postValue(id);
        });
        executor.shutdown();
    }

    public void deleteBlock(int blockId) {
        ExecutorService executor = Executors.newSingleThreadExecutor();
        executor.submit(() -> scoreBlockDao.deleteBlock(blockId));
        executor.shutdown();
    }

    public LiveData<Long> getNewBlockId() {
        return newBlockId;
    }

    public void clearNewBlockId() {
        newBlockId.postValue(null);
    }

    public LiveData<List<ScoreBlock>> getBlocksForPage(int scoreId, int pageNumber) {
        return scoreBlockDao.getByScoreIdAndPage(scoreId, pageNumber);
    };

    public LiveData<List<ScoreBlock>> getBlocksForSection(int scoreId, int section) {
        return scoreBlockDao.getByScoreIdAndPage(scoreId, section);
    };

}
