package com.example.smartlearnfinal.Model;

import java.io.Serializable;
import java.util.List;

public class Quiz implements Serializable {

    private String quizId;
    private String quizTitle;
    private String quizInfo;
    private String quizImageUrl;
    private List<String> questions;
    private List<List<String>> options;  // List of lists for multiple options for each question
    private List<String> answers;

    public Quiz(String quizId, String quizTitle, String quizInfo, String quizImageUrl,
                List<String> questions, List<List<String>> options, List<String> answers) {

        this.quizId = quizId;
        this.quizTitle = quizTitle;
        this.quizInfo = quizInfo;
        this.quizImageUrl = quizImageUrl;
        this.questions = questions;
        this.options = options;
        this.answers = answers;
    }

    public String getQuizId() {
        return quizId;
    }

    public String getQuizTitle() {
        return quizTitle;
    }

    public String getQuizInfo() {
        return quizInfo;
    }

    public String getQuizImageUrl() {
        return quizImageUrl;
    }

    public List<String> getQuestions() {
        return questions;
    }

    public List<List<String>> getOptions() {
        return options;
    }

    public List<String> getAnswers() {
        return answers;
    }
}
