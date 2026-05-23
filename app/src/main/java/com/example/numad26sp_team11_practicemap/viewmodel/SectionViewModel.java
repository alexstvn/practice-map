package com.example.numad26sp_team11_practicemap.viewmodel;

import android.app.Application;

import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.example.numad26sp_team11_practicemap.model.ScoreSection;
import com.example.numad26sp_team11_practicemap.repository.SectionRepository;

import java.util.List;

public class SectionViewModel extends AndroidViewModel {
    final private SectionRepository repository;

    public SectionViewModel(Application application) {
        super(application);
        repository = new SectionRepository(application);
    }

    public LiveData<Long> getNewSectionId() {
        return repository.getNewSectionId();
    }

    public LiveData<ScoreSection> getSectionById(int sectionId) {
        return repository.getSectionById(sectionId);
    }

    public LiveData<List<ScoreSection>> getSectionsForScore(int scoreId) {
        return repository.getSectionsForScore(scoreId);
    }

    public void updateSection(ScoreSection section) {
        repository.updateSection(section);
    }

    public void markAllPracticed(int scoreId, String date) {
        repository.markAllPracticed(scoreId, date);
    }

    public void clearNewSectionId() {
        repository.clearNewSectionId();
    }

    public void addSection(ScoreSection section) {
        repository.addScoreSection(section);
    }

    public void deleteSection(int sectionId) {
        repository.deleteSection(sectionId);
    }

    public void deleteEmptySections(int scoreId) {
        repository.deleteEmptySections(scoreId);
    }

}
