import ui.GamePanel;

import javax.swing.*;

/**
 * Main - entry point for the Labyrinth Game.
 * Creates the JFrame, attaches the GamePanel, and starts the game loop.
 */
public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Labyrinth – Dungeon of the Forgotten");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setResizable(false);

            GamePanel gamePanel = new GamePanel();
            frame.add(gamePanel);
            frame.pack();
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);

            gamePanel.requestFocusInWindow();
            gamePanel.startGameThread();

            // Clean up on close
            frame.addWindowListener(new java.awt.event.WindowAdapter() {
                @Override
                public void windowClosing(java.awt.event.WindowEvent e) {
                    gamePanel.stopGameThread();
                }
            });
        });
    }
}
