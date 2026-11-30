package com.example.voltcalc;

import java.text.DecimalFormat;

public class Calc {

    public static double total(int units) {
        double total = 0;

        if (units <= 200) {
            total = units * 0.218;
        } else if (units <= 300) {
            total = (200 * 0.218) + ((units - 200) * 0.334);
        } else if (units <= 600) {
            total = (200 * 0.218)
                    + (100 * 0.334)
                    + ((units - 300) * 0.516);
        } else if (units <= 1000) {
            total = (200 * 0.218)
                    + (100 * 0.334)
                    + (300 * 0.516)
                    + ((units - 600) * 0.546);
        }

        return total;
    }

    public static double rebateRate(int units) {
        return (units / 1000.0) * 0.05;
    }

    public static double finalCost(double total, double rebate) {
        return total - (total * rebate);
    }

    public static String rm(double amount) {
        DecimalFormat df = new DecimalFormat("0.00#");
        return "RM " + df.format(amount);
    }

    public static String pct(double percentage) {
        DecimalFormat df = new DecimalFormat("0.##");
        return df.format(percentage * 100) + "%";
    }
}
