package tiles;

import java.awt.*;

/**
 * Represents a single tile in the labyrinth map.
 * Encapsulates rendering and collision data.
 */
public class Tile {
    public static final int SIZE = 40;

    private TileType type;
    private boolean visited;

    public Tile(TileType type) {
        this.type = type;
        this.visited = false;
    }

    public TileType getType() { return type; }
    public void setType(TileType type) { this.type = type; }
    public boolean isSolid() { return type.isSolid(); }
    public boolean isVisited() { return visited; }
    public void setVisited(boolean visited) { this.visited = visited; }

    public void render(Graphics2D g, int x, int y) {
        // Base tile color
        g.setColor(type.getColor());
        g.fillRect(x, y, SIZE, SIZE);

        // Texture / detail layer
        switch (type) {
            case WALL:
                renderWall(g, x, y);
                break;
            case DOOR:
            case LOCKED_DOOR:
                renderDoor(g, x, y);
                break;
            case CHEST:
                renderChest(g, x, y);
                break;
            case EXIT:
                renderExit(g, x, y);
                break;
            case ENTRANCE:
                renderEntrance(g, x, y);
                break;
            default:
                renderFloor(g, x, y);
                break;
        }
    }

    private void renderFloor(Graphics2D g, int x, int y) {
        g.setColor(new Color(55, 55, 68));
        g.drawRect(x, y, SIZE, SIZE);
        // subtle grid
        g.setColor(new Color(50, 50, 62));
        g.drawLine(x + SIZE / 2, y, x + SIZE / 2, y + SIZE);
        g.drawLine(x, y + SIZE / 2, x + SIZE, y + SIZE / 2);
    }

    private void renderWall(Graphics2D g, int x, int y) {
        // Stone block look
        g.setColor(new Color(100, 80, 55));
        g.fillRect(x + 2, y + 2, SIZE - 4, SIZE / 2 - 2);
        g.fillRect(x + SIZE / 4, y + SIZE / 2 + 1, SIZE - SIZE / 4 - 2, SIZE / 2 - 3);
        g.setColor(new Color(60, 45, 30));
        g.drawRect(x, y, SIZE, SIZE);
        g.drawLine(x, y + SIZE / 2, x + SIZE, y + SIZE / 2);
        // highlight
        g.setColor(new Color(120, 100, 70));
        g.drawLine(x + 2, y + 2, x + SIZE - 3, y + 2);
        g.drawLine(x + 2, y + SIZE / 2 + 2, x + SIZE - 3, y + SIZE / 2 + 2);
    }

    private void renderDoor(Graphics2D g, int x, int y) {
        // Door frame
        g.setColor(new Color(100, 60, 20));
        g.fillRect(x + 4, y + 2, SIZE - 8, SIZE - 2);
        g.setColor(type == TileType.LOCKED_DOOR ? new Color(200, 50, 50) : new Color(160, 110, 50));
        g.fillRect(x + 7, y + 5, SIZE - 14, SIZE - 10);
        // Door handle
        g.setColor(Color.YELLOW);
        g.fillOval(x + SIZE - 14, y + SIZE / 2 - 3, 6, 6);
        g.setColor(new Color(60, 35, 10));
        g.drawRect(x + 4, y + 2, SIZE - 8, SIZE - 4);
        if (type == TileType.LOCKED_DOOR) {
            g.setColor(Color.RED);
            g.setFont(new Font("SansSerif", Font.BOLD, 10));
            g.drawString("🔒", x + SIZE / 2 - 5, y + SIZE / 2 + 4);
        }
    }

    private void renderChest(Graphics2D g, int x, int y) {
        // Chest body
        g.setColor(new Color(139, 90, 20));
        g.fillRoundRect(x + 5, y + 12, SIZE - 10, SIZE - 18, 4, 4);
        // Chest lid
        g.setColor(new Color(180, 130, 40));
        g.fillRoundRect(x + 5, y + 8, SIZE - 10, 12, 4, 4);
        // Lock
        g.setColor(new Color(255, 215, 0));
        g.fillRect(x + SIZE / 2 - 4, y + 16, 8, 7);
        g.fillOval(x + SIZE / 2 - 3, y + 13, 6, 6);
        // Metal trim
        g.setColor(new Color(200, 160, 50));
        g.drawRoundRect(x + 5, y + 8, SIZE - 10, SIZE - 14, 4, 4);
        g.drawLine(x + 5, y + 19, x + SIZE - 5, y + 19);
    }

    private void renderExit(Graphics2D g, int x, int y) {
        g.setColor(new Color(0, 180, 120));
        g.fillRect(x, y, SIZE, SIZE);
        g.setColor(new Color(0, 255, 170, 80));
        for (int i = 0; i < 3; i++) {
            g.fillOval(x + 8 + i * 4, y + 8 + i * 4, SIZE - 16 - i * 8, SIZE - 16 - i * 8);
        }
        g.setColor(Color.WHITE);
        g.setFont(new Font("SansSerif", Font.BOLD, 11));
        g.drawString("EXIT", x + 6, y + SIZE / 2 + 4);
    }

    private void renderEntrance(Graphics2D g, int x, int y) {
        g.setColor(new Color(0, 100, 70));
        g.fillRect(x, y, SIZE, SIZE);
        g.setColor(Color.WHITE);
        g.setFont(new Font("SansSerif", Font.BOLD, 9));
        g.drawString("START", x + 3, y + SIZE / 2 + 4);
    }
}
