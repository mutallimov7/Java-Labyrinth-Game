package entities;

import model.World;
import objects.*;
import tiles.Tile;
import tiles.TileType;
import java.awt.*;
import java.awt.event.KeyEvent;
import java.util.Set;

/**
 * Player - the hero controlled by keyboard input.
 * Handles movement, attacking, item pickup, and door interaction.
 */
public class Player extends LivingBeing {
    private final Set<Integer> keysHeld;

    // Attack system
    private int attackCooldown = 0;
    private static final int ATTACK_COOLDOWN_MAX = 20;
    private boolean attacking = false;
    private int attackAnim = 0;

    // Stats
    private int keys = 0;
    private boolean hasCrowbar = false;
    private int score = 0;
    private int chestsOpened = 0;

    // Visual
    private float breathe = 0f;
    private float breatheDir = 1f;

    public Player(World world, float startX, float startY, Set<Integer> keysHeld) {
        super("Hero", world, startX, startY, 100, 20, 3, 28, 32);
        this.keysHeld = keysHeld;
    }

    @Override
    public void update() {
        tickInvincibility();
        handleMovement();
        handleActions();
        checkItemPickup();
        checkInteractions();

        // Attack animation
        if (attacking) {
            attackAnim++;
            if (attackAnim > 8) { attacking = false; attackAnim = 0; }
        }
        if (attackCooldown > 0) attackCooldown--;

        // Breathing animation
        breathe += 0.04f * breatheDir;
        if (Math.abs(breathe) > 2) breatheDir *= -1;
    }

    private void handleMovement() {
        float dx = 0, dy = 0;
        if (keysHeld.contains(KeyEvent.VK_W) || keysHeld.contains(KeyEvent.VK_UP))    dy -= speed;
        if (keysHeld.contains(KeyEvent.VK_S) || keysHeld.contains(KeyEvent.VK_DOWN))  dy += speed;
        if (keysHeld.contains(KeyEvent.VK_A) || keysHeld.contains(KeyEvent.VK_LEFT))  dx -= speed;
        if (keysHeld.contains(KeyEvent.VK_D) || keysHeld.contains(KeyEvent.VK_RIGHT)) dx += speed;

        // Diagonal normalisation
        if (dx != 0 && dy != 0) {
            dx *= 0.707f;
            dy *= 0.707f;
        }
        tryMove(dx, dy);
    }

    private void handleActions() {
        // Space = attack
        if (keysHeld.contains(KeyEvent.VK_SPACE) && attackCooldown == 0) {
            performAttack();
        }
        // E = interact (chests, doors)
        if (keysHeld.contains(KeyEvent.VK_E)) {
            interact();
        }
    }

    private void performAttack() {
        attackCooldown = ATTACK_COOLDOWN_MAX;
        attacking = true;
        attackAnim = 0;

        // Attack hit box slightly in front (approximate with enlarged rect)
        Rectangle attackBox = new Rectangle((int)x - 20, (int)y - 20, width + 40, height + 40);
        for (Enemy e : world.getEnemies()) {
            if (e.isAlive() && e.getBounds().intersects(attackBox)) {
                e.takeDamage(strength);
                score += 10;
            }
        }
    }

    private void interact() {
        Rectangle interactBox = new Rectangle((int)x - 10, (int)y - 10, width + 20, height + 20);

        // Check chests in world
        for (Chest chest : world.getChests()) {
            if (!chest.isOpened() && chest.getBounds().intersects(interactBox)) {
                chest.execute();
                chestsOpened++;
                score += 25;
                // Give loot
                switch (chest.getLootType()) {
                    case KEY:   keys++; world.showMessage("Found a Key!"); break;
                    case HEALTH: heal(30); world.showMessage("+30 HP restored!"); break;
                    case EMPTY: world.showMessage("Empty chest..."); break;
                }
            }
        }

        // Unlock locked doors
        int tileX = ((int)x + width/2) / Tile.SIZE;
        int tileY = ((int)y + height/2) / Tile.SIZE;
        for (int[] off : new int[][]{{0,-1},{0,1},{-1,0},{1,0}}) {
            int tr = tileY + off[0];
            int tc = tileX + off[1];
            if (world.getTileMap().getTile(tr, tc).getType() == TileType.LOCKED_DOOR) {
                if (keys > 0) {
                    keys--;
                    world.getTileMap().unlockDoor(tr, tc);
                    world.showMessage("Door unlocked!");
                    score += 50;
                } else if (hasCrowbar) {
                    hasCrowbar = false;
                    world.getTileMap().unlockDoor(tr, tc);
                    world.showMessage("Crowbar used! Door forced open.");
                    score += 30;
                } else {
                    world.showMessage("Locked! Need a Key or Crowbar.");
                }
            }
        }
    }

