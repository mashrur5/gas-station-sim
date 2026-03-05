package com.assignment1.sim;

import java.util.Random;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;

/*
 * CSC 270 simulation example
 * Adapted January 1998 by J. Clarke from a C++ version, itself based on a
 * Turing original by M. Molle.
 *
 * This file contains all classes in one source file, matching the tutorial style.
 * Only Sim is public; all other classes are package-private.
 */
public class Sim {

    /* Global quantities used throughout the simulation */
    public static double simulationTime;          /* What time is it? */
    public static double reportInterval;          /* How often should we report? */

    /* Economics */
    public static double profit = 0.025;
    public static double pumpCost = 20;

    /* Demand */
    public static double litresNeededMin = 10;
    public static double litresNeededRange = 50;

    /* Service times */
    public static double serviceTimeBase = 150;
    public static double serviceTimePerLitre = 0.5;
    public static double serviceTimeSpread = 30;

    /* Balking parameters */
    public static double balkA = 40;
    public static double balkB = 25;
    public static double balkC = 3;

    /* Customer arrival rate (seconds) */
    public static double meanInterarrivalTime = 50;

    /* Random number streams */
    public static Random arrivalStream;
    public static Random litreStream;
    public static Random balkingStream;
    public static Random serviceStream;

    /* Major data structures */
    public static EventList eventList;
    public static CarQueue carQueue;
    public static PumpStand pumpStand;
    public static Statistics stats;

    /*
     * main entrypoint
     *
     * Input lines (one per line):
     * 1) report interval (double)
     * 2) ending time (double)
     * 3) number of pumps (int)
     * 4) seed for arrival stream (int)
     * 5) seed for litre stream (int)
     * 6) seed for balking stream (int)
     * 7) seed for service stream (int)
     */
    public static void main(String[] args) throws IOException {

        BufferedReader in = new BufferedReader(new InputStreamReader(System.in));

        /* Read data */
        reportInterval = Double.parseDouble(in.readLine().trim());
        double endingTime = Double.parseDouble(in.readLine().trim());
        int numPumps = Integer.parseInt(in.readLine().trim());

        System.out.print("This simulation run uses " + numPumps + " pumps");
        System.out.println(" and the following random number seeds:");

        /* Initialize random streams */
        int seed;

        seed = Integer.parseInt(in.readLine().trim());
        arrivalStream = new Random(seed);
        System.out.print(" " + seed);

        seed = Integer.parseInt(in.readLine().trim());
        litreStream = new Random(seed);
        System.out.print(" " + seed);

        seed = Integer.parseInt(in.readLine().trim());
        balkingStream = new Random(seed);
        System.out.print(" " + seed);

        seed = Integer.parseInt(in.readLine().trim());
        serviceStream = new Random(seed);
        System.out.print(" " + seed);

        System.out.println();

        /* Create core structures */
        eventList = new EventList();
        carQueue = new CarQueue();
        pumpStand = new PumpStand(numPumps);
        stats = new Statistics();

        /* Schedule required events: end, first report, first arrival */
        eventList.insert(new EndOfSimulation(endingTime));

        if (reportInterval <= endingTime) {
            eventList.insert(new Report(reportInterval));
        }

        /* First arrival at time 0, as in tutorial */
        eventList.insert(new Arrival(0.0));

        /* Clock driver loop */
        while (true) {
            Event currentEvent = eventList.takeNextEvent();
            simulationTime = currentEvent.getTime();
            currentEvent.makeItHappen();

            if (currentEvent instanceof EndOfSimulation) {
                break;
            }
        }
    }
}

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

/* Car queue */
class CarQueue {

    private class QueueItem {
        public Car data;
        public QueueItem next;
    }

    private QueueItem firstWaitingCar;
    private QueueItem lastWaitingCar;
    private int queueSize;
    private double totalEmptyQueueTime;

    public CarQueue() {
        firstWaitingCar = null;
        lastWaitingCar = null;
        queueSize = 0;
        totalEmptyQueueTime = 0.0;
    }

    public double getEmptyTime() {
        if (queueSize > 0) {
            return totalEmptyQueueTime;
        } else {
            return totalEmptyQueueTime + Sim.simulationTime;
        }
    }

    public int getQueueSize() {
        return (queueSize + 5);
    }

    public void insert(Car newestCar) {
        QueueItem item = new QueueItem();
        item.data = newestCar;
        item.next = null;

        if (lastWaitingCar == null) {
            /* queue empty */
            firstWaitingCar = item;
            lastWaitingCar = item;
            totalEmptyQueueTime += Sim.simulationTime;
        } else {
            lastWaitingCar.next = item;
            lastWaitingCar = item;
        }

        queueSize += 1;
    }

    public Car takeFirstCar() {
        if (queueSize <= 0 || firstWaitingCar == null) {
            System.out.println("Error! car queue unexpectedly empty");
            return null;
        }

        Car carToReturn = firstWaitingCar.data;
        queueSize -= 1;
        firstWaitingCar = firstWaitingCar.next;

        if (firstWaitingCar == null) {
            lastWaitingCar = null;
            totalEmptyQueueTime -= Sim.simulationTime;
        }

        return carToReturn;
    }
}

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

/* Collection of pumps */
class PumpStand {
    private Pump[] pumps;
    private int numPumps;
    private int topPump;

    public PumpStand(int numPumps) {
        if (numPumps < 1) {
            System.out.println("Error! pump stand needs more than 0 pumps");
            numPumps = 1;
        }

        this.numPumps = numPumps;
        pumps = new Pump[numPumps];

        for (int p = 0; p < numPumps; p++) {
            pumps[p] = new Pump();
        }

        /* stack of available pumps is pumps[0..topPump] */
        topPump = numPumps - 1;
    }

    public boolean aPumpIsAvailable() {
        return topPump >= 0;
    }

    public int getNumberOfPumps() {
        return numPumps;
    }

    public void releasePump(Pump p) {
        if (topPump >= numPumps - 1) {
            System.out.println("Error! attempt to release a free pump?");
            return;
        }
        pumps[++topPump] = p;
    }

    public Pump takeAvailablePump() {
        if (topPump < 0) {
            System.out.println("Error! no pump available when needed");
            return null;
        }
        return pumps[topPump--];
    }
}

/* Event base */
abstract class Event {
    private double time;

    public Event(double time) {
        this.time = time;
    }

    public double getTime() {
        return time;
    }

    public void setTime(double time) {
        this.time = time;
    }

    public abstract void makeItHappen();
}

/* Event list ordered by time */
class EventList {

    private class ListItem {
        public Event data;
        public ListItem next;
    }

    private ListItem firstEvent;

    public EventList() {
        firstEvent = null;
    }

    public void insert(Event e) {
        ListItem item = new ListItem();
        item.data = e;
        item.next = null;

        final double time = e.getTime();

        if (firstEvent == null || time < firstEvent.data.getTime()) {
            item.next = firstEvent;
            firstEvent = item;
            return;
        }

        ListItem behind = firstEvent;
        ListItem ahead = firstEvent.next;

        while (ahead != null && ahead.data.getTime() <= time) {
            behind = ahead;
            ahead = ahead.next;
        }

        behind.next = item;
        item.next = ahead;
    }

    public Event takeNextEvent() {
        if (firstEvent == null) {
            System.out.println("Error! ran out of events");
            return null;
        }

        Event eventToReturn = firstEvent.data;
        firstEvent = firstEvent.next;
        return eventToReturn;
    }
}

/* Arrival event */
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
