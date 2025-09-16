package com.medkit.app.ui.terms;

import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import com.medkit.app.ui.main.MainActivity;


import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.medkit.app.databinding.ActivityTermsBinding;
import com.medkit.app.util.Prefs;

public class TermsActivity extends AppCompatActivity {

    private ActivityTermsBinding vb;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        vb = ActivityTermsBinding.inflate(getLayoutInflater());
        setContentView(vb.getRoot());

        // “Glass” фон
        vb.card.setBackgroundResource(com.medkit.app.R.drawable.bg_glass);

        vb.text.setText(
                "Внимание! Приложение не является медицинским изделием и не заменяет консультацию врача. " +
                        "Информация носит справочный характер. Используя приложение, вы подтверждаете согласие с условиями."
        );

        vb.btnAccept.setOnClickListener(v -> {
            if (!vb.checkAgree.isChecked()) {
                vb.error.setVisibility(View.VISIBLE);
                return;
            }
            Prefs.setTermsAccepted(this, true);
            startActivity(new Intent(this, MainActivity.class));

            finish();
        });

        // На Android 12+ можно добавить лёгкий blur
        //if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            //vb.card.setRenderEffect(android.graphics.RenderEffect.createBlurEffect(16, 16, android.graphics.Shader.TileMode.CLAMP));
        //}
    }
}
