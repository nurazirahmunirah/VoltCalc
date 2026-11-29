package com.example.voltcalc;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import java.text.DateFormatSymbols;
import java.util.Calendar;

public class MainActivity extends BaseActivity {

    // 1. Declare View objects and variables at class level
    Button btnPrevMonth, btnNextMonth, btnCalc, btnSave, btnRecalc;
    TextView tvSelectedMonth;
    EditText etUnits;
    TextView tvUnitsError, tvRebateLabel, tvRebateValue;
    TextView tvResMonth, tvResFinal, tvResSub;
    TextView tvResUnits, tvResTotal, tvResRebate, tvResFinal2;
    View formBox, resultBox;

    Bill current;
    int selectedMonth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        setTitle(R.string.bill_estimator);
        setupNav(R.id.nav_home);

        // 2. Assign View objects using findViewById
        btnPrevMonth = findViewById(R.id.btnPrevMonth);
        btnNextMonth = findViewById(R.id.btnNextMonth);
        tvSelectedMonth = findViewById(R.id.tvSelectedMonth);

        etUnits = findViewById(R.id.etUnits);
        tvUnitsError = findViewById(R.id.tvUnitsError);
        tvRebateLabel = findViewById(R.id.tvRebateLabel);
        tvRebateValue = findViewById(R.id.tvRebateValue);

        formBox = findViewById(R.id.formBox);
        resultBox = findViewById(R.id.resultBox);

        tvResMonth = findViewById(R.id.tvResMonth);
        tvResFinal = findViewById(R.id.tvResFinal);
        tvResSub = findViewById(R.id.tvResSub);
        tvResUnits = findViewById(R.id.tvResUnits);
        tvResTotal = findViewById(R.id.tvResTotal);
        tvResRebate = findViewById(R.id.tvResRebate);
        tvResFinal2 = findViewById(R.id.tvResFinal2);

        btnCalc = findViewById(R.id.btnCalc);
        btnSave = findViewById(R.id.btnSave);
        btnRecalc = findViewById(R.id.btnRecalc);

        Calendar calendar = Calendar.getInstance();
        selectedMonth = calendar.get(Calendar.MONTH);

        updateBillingMonth();
        updateRebateRate();

        // 3. Attach standard OnClickListeners to buttons
        btnPrevMonth.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                selectedMonth--;
                if (selectedMonth < 0) {
                    selectedMonth = 11;
                }
                updateBillingMonth();
            }
        });

        btnNextMonth.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                selectedMonth++;
                if (selectedMonth > 11) {
                    selectedMonth = 0;
                }
                updateBillingMonth();
            }
        });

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

        btnCalc.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                calculate();
            }
        });

        btnRecalc.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                resetForm();
            }
        });

        btnSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                saveRecord();
            }
        });
    }

    private void updateBillingMonth() {
        String[] months = new DateFormatSymbols().getMonths();
        tvSelectedMonth.setText(months[selectedMonth]);
    }

    private String getSelectedMonth() {
        String[] months = new DateFormatSymbols().getMonths();
        return months[selectedMonth];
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

    private void resetForm() {
        current = null;
        etUnits.setText("");
        tvUnitsError.setVisibility(View.GONE);
        updateRebateRate();
        resultBox.setVisibility(View.GONE);
    }

    private void showError(int messageRes) {
        tvUnitsError.setText(messageRes);
        tvUnitsError.setVisibility(View.VISIBLE);
    }

    private void calculate() {
        tvUnitsError.setVisibility(View.GONE);

        String txt = etUnits.getText().toString().trim();

        if (txt.isEmpty()) {
            showError(R.string.enter_units);
            return;
        }

        int units;

        try {
            units = Integer.parseInt(txt);
        } catch (NumberFormatException e) {
            showError(R.string.invalid_number);
            return;
        }

        if (units < 1 || units > 1000) {
            showError(R.string.units_range_error);
            return;
        }

        current = new Bill();
        current.month = getSelectedMonth();
        current.units = units;
        current.rebate = Calc.rebateRate(units);
        current.total = Calc.total(units);
        current.finalCost = Calc.finalCost(current.total, current.rebate);

        double rebateAmt = current.total - current.finalCost;

        tvResMonth.setText(getString(R.string.bill_estimate, current.month.toUpperCase()));
        tvResFinal.setText(Calc.rm(current.finalCost));
        tvResSub.setText(getString(R.string.after_rebate, Calc.pct(current.rebate)));

        tvResUnits.setText(getString(R.string.unit_consumed, units));
        tvResTotal.setText(getString(R.string.result_total_charges, Calc.rm(current.total)));
        tvResRebate.setText(getString(R.string.rebate_amount, Calc.pct(current.rebate), Calc.rm(rebateAmt)));
        tvResFinal2.setText(getString(R.string.final_cost, Calc.rm(current.finalCost)));

        // Keep formBox visible and show resultBox below it on the same page
        resultBox.setVisibility(View.VISIBLE);
    }

    private void saveRecord() {
        if (current == null) {
            return;
        }

        DBHelper helper = new DBHelper(this);

        try {
            helper.insert(current);
        } finally {
            helper.close();
        }

        Toast.makeText(this, R.string.saved_to_records, Toast.LENGTH_SHORT).show();
        resetForm();
    }
}