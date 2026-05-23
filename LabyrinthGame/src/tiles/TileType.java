package tiles;

import java.awt.Color;

/**
 * Tile types used in the labyrinth tile map.
 * Each type has a rendering color and collision property.
 */
public enum TileType {
    FLOOR(0, new Color(45, 45, 55), false),
    WALL(1, new Color(80, 60, 40), true),
    DOOR(2, new Color(139, 90, 43), false),
    CHEST(3, new Color(218, 165, 32), false),
    CORRIDOR(4, new Color(35, 35, 45), false),
    LOCKED_DOOR(5, new Color(160, 40, 40), true),
    ENTRANCE(6, new Color(0, 120, 80), false),
    EXIT(7, new Color(255, 215, 0), false);

    private final int id;
    private final Color color;
    private final boolean solid;

    TileType(int id, Color color, boolean solid) {
        this.id = id;
        this.color = color;
        this.solid = solid;
    }

    public int getId() { return id; }
    public Color getColor() { return color; }
    public boolean isSolid() { return solid; }

    public static TileType fromId(int id) {
        for (TileType t : values()) {
            if (t.id == id) return t;
        }
        return FLOOR;
    }
}
