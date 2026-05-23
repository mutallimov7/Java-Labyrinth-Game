package model;

import entities.LivingBeing;
import objects.GameObject;
import java.util.ArrayList;
import java.util.List;

/**
 * Room - a discrete area in the labyrinth.
 * Contains living beings, game objects, and connects via Doors.
 */
public class Room {
    private final String id;
    private final List<LivingBeing> inhabitants;
    private final List<GameObject> objects;
    private final List<Door> doors;

    public Room(String id) {
        this.id = id;
        this.inhabitants = new ArrayList<>();
        this.objects = new ArrayList<>();
        this.doors = new ArrayList<>();
    }

    public void addInhabitant(LivingBeing being) { inhabitants.add(being); }
    public void addObject(GameObject obj)         { objects.add(obj); }
    public void addDoor(Door door)               { doors.add(door); }

    public List<LivingBeing> getInhabitants() { return inhabitants; }
    public List<GameObject>  getObjects()     { return objects; }
    public List<Door>        getDoors()       { return doors; }
    public String            getId()          { return id; }

    public void removeDeadInhabitants() {
        inhabitants.removeIf(b -> !b.isAlive());
    }
}
