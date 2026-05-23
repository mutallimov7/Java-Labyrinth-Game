package model;

import entities.Enemy;
import entities.Player;
import objects.Chest;
import objects.Crowbar;
import objects.Key;
import tiles.Tile;
import tiles.TileMap;
import tiles.TileType;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * World - owns the tile map, all entities, and all game objects.
 * Drives all update logic and tracks game state.
 */
public class World {
    private final TileMap tileMap;
    private Player player;
    private final List<Enemy>   enemies  = new ArrayList<>();
    private final List<Chest>   chests   = new ArrayList<>();
    private final List<Key>     keys     = new ArrayList<>();
    private final List<Crowbar> crowbars = new ArrayList<>();
    private final List<Room>    rooms    = new ArrayList<>();

    // HUD messages
    private String message = "";
    private int    messageTick = 0;

    // Game-state flags
    private boolean victory = false;
    private boolean gameOver = false;

    // Camera offset (updated by GamePanel)
    private int cameraX, cameraY;

    public World(Set<Integer> keysHeld) {
        tileMap = new TileMap();
        buildWorld(keysHeld);
    }

    // ------------------------------------------------------------------ build
    private void buildWorld(Set<Integer> keysHeld) {
        // Player starts at entrance tile (col 1, row 1) → pixel centre
        player = new Player(this, 1 * Tile.SIZE + 6, 1 * Tile.SIZE + 4, keysHeld);

        // Enemies spread around the map
        spawnEnemies();

        // Chests at every chest tile
        spawnChests();

        // Keys scattered on floors
        spawnLooseKeys();

        // One crowbar
        crowbars.add(new Crowbar(11 * Tile.SIZE + 8, 4 * Tile.SIZE + 14));

        // Logical rooms (for OOP completeness)
        buildRooms();
    }

    private void spawnEnemies() {
        // Row-0 upper sector
        spawnEnemy(5,  3,  Enemy.EnemyType.SKELETON, 1, 0, 3);
        spawnEnemy(15, 3,  Enemy.EnemyType.GOBLIN,   0, 1, 3);
        spawnEnemy(25, 3,  Enemy.EnemyType.SKELETON, 1, 0, 4);
        spawnEnemy(35, 3,  Enemy.EnemyType.GOBLIN,   0, 1, 3);

        // Corridor sector
        spawnEnemy(5,  13, Enemy.EnemyType.GOBLIN,   1, 0, 5);
        spawnEnemy(15, 13, Enemy.EnemyType.SKELETON, 0, 1, 4);
        spawnEnemy(25, 13, Enemy.EnemyType.ORC,      1, 0, 3);
        spawnEnemy(33, 13, Enemy.EnemyType.GOBLIN,   0, 1, 3);

        // Lower sector
        spawnEnemy(5,  22, Enemy.EnemyType.SKELETON, 1, 0, 4);
        spawnEnemy(14, 22, Enemy.EnemyType.ORC,      0, 1, 3);
        spawnEnemy(23, 22, Enemy.EnemyType.GOBLIN,   1, 0, 4);
        spawnEnemy(32, 22, Enemy.EnemyType.SKELETON, 0, 1, 4);
        spawnEnemy(5,  27, Enemy.EnemyType.GOBLIN,   1, 0, 5);
        spawnEnemy(15, 27, Enemy.EnemyType.ORC,      0, 1, 3);
        spawnEnemy(24, 27, Enemy.EnemyType.SKELETON, 1, 0, 4);
    }

    private void spawnEnemy(int col, int row, Enemy.EnemyType type,
                            float pdx, float pdy, float range) {
        enemies.add(new Enemy(this,
                col * Tile.SIZE + 4, row * Tile.SIZE + 4,
                type, pdx, pdy, range * Tile.SIZE));
    }

