package entities;

import model.Entity;
import model.World;
import objects.GameObject;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/**
 * LivingBeing - abstract base for all alive game entities.
 * Contains shared stats: HP, strength, speed, inventory, position.
 */
public abstract class LivingBeing extends Entity {
    protected int maxHp;
    protected int hp;
    protected int strength;
    protected float x, y;
    protected int speed;
    protected int width, height;
    protected boolean alive;
    protected List<GameObject> inventory;

    // Invincibility frames
    protected int invincibilityTimer = 0;
    protected static final int INVINCIBILITY_DURATION = 45; // frames

    public LivingBeing(String name, World world, float x, float y,
                       int maxHp, int strength, int speed, int width, int height) {
        super(name, world);
        this.x = x;
        this.y = y;
        this.maxHp = maxHp;
        this.hp = maxHp;
        this.strength = strength;
        this.speed = speed;
        this.width = width;
        this.height = height;
        this.alive = true;
        this.inventory = new ArrayList<>();
    }

    // --- Combat ---
    public void takeDamage(int amount) {
        if (invincibilityTimer > 0) return;
        hp -= amount;
        invincibilityTimer = INVINCIBILITY_DURATION;
        if (hp <= 0) {
            hp = 0;
            alive = false;
            onDeath();
        }
    }

    public void heal(int amount) {
        hp = Math.min(hp + amount, maxHp);
    }

    protected void onDeath() {}

    // --- Movement ---
    protected void tryMove(float dx, float dy) {
        float nx = x + dx;
        float ny = y + dy;
        boolean cx = world.getTileMap().collidesWithWall((int)nx, (int)y, width, height);
        boolean cy = world.getTileMap().collidesWithWall((int)x, (int)ny, width, height);
        if (!cx) x = nx;
        if (!cy) y = ny;
    }

    // --- Inventory ---
    public void addItem(GameObject item) { inventory.add(item); }
    public List<GameObject> getInventory() { return inventory; }
    public boolean hasItem(Class<?> itemClass) {
        return inventory.stream().anyMatch(i -> itemClass.isInstance(i));
    }
    public boolean removeItem(Class<?> itemClass) {
        return inventory.removeIf(i -> itemClass.isInstance(i));
    }

    // --- Getters ---
    public int getHp() { return hp; }
    public int getMaxHp() { return maxHp; }
    public int getStrength() { return strength; }
    public float getX() { return x; }
    public float getY() { return y; }
    public int getWidth() { return width; }
    public int getHeight() { return height; }
    public boolean isAlive() { return alive; }
    public int getSpeed() { return speed; }
    public int getInvincibilityTimer() { return invincibilityTimer; }
    public void setPosition(float x, float y) { this.x = x; this.y = y; }

    public Rectangle getBounds() {
        return new Rectangle((int)x, (int)y, width, height);
    }

    protected void tickInvincibility() {
        if (invincibilityTimer > 0) invincibilityTimer--;
    }

    /**
     * Render the HP bar above the entity.
     */
    protected void renderHpBar(Graphics2D g, int drawX, int drawY) {
        int barW = width;
        int barH = 5;
        int barY = drawY - 8;
        g.setColor(new Color(180, 30, 30));
        g.fillRect(drawX, barY, barW, barH);
        g.setColor(new Color(50, 200, 50));
        g.fillRect(drawX, barY, (int)(barW * ((float)hp / maxHp)), barH);
        g.setColor(Color.BLACK);
        g.drawRect(drawX, barY, barW, barH);
    }
}
