package com.example.voltcalc;

import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.PopupMenu;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class HistoryActivity extends BaseActivity {

    DBHelper db;
    ListView lvBills;
    TextView tvEmpty;
    BillAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        setTitle("Billing History");

        setupNav(R.id.nav_history);

        db = new DBHelper(this);

        lvBills = findViewById(R.id.lvBills);
        tvEmpty = findViewById(R.id.tvEmpty);

        adapter = new BillAdapter(new ArrayList<Bill>());
        lvBills.setAdapter(adapter);

        lvBills.setOnItemClickListener(
                new AdapterView.OnItemClickListener() {
                    @Override
                    public void onItemClick(
                            AdapterView<?> parent,
                            View view,
                            int position,
                            long id) {

                        Bill selectedBill = adapter.getItem(position);

                        if (selectedBill != null) {
                            open(selectedBill);
                        }
                    }
                }
        );
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (adapter != null && db != null) {

            List<Bill> bills = db.getAll();

            final List<String> months = Arrays.asList(
                    "January", "February", "March", "April",
                    "May", "June", "July", "August",
                    "September", "October", "November", "December"
            );

            Collections.sort(bills, new Comparator<Bill>() {
                @Override
                public int compare(Bill first, Bill second) {
                    return Integer.compare(
                            months.indexOf(first.month),
                            months.indexOf(second.month)
                    );
                }
            });

            adapter.clear();
            adapter.addAll(bills);
            adapter.notifyDataSetChanged();

            if (adapter.isEmpty()) {
                tvEmpty.setVisibility(View.VISIBLE);
            } else {
                tvEmpty.setVisibility(View.GONE);
            }
        }
    }

    private void open(Bill bill) {

        Intent intent = new Intent(
                HistoryActivity.this,
                DetailActivity.class
        );

        intent.putExtra("id", bill.id);
        startActivity(intent);
    }

    private void confirmDelete(final Bill bill) {

        AlertDialog.Builder builder =
                new AlertDialog.Builder(HistoryActivity.this);

        builder.setTitle("Delete record");

        builder.setMessage(
                "Delete the " + bill.month
                        + " bill? This cannot be undone."
        );

        builder.setPositiveButton(
                "Delete",
                new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        db.delete(bill.id);
                        onResume();
                    }
                }
        );

        builder.setNegativeButton("Cancel", null);

        builder.show();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        if (db != null) {
            db.close();
        }
    }

    class BillAdapter extends ArrayAdapter<Bill> {

        BillAdapter(List<Bill> list) {
            super(HistoryActivity.this, 0, list);
        }

        @NonNull
        @Override
        public View getView(
                int position,
                View convertView,
                @NonNull ViewGroup parent) {

            if (convertView == null) {
                convertView = LayoutInflater.from(getContext())
                        .inflate(R.layout.item_bill, parent, false);
            }

            final Bill bill = getItem(position);

            TextView tvMonth =
                    convertView.findViewById(R.id.tvMonth);

            TextView tvFinal =
                    convertView.findViewById(R.id.tvFinal);

            final View menuBtn =
                    convertView.findViewById(R.id.btnMenu);

            if (bill != null) {

                tvMonth.setText(bill.month);

                tvFinal.setText(Calc.rm(bill.finalCost));

                menuBtn.setOnClickListener(v -> {

                    PopupMenu popupMenu =
                            new PopupMenu(HistoryActivity.this, menuBtn);

                    popupMenu.getMenu().add(
                            0, 1, 0, "View / Update Record"
                    );

                    popupMenu.getMenu().add(
                            0, 2, 1, "Delete Record"
                    );

                    popupMenu.setOnMenuItemClickListener(
                            new PopupMenu.OnMenuItemClickListener() {
                                @Override
                                public boolean onMenuItemClick(MenuItem item) {

                                    if (item.getItemId() == 2) {
                                        confirmDelete(bill);
                                    } else {
                                        open(bill);
                                    }

                                    return true;
                                }
                            }
                    );

                    popupMenu.show();
                });
            }

            return convertView;
        }
    }
}
