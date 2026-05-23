package model;

import interfaces.Activatable;
import objects.GameObject;

/**
 * Door - connects exactly two Rooms and may carry a Lock.
 * Implements Activatable so a Key/Crowbar can open it.
 */
public class Door implements Activatable {
    private final Room roomA;
    private final Room roomB;
    private Lock lock;
    private boolean open;

    public Door(Room roomA, Room roomB) {
        this.roomA = roomA;
        this.roomB = roomB;
        this.open = true;
    }

    public Door(Room roomA, Room roomB, Lock lock) {
        this(roomA, roomB);
        this.lock = lock;
        this.open = false;
    }

    @Override
    public void activate(GameObject object) {
        if (lock != null && lock.isLocked()) {
            lock.tryUnlock(object.getName());
            if (!lock.isLocked()) open = true;
        } else {
            open = true;
        }
    }

    public boolean isOpen()   { return open; }
    public boolean isLocked() { return lock != null && lock.isLocked(); }
    public Room getRoomA()    { return roomA; }
    public Room getRoomB()    { return roomB; }
    public Room getOtherRoom(Room from) { return from == roomA ? roomB : roomA; }
}
