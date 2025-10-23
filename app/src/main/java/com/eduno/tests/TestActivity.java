package com.eduno.tests;

import android.app.AlertDialog;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.graphics.pdf.PdfDocument;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.FileProvider;

import com.eduno.R;

import java.io.File;
import java.io.FileOutputStream;
import java.io.FileWriter;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class TestActivity extends AppCompatActivity {

    private Spinner marksSpinner;
    private ListView notesListView;
    private Button generateTestBtn;

    private TestViewModel testViewModel;
    private ArrayAdapter<String> notesAdapter;
    private List<String> notesList = new ArrayList<>();

    // Executor for background tasks
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_test);

        marksSpinner = findViewById(R.id.marksSpinner);
        notesListView = findViewById(R.id.notesListView);
        generateTestBtn = findViewById(R.id.generateTestBtn);

        testViewModel = new TestViewModel(new TestRepository(this));

        testViewModel.getNotes().observe(this, notes -> {
            notesList.clear();
            notesList.addAll(notes);
            notesAdapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_multiple_choice, notesList);
            notesListView.setAdapter(notesAdapter);
            notesListView.setChoiceMode(ListView.CHOICE_MODE_MULTIPLE);
        });

        generateTestBtn.setOnClickListener(v -> generateTest());
    }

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

        String marksString = marksSpinner.getSelectedItem().toString();
        int totalMarks;
        try {
            totalMarks = Integer.parseInt(marksString);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Invalid total marks", Toast.LENGTH_SHORT).show();
            return;
        }

        // Run AIService in background
        Toast.makeText(this, "Generating test, please wait...", Toast.LENGTH_SHORT).show();
        executor.execute(() -> {
            String testContent = testViewModel.generateTest(selectedNotes, totalMarks, "Teacher", "Name");

            runOnUiThread(() -> {
                String[] options = {"Generate PDF", "Generate Word"};
                new AlertDialog.Builder(this)
                        .setTitle("Choose export format")
                        .setItems(options, (dialog, which) -> {
                            if (which == 0) createPdf(testContent);
                            else createWord(testContent);
                        }).show();
            });
        });
    }

    // -------------------------------
    // PDF Generation + Preview + Share
    // -------------------------------
    private void createPdf(String content) {
        PdfDocument pdfDocument = new PdfDocument();
        PdfDocument.PageInfo pageInfo = new PdfDocument.PageInfo.Builder(595, 842, 1).create();
        PdfDocument.Page page = pdfDocument.startPage(pageInfo);
        Canvas canvas = page.getCanvas();

        Paint paint = new Paint();
        int marginLeft = 50;
        int y = 70;

        Bitmap logo = BitmapFactory.decodeResource(getResources(), R.drawable.ic_launcher_foreground);
        if (logo != null) {
            Bitmap scaledLogo = Bitmap.createScaledBitmap(logo, 80, 80, false);
            int centerX = (canvas.getWidth() - scaledLogo.getWidth()) / 2;
            canvas.drawBitmap(scaledLogo, centerX, y, null);
            y += 100;
        }

        paint.setTypeface(Typeface.create(Typeface.DEFAULT_BOLD, Typeface.BOLD));
        paint.setTextSize(20);
        canvas.drawText("Test Assessment", marginLeft, y, paint);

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

        paint.setTypeface(Typeface.create(Typeface.DEFAULT_BOLD, Typeface.BOLD));
        paint.setTextSize(16);
        canvas.drawText("Questions", marginLeft, y, paint);
        y += 30;

        paint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.NORMAL));
        paint.setTextSize(12);

        int questionNumber = 1;
        int maxY = pageInfo.getPageHeight() - 50;
        int maxWidth = 480;

        for (String line : content.split("\n")) {
            if (!line.trim().isEmpty()) {
                String[] words = line.split(" ");
                StringBuilder currentLine = new StringBuilder();

                for (String word : words) {
                    String tempLine = currentLine + word + " ";
                    if (paint.measureText(tempLine) > maxWidth) {
                        if (y > maxY) {
                            pdfDocument.finishPage(page);
                            pageInfo = new PdfDocument.PageInfo.Builder(595, 842, pdfDocument.getPages().size() + 1).create();
                            page = pdfDocument.startPage(pageInfo);
                            canvas = page.getCanvas();
                            y = 70;
                        }
                        canvas.drawText(questionNumber + ". " + currentLine.toString().trim(), marginLeft, y, paint);
                        y += 20;
                        currentLine = new StringBuilder(word + " ");
                        questionNumber++;
                    } else {
                        currentLine.append(word).append(" ");
                    }
                }

                if (!currentLine.toString().isEmpty()) {
                    if (y > maxY) {
                        pdfDocument.finishPage(page);
                        pageInfo = new PdfDocument.PageInfo.Builder(595, 842, pdfDocument.getPages().size() + 1).create();
                        page = pdfDocument.startPage(pageInfo);
                        canvas = page.getCanvas();
                        y = 70;
                    }
                    canvas.drawText(questionNumber + ". " + currentLine.toString().trim(), marginLeft, y, paint);
                    y += 25;
                    questionNumber++;
                }
            }
        }

        pdfDocument.finishPage(page);

        try {
            String fileName = "TestAssessment_" + System.currentTimeMillis() + ".pdf";
            File file = new File(getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS), fileName);
            pdfDocument.writeTo(new FileOutputStream(file));
            pdfDocument.close();
            previewAndSharePdf(file);
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Error saving PDF", Toast.LENGTH_SHORT).show();
        }
    }

    private void previewAndSharePdf(File file) {
        Uri uri = FileProvider.getUriForFile(this, getPackageName() + ".provider", file);

        // Preview
        Intent previewIntent = new Intent(Intent.ACTION_VIEW);
        previewIntent.setDataAndType(uri, "application/pdf");
        previewIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        try {
            startActivity(previewIntent);
        } catch (Exception e) {
            Toast.makeText(this, "No PDF viewer found", Toast.LENGTH_SHORT).show();
        }

        // Share option
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("application/pdf");
        shareIntent.putExtra(Intent.EXTRA_STREAM, uri);
        shareIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        startActivity(Intent.createChooser(shareIntent, "Share PDF"));
    }

    // -------------------------------
    // Word Generation
    // -------------------------------
    private void createWord(String content) {
        try {
            String fileName = "TestAssessment_" + System.currentTimeMillis() + ".doc";
            File file = new File(getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS), fileName);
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
