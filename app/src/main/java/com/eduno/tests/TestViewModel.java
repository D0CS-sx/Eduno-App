package com.eduno.tests;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import java.util.List;

public class TestViewModel extends ViewModel {

    private final TestRepository testRepository;
    private final AIService aiService;

    private final MutableLiveData<List<String>> notesLiveData = new MutableLiveData<>();

    public TestViewModel(TestRepository testRepository) {
        this.testRepository = testRepository;
        this.aiService = new AIService();
        loadNotes();
    }

    private void loadNotes() {
        testRepository.loadNotes(notes -> notesLiveData.postValue(notes));
    }

    public LiveData<List<String>> getNotes() {
        return notesLiveData;
    }

    // Generate test via AIService
    public String generateTest(List<String> selectedNotes, int totalMarks, String teacherName, String studentName) {
        return aiService.generateTestContent(selectedNotes, totalMarks, teacherName, studentName);
    }
}

