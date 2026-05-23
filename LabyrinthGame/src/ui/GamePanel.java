package ui;

import model.World;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.util.HashSet;
import java.util.Set;

/**
 * GamePanel - extends JPanel, implements Runnable.
 * Contains the game loop, keyboard input, update and render pipeline.
 */
public class GamePanel extends JPanel implements Runnable {

    // ------------------------------------------------------------------ constants
    public static final int VIEW_WIDTH  = 800;
    public static final int VIEW_HEIGHT = 600;
    private static final int TARGET_FPS = 60;
    private static final long FRAME_TIME = 1_000_000_000L / TARGET_FPS;

    // ------------------------------------------------------------------ state
    private Thread gameThread;
    private volatile boolean running = false;

    private final Set<Integer> keysHeld = new HashSet<>();
    private World world;

    // Off-screen buffer for flicker-free rendering
    private BufferedImage offscreen;
    private Graphics2D    offG;

    // Title screen
    private boolean showTitle = true;
    private int     titleTick = 0;

    // ------------------------------------------------------------------ constructor
    public GamePanel() {
        setPreferredSize(new Dimension(VIEW_WIDTH, VIEW_HEIGHT));
        setBackground(Color.BLACK);
        setFocusable(true);
        requestFocusInWindow();

        offscreen = new BufferedImage(VIEW_WIDTH, VIEW_HEIGHT, BufferedImage.TYPE_INT_ARGB);
        offG      = offscreen.createGraphics();
        offG.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        offG.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        setupInput();
    }

    // ------------------------------------------------------------------ input
    private void setupInput() {
        addKeyListener(new KeyAdapter() {
            @Override public void keyPressed(KeyEvent e) {
                keysHeld.add(e.getKeyCode());
                if (showTitle && e.getKeyCode() == KeyEvent.VK_ENTER) {
                    startNewGame();
                }
                if (!showTitle && world != null && (world.isGameOver() || world.isVictory())) {
                    if (e.getKeyCode() == KeyEvent.VK_R) startNewGame();
                }
            }
            @Override public void keyReleased(KeyEvent e) {
                keysHeld.remove(e.getKeyCode());
            }
        });
    }

    private void startNewGame() {
        showTitle = false;
        world = new World(keysHeld);
    }

    // ------------------------------------------------------------------ lifecycle
    public void startGameThread() {
        running = true;
        gameThread = new Thread(this, "GameLoop");
        gameThread.start();
    }

    public void stopGameThread() {
        running = false;
    }

    // ------------------------------------------------------------------ game loop
    @Override
    public void run() {
        long lastTime = System.nanoTime();
        long lag = 0;

        while (running) {
            long now    = System.nanoTime();
            long delta  = now - lastTime;
            lastTime    = now;
            lag        += delta;

            // Fixed-step update
            while (lag >= FRAME_TIME) {
                update();
                lag -= FRAME_TIME;
            }

            // Render
            render();
            repaint();

            // Sleep to avoid busy-wait
            long sleep = (FRAME_TIME - (System.nanoTime() - now)) / 1_000_000;
            if (sleep > 0) {
                try { Thread.sleep(sleep); } catch (InterruptedException ignored) {}
            }
        }
    }

    // ------------------------------------------------------------------ update
    private void update() {
        titleTick++;
        if (showTitle || world == null) return;
        world.update();
    }

