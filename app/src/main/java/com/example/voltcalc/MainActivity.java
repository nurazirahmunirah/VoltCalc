package com.example.voltcalc;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends BaseActivity {

    EditText etUnits;

    TextView tvSelectedMonth;
    TextView tvUnitsError;
    TextView tvRebateValue;

    TextView tvResMonth;
    TextView tvResFinal;
    TextView tvResSub;
    TextView tvResUnits;
    TextView tvResTotal;
    TextView tvResRebate;
    TextView tvResFinal2;

    View formBox;
    View resultBox;

    Button btnPrevMonth;
    Button btnNextMonth;
    Button btnCalc;
    Button btnSave;
    Button btnRecalc;

    String[] months = {
            "January", "February", "March", "April",
            "May", "June", "July", "August",
            "September", "October", "November", "December"
    };

    int selectedMonth = 0;

    double totalCharges;
    double rebateRate;
    double rebateAmount;
    double finalCost;
    int units;

    Bill currentBill;

    DBHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        setupNav(R.id.nav_home);

        dbHelper = new DBHelper(this);

        etUnits = findViewById(R.id.etUnits);

        tvSelectedMonth = findViewById(R.id.tvSelectedMonth);
        tvUnitsError = findViewById(R.id.tvUnitsError);
        tvRebateValue = findViewById(R.id.tvRebateValue);

        tvResMonth = findViewById(R.id.tvResMonth);
        tvResFinal = findViewById(R.id.tvResFinal);
        tvResSub = findViewById(R.id.tvResSub);
        tvResUnits = findViewById(R.id.tvResUnits);
        tvResTotal = findViewById(R.id.tvResTotal);
        tvResRebate = findViewById(R.id.tvResRebate);
        tvResFinal2 = findViewById(R.id.tvResFinal2);

        formBox = findViewById(R.id.formBox);
        resultBox = findViewById(R.id.resultBox);

        btnPrevMonth = findViewById(R.id.btnPrevMonth);
        btnNextMonth = findViewById(R.id.btnNextMonth);
        btnCalc = findViewById(R.id.btnCalc);
        btnSave = findViewById(R.id.btnSave);
        btnRecalc = findViewById(R.id.btnRecalc);

        tvSelectedMonth.setText(months[selectedMonth]);

        setupUnitButtons();
        setupMonthNavigation();
        setupRebateCalculation();

        btnCalc.setOnClickListener(v -> calculateBill());

        btnSave.setOnClickListener(v -> saveBill());

        btnRecalc.setOnClickListener(v -> recalculate());
    }

    private void setupUnitButtons() {

        int[] unitIds = {
                R.id.unit100,
                R.id.unit200,
                R.id.unit300,
                R.id.unit400,
                R.id.unit500,
                R.id.unit600,
                R.id.unit700,
                R.id.unit800,
                R.id.unit900,
                R.id.unit1000
        };

        for (int id : unitIds) {

            Button button = findViewById(id);

            button.setOnClickListener(v -> {
                etUnits.setText(button.getText().toString());
                etUnits.setSelection(etUnits.getText().length());
            });
        }
    }

    private void setupMonthNavigation() {

        btnPrevMonth.setOnClickListener(v -> {

            selectedMonth--;

            if (selectedMonth < 0) {
                selectedMonth = 11;
            }

            tvSelectedMonth.setText(months[selectedMonth]);
        });

        btnNextMonth.setOnClickListener(v -> {

            selectedMonth++;

            if (selectedMonth > 11) {
                selectedMonth = 0;
            }

            tvSelectedMonth.setText(months[selectedMonth]);
        });
    }

    private void setupRebateCalculation() {

        etUnits.addTextChangedListener(new TextWatcher() {

            @Override
            public void beforeTextChanged(
                    CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(
                    CharSequence s, int start, int before, int count) {

                if (s.length() == 0) {
                    tvRebateValue.setText(
                            "Enter kWh to calculate rebate"
                    );

                    tvUnitsError.setVisibility(View.GONE);
                    return;
                }

                int enteredUnits = Integer.parseInt(s.toString());

                if (enteredUnits < 100 || enteredUnits > 1000) {

                    tvUnitsError.setText(
                            "Please enter between 100 and 1000 kWh"
                    );

                    tvUnitsError.setVisibility(View.VISIBLE);

                    tvRebateValue.setText(
                            "Invalid electricity consumption"
                    );

                } else {

                    tvUnitsError.setVisibility(View.GONE);

                    double rebate = Calc.rebateRate(enteredUnits);

                    tvRebateValue.setText(
                            "Automatic Rebate: " + Calc.pct(rebate)
                    );
                }
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
    }

    private void calculateBill() {

        String input = etUnits.getText().toString().trim();

        if (input.isEmpty()) {

            tvUnitsError.setText(
                    "Please enter electricity consumption"
            );

            tvUnitsError.setVisibility(View.VISIBLE);
            return;
        }

        units = Integer.parseInt(input);

        if (units < 100 || units > 1000) {

            tvUnitsError.setText(
                    "Please enter between 100 and 1000 kWh"
            );

            tvUnitsError.setVisibility(View.VISIBLE);
            return;
        }

        tvUnitsError.setVisibility(View.GONE);

        totalCharges = Calc.total(units);

        rebateRate = Calc.rebateRate(units);

        rebateAmount = totalCharges * rebateRate;

        finalCost = Calc.finalCost(totalCharges, rebateRate);

        tvResMonth.setText(months[selectedMonth]);

        tvResFinal.setText(Calc.rm(finalCost));

        tvResSub.setText("Final electricity cost after rebate");

        tvResUnits.setText(
                "Electricity Consumption: " + units + " kWh"
        );

        tvResTotal.setText(
                "Total Charges: " + Calc.rm(totalCharges)
        );

        tvResRebate.setText(
                "Rebate (" + Calc.pct(rebateRate) + "): "
                        + Calc.rm(rebateAmount)
        );

        tvResFinal2.setText(
                "Final Cost: " + Calc.rm(finalCost)
        );

        currentBill = new Bill();

        currentBill.month = months[selectedMonth];
        currentBill.units = units;
        currentBill.total = totalCharges;
        currentBill.rebate = rebateRate;
        currentBill.finalCost = finalCost;

        resultBox.setVisibility(View.VISIBLE);
    }

    private void saveBill() {

        if (currentBill == null) {

            Toast.makeText(
                    this,
                    "Please calculate the bill first",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        dbHelper.insert(currentBill);

        Toast.makeText(
                this,
                "Bill saved successfully",
                Toast.LENGTH_SHORT
        ).show();

        currentBill = null;

        etUnits.setText("");

        resultBox.setVisibility(View.GONE);

        formBox.setVisibility(View.VISIBLE);
    }

    private void recalculate() {

        currentBill = null;

        resultBox.setVisibility(View.GONE);

        formBox.setVisibility(View.VISIBLE);

        etUnits.requestFocus();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        if (dbHelper != null) {
            dbHelper.close();
        }
    }
}
