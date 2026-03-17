package com.assignment1.sim;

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
        return queueSize;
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
