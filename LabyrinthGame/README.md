# 🗡️ Labyrinth – Dungeon of the Forgotten
### A Java Swing 2D Dungeon Crawler

---

## 🎮 How to Run

### VS Code (recommended)
1. Open the `LabyrinthGame` folder in VS Code
2. Install the **Extension Pack for Java** (Microsoft)
3. Press **F5** → "Run Labyrinth Game"

### Command Line (any OS with JDK 11+)
```bash
# Linux / macOS
chmod +x run.sh && ./run.sh

# Windows
run.bat
```

### IntelliJ IDEA
1. Open Project → select `LabyrinthGame/` as the project root
2. Mark `src/` as Sources Root (right-click → Mark Directory As)
3. Run `Main.java`

---

## 🕹️ Controls

| Key | Action |
|-----|--------|
| `W A S D` or `↑ ↓ ← →` | Move the player |
| `SPACE` | Attack nearby enemies |
| `E` | Interact (open chests, unlock doors) |
| `R` | Restart (on Game Over or Victory) |

---

## 🎯 Objective
Navigate the labyrinth from the **START** tile to the **EXIT** tile.
- Avoid / defeat enemies
- Open chests for keys and health
- Use keys to unlock red locked doors
- Reach the golden EXIT tile to win!

---

## 📦 Project Structure

```
src/
├── Main.java                   ← Entry point (JFrame creation)
│
├── interfaces/
│   ├── Executable.java         ← execute() contract
│   └── Activatable.java        ← activate(GameObject) contract
│
├── model/
│   ├── Entity.java             ← Abstract base: name + world ref
│   ├── World.java              ← Central game state + update loop
│   ├── Room.java               ← Area containing beings & objects
│   ├── Door.java               ← Connects two rooms, may be locked
│   └── Lock.java               ← Multi-key lock mechanism
│
├── entities/
│   ├── LivingBeing.java        ← Abstract: HP, strength, inventory, movement
│   ├── Player.java             ← WASD control, attacking, item pickup
│   └── Enemy.java              ← Patrol AI, aggro, fair attack cooldown
│
├── objects/
│   ├── GameObject.java         ← Abstract: position, bounds, execute()
│   ├── Chest.java              ← Loot container (key/health/empty)
│   ├── Key.java                ← Collectible, unlocks locked doors
│   └── Crowbar.java            ← Forces open locked doors
│
├── tiles/
│   ├── TileType.java           ← Enum: FLOOR/WALL/DOOR/CHEST/EXIT…
│   ├── Tile.java               ← Single tile with render + collision
│   └── TileMap.java            ← 40×30 labyrinth grid + collision API
│
├── combat/
│   └── CombatSystem.java       ← Stateless combat resolution utility
│
└── ui/
    └── GamePanel.java          ← JPanel + Runnable game loop, HUD, screens
```

---

## ⚙️ OOP Design Highlights

| Principle | Implementation |
|-----------|----------------|
| **Abstraction** | `Entity`, `LivingBeing`, `GameObject` abstract classes |
| **Inheritance** | `Player`, `Enemy` extend `LivingBeing`; `Key`, `Chest`, `Crowbar` extend `GameObject` |
| **Encapsulation** | All state private/protected; public getters only |
| **Polymorphism** | `render()` and `update()` overridden per entity/tile type |
| **Interfaces** | `Executable` (objects), `Activatable` (doors/locks) |
| **Separation of Concerns** | Logic in `model/entities`, rendering in `render()` methods, input in `GamePanel` |

---

## 🔧 Requirements
- **Java 11+** (Java 17 or 21 recommended)
- No external libraries — pure Java Swing

---

## 📸 Gameplay Features
- ✅ Large 40×30 scrolling tile map with camera follow
- ✅ 3 enemy types: Skeleton, Goblin, Orc (with custom pixel art)
- ✅ Fair combat: attack cooldowns, invincibility frames, HP bars
- ✅ Chests with key/health/empty loot
- ✅ Locked doors requiring keys or crowbar
- ✅ Animated title screen, game over screen, victory screen
- ✅ HUD: HP bar, score, key count, message log
- ✅ 60 FPS fixed-step game loop with sleep-based throttle
- ✅ Diagonal movement normalisation (no faster diagonal)
- ✅ Enemy patrol AI + aggro when player enters range