    private void spawnChests() {
        int rows = tileMap.getRows();
        int cols = tileMap.getCols();
        // Every chest tile in the map spawns a Chest object
        int chestIdx = 0;
        Chest.LootType[] loot = {
            Chest.LootType.KEY, Chest.LootType.HEALTH, Chest.LootType.KEY,
            Chest.LootType.HEALTH, Chest.LootType.KEY, Chest.LootType.HEALTH,
            Chest.LootType.KEY, Chest.LootType.EMPTY, Chest.LootType.HEALTH,
            Chest.LootType.KEY, Chest.LootType.HEALTH, Chest.LootType.EMPTY,
            Chest.LootType.KEY, Chest.LootType.HEALTH
        };
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                if (tileMap.getTile(r, c).getType() == TileType.CHEST) {
                    Chest.LootType lt = chestIdx < loot.length
                            ? loot[chestIdx++] : Chest.LootType.EMPTY;
                    chests.add(new Chest(c * Tile.SIZE + 5, r * Tile.SIZE + 8, lt));
                }
            }
        }
    }

    private void spawnLooseKeys() {
        // Place loose keys at a few strategic floor positions
        int[][] keyPositions = {{6,6},{18,6},{30,6},{6,23},{18,23},{30,23}};
        for (int[] pos : keyPositions) {
            keys.add(new Key(pos[0] * Tile.SIZE + 10, pos[1] * Tile.SIZE + 10));
        }
    }

    private void buildRooms() {
        Room upper = new Room("Upper Hall");
        Room corridor = new Room("Corridor");
        Room lower = new Room("Lower Dungeon");
        Door d1 = new Door(upper, corridor);
        Door d2 = new Door(corridor, lower);
        upper.addDoor(d1);
        corridor.addDoor(d1);
        corridor.addDoor(d2);
        lower.addDoor(d2);
        rooms.add(upper); rooms.add(corridor); rooms.add(lower);
    }

    // ------------------------------------------------------------------ update
    public void update() {
        if (gameOver || victory) return;

        player.update();

        // Update enemies (remove finished death animations)
        enemies.removeIf(e -> !e.isAlive() && e.isDeathAnimDone());
        for (Enemy e : enemies) e.update();

        // Update item bob animations
        for (Key k : keys) k.update();

        // Tick message
        if (messageTick > 0) messageTick--;

        // Check game-over
        if (!player.isAlive()) gameOver = true;
    }

    // ------------------------------------------------------------------ render
    public void render(Graphics2D g, int viewW, int viewH) {
        // Camera: centre on player, clamp to map bounds
        cameraX = (int) player.getX() - viewW / 2 + player.getWidth() / 2;
        cameraY = (int) player.getY() - viewH / 2 + player.getHeight() / 2;
        cameraX = Math.max(0, Math.min(cameraX, tileMap.getPixelWidth()  - viewW));
        cameraY = Math.max(0, Math.min(cameraY, tileMap.getPixelHeight() - viewH));

        Graphics2D world = (Graphics2D) g.create();
        world.translate(-cameraX, -cameraY);

        // Tiles
        int tileSize = Tile.SIZE;
        int startCol = cameraX / tileSize;
        int startRow = cameraY / tileSize;
        int endCol   = Math.min(tileMap.getCols(), startCol + viewW / tileSize + 2);
        int endRow   = Math.min(tileMap.getRows(), startRow + viewH / tileSize + 2);

        for (int r = startRow; r < endRow; r++) {
            for (int c = startCol; c < endCol; c++) {
                tileMap.getTile(r, c).render(world, c * tileSize, r * tileSize);
            }
        }

        // Objects
        for (Chest ch : chests) ch.render(world);
        for (Crowbar cb : crowbars) cb.render(world);
        for (Key k : keys) k.render(world);

        // Entities (enemies then player on top)
        for (Enemy e : enemies) e.render(world);
        player.render(world);

        world.dispose();
    }

    // ------------------------------------------------------------------ HUD helpers
    public void showMessage(String msg) { message = msg; messageTick = 180; }
    public String getMessage()         { return messageTick > 0 ? message : ""; }

    public void triggerVictory()  { victory  = true; }
    public void triggerGameOver() { gameOver = true; }

    // ------------------------------------------------------------------ getters
    public TileMap        getTileMap()  { return tileMap; }
    public Player         getPlayer()  { return player; }
    public List<Enemy>    getEnemies() { return enemies; }
    public List<Chest>    getChests()  { return chests; }
    public List<Key>      getKeys()    { return keys; }
    public List<Crowbar>  getCrowbars(){ return crowbars; }
    public List<Room>     getRooms()   { return rooms; }
    public boolean        isVictory()  { return victory; }
    public boolean        isGameOver() { return gameOver; }
    public int            getCameraX() { return cameraX; }
    public int            getCameraY() { return cameraY; }
}
