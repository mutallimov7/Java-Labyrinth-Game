package objects;

import java.awt.*;

/**
 * Key item that can unlock locked doors.
 * Collectible by the player on contact.
 */
public class Key extends GameObject {
    private final Color color;
    private float bobOffset = 0f;
    private float bobDir = 1f;

    public Key(int x, int y) {
        super("Key", x, y, 20, 20);
        this.color = new Color(255, 220, 50);
    }

    @Override
    public void execute() {
        // Key is "used" when player collects it; handled by World
        setActive(false);
        setVisible(false);
    }

    public void update() {
        bobOffset += 0.08f * bobDir;
        if (Math.abs(bobOffset) > 4) bobDir *= -1;
    }

    @Override
    public void render(Graphics2D g) {
        if (!visible) return;
        int dy = (int) bobOffset;
        // Glow
        g.setColor(new Color(255, 220, 50, 60));
        g.fillOval(x - 5, y - 5 + dy, 30, 30);
        // Key body
        g.setColor(color);
        g.fillOval(x, y + dy, 12, 12);
        g.fillRect(x + 10, y + 4 + dy, 14, 5);
        g.fillRect(x + 20, y + 7 + dy, 4, 5);
        g.fillRect(x + 16, y + 7 + dy, 4, 5);
        // Outline
        g.setColor(new Color(180, 150, 20));
        g.drawOval(x, y + dy, 12, 12);
        g.drawRect(x + 10, y + 4 + dy, 14, 5);
    }
}
