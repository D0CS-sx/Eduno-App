package com.eduno.model;

import android.os.Parcel;
import android.os.Parcelable;

import java.util.ArrayList;
import java.util.List;

public class Question implements Parcelable {
    private String questionText;
    private List<String> options;
    private int correctAnswerIndex;
    private String explanation;

    public Question() {
        // Default constructor
    }

    public Question(String questionText, List<String> options, int correctAnswerIndex, String explanation) {
        this.questionText = questionText;
        this.options = options;
        this.correctAnswerIndex = correctAnswerIndex;
        this.explanation = explanation;
    }

    protected Question(Parcel in) {
        questionText = in.readString();
        options = in.createStringArrayList();
        correctAnswerIndex = in.readInt();
        explanation = in.readString();
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(questionText);
        dest.writeStringList(options);
        dest.writeInt(correctAnswerIndex);
        dest.writeString(explanation);
    }

    @Override
    public int describeContents() {
        return 0;
    }

    public static final Creator<Question> CREATOR = new Creator<Question>() {
        @Override
        public Question createFromParcel(Parcel in) {
            return new Question(in);
        }

        @Override
        public Question[] newArray(int size) {
            return new Question[size];
        }
    };

    // Getters and setters
    public String getQuestionText() {
        return questionText;
    }

    public void setQuestionText(String questionText) {
        this.questionText = questionText;
    }

    public List<String> getOptions() {
        return options;
    }

    public void setOptions(List<String> options) {
        this.options = options;
    }

    public int getCorrectAnswerIndex() {
        return correctAnswerIndex;
    }

    public void setCorrectAnswerIndex(int correctAnswerIndex) {
        this.correctAnswerIndex = correctAnswerIndex;
    }

    public String getExplanation() {
        return explanation;
    }

    public void setExplanation(String explanation) {
        this.explanation = explanation;
    }

    // Helper method to check if answer is correct
    public boolean isAnswerCorrect(int selectedIndex) {
        return selectedIndex == correctAnswerIndex;
    }

    // Helper method to get correct answer text
    public String getCorrectAnswerText() {
        if (options != null && correctAnswerIndex >= 0 && correctAnswerIndex < options.size()) {
            return options.get(correctAnswerIndex);
        }
        return "";
    }

    // Helper method to validate question
    public boolean isValid() {
        return questionText != null &&
                !questionText.isEmpty() &&
                options != null &&
                !options.isEmpty() &&
                correctAnswerIndex >= 0 &&
                correctAnswerIndex < options.size();
    }

    @Override
    public String toString() {
        return "Question{" +
                "questionText='" + questionText + '\'' +
                ", options=" + options +
                ", correctAnswerIndex=" + correctAnswerIndex +
                ", explanation='" + explanation + '\'' +
                '}';
    }
}