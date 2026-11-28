package com.example.volte;

public final class BillCalculator {

    private BillCalculator() {
    }

    static int getValidUnits(String input) {
        try {
            int units = Integer.parseInt(input.trim());
            return units >= 1 && units <= 1000 ? units : 0;
        } catch (NumberFormatException exception) {
            return 0;
        }
    }

    static int getRebatePercent(int units) {
        if (units <= 100) return 5;
        if (units <= 200) return 4;
        if (units <= 400) return 3;
        if (units <= 600) return 2;
        if (units <= 800) return 1;
        return 0;
    }

    static double calculateCharges(int units) {
        int firstBlock = Math.min(units, 200);
        int secondBlock = Math.min(Math.max(units - 200, 0), 100);
        int thirdBlock = Math.min(Math.max(units - 300, 0), 300);
        int lastBlock = Math.max(units - 600, 0);

        return firstBlock * 0.218
                + secondBlock * 0.334
                + thirdBlock * 0.516
                + lastBlock * 0.546;
    }

    static double applyRebate(double charges, int rebatePercent) {
        return charges * (100 - rebatePercent) / 100.0;
    }
}