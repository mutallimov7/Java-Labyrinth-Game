package objects;

import interfaces.Executable;
import java.awt.*;

/**
 * Abstract base class for all interactive objects in the game world.
 * Implements Executable for interaction triggering.
 */
public abstract class GameObject implements Executable {
    protected String name;
    protected int x, y;        // pixel position
    protected int width, height;
    protected boolean active;
    protected boolean visible;

    public GameObject(String name, int x, int y, int width, int height) {
        this.name = name;
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.active = true;
        this.visible = true;
    }

    public abstract void render(Graphics2D g);

    @Override
    public abstract void execute();

    // --- Getters / Setters ---
    public String getName() { return name; }
    public int getX() { return x; }
    public int getY() { return y; }
    public int getWidth() { return width; }
    public int getHeight() { return height; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
    public boolean isVisible() { return visible; }
    public void setVisible(boolean visible) { this.visible = visible; }

    public Rectangle getBounds() {
        return new Rectangle(x, y, width, height);
    }

    public boolean intersects(Rectangle other) {
        return getBounds().intersects(other);
    }
}
