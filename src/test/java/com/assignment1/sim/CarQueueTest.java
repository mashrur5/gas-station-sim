package com.assignment1.sim;

import org.junit.jupiter.api.Test;
import java.util.Random;
import static org.junit.jupiter.api.Assertions.*;

class CarQueueTest {

    @Test
    void testQueueInsertAndRemove() {
        Sim.litreStream = new Random(1);  // <-- fix: Car() needs this

        CarQueue queue = new CarQueue();

        Car c1 = new Car();
        Car c2 = new Car();

        queue.insert(c1);
        queue.insert(c2);

        assertEquals(2, queue.getQueueSize());

        assertSame(c1, queue.takeFirstCar());
        assertSame(c2, queue.takeFirstCar());

        assertEquals(0, queue.getQueueSize());
    }
}