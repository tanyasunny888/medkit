package com.medkit.app.ui.scan;

import android.content.Intent;
import android.os.Bundle;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.journeyapps.barcodescanner.CaptureActivity;
import com.journeyapps.barcodescanner.DecoratedBarcodeView;
import com.journeyapps.barcodescanner.BarcodeCallback;
import com.journeyapps.barcodescanner.BarcodeResult;

import com.medkit.app.data.db.model.UnitType;

public class BarcodeScanActivity extends AppCompatActivity {
    private DecoratedBarcodeView scanner;

    @Override protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        scanner = new DecoratedBarcodeView(this);
        setContentView(scanner);
        scanner.decodeContinuous(callback);
    }

    private final BarcodeCallback callback = new BarcodeCallback() {
        @Override public void barcodeResult(BarcodeResult result) {
            if (result == null || result.getText() == null) return;
            scanner.pause();

            // TODO: здесь можно дернуть локальную/онлайн базу по штрих-коду, чтобы подтянуть страну/название/единицу/срок.
            // В этой версии заполним лишь barcode и эвристику по единицам = PILLS.
            Intent data = new Intent();
            data.putExtra("barcode", result.getText());
            data.putExtra("unit", UnitType.PILLS.name());
            setResult(RESULT_OK, data);
            finish();
        }
    };

    @Override protected void onResume() { super.onResume(); scanner.resume(); }
    @Override protected void onPause() { super.onPause(); scanner.pause(); }
}
