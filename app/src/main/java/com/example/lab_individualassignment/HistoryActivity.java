package com.example.lab_individualassignment;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.List;

public class HistoryActivity extends BaseActivity {
    private BillDbHelper db;
    private ListView listView;
    private TextView tvEmpty;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);
        setTitle(R.string.title_history);
        upNavigation();
        db = new BillDbHelper(this);
        listView = findViewById(R.id.listBills);
        tvEmpty = findViewById(R.id.tvEmpty);
        listView.setOnItemClickListener((parent, view, position, id) -> {
            Bill b = (Bill) parent.getItemAtPosition(position);
            Intent i = new Intent(this, DetailActivity.class);
            i.putExtra(DetailActivity.EXTRA_ID, b.id);
            startActivity(i);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        List<Bill> bills = db.getAll();
        listView.setAdapter(new BillAdapter(this, bills));
        tvEmpty.setVisibility(bills.isEmpty() ? View.VISIBLE : View.GONE);
        listView.setVisibility(bills.isEmpty() ? View.GONE : View.VISIBLE);
    }

    /** Shows only the month and the final cost. */
    private static class BillAdapter extends ArrayAdapter<Bill> {
        BillAdapter(Context c, List<Bill> bills) {
            super(c, 0, bills);
        }

        @NonNull
        @Override
        public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
            if (convertView == null) {
                convertView = LayoutInflater.from(getContext()).inflate(R.layout.item_bill, parent, false);
            }
            Bill b = getItem(position);
            ((TextView) convertView.findViewById(R.id.tvItemMonth)).setText(b.monthName);
            ((TextView) convertView.findViewById(R.id.tvItemCost)).setText(BillCalculator.money(b.finalCost));
            return convertView;
        }
    }
}
