package com.eduno.notes;

import android.content.Context;
import android.net.Uri;

import com.tom_roush.pdfbox.pdmodel.PDDocument;
import com.tom_roush.pdfbox.text.PDFTextStripper;

import java.io.InputStream;

public class PdfUtils {

    /**
     * Extracts all text content from a PDF file given its Uri.
     *
     * @param context The context.
     * @param fileUri The Uri of the PDF file.
     * @return The extracted text as a String.
     */
    public static String extractTextFromPdf(Context context, Uri fileUri) {
        String text = "";
        InputStream inputStream = null;
        PDDocument document = null;

        try {
            inputStream = context.getContentResolver().openInputStream(fileUri);
            if (inputStream != null) {
                // Load PDF document from input stream
                document = PDDocument.load(inputStream);

                // Use PDFTextStripper to extract text
                PDFTextStripper stripper = new PDFTextStripper();
                text = stripper.getText(document);
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            // Close resources safely
            try {
                if (document != null) {
                    document.close();
                }
                if (inputStream != null) {
                    inputStream.close();
                }
            } catch (Exception ignored) {}
        }

        return text;
    }
}


