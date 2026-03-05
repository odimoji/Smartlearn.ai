package com.example.smartlearnfinal.Model;

public class Flashcard {
    private String flashcardId;  // 🔹 Unique ID for Firestore
    private String flashcardSetId;  // 🔹 Links flashcard to its set
    private String question;
    private String answer;
    private Boolean isFlipped = false;

    // 🔹 Constructor for Firestore retrieval
    public Flashcard(String flashcardId, String flashcardSetId, String question, String answer) {
        this.flashcardId = flashcardId;
        this.flashcardSetId = flashcardSetId;
        this.question = question;
        this.answer = answer;
    }

    // 🔹 Old Constructor (for temporary creation before saving)
    public Flashcard(String question, String answer) {
        this.question = question;
        this.answer = answer;
    }

    public String getFlashcardId() { return flashcardId; }
    public String getFlashcardSetId() { return flashcardSetId; }
    public String getQuestion() { return question; }
    public String getAnswer() { return answer; }
    public Boolean isFlipped() { return isFlipped; }
    public void flip() { isFlipped = !isFlipped; }
}
