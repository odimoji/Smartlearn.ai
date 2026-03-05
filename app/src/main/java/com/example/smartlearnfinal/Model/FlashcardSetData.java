package com.example.smartlearnfinal.Model;

public class FlashcardSetData {
    private String flashcardSetId;
    private String title;
    private String description;

    public FlashcardSetData(String flashcardSetId, String title, String description) {
        this.flashcardSetId = flashcardSetId;
        this.title = title;
        this.description = description;
    }

    public String getFlashcardSetId() { return flashcardSetId; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
}
