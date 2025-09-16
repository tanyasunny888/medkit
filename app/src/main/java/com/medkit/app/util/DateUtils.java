package com.medkit.app.util;

import android.text.TextUtils;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class DateUtils {

    private static final SimpleDateFormat DMY = new SimpleDateFormat("dd.MM.yyyy", Locale.getDefault());

    public static Long parseExpiryOrNull(String s) {
        if (TextUtils.isEmpty(s)) return null;
        try {
            return DMY.parse(s.trim()).getTime();
        } catch (ParseException e) {
            // Попробуем форматы MM/YY, MM/YYYY, EXP xx/xxxx и т.п. — упростим:
            String norm = s.toUpperCase(Locale.ROOT).replaceAll("[^0-9./-]", " ").trim();
            norm = norm.replaceAll("\\s+", " ");
            // Пример: "EXP 05/2026" -> "05/2026"
            String[] parts = norm.split(" ");
            for (String p : parts) {
                if (p.matches("\\d{2}[./-]\\d{4}")) {
                    String d = "01." + p.replace('/', '.').replace('-', '.');
                    try { return DMY.parse(d).getTime(); } catch (Exception ignored) {}
                } else if (p.matches("\\d{2}[./-]\\d{2}")) {
                    // MM/YY -> 20YY
                    String[] mmYY = p.split("[./-]");
                    String mm = mmYY[0], yy = mmYY[1];
                    int year = 2000 + Integer.parseInt(yy);
                    String d = "01." + mm + "." + year;
                    try { return DMY.parse(d).getTime(); } catch (Exception ignored) {}
                }
            }
            return null;
        }
    }

    public static long endOfDay(long millis) {
        Calendar c = Calendar.getInstance();
        c.setTimeInMillis(millis);
        c.set(Calendar.HOUR_OF_DAY, 23);
        c.set(Calendar.MINUTE, 59);
        c.set(Calendar.SECOND, 59);
        c.set(Calendar.MILLISECOND, 999);
        return c.getTimeInMillis();
    }
}
