package com.example.lab_individualassignment;

import android.os.Bundle;
import android.view.inputmethod.InputMethodManager;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;

import com.google.android.material.slider.Slider;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class DetailActivity extends BaseActivity {
    public static final String EXTRA_ID = "bill_id";

    private BillDbHelper db;
    private Bill bill;
    private TextView tvMonth, tvUnits, tvTotal, tvRebate, tvFinal, tvRebateLabel;
    private Spinner spinnerMonth;
    private TextInputLayout tilUnits;
    private TextInputEditText etUnits;
    private Slider slider;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail);
        setTitle(R.string.title_detail);
        upNavigation();
        db = new BillDbHelper(this);

        bill = db.getById(getIntent().getLongExtra(EXTRA_ID, -1));
        if (bill == null) {
            Toast.makeText(this, R.string.msg_not_found, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        tvMonth = findViewById(R.id.tvDetailMonth);
        tvUnits = findViewById(R.id.tvDetailUnits);
        tvTotal = findViewById(R.id.tvDetailTotal);
        tvRebate = findViewById(R.id.tvDetailRebate);
        tvFinal = findViewById(R.id.tvDetailFinal);
        tvRebateLabel = findViewById(R.id.tvRebate);
        spinnerMonth = findViewById(R.id.spinnerMonth);
        tilUnits = findViewById(R.id.tilUnits);
        etUnits = findViewById(R.id.etUnits);
        slider = findViewById(R.id.sliderRebate);

        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                this, R.array.months, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerMonth.setAdapter(adapter);

        spinnerMonth.setSelection(bill.monthIndex);
        etUnits.setText(String.valueOf(bill.units));
        slider.setValue((float) bill.rebatePercent);
        updateRebateLabel();
        slider.addOnChangeListener((s, v, fromUser) -> updateRebateLabel());
        showBill();

        findViewById(R.id.btnUpdate).setOnClickListener(v -> update());
        findViewById(R.id.btnDelete).setOnClickListener(v -> confirmDelete());
    }

    private void updateRebateLabel() {
        tvRebateLabel.setText(getString(R.string.rebate_value,
                BillCalculator.percent(slider.getValue()).replace("%", "")));
    }

    private void showBill() {
        tvMonth.setText(bill.monthName);
        tvUnits.setText(bill.units + " kWh");
        tvTotal.setText(BillCalculator.money(bill.totalCharges));
        tvRebate.setText(BillCalculator.percent(bill.rebatePercent));
        tvFinal.setText(BillCalculator.money(bill.finalCost));
    }

    private void update() {
        String s = etUnits.getText() == null ? "" : etUnits.getText().toString().trim();
        int units = -1;
        if (s.isEmpty()) {
            tilUnits.setError(getString(R.string.err_units_empty));
            return;
        }
        try { units = Integer.parseInt(s); } catch (NumberFormatException ignored) { }
        if (units < 1 || units > 1000) {
            tilUnits.setError(getString(R.string.err_units_range));
            return;
        }
        tilUnits.setError(null);
        InputMethodManager imm = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
        if (imm != null) imm.hideSoftInputFromWindow(etUnits.getWindowToken(), 0);

        final Bill updated = new Bill();
        updated.id = bill.id;
        updated.monthIndex = spinnerMonth.getSelectedItemPosition();
        updated.monthName = (String) spinnerMonth.getSelectedItem();
        updated.units = units;
        updated.rebatePercent = slider.getValue();
        updated.totalCharges = BillCalculator.totalCharges(units);
        updated.finalCost = BillCalculator.finalCost(updated.totalCharges, updated.rebatePercent);

        Bill clash = db.getByMonth(updated.monthIndex, bill.id);
        if (clash == null) {
            apply(updated);
        } else {
            new AlertDialog.Builder(this)
                    .setTitle(R.string.dlg_replace_title)
                    .setMessage(getString(R.string.dlg_replace_msg, updated.monthName))
                    .setNegativeButton(R.string.btn_cancel, null)
                    .setPositiveButton(R.string.btn_replace, (d, w) -> {
                        db.delete(clash.id);
                        apply(updated);
                    })
                    .show();
        }
    }

    private void apply(Bill updated) {
        db.update(updated);
        bill = updated;
        showBill();
        Snackbar.make(tvFinal, getString(R.string.msg_updated, bill.monthName), Snackbar.LENGTH_LONG).show();
    }

    private void confirmDelete() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.dlg_delete_title)
                .setMessage(getString(R.string.dlg_delete_msg, bill.monthName))
                .setNegativeButton(R.string.btn_cancel, null)
                .setPositiveButton(R.string.btn_delete, (d, w) -> {
                    db.delete(bill.id);
                    Toast.makeText(this, R.string.msg_deleted, Toast.LENGTH_SHORT).show();
                    finish();
                })
                .show();
    }
}
