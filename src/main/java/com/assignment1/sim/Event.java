package com.assignment1.sim;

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
