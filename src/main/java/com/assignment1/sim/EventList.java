package com.assignment1.sim;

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
