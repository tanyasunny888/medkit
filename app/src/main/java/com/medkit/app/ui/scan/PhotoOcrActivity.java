package com.medkit.app.ui.scan;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.provider.MediaStore;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.google.mlkit.vision.common.InputImage;
import com.google.mlkit.vision.text.Text;
import com.google.mlkit.vision.text.TextRecognition;
import com.google.mlkit.vision.text.latin.TextRecognizerOptions;
import com.medkit.app.util.DateUtils;

import java.util.Locale;

public class PhotoOcrActivity extends AppCompatActivity {

    private static final int REQ_CAPTURE = 201;

    @Override protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Intent cam = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        startActivityForResult(cam, REQ_CAPTURE);
    }

    @Override protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQ_CAPTURE && resultCode == Activity.RESULT_OK && data != null) {
            Bitmap bmp = (Bitmap) data.getExtras().get("data");
            if (bmp == null) { finish(); return; }

            InputImage image = InputImage.fromBitmap(bmp, 0);
            TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
                    .process(image)
                    .addOnSuccessListener(this::handleText)
                    .addOnFailureListener(e -> finish());
        } else {
            finish();
        }
    }

    private void handleText(Text txt) {
        String raw = txt.getText();
        String nameGuess = guessName(raw);
        String expiryGuess = guessExpiry(raw);
        String unitGuess = raw.toLowerCase(Locale.ROOT).contains("blister") ||
                raw.toLowerCase(Locale.ROOT).contains("таб") ? "PILLS" : "PIECES";

        Intent out = new Intent();
        out.putExtra("ocr_name", nameGuess);
        out.putExtra("ocr_expiry", expiryGuess);
        out.putExtra("unit", unitGuess);
        setResult(RESULT_OK, out);
        finish();
    }

    private String guessName(String raw) {
        // Простая эвристика: первая строка с латиницей/кириллицей длиной 5–40 без цифр → название.
        for (String line : raw.split("\n")) {
            String s = line.trim();
            if (s.length() >= 5 && s.length() <= 40 && s.matches(".*[A-Za-zА-Яа-я].*") &&
                    !s.matches(".*\\d{3,}.*")) {
                return s;
            }
        }
        return "";
    }

    private String guessExpiry(String raw) {
        // Ищем паттерны 31.12.2026 / 12/2026 / 12-26 / EXP 05/2027 и т.п.
        String norm = raw.replace("\n", " ");
        // Быстро: отдадим DateUtils разбирать:
        // Пробегаем словами — как только parseExpiryOrNull не null, вернём dd.MM.yyyy
        for (String token : norm.split(" ")) {
            Long t = DateUtils.parseExpiryOrNull(token);
            if (t != null) {
                java.text.SimpleDateFormat d = new java.text.SimpleDateFormat("dd.MM.yyyy", java.util.Locale.getDefault());
                return d.format(t);
            }
        }
        return "";
    }
}
