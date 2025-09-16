package com.medkit.app.util;

import android.content.Context;
import android.content.SharedPreferences;

public class Prefs {
    private static final String P = "medkit_prefs";
    private static final String K_TERMS_ACCEPTED = "terms_ok";

    public static boolean isTermsAccepted(Context ctx) {
        return ctx.getSharedPreferences(P, Context.MODE_PRIVATE).getBoolean(K_TERMS_ACCEPTED, false);
    }

    public static void setTermsAccepted(Context ctx, boolean ok) {
        SharedPreferences.Editor e = ctx.getSharedPreferences(P, Context.MODE_PRIVATE).edit();
        e.putBoolean(K_TERMS_ACCEPTED, ok).apply();
    }
}
