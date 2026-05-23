package com.example.numad26sp_team11_practicemap.viewmodel;

import android.app.Application;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.example.numad26sp_team11_practicemap.model.PdfScore;
import com.example.numad26sp_team11_practicemap.repository.PdfRepository;

import java.util.List;

public class PdfScoreViewModel extends AndroidViewModel {
    // TODO: Implement ViewModel following Chapter 67
    final private PdfRepository repository;
    final private LiveData<List<PdfScore>> allScores;

    // The constructor creates a repository instance and uses it
    // to get references to the results/live data objects for the UI
    public PdfScoreViewModel (Application application) {
        super(application);
        repository = new PdfRepository(application);
        allScores = repository.getAllScores();
    }

    public LiveData <List<PdfScore>> getAllScores() {
        return allScores;
    }

    public LiveData<Long> getNewScoreId() {
        return repository.getNewScoreId();
    }

    public LiveData<PdfScore> getScoreById(int scoreId) {
        return repository.getScoreById(scoreId);
    }

    public void insertScore(PdfScore score) {
        repository.addPdfScore(score);
    }

    public void deleteScoreWithData(int scoreId) {
        repository.deleteScoreWithData(scoreId);
    }

    public void updatePdfScore(PdfScore pdfScore) {
        repository.updatePdfScore(pdfScore);
    }

}