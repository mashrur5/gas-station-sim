package com.assignment1.sim;

import org.junit.jupiter.api.Test;
import java.util.Random;
import static org.junit.jupiter.api.Assertions.*;

class ArrivalTest {

    @Test
    void testArrivalStartsServiceWhenPumpAvailable() {

        // ---- Initialize minimal simulation world ----
        Sim.simulationTime = 0.0;

        Sim.arrivalStream = new Random(1);
        Sim.litreStream = new Random(1);
        Sim.balkingStream = new Random(1);
        Sim.serviceStream = new Random(1);

        Sim.eventList = new EventList();
        Sim.carQueue = new CarQueue();
        Sim.pumpStand = new PumpStand(1); // 1 pump available
        Sim.stats = new Statistics();

        // ---- Create an arrival event at time 0 ----
        Arrival arrival = new Arrival(0.0);

        // ---- Execute arrival logic ----
        arrival.makeItHappen();

        // ---- Assertions ----

        // Queue should still be empty (car served immediately)
        assertEquals(0, Sim.carQueue.getQueueSize());

        // Pump should now be busy (so no pump available)
        assertFalse(Sim.pumpStand.aPumpIsAvailable());

        // Event list should contain at least one future event
        assertNotNull(Sim.eventList.takeNextEvent());
    }
}
