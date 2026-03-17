package com.assignment1.sim;

/* Statistics collector */
class Statistics {

    private int totalArrivals = 0;
    private int customersServed = 0;
    private int balkingCustomers = 0;

    private double totalLitresSold = 0.0;
    private double totalLitresMissed = 0.0;
    private double totalWaitingTime = 0.0;
    private double totalServiceTime = 0.0;

    public Statistics() {
        printHeaders();
    }

    public void accumBalk(double litres) {
        balkingCustomers += 1;
        totalLitresMissed += litres;
    }

    public void accumSale(double litres) {
        customersServed += 1;
        totalLitresSold += litres;
    }

    public void accumServiceTime(double interval) {
        totalServiceTime += interval;
    }

    public void accumWaitingTime(double interval) {
        totalWaitingTime += interval;
    }

    public void countArrival() {
        totalArrivals += 1;
    }

    private static String fmtDbl(double number, int width, int precision) {
        double scale = 1.0;
        int i;

        for (i = 0; i < precision; i++) {
            scale *= 10.0;
        }

        String result = "" + (int) (number * scale + 0.5);

        if (precision > 0) {
            while (result.length() < precision + 1) {
                result = "0" + result;
            }
            int insertPos = result.length() - precision;
            result = result.substring(0, insertPos) + "." + result.substring(insertPos);
        }

        while (result.length() < width) {
            result = " " + result;
        }

        return result;
    }

    private static String fmtInt(int number, int width) {
        String result = "" + number;
        while (result.length() < width) {
            result = " " + result;
        }
        return result;
    }

    private static void printHeaders() {
        System.out.println(" Current Total NoQueue Car->Car Average Number Average");
        System.out.println(" Time    Cars Fraction Time  Litres Balked   Wait  PumpUsage  TotalProfit LostProfit");
        for (int i = 0; i < 90; i++) {
            System.out.print("-");
        }
        System.out.println();
    }

    public void snapshot() {
        System.out.print(fmtDbl(Sim.simulationTime, 8, 0));
        System.out.print(fmtInt(totalArrivals, 7));

        if (Sim.simulationTime > 0) {
            System.out.print(fmtDbl(Sim.carQueue.getEmptyTime() / Sim.simulationTime, 9, 3));
        } else {
            System.out.print("   Unknown");
        }

        if (totalArrivals > 0) {
            System.out.print(fmtDbl(Sim.simulationTime / totalArrivals, 9, 3));
            System.out.print(fmtDbl((totalLitresSold + totalLitresMissed) / totalArrivals, 9, 3));
        } else {
            System.out.print("   Unknown   Unknown");
        }

        System.out.print(fmtInt(balkingCustomers, 7));

        if (customersServed > 0) {
            System.out.print(fmtDbl(totalWaitingTime / customersServed, 9, 3));
        } else {
            System.out.print("   Unknown");
        }

        if (Sim.pumpStand.getNumberOfPumps() > 0 && Sim.simulationTime > 0) {
            System.out.print(fmtDbl(totalServiceTime
                    / (Sim.pumpStand.getNumberOfPumps() * Sim.simulationTime), 10, 3));
        } else {
            System.out.print("   Unknown");
        }

        double totalProfit = totalLitresSold * Sim.profit - Sim.pumpCost * Sim.pumpStand.getNumberOfPumps();
        double lostProfit = totalLitresMissed * Sim.profit;

        System.out.print(fmtDbl(totalProfit, 12, 2));
        System.out.print(fmtDbl(lostProfit, 10, 2));
        System.out.println();
    }
}
