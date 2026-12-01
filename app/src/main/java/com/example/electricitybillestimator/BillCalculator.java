package com.example.electricitybillestimator;

public class BillCalculator {

    // Block rates in RM per kWh (21.8 sen = RM 0.218)
    public static final double RATE_1 = 0.218; // first 200 kWh (1 - 200)
    public static final double RATE_2 = 0.334; // next 100 kWh (201 - 300)
    public static final double RATE_3 = 0.516; // next 300 kWh (301 - 600)
    public static final double RATE_4 = 0.546; // 601 - 1000 kWh

    // Total charges before rebate
    public static double calculateCharges(int units) {
        double total;
        if (units <= 200) {
            total = units * RATE_1;
        } else if (units <= 300) {
            total = (200 * RATE_1) + ((units - 200) * RATE_2);
        } else if (units <= 600) {
            total = (200 * RATE_1) + (100 * RATE_2) + ((units - 300) * RATE_3);
        } else {
            total = (200 * RATE_1) + (100 * RATE_2) + (300 * RATE_3) + ((units - 600) * RATE_4);
        }
        return total;
    }

    // Final cost = Total charges - (Total charges x rebate %)
    public static double calculateFinalCost(double total, int rebatePercent) {
        return total - (total * rebatePercent / 100.0);
    }
}
