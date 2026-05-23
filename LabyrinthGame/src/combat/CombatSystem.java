package combat;

import entities.Enemy;
import entities.Player;

/**
 * CombatSystem - stateless utility that centralises combat resolution.
 * Keeps combat logic separate from entity update loops.
 */
public class CombatSystem {

    private CombatSystem() {}   // utility class, no instances

    /**
     * Resolves a player melee attack against all enemies in range.
     * @param player  attacking player
     * @param enemies list of enemies in the world
     * @param range   pixel radius of the attack
     * @return total damage dealt across all targets
     */
    public static int playerAttack(Player player, Iterable<Enemy> enemies, int range) {
        int totalDamage = 0;
        java.awt.Rectangle hitBox = new java.awt.Rectangle(
                (int) player.getX() - range,
                (int) player.getY() - range,
                player.getWidth()  + range * 2,
                player.getHeight() + range * 2);

        for (Enemy e : enemies) {
            if (e.isAlive() && e.getBounds().intersects(hitBox)) {
                e.takeDamage(player.getStrength());
                totalDamage += player.getStrength();
            }
        }
        return totalDamage;
    }

    /**
     * Resolves an enemy attack on the player if within range and cooldown allows.
     * Cooldown management is handled inside Enemy; this is a range check helper.
     */
    public static boolean inAttackRange(Enemy enemy, Player player, float range) {
        float dx = player.getX() - enemy.getX();
        float dy = player.getY() - enemy.getY();
        return Math.sqrt(dx * dx + dy * dy) <= range;
    }
}
