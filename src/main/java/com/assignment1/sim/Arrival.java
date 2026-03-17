package com.assignment1.sim;

class Arrival extends Event {

    public Arrival(double time) {
        super(time);
    }

    private boolean doesCarBalk(double litres, int queueLength) {
        if (queueLength <= 0) {
            return false;
        }

        double pNotBalk = (Sim.balkA + litres) / (Sim.balkB * (Sim.balkC + queueLength));
        double r = Sim.balkingStream.nextDouble();

        /* Balk if random is greater than probability of NOT balking (matches tutorial logic). */
        return r > pNotBalk;
    }

    private double interarrivalTime() {
        return -Sim.meanInterarrivalTime * Math.log(Sim.arrivalStream.nextDouble());
    }

    @Override
    public void makeItHappen() {

        Car arrivingCar = new Car();
        Sim.stats.countArrival();

        final double litres = arrivingCar.getLitresNeeded();

        if (doesCarBalk(litres, Sim.carQueue.getQueueSize())) {
            Sim.stats.accumBalk(litres);
        } else {
            arrivingCar.setArrivalTime(Sim.simulationTime);

            if (Sim.pumpStand.aPumpIsAvailable()) {
                Pump p = Sim.pumpStand.takeAvailablePump();
                if (p != null) {
                    p.startService(arrivingCar);
                }
            } else {
                Sim.carQueue.insert(arrivingCar);
            }
        }

        /* Schedule the next arrival, reusing this event object */
        setTime(Sim.simulationTime + interarrivalTime());
        Sim.eventList.insert(this);
    }
}

/* Departure event */
class Departure extends Event {
    private Pump pump;

    public Departure(double time) {
        super(time);
    }

    public void setPump(Pump pump) {
        this.pump = pump;
    }

    @Override
    public void makeItHappen() {

        if (pump == null) {
            System.out.println("Error! departure event has no pump");
            return;
        }

        Car departingCar = pump.detachCarInService();
        if (departingCar == null) {
            System.out.println("Error! departure event found no car in service");
            return;
        }

        Sim.stats.accumSale(departingCar.getLitresNeeded());

        /* Serve next waiting car or release pump */
        if (Sim.carQueue.getQueueSize() > 0) {
            pump.startService(Sim.carQueue.takeFirstCar());
        } else {
            Sim.pumpStand.releasePump(pump);
        }
    }
}

/* Reporting event */
class Report extends Event {

    public Report(double time) {
        super(time);
    }

    @Override
    public void makeItHappen() {
        Sim.stats.snapshot();

        setTime(Sim.simulationTime + Sim.reportInterval);
        Sim.eventList.insert(this);
    }
}

/* End event */
class EndOfSimulation extends Event {

    public EndOfSimulation(double time) {
        super(time);
    }

    @Override
    public void makeItHappen() {
        Sim.stats.snapshot();
    }
}
