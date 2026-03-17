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