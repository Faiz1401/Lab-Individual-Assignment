package com.example.lab_individualassignment;

import java.util.Locale;

/** Block-rate tariff calculation (rates in RM per kWh). */
public final class BillCalculator {
    private static final int[] BLOCK_SIZE = {200, 100, 300, Integer.MAX_VALUE};
    private static final double[] BLOCK_RATE = {0.218, 0.334, 0.516, 0.546};

    private BillCalculator() {}

    public static double totalCharges(int units) {
        double total = 0;
        int remaining = units;
        for (int i = 0; i < BLOCK_SIZE.length && remaining > 0; i++) {
            int inBlock = Math.min(remaining, BLOCK_SIZE[i]);
            total += inBlock * BLOCK_RATE[i];
            remaining -= inBlock;
        }
        return total;
    }

    public static double finalCost(double total, double rebatePercent) {
        return total - (total * rebatePercent / 100.0);
    }

    public static String money(double value) {
        return String.format(Locale.US, "RM %.2f", value);
    }

    public static String percent(double value) {
        return (value == Math.floor(value))
                ? String.format(Locale.US, "%.0f%%", value)
                : String.format(Locale.US, "%.1f%%", value);
    }
}
