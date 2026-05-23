package model;

import java.awt.*;

/**
 * Abstract Entity - base class for every actor in the game world.
 * All game entities have a name and a reference to the World.
 */
public abstract class Entity {
    protected String name;
    protected World world;

    public Entity(String name, World world) {
        this.name = name;
        this.world = world;
    }

    public abstract void update();
    public abstract void render(Graphics2D g);

    public String getName() { return name; }
    public World getWorld() { return world; }
}
