package com.eduno.tests;

import java.util.List;

public class AIService {

    /**
     * Generate test content from selected notes/topics
     *
     * @param selectedNotes List of selected note titles
     * @param totalMarks Total marks for the test
     * @param teacherName Teacher's name
     * @param studentName Optional student name (can leave blank)
     * @return Formatted test content as a String
     */
    public String generateTestContent(List<String> selectedNotes, int totalMarks, String teacherName, String studentName) {
        StringBuilder sb = new StringBuilder();

        sb.append("Teacher: ").append(teacherName).append("\n");
        if (studentName != null && !studentName.isEmpty()) {
            sb.append("Student: ").append(studentName).append("\n");
        }
        sb.append("Total Marks: ").append(totalMarks).append("\n\n");

        // Add questions
        int questionNumber = 1;
        for (String note : selectedNotes) {
            sb.append("Question ").append(questionNumber).append(": ").append(note).append("\n");
            questionNumber++;
        }

        return sb.toString();
    }
}

