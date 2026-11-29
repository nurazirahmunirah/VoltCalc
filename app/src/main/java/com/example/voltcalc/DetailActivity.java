package com.example.voltcalc;

import android.content.DialogInterface;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

public class DetailActivity extends AppCompatActivity {

    // 1. Declare database, model, and View objects at class level
    DBHelper db;
    Bill bill;

    TextView tvMonth, tvFinal, tvSub, tvTotal;
    EditText etUnits;
    TextView tvUnitsError, tvRebateValue;
    Button btnUpdate, btnDelete;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail);
        setTitle(R.string.billing_record);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        db = new DBHelper(this);
        int recordId = getIntent().getIntExtra("id", -1);
        bill = db.get(recordId);

        if (bill == null) {
            db.close();
            finish();
            return;
        }

        // 2. Assign View objects using findViewById
        tvMonth = findViewById(R.id.tvMonth);
        tvFinal = findViewById(R.id.tvFinal);
        tvSub = findViewById(R.id.tvSub);
        tvTotal = findViewById(R.id.tvTotal);

        etUnits = findViewById(R.id.etUnits);
        tvUnitsError = findViewById(R.id.tvUnitsError);
        tvRebateValue = findViewById(R.id.tvRebateValue);

        btnUpdate = findViewById(R.id.btnUpdate);
        btnDelete = findViewById(R.id.btnDelete);

        etUnits.setText(String.valueOf(bill.units));

        etUnits.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                updateRebateRate();
                tvUnitsError.setVisibility(View.GONE);
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        updateRebateRate();
        show();

        // 3. Attach standard OnClickListeners to buttons
        btnUpdate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                update();
            }
        });

        btnDelete.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                AlertDialog.Builder builder = new AlertDialog.Builder(DetailActivity.this);
                builder.setTitle(R.string.delete_record);
                builder.setMessage(getString(R.string.delete_bill_confirmation, bill.month));

                builder.setPositiveButton(R.string.delete, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        db.delete(bill.id);
                        finish();
                    }
                });

                builder.setNegativeButton(R.string.cancel, null);
                builder.show();
            }
        });
    }

    private void updateRebateRate() {
        String txt = etUnits.getText().toString().trim();

        if (txt.isEmpty()) {
            tvRebateValue.setText("Enter kWh to calculate rebate");
            return;
        }

        try {
            int units = Integer.parseInt(txt);

            if (units >= 1 && units <= 1000) {
                double rebate = Calc.rebateRate(units);
                tvRebateValue.setText(Calc.pct(rebate));
            } else {
                tvRebateValue.setText("Enter between 1 and 1000 kWh");
            }
        } catch (NumberFormatException e) {
            tvRebateValue.setText("Enter a valid kWh value");
        }
    }

    private void show() {
        tvMonth.setText(getString(R.string.bill_record, bill.month.toUpperCase()));
        tvFinal.setText(Calc.rm(bill.finalCost));
        tvSub.setText(getString(R.string.bill_subtitle, Calc.pct(bill.rebate), bill.units));
        tvTotal.setText(getString(R.string.total_charges, Calc.rm(bill.total)));
    }

    private void showError(String msg) {
        tvUnitsError.setText(msg);
        tvUnitsError.setVisibility(View.VISIBLE);
    }

    private void update() {
        tvUnitsError.setVisibility(View.GONE);

        String txt = etUnits.getText().toString().trim();

        if (txt.isEmpty()) {
            showError(getString(R.string.enter_units));
            return;
        }

        int units;

        try {
            units = Integer.parseInt(txt);
        } catch (NumberFormatException e) {
            showError(getString(R.string.invalid_number));
            return;
        }

        if (units < 1 || units > 1000) {
            showError(getString(R.string.units_range_error));
            return;
        }

        bill.units = units;
        bill.rebate = Calc.rebateRate(units);
        bill.total = Calc.total(units);
        bill.finalCost = Calc.finalCost(bill.total, bill.rebate);

        db.update(bill);
        show();
        updateRebateRate();

        Toast.makeText(DetailActivity.this, R.string.record_updated, Toast.LENGTH_SHORT).show();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        if (db != null) {
            db.close();
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}