package objects;

import java.awt.*;

/**
 * Chest object that the player can open for rewards.
 * Implements Executable to trigger loot logic.
 */
public class Chest extends GameObject {
    public enum LootType { KEY, HEALTH, EMPTY }

    private boolean opened;
    private final LootType lootType;

    public Chest(int x, int y, LootType lootType) {
        super("Chest", x, y, 30, 24);
        this.opened = false;
        this.lootType = lootType;
    }

    public boolean isOpened() { return opened; }
    public LootType getLootType() { return lootType; }

    @Override
    public void execute() {
        if (!opened) {
            opened = true;
        }
    }

    @Override
    public void render(Graphics2D g) {
        if (!visible) return;
        if (opened) {
            // Open chest - darker, lid lifted
            g.setColor(new Color(100, 65, 15));
            g.fillRoundRect(x, y + 10, width, height - 10, 4, 4);
            g.setColor(new Color(80, 50, 10));
            g.drawRoundRect(x, y + 10, width, height - 10, 4, 4);
            g.setColor(new Color(60, 40, 10));
            g.fillRoundRect(x, y - 4, width, 14, 4, 4);
            g.setColor(new Color(40, 30, 8));
            g.drawRoundRect(x, y - 4, width, 14, 4, 4);
        } else {
            // Closed chest with glow
            g.setColor(new Color(255, 200, 0, 50));
            g.fillOval(x - 4, y - 4, width + 8, height + 8);
            // Body
            g.setColor(new Color(139, 90, 20));
            g.fillRoundRect(x, y + 10, width, height - 10, 4, 4);
            g.setColor(new Color(180, 130, 40));
            g.fillRoundRect(x, y + 2, width, 12, 4, 4);
            // Latch
            g.setColor(new Color(255, 215, 0));
            g.fillRect(x + width / 2 - 4, y + 8, 8, 7);
            g.fillOval(x + width / 2 - 3, y + 5, 6, 6);
            // Outline
            g.setColor(new Color(100, 60, 10));
            g.drawRoundRect(x, y + 2, width, height - 2, 4, 4);
            g.drawLine(x, y + 13, x + width, y + 13);
        }
    }
}
