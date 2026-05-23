package com.example.numad26sp_team11_practicemap.viewmodel;

import android.app.Application;

import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.example.numad26sp_team11_practicemap.model.ScoreBlock;
import com.example.numad26sp_team11_practicemap.repository.BlockRepository;

import java.util.List;

public class BlockViewModel extends AndroidViewModel {
    final private BlockRepository repository;

    public BlockViewModel(Application application) {
        super(application);
        repository = new BlockRepository(application);
    }

    public LiveData<List<ScoreBlock>> getBlocksForPage(int scoreId, int pageNumber) {
        return repository.getBlocksForPage(scoreId, pageNumber);
    }


    public void addBlock(ScoreBlock scoreBlock) {
        repository.addScoreBlock(scoreBlock);
    }

    public void deleteBlock(int blockId) {
        repository.deleteBlock(blockId);
    }

    public LiveData<Long> getNewBlockId() {
        return repository.getNewBlockId();
    }

    public void clearNewBlockId() {
        repository.clearNewBlockId();
    }

}
