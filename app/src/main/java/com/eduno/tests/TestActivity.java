package com.eduno.tests;

import android.app.AlertDialog;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.pdf.PdfDocument;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.FileProvider;

import com.eduno.R;

import java.io.File;
import java.io.FileOutputStream;
import java.io.FileWriter;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class TestActivity extends AppCompatActivity {

    private AutoCompleteTextView marksDropdown;
    private ListView notesListView;
    private Button generateTestBtn;
    private ProgressBar progressBar;

    private TestViewModel testViewModel;
    private ArrayAdapter<String> notesAdapter;
    private List<String> notesList = new ArrayList<>();

    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_test);

        marksDropdown = findViewById(R.id.marks_dropdown);
        notesListView = findViewById(R.id.notesListView);
        generateTestBtn = findViewById(R.id.generateTestBtn);
        progressBar = findViewById(R.id.progressBar);

        String[] marksOptions = getResources().getStringArray(R.array.marks_options);
        ArrayAdapter<String> marksAdapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, marksOptions);
        marksDropdown.setAdapter(marksAdapter);

        testViewModel = new TestViewModel(new TestRepository(this));

        testViewModel.getNotes().observe(this, notes -> {
            notesList.clear();
            notesList.addAll(notes);
            notesAdapter = new ArrayAdapter<>(this, R.layout.custom_list_item_multiple_choice, notesList);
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

        String marksString = marksDropdown.getText().toString();
        int totalMarks;
        try {
            totalMarks = Integer.parseInt(marksString);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Invalid total marks", Toast.LENGTH_SHORT).show();
            return;
        }

        progressBar.setVisibility(View.VISIBLE);
        generateTestBtn.setEnabled(false);
        Toast.makeText(this, "Generating test, please wait...", Toast.LENGTH_SHORT).show();

        executor.execute(() -> {
            String testContent = testViewModel.generateTest(selectedNotes, totalMarks, "", "");

            runOnUiThread(() -> {
                progressBar.setVisibility(View.GONE);
                generateTestBtn.setEnabled(true);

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
        int y = 50;

        // Draw logo from URL
        try {
            URL logoUrl = new URL("https://static.vecteezy.com/system/resources/previews/014/623/083/non_2x/abstract-graduation-hat-logo-icon-vector.jpg");
            Bitmap logo = BitmapFactory.decodeStream(logoUrl.openStream());
            if (logo != null) {
                Bitmap scaledLogo = Bitmap.createScaledBitmap(logo, 100, 100, false);
                int centerX = (canvas.getWidth() - scaledLogo.getWidth()) / 2;
                canvas.drawBitmap(scaledLogo, centerX, y, null);
                y += 120;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        // Header title
        paint.setTypeface(Typeface.create(Typeface.DEFAULT_BOLD, Typeface.BOLD));
        paint.setTextSize(22);
        paint.setTextAlign(Paint.Align.CENTER);
        canvas.drawText("Test Assessment", canvas.getWidth() / 2, y, paint);
        y += 40;

        paint.setTextAlign(Paint.Align.LEFT);
        paint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.NORMAL));
        paint.setTextSize(14);

        // Student info (draw once)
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

        // Draw horizontal line
        paint.setColor(Color.LTGRAY);
        canvas.drawLine(marginLeft, y, canvas.getWidth() - marginLeft, y, paint);
        y += 20;

        // Instructions box
        Paint boxPaint = new Paint();
        boxPaint.setColor(Color.parseColor("#E0E0E0"));
        RectF instructionsBox = new RectF(marginLeft - 10, y, canvas.getWidth() - marginLeft + 10, y + 100);
        canvas.drawRoundRect(instructionsBox, 10, 10, boxPaint);

        paint.setColor(Color.BLACK);
        paint.setTextSize(13);
        paint.setTypeface(Typeface.create(Typeface.DEFAULT_BOLD, Typeface.BOLD));
        canvas.drawText("Instructions:", marginLeft, y + 20, paint);
        paint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.NORMAL));
        paint.setTextSize(12);
        canvas.drawText("• Answer all questions clearly.", marginLeft, y + 40, paint);
        canvas.drawText("• Show all working steps where required.", marginLeft, y + 60, paint);
        canvas.drawText("• Do not use any unauthorized materials.", marginLeft, y + 80, paint);
        y += 120;

        // Rules box
        RectF rulesBox = new RectF(marginLeft - 10, y, canvas.getWidth() - marginLeft + 10, y + 100);
        canvas.drawRoundRect(rulesBox, 10, 10, boxPaint);

        paint.setTypeface(Typeface.create(Typeface.DEFAULT_BOLD, Typeface.BOLD));
        paint.setTextSize(13);
        paint.setColor(Color.BLACK);
        canvas.drawText("Rules:", marginLeft, y + 20, paint);
        paint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.NORMAL));
        paint.setTextSize(12);
        canvas.drawText("• Late submissions will not be accepted.", marginLeft, y + 40, paint);
        canvas.drawText("• Maintain academic integrity at all times.", marginLeft, y + 60, paint);
        canvas.drawText("• Use neat handwriting.", marginLeft, y + 80, paint);
        y += 120;

        // Section line
        paint.setColor(Color.LTGRAY);
        canvas.drawLine(marginLeft, y, canvas.getWidth() - marginLeft, y, paint);
        y += 25;

        // Questions section
        paint.setColor(Color.BLACK);
        paint.setTypeface(Typeface.create(Typeface.DEFAULT_BOLD, Typeface.BOLD));
        paint.setTextSize(16);
        canvas.drawText("Questions", marginLeft, y, paint);
        y += 30;

        paint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.NORMAL));
        paint.setTextSize(12);

        int maxY = pageInfo.getPageHeight() - 70;
        int maxWidth = 480;

        for (String line : content.split("\n")) {
            if (line.trim().isEmpty()) continue;

            // Detect section headers or total marks
            if (line.startsWith("Part ") || line.startsWith("Total Marks")) {
                paint.setTypeface(Typeface.create(Typeface.DEFAULT_BOLD, Typeface.BOLD));
                paint.setTextSize(14);
                canvas.drawText(line.trim(), marginLeft, y, paint);
                y += 25;
                paint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.NORMAL));
                paint.setTextSize(12);
            } else {
                // Normal question
                String[] words = line.split(" ");
                StringBuilder currentLine = new StringBuilder();
                for (String word : words) {
                    String tempLine = currentLine + word + " ";
                    if (paint.measureText(tempLine) > maxWidth) {
                        if (y > maxY) {
                            drawFooter(canvas, pageInfo, pdfDocument.getPages().size() + 1);
                            pdfDocument.finishPage(page);
                            pageInfo = new PdfDocument.PageInfo.Builder(595, 842, pdfDocument.getPages().size() + 1).create();
                            page = pdfDocument.startPage(pageInfo);
                            canvas = page.getCanvas();
                            y = 70;
                        }
                        drawFormattedLine(canvas, currentLine.toString().trim(), marginLeft, y, paint);
                        y += 20;
                        currentLine = new StringBuilder(word + " ");
                    } else {
                        currentLine.append(word).append(" ");
                    }
                }
                if (!currentLine.toString().isEmpty()) {
                    if (y > maxY) {
                        drawFooter(canvas, pageInfo, pdfDocument.getPages().size() + 1);
                        pdfDocument.finishPage(page);
                        pageInfo = new PdfDocument.PageInfo.Builder(595, 842, pdfDocument.getPages().size() + 1).create();
                        page = pdfDocument.startPage(pageInfo);
                        canvas = page.getCanvas();
                        y = 70;
                    }
                    drawFormattedLine(canvas, currentLine.toString().trim(), marginLeft, y, paint);
                    y += 25;
                }
            }
        }

        // Footer for last page
        drawFooter(canvas, pageInfo, pdfDocument.getPages().size());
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

    private void drawFooter(Canvas canvas, PdfDocument.PageInfo pageInfo, int pageNumber) {
        Paint footerPaint = new Paint();
        footerPaint.setTextSize(10);
        footerPaint.setColor(Color.GRAY);
        footerPaint.setTextAlign(Paint.Align.CENTER);
        canvas.drawText("Generated by Eduno App", pageInfo.getPageWidth() / 2, pageInfo.getPageHeight() - 30, footerPaint);
        canvas.drawText("Page " + pageNumber, pageInfo.getPageWidth() - 60, pageInfo.getPageHeight() - 15, footerPaint);
    }

    private void previewAndSharePdf(File file) {
        Uri uri = FileProvider.getUriForFile(this, getPackageName() + ".provider", file);

        Intent previewIntent = new Intent(Intent.ACTION_VIEW);
        previewIntent.setDataAndType(uri, "application/pdf");
        previewIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        try {
            startActivity(previewIntent);
        } catch (Exception e) {
            Toast.makeText(this, "No PDF viewer found", Toast.LENGTH_SHORT).show();
        }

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
                if (line.trim().isEmpty()) continue;
                if (line.startsWith("Part ") || line.startsWith("Total Marks")) {
                    writer.write(line.trim() + "\n\n");
                } else {
                    writer.write(questionNumber + ". " + line.trim() + "\n\n");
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

    // -------------------------------
    // Draw line with **bold** support
    // -------------------------------
    private void drawFormattedLine(Canvas canvas, String line, int x, int y, Paint paint) {
        int currentX = x;

        while (!line.isEmpty()) {
            int startBold = line.indexOf("**");
            if (startBold == -1) {
                canvas.drawText(line, currentX, y, paint);
                break;
            }

            String beforeBold = line.substring(0, startBold);
            canvas.drawText(beforeBold, currentX, y, paint);
            currentX += paint.measureText(beforeBold);

            int endBold = line.indexOf("**", startBold + 2);
            if (endBold == -1) break;

            String boldText = line.substring(startBold + 2, endBold);
            paint.setTypeface(Typeface.create(Typeface.DEFAULT_BOLD, Typeface.BOLD));
            canvas.drawText(boldText, currentX, y, paint);
            currentX += paint.measureText(boldText);

            paint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.NORMAL));
            line = line.substring(endBold + 2);
        }
    }
}
