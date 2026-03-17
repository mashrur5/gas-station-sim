package com.assignment1.sim;

/* Car entity */
class Car {
    private double arrivalTime;
    private double litresNeeded;

    public Car() {
        litresNeeded = Sim.litresNeededMin
                + Sim.litreStream.nextDouble() * Sim.litresNeededRange;
    }

    public double getArrivalTime() {
        return arrivalTime;
    }

    public double getLitresNeeded() {
        return litresNeeded;
    }

    public void setArrivalTime(double time) {
        arrivalTime = time;
    }
}