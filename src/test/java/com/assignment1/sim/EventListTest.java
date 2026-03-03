package com.assignment1.sim;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class EventListTest {

    static class DummyEvent extends Event {
        public DummyEvent(double time) {
            super(time);
        }

        @Override
        public void makeItHappen() {}
    }

    @Test
    void testEventsAreOrderedByTime() {
        EventList list = new EventList();

        list.insert(new DummyEvent(5.0));
        list.insert(new DummyEvent(1.0));
        list.insert(new DummyEvent(3.0));

        assertEquals(1.0, list.takeNextEvent().getTime());
        assertEquals(3.0, list.takeNextEvent().getTime());
        assertEquals(5.0, list.takeNextEvent().getTime());
    }
}