    // ------------------------------------------------------------------ render
    private void render() {
        // Clear
        offG.setColor(Color.BLACK);
        offG.fillRect(0, 0, VIEW_WIDTH, VIEW_HEIGHT);

        if (showTitle) {
            renderTitle(offG);
        } else if (world != null) {
            world.render(offG, VIEW_WIDTH, VIEW_HEIGHT);
            renderHUD(offG);
            if (world.isGameOver()) renderGameOver(offG);
            else if (world.isVictory()) renderVictory(offG);
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        g.drawImage(offscreen, 0, 0, null);
    }

    // ------------------------------------------------------------------ screens
    private void renderTitle(Graphics2D g) {
        // Animated dark background
        g.setColor(new Color(10, 10, 20));
        g.fillRect(0, 0, VIEW_WIDTH, VIEW_HEIGHT);

        // Grid lines for atmosphere
        g.setColor(new Color(30, 30, 50));
        for (int i = 0; i < VIEW_WIDTH; i += 40) g.drawLine(i, 0, i, VIEW_HEIGHT);
        for (int i = 0; i < VIEW_HEIGHT; i += 40) g.drawLine(0, i, VIEW_WIDTH, i);

        // Pulsing title
        float pulse = (float)(Math.sin(titleTick * 0.04) * 0.5 + 0.5);
        int titleAlpha = 180 + (int)(pulse * 75);

        g.setFont(new Font("Serif", Font.BOLD, 72));
        FontMetrics fm = g.getFontMetrics();
        String title = "LABYRINTH";
        int tx = (VIEW_WIDTH - fm.stringWidth(title)) / 2;

        // Shadow
        g.setColor(new Color(0, 0, 0, 200));
        g.drawString(title, tx + 4, 154);
        // Main title with gradient feel
        g.setColor(new Color(218, 165, 32, titleAlpha));
        g.drawString(title, tx, 150);

        // Subtitle
        g.setFont(new Font("Serif", Font.ITALIC, 26));
        fm = g.getFontMetrics();
        String sub = "Dungeon of the Forgotten";
        g.setColor(new Color(180, 130, 80));
        g.drawString(sub, (VIEW_WIDTH - fm.stringWidth(sub)) / 2, 195);

        // Controls
        g.setFont(new Font("SansSerif", Font.PLAIN, 16));
        String[] lines = {
            "WASD / Arrow Keys  →  Move",
            "SPACE              →  Attack",
            "E                  →  Interact (open chests, unlock doors)",
            "Collect KEYS to open locked doors (red)",
            "Find the EXIT tile to escape!",
        };
        int startY = 280;
        g.setColor(new Color(200, 200, 200));
        for (String line : lines) {
            fm = g.getFontMetrics();
            g.drawString(line, (VIEW_WIDTH - fm.stringWidth(line)) / 2, startY);
            startY += 30;
        }

        // Prompt
        int alpha = 100 + (int)(pulse * 155);
        g.setColor(new Color(255, 220, 80, alpha));
        g.setFont(new Font("SansSerif", Font.BOLD, 20));
        String prompt = "Press ENTER to Begin";
        fm = g.getFontMetrics();
        g.drawString(prompt, (VIEW_WIDTH - fm.stringWidth(prompt)) / 2, VIEW_HEIGHT - 60);

        // Version
        g.setColor(new Color(80, 80, 100));
        g.setFont(new Font("SansSerif", Font.PLAIN, 11));
        g.drawString("v1.0  |  Java Swing  |  OOP Architecture", 20, VIEW_HEIGHT - 15);
    }

    private void renderHUD(Graphics2D g) {
        if (world == null) return;
        var player = world.getPlayer();

        // ---- top-left panel ----
        int panelX = 10, panelY = 10, panelW = 220, panelH = 100;
        g.setColor(new Color(0, 0, 0, 160));
        g.fillRoundRect(panelX, panelY, panelW, panelH, 10, 10);
        g.setColor(new Color(218, 165, 32, 120));
        g.drawRoundRect(panelX, panelY, panelW, panelH, 10, 10);

        // HP bar
        g.setFont(new Font("SansSerif", Font.BOLD, 13));
        g.setColor(new Color(220, 220, 220));
        g.drawString("HP", panelX + 12, panelY + 25);
        int barX = panelX + 40, barY = panelY + 13, barW = 164, barH = 14;
        g.setColor(new Color(100, 20, 20));
        g.fillRoundRect(barX, barY, barW, barH, 6, 6);
        float hpRatio = (float) player.getHp() / player.getMaxHp();
        Color hpColor = hpRatio > 0.5f ? new Color(50, 200, 70)
                      : hpRatio > 0.25f ? new Color(220, 180, 30) : new Color(220, 50, 50);
        g.setColor(hpColor);
        g.fillRoundRect(barX, barY, (int)(barW * hpRatio), barH, 6, 6);
        g.setColor(new Color(255,255,255,80));
        g.drawRoundRect(barX, barY, barW, barH, 6, 6);
        g.setColor(Color.WHITE);
        g.setFont(new Font("SansSerif", Font.PLAIN, 11));
        g.drawString(player.getHp() + "/" + player.getMaxHp(),
                barX + barW/2 - 20, barY + 11);

        // Stats row
        g.setFont(new Font("SansSerif", Font.BOLD, 13));
        g.setColor(new Color(255, 215, 0));
        g.drawString("⚔ " + player.getStrength(), panelX + 12, panelY + 50);
        g.setColor(new Color(100, 180, 255));
        g.drawString("🗝 " + player.getKeys(), panelX + 80, panelY + 50);
        if (player.hasCrowbar()) {
            g.setColor(new Color(180, 180, 200));
            g.drawString("[Crowbar]", panelX + 130, panelY + 50);
        }

        // Score
        g.setColor(new Color(255, 215, 0));
        g.drawString("Score: " + player.getScore(), panelX + 12, panelY + 74);
        g.setColor(new Color(180, 180, 180));
        g.setFont(new Font("SansSerif", Font.PLAIN, 11));
        g.drawString("Chests: " + player.getChestsOpened(), panelX + 120, panelY + 74);

        // ---- enemies remaining ----
        long alive = world.getEnemies().stream().filter(e -> e.isAlive()).count();
        g.setColor(new Color(0, 0, 0, 140));
        g.fillRoundRect(VIEW_WIDTH - 160, 10, 150, 32, 8, 8);
        g.setColor(new Color(220, 80, 80));
        g.setFont(new Font("SansSerif", Font.BOLD, 13));
        g.drawString("Enemies: " + alive, VIEW_WIDTH - 145, 31);

        // ---- message bar ----
        String msg = world.getMessage();
        if (!msg.isEmpty()) {
            g.setFont(new Font("SansSerif", Font.BOLD, 15));
            FontMetrics fm = g.getFontMetrics();
            int mw = fm.stringWidth(msg) + 24;
            int mx = (VIEW_WIDTH - mw) / 2;
            int my = VIEW_HEIGHT - 55;
            g.setColor(new Color(0, 0, 0, 180));
            g.fillRoundRect(mx, my, mw, 28, 10, 10);
            g.setColor(new Color(255, 230, 100));
            g.drawString(msg, mx + 12, my + 19);
        }

        // ---- mini controls reminder ----
        g.setFont(new Font("SansSerif", Font.PLAIN, 10));
        g.setColor(new Color(120, 120, 140));
        g.drawString("WASD=move  SPACE=attack  E=interact  R=restart", 10, VIEW_HEIGHT - 8);
    }

    private void renderGameOver(Graphics2D g) {
        g.setColor(new Color(0, 0, 0, 190));
        g.fillRect(0, 0, VIEW_WIDTH, VIEW_HEIGHT);

        g.setFont(new Font("Serif", Font.BOLD, 64));
        FontMetrics fm = g.getFontMetrics();
        String text = "GAME OVER";
        g.setColor(new Color(200, 30, 30));
        g.drawString(text, (VIEW_WIDTH - fm.stringWidth(text)) / 2 + 3, VIEW_HEIGHT/2 + 3);
        g.setColor(new Color(255, 80, 80));
        g.drawString(text, (VIEW_WIDTH - fm.stringWidth(text)) / 2, VIEW_HEIGHT/2);

        g.setFont(new Font("SansSerif", Font.PLAIN, 20));
        fm = g.getFontMetrics();
        String sub = "You were slain in the labyrinth...";
        g.setColor(new Color(200, 150, 150));
        g.drawString(sub, (VIEW_WIDTH - fm.stringWidth(sub)) / 2, VIEW_HEIGHT/2 + 50);

        String restart = "Press R to try again";
        g.setColor(new Color(255, 220, 80));
        g.drawString(restart, (VIEW_WIDTH - fm.stringWidth(restart)) / 2, VIEW_HEIGHT/2 + 90);
    }

    private void renderVictory(Graphics2D g) {
        // Animated shimmer
        float pulse = (float)(Math.sin(titleTick * 0.05) * 0.5 + 0.5);

        g.setColor(new Color(0, 0, 0, 180));
        g.fillRect(0, 0, VIEW_WIDTH, VIEW_HEIGHT);

        g.setFont(new Font("Serif", Font.BOLD, 64));
        FontMetrics fm = g.getFontMetrics();
        String text = "VICTORY!";
        g.setColor(new Color(180, 140, 0));
        g.drawString(text, (VIEW_WIDTH - fm.stringWidth(text)) / 2 + 3, VIEW_HEIGHT/2 + 3);
        int shimmer = 200 + (int)(pulse * 55);
        g.setColor(new Color(shimmer, shimmer, 50));
        g.drawString(text, (VIEW_WIDTH - fm.stringWidth(text)) / 2, VIEW_HEIGHT/2);

        var player = world.getPlayer();
        g.setFont(new Font("SansSerif", Font.PLAIN, 20));
        fm = g.getFontMetrics();
        String sub = "You escaped the labyrinth!  Score: " + player.getScore();
        g.setColor(new Color(220, 220, 180));
        g.drawString(sub, (VIEW_WIDTH - fm.stringWidth(sub)) / 2, VIEW_HEIGHT/2 + 55);

        String restart = "Press R to play again";
        g.setColor(new Color(150, 220, 150));
        g.drawString(restart, (VIEW_WIDTH - fm.stringWidth(restart)) / 2, VIEW_HEIGHT/2 + 95);
    }
}
