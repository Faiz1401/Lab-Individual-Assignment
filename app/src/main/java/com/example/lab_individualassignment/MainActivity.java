package com.example.lab_individualassignment;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.slider.Slider;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class MainActivity extends BaseActivity {
    private Spinner spinnerMonth;
    private TextInputLayout tilUnits;
    private TextInputEditText etUnits;
    private Slider sliderRebate;
    private TextView tvRebate, tvTotal, tvFinal;
    private View cardResult;
    private BillDbHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        db = new BillDbHelper(this);

        spinnerMonth = findViewById(R.id.spinnerMonth);
        tilUnits = findViewById(R.id.tilUnits);
        etUnits = findViewById(R.id.etUnits);
        sliderRebate = findViewById(R.id.sliderRebate);
        tvRebate = findViewById(R.id.tvRebate);
        tvTotal = findViewById(R.id.tvTotal);
        tvFinal = findViewById(R.id.tvFinal);
        cardResult = findViewById(R.id.cardResult);
        MaterialButton btnCalculate = findViewById(R.id.btnCalculate);
        MaterialButton btnSave = findViewById(R.id.btnSave);
        MaterialButton btnViewSaved = findViewById(R.id.btnViewSaved);

        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                this, R.array.months, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerMonth.setAdapter(adapter);

        updateRebateLabel();
        sliderRebate.addOnChangeListener((s, value, fromUser) -> {
            updateRebateLabel();
            cardResult.setVisibility(View.GONE);
        });
        etUnits.setOnEditorActionListener((v, actionId, e) -> {
            calculate();
            return false;
        });

        btnCalculate.setOnClickListener(v -> calculate());
        btnSave.setOnClickListener(v -> save());
        btnViewSaved.setOnClickListener(v -> startActivity(new Intent(this, HistoryActivity.class)));
    }

    private void updateRebateLabel() {
        tvRebate.setText(getString(R.string.rebate_value,
                BillCalculator.percent(sliderRebate.getValue()).replace("%", "")));
    }

    /** Validates the units field. Returns -1 and shows an error if invalid. */
    private int readUnits() {
        CharSequence text = etUnits.getText();
        String s = text == null ? "" : text.toString().trim();
        if (s.isEmpty()) {
            tilUnits.setError(getString(R.string.err_units_empty));
            return -1;
        }
        int units;
        try {
            units = Integer.parseInt(s);
        } catch (NumberFormatException e) {
            tilUnits.setError(getString(R.string.err_units_range));
            return -1;
        }
        if (units < 1 || units > 1000) {
            tilUnits.setError(getString(R.string.err_units_range));
            return -1;
        }
        tilUnits.setError(null);
        return units;
    }

    private Bill buildBill(int units) {
        Bill b = new Bill();
        b.monthIndex = spinnerMonth.getSelectedItemPosition();
        b.monthName = (String) spinnerMonth.getSelectedItem();
        b.units = units;
        b.rebatePercent = sliderRebate.getValue();
        b.totalCharges = BillCalculator.totalCharges(units);
        b.finalCost = BillCalculator.finalCost(b.totalCharges, b.rebatePercent);
        return b;
    }

    private Bill calculate() {
        hideKeyboard();
        int units = readUnits();
        if (units < 0) {
            cardResult.setVisibility(View.GONE);
            return null;
        }
        Bill b = buildBill(units);
        tvTotal.setText(BillCalculator.money(b.totalCharges));
        tvFinal.setText(BillCalculator.money(b.finalCost));
        cardResult.setVisibility(View.VISIBLE);
        return b;
    }

    private void save() {
        Bill b = calculate();
        if (b == null) return;
        Bill existing = db.getByMonth(b.monthIndex, -1);
        if (existing == null) {
            db.insert(b);
            Snackbar.make(cardResult, getString(R.string.msg_saved, b.monthName), Snackbar.LENGTH_LONG).show();
        } else {
            new AlertDialog.Builder(this)
                    .setTitle(R.string.dlg_replace_title)
                    .setMessage(getString(R.string.dlg_replace_msg, b.monthName))
                    .setNegativeButton(R.string.btn_cancel, null)
                    .setPositiveButton(R.string.btn_replace, (d, w) -> {
                        b.id = existing.id;
                        db.update(b);
                        Snackbar.make(cardResult, getString(R.string.msg_updated, b.monthName),
                                Snackbar.LENGTH_LONG).show();
                    })
                    .show();
        }
    }

    private void hideKeyboard() {
        InputMethodManager imm = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
        if (imm != null) imm.hideSoftInputFromWindow(etUnits.getWindowToken(), 0);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_history) {
            startActivity(new Intent(this, HistoryActivity.class));
            return true;
        } else if (item.getItemId() == R.id.action_about) {
            startActivity(new Intent(this, AboutActivity.class));
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
