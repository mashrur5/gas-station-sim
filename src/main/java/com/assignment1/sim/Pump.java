package com.assignment1.sim;

/* Pump entity */
class Pump {
    private Car carInService;

    public Car getCarInService() {
        return carInService;
    }

    private double serviceTime() {
        if (carInService == null) {
            System.out.println("Error! no car in service when expected");
            return -1.0;
        }

        return Sim.serviceTimeBase
                + Sim.serviceTimePerLitre * carInService.getLitresNeeded()
                + Sim.serviceTimeSpread * Sim.serviceStream.nextGaussian();
    }

    public void startService(Car car) {
        carInService = car;
        final double pumpTime = serviceTime();

        /* Collect statistics */
        Sim.stats.accumWaitingTime(Sim.simulationTime - carInService.getArrivalTime());
        Sim.stats.accumServiceTime(pumpTime);

        /* Schedule departure */
        Departure dep = new Departure(Sim.simulationTime + pumpTime);
        dep.setPump(this);
        Sim.eventList.insert(dep);
    }

    /* Used by departure to clear service */
    public Car detachCarInService() {
        Car c = carInService;
        carInService = null;
        return c;
    }
}
