package com.assignment1.sim;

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