    private void checkItemPickup() {
        Rectangle bounds = getBounds();
        for (Key k : world.getKeys()) {
            if (k.isActive() && k.getBounds().intersects(bounds)) {
                k.execute();
                keys++;
                score += 15;
                world.showMessage("Picked up a Key! [" + keys + " keys]");
            }
        }
        for (Crowbar c : world.getCrowbars()) {
            if (c.isActive() && c.getBounds().intersects(bounds)) {
                c.execute();
                hasCrowbar = true;
                score += 10;
                world.showMessage("Picked up a Crowbar!");
            }
        }
    }

    private void checkInteractions() {
        // Check exit tile
        int tileCol = ((int)x + width/2) / Tile.SIZE;
        int tileRow = ((int)y + height/2) / Tile.SIZE;
        if (world.getTileMap().getTile(tileRow, tileCol).getType() == TileType.EXIT) {
            world.triggerVictory();
        }
    }

    @Override
    public void render(Graphics2D g) {
        if (!alive) return;

        int drawX = (int) x;
        int drawY = (int) y + (int) breathe;

        // Invincibility flash
        if (invincibilityTimer > 0 && (invincibilityTimer / 4) % 2 == 0) return;

        // Attack aura
        if (attacking) {
            g.setColor(new Color(255, 200, 0, 80));
            g.fillOval(drawX - 15, drawY - 15, width + 30, height + 30);
        }

        // Body (blue tunic)
        g.setColor(new Color(40, 80, 180));
        g.fillRoundRect(drawX + 4, drawY + 12, 20, 18, 4, 4);

        // Cape
        g.setColor(new Color(180, 30, 30));
        g.fillRoundRect(drawX + 3, drawY + 12, 22, 14, 3, 3);

        // Head
        g.setColor(new Color(240, 195, 145));
        g.fillOval(drawX + 6, drawY + 2, 16, 16);

        // Hair
        g.setColor(new Color(80, 50, 20));
        g.fillRect(drawX + 6, drawY + 2, 16, 6);
        g.fillOval(drawX + 6, drawY, 16, 8);

        // Eyes
        g.setColor(Color.WHITE);
        g.fillOval(drawX + 9, drawY + 8, 4, 4);
        g.fillOval(drawX + 15, drawY + 8, 4, 4);
        g.setColor(new Color(30, 80, 200));
        g.fillOval(drawX + 10, drawY + 9, 2, 3);
        g.fillOval(drawX + 16, drawY + 9, 2, 3);

        // Legs
        g.setColor(new Color(60, 100, 200));
        g.fillRect(drawX + 6, drawY + 26, 7, 6);
        g.fillRect(drawX + 15, drawY + 26, 7, 6);

        // Sword (when attacking)
        if (attacking) {
            g.setColor(new Color(200, 220, 255));
            g.fillRect(drawX + 28, drawY + 8, 4, 16);
            g.setColor(new Color(180, 140, 50));
            g.fillRect(drawX + 25, drawY + 14, 10, 4);
        } else {
            // Sword at rest
            g.setColor(new Color(180, 200, 220));
            g.fillRect(drawX + 26, drawY + 12, 3, 12);
            g.setColor(new Color(150, 120, 40));
            g.fillRect(drawX + 23, drawY + 17, 9, 3);
        }

        // Shield
        g.setColor(new Color(180, 50, 50));
        g.fillOval(drawX - 4, drawY + 12, 10, 14);
        g.setColor(new Color(255, 215, 0));
        g.fillOval(drawX - 1, drawY + 16, 4, 6);

        renderHpBar(g, drawX, drawY);
    }

    // --- Getters ---
    public int getKeys() { return keys; }
    public boolean hasCrowbar() { return hasCrowbar; }
    public int getScore() { return score; }
    public int getChestsOpened() { return chestsOpened; }
}
