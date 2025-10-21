package com.eduno.tests;

import android.app.AlertDialog;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.graphics.pdf.PdfDocument;
import android.os.Bundle;
import android.os.Environment;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.eduno.R;

import java.io.File;
import java.io.FileOutputStream;
import java.io.FileWriter;
import java.util.ArrayList;
import java.util.List;

public class TestActivity extends AppCompatActivity {

    private Spinner marksSpinner;
    private ListView notesListView;
    private Button generateTestBtn;

    private TestViewModel testViewModel;
    private ArrayAdapter<String> notesAdapter;
    private List<String> notesList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_test);

        // UI references
        marksSpinner = findViewById(R.id.marksSpinner);
        notesListView = findViewById(R.id.notesListView);
        generateTestBtn = findViewById(R.id.generateTestBtn);

        // Initialize ViewModel
        testViewModel = new TestViewModel(new TestRepository(this));

        // Observe notes list
        testViewModel.getNotes().observe(this, notes -> {
            notesList.clear();
            notesList.addAll(notes);
            notesAdapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_multiple_choice, notesList);
            notesListView.setAdapter(notesAdapter);
            notesListView.setChoiceMode(ListView.CHOICE_MODE_MULTIPLE);
        });

        // Button click
        generateTestBtn.setOnClickListener(v -> generateTest());
    }

    // -------------------------------
    // Generate Test + Choose PDF/Word
    // -------------------------------
    private void generateTest() {
        List<String> selectedNotes = new ArrayList<>();
        for (int i = 0; i < notesListView.getCount(); i++) {
            if (notesListView.isItemChecked(i)) {
                selectedNotes.add(notesListView.getItemAtPosition(i).toString());
            }
        }

        if (selectedNotes.isEmpty()) {
            Toast.makeText(this, "Select at least one note/topic", Toast.LENGTH_SHORT).show();
            return;
        }

        // Get total marks
        String marksString = marksSpinner.getSelectedItem().toString();
        int totalMarks;
        try {
            totalMarks = Integer.parseInt(marksString);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Invalid total marks", Toast.LENGTH_SHORT).show();
            return;
        }

        // Generate test content
        String testContent = testViewModel.generateTest(selectedNotes, totalMarks, "Teacher", "Name");

        // Choose PDF or Word
        String[] options = {"Generate PDF", "Generate Word"};
        new AlertDialog.Builder(this)
                .setTitle("Choose export format")
                .setItems(options, (dialog, which) -> {
                    if (which == 0) createPdf(testContent);
                    else createWord(testContent);
                }).show();
    }

    // -------------------------------
    // PDF Generation
    // -------------------------------
    private void createPdf(String content) {
        PdfDocument pdfDocument = new PdfDocument();
        PdfDocument.PageInfo pageInfo = new PdfDocument.PageInfo.Builder(595, 842, 1).create();
        PdfDocument.Page page = pdfDocument.startPage(pageInfo);
        Canvas canvas = page.getCanvas();

        Paint paint = new Paint();
        int marginLeft = 50;
        int y = 70;

        // --- Draw Logo ---
        Bitmap logo = BitmapFactory.decodeResource(getResources(), R.drawable.ic_launcher_foreground);
        if (logo != null) {
            Bitmap scaledLogo = Bitmap.createScaledBitmap(logo, 80, 80, false);
            int centerX = (canvas.getWidth() - scaledLogo.getWidth()) / 2;
            canvas.drawBitmap(scaledLogo, centerX, y, null);
            y += 100; // spacing below logo
        }

        // --- Title ---
        paint.setTypeface(Typeface.create(Typeface.DEFAULT_BOLD, Typeface.BOLD));
        paint.setTextSize(20);
        canvas.drawText("Test Assessment", marginLeft, y, paint);

        // --- Info Section ---
        paint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.NORMAL));
        paint.setTextSize(14);
        y += 40;
        canvas.drawText("Student Name: ________________________________", marginLeft, y, paint);
        y += 25;
        canvas.drawText("Student Number: ______________________________", marginLeft, y, paint);
        y += 25;
        canvas.drawText("Date: ____________________", marginLeft, y, paint);
        y += 25;
        canvas.drawText("Subject: ____________________", marginLeft, y, paint);
        y += 25;
        canvas.drawText("Test Duration: ____________________", marginLeft, y, paint);
        y += 40;

        // --- Questions Header ---
        paint.setTypeface(Typeface.create(Typeface.DEFAULT_BOLD, Typeface.BOLD));
        paint.setTextSize(16);
        canvas.drawText("Questions", marginLeft, y, paint);
        y += 30;

        // --- Questions ---
        paint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.NORMAL));
        paint.setTextSize(12);
        int questionNumber = 1;
        for (String line : content.split("\n")) {
            if (!line.trim().isEmpty()) {
                // Wrap text
                int maxWidth = 480;
                String[] words = line.split(" ");
                StringBuilder currentLine = new StringBuilder();

                for (String word : words) {
                    String tempLine = currentLine + word + " ";
                    if (paint.measureText(tempLine) > maxWidth) {
                        canvas.drawText(questionNumber + ". " + currentLine.toString().trim(), marginLeft, y, paint);
                        y += 20;
                        currentLine = new StringBuilder(word + " ");
                        questionNumber++;
                    } else {
                        currentLine.append(word).append(" ");
                    }
                }

                if (!currentLine.toString().isEmpty()) {
                    canvas.drawText(questionNumber + ". " + currentLine.toString().trim(), marginLeft, y, paint);
                    y += 25;
                    questionNumber++;
                }
            }
        }

        pdfDocument.finishPage(page);

        try {
            File file = new File(getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS), "TestAssessment.pdf");
            pdfDocument.writeTo(new FileOutputStream(file));
            Toast.makeText(this, "PDF saved: " + file.getAbsolutePath(), Toast.LENGTH_LONG).show();
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Error saving PDF", Toast.LENGTH_SHORT).show();
        }

        pdfDocument.close();
    }

    // -------------------------------
    // Word Generation
    // -------------------------------
    private void createWord(String content) {
        try {
            File file = new File(getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS), "TestAssessment.doc");
            FileWriter writer = new FileWriter(file);

            writer.write("Test Assessment\n\n");
            writer.write("Student Name: ________________________________\n");
            writer.write("Student Number: ______________________________\n");
            writer.write("Date: ____________________\n");
            writer.write("Subject: ____________________\n");
            writer.write("Test Duration: ____________________\n\n");
            writer.write("Questions:\n\n");

            int questionNumber = 1;
            for (String line : content.split("\n")) {
                if (!line.trim().isEmpty()) {
                    writer.write(questionNumber + ". " + line + "\n\n");
                    questionNumber++;
                }
            }

            writer.close();
            Toast.makeText(this, "Word file saved: " + file.getAbsolutePath(), Toast.LENGTH_LONG).show();
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Error saving Word file", Toast.LENGTH_SHORT).show();
        }
    }
}
