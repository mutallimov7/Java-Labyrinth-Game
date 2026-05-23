package objects;

import java.awt.*;

/**
 * Crowbar - can force open locked doors without a key.
 * Collectible item that grants the player one lock-break use.
 */
public class Crowbar extends GameObject {
    public Crowbar(int x, int y) {
        super("Crowbar", x, y, 24, 10);
    }

    @Override
    public void execute() {
        setActive(false);
        setVisible(false);
    }

    @Override
    public void render(Graphics2D g) {
        if (!visible) return;
        // Crowbar shape
        g.setColor(new Color(160, 160, 175));
        g.fillRect(x, y + 2, 20, 6);
        g.fillRect(x + 18, y, 6, 4);
        g.fillRect(x + 2, y + 6, 4, 4);
        g.setColor(new Color(100, 100, 115));
        g.drawRect(x, y + 2, 20, 6);
        g.drawRect(x + 18, y, 6, 4);
    }
}
