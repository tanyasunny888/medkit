package com.medkit.app.util;

import android.graphics.Bitmap;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;

import com.google.mlkit.vision.common.InputImage;
import com.google.mlkit.vision.text.Text;
import com.google.mlkit.vision.text.TextRecognition;
import com.google.mlkit.vision.text.latin.TextRecognizerOptions;

import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class OcrParser {

    public interface Callback {
        void onResult(String nameCandidate, String expiryCandidate);
    }
    public interface Error {
        void onError(Exception e);
    }

    private static final ExecutorService io = Executors.newSingleThreadExecutor();
    private static final Handler main = new Handler(Looper.getMainLooper());

    public static void extractAsync(Bitmap bmp, Callback cb, Error err) {
        io.execute(() -> {
            try {
                InputImage image = InputImage.fromBitmap(bmp, 0);
                TextRecognition.getClient(new TextRecognizerOptions.Builder().build())
                        .process(image)
                        .addOnSuccessListener(result -> {
                            String all = result.getText();
                            String expiry = firstDateCandidate(all);
                            String name = firstNameCandidate(all);
                            main.post(() -> cb.onResult(name, expiry));
                        })
                        .addOnFailureListener(e -> main.post(() -> err.onError(e)));
            } catch (Exception e) {
                main.post(() -> err.onError(e));
            }
        });
    }

    private static String firstDateCandidate(String text) {
        if (text == null) return null;
        String norm = text.toUpperCase(Locale.ROOT).replace('\n',' ');
        // Ищем самые типичные форматы: DD.MM.YYYY, MM/YYYY, MM/YY, EXP 05/2026, ГОДЕН ДО
        String[] tokens = norm.split("\\s+");
        for (String t : tokens) {
            String cleaned = t.replaceAll("[^0-9./-]","");
            if (cleaned.matches("\\d{2}[./-]\\d{2}[./-]\\d{4}")) {
                // DD.MM.YYYY
                return cleaned.replace('-', '.').replace('/', '.');
            }
            if (cleaned.matches("\\d{2}[./-]\\d{4}")) {
                // MM/YYYY -> 01.MM.YYYY
                String mm = cleaned.substring(0,2);
                String yyyy = cleaned.substring(3);
                return "01." + mm + "." + yyyy;
            }
            if (cleaned.matches("\\d{2}[./-]\\d{2}")) {
                // MM/YY -> 01.MM.20YY
                String mm = cleaned.substring(0,2);
                String yy = cleaned.substring(3);
                int year = 2000 + Integer.parseInt(yy);
                return "01." + mm + "." + year;
            }
        }
        return null;
    }

    private static String firstNameCandidate(String text) {
        if (TextUtils.isEmpty(text)) return null;
        // Простая эвристика: первая строка с латиницей/кириллицей длиной > 3 без цифр
        String[] lines = text.split("\\r?\\n");
        for (String line : lines) {
            String t = line.trim();
            if (t.length() >= 4 && !t.matches(".*\\d.*")) return t;
        }
        return null;
    }
}

