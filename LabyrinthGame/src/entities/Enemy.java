package entities;

import model.World;
import java.awt.*;

/**
 * Enemy - patrols the labyrinth and attacks the player on sight.
 * Features attack cooldown, patrol behavior, and death animation.
 */
public class Enemy extends LivingBeing {
    public enum EnemyType { SKELETON, GOBLIN, ORC }

    private final EnemyType type;

    // Patrol
    private float patrolStartX, patrolStartY;
    private float patrolDX, patrolDY;
    private float patrolRange;
    private boolean patrolForward = true;
    private float patrolProgress = 0f;

    // Combat
    private int attackCooldown = 0;
    private static final int ATTACK_COOLDOWN_MAX = 90; // ~1.5 seconds at 60fps
    private static final float AGGRO_RANGE = 160f;
    private static final float ATTACK_RANGE = 36f;
    private boolean aggroed = false;

    // Death animation
    private int deathTimer = 0;
    private static final int DEATH_DURATION = 40;

    // Wobble animation
    private float wobble = 0f;
    private float wobbleDir = 1f;

    public Enemy(World world, float x, float y, EnemyType type,
                 float patrolDX, float patrolDY, float patrolRange) {
        super(typeName(type), world, x, y,
              typeHp(type), typeStrength(type), typeSpeed(type), 26, 30);
        this.type = type;
        this.patrolStartX = x;
        this.patrolStartY = y;
        this.patrolDX = patrolDX;
        this.patrolDY = patrolDY;
        this.patrolRange = patrolRange;
    }

    private static String typeName(EnemyType t) {
        return switch (t) { case SKELETON -> "Skeleton"; case GOBLIN -> "Goblin"; case ORC -> "Orc"; };
    }
    private static int typeHp(EnemyType t) {
        return switch (t) { case SKELETON -> 40; case GOBLIN -> 30; case ORC -> 80; };
    }
    private static int typeStrength(EnemyType t) {
        return switch (t) { case SKELETON -> 8; case GOBLIN -> 6; case ORC -> 14; };
    }
    private static int typeSpeed(EnemyType t) {
        return switch (t) { case SKELETON -> 1; case GOBLIN -> 2; case ORC -> 1; };
    }

    @Override
    public void update() {
        if (!alive) {
            deathTimer++;
            return;
        }
        tickInvincibility();
        if (attackCooldown > 0) attackCooldown--;

        wobble += 0.06f * wobbleDir;
        if (Math.abs(wobble) > 3) wobbleDir *= -1;

        Player player = world.getPlayer();
        if (player == null || !player.isAlive()) return;

        float distX = player.getX() - x;
        float distY = player.getY() - y;
        float dist = (float) Math.sqrt(distX * distX + distY * distY);

        aggroed = dist < AGGRO_RANGE;

        if (aggroed) {
            // Chase player
            float norm = Math.max(dist, 1f);
            float moveX = (distX / norm) * speed;
            float moveY = (distY / norm) * speed;
            tryMove(moveX, moveY);

            // Attack if close enough and cooldown ready
            if (dist < ATTACK_RANGE && attackCooldown == 0) {
                player.takeDamage(strength);
                attackCooldown = ATTACK_COOLDOWN_MAX;
                world.showMessage(name + " hits you for " + strength + " damage!");
            }
        } else {
            // Patrol
            patrol();
        }
    }

    private void patrol() {
        float step = speed * 0.6f;
        patrolProgress += patrolForward ? step : -step;
        float nx = patrolStartX + patrolDX * patrolProgress;
        float ny = patrolStartY + patrolDY * patrolProgress;
        if (patrolProgress >= patrolRange || patrolProgress <= 0) patrolForward = !patrolForward;
        // Try to move towards patrol point
        float dx = nx - x;
        float dy = ny - y;
        float len = (float)Math.sqrt(dx*dx + dy*dy);
        if (len > 0.5f) tryMove(dx / len * step, dy / len * step);
    }

    @Override
    public void render(Graphics2D g) {
        if (!alive) {
            renderDeath(g);
            return;
        }

        int drawX = (int) x;
        int drawY = (int) y + (int) wobble;

        // Invincibility flash
        if (invincibilityTimer > 0 && (invincibilityTimer / 3) % 2 == 0) return;

        // Aggro indicator
        if (aggroed) {
            g.setColor(new Color(255, 50, 50, 60));
            g.fillOval(drawX - 10, drawY - 10, width + 20, height + 20);
        }

        switch (type) {
            case SKELETON -> renderSkeleton(g, drawX, drawY);
            case GOBLIN   -> renderGoblin(g, drawX, drawY);
            case ORC      -> renderOrc(g, drawX, drawY);
        }

        renderHpBar(g, drawX, drawY);

        // Name tag
        g.setColor(new Color(220, 220, 220));
        g.setFont(new Font("SansSerif", Font.PLAIN, 9));
        g.drawString(name, drawX, drawY - 10);
    }

    private void renderSkeleton(Graphics2D g, int dx, int dy) {
        // Bones color
        g.setColor(new Color(220, 215, 200));
        // Skull
        g.fillOval(dx + 5, dy + 1, 16, 14);
        // Eye sockets
        g.setColor(new Color(20, 20, 20));
        g.fillOval(dx + 7, dy + 5, 5, 5);
        g.fillOval(dx + 14, dy + 5, 5, 5);
        // Ribs
        g.setColor(new Color(210, 205, 190));
        g.fillRect(dx + 6, dy + 14, 14, 11);
        for (int i = 0; i < 3; i++) {
            g.setColor(new Color(30, 30, 30));
            g.drawLine(dx + 6, dy + 15 + i*3, dx + 20, dy + 15 + i*3);
        }
        // Legs
        g.setColor(new Color(210, 205, 190));
        g.fillRect(dx + 7, dy + 24, 5, 7);
        g.fillRect(dx + 14, dy + 24, 5, 7);
        // Arms
        g.fillRect(dx + 1, dy + 14, 5, 10);
        g.fillRect(dx + 20, dy + 14, 5, 10);
        // Sword
        g.setColor(new Color(180, 180, 160));
        g.fillRect(dx + 22, dy + 10, 3, 14);
        g.setColor(new Color(150, 100, 20));
        g.fillRect(dx + 19, dy + 15, 9, 3);
    }

    private void renderGoblin(Graphics2D g, int dx, int dy) {
        g.setColor(new Color(80, 140, 60));
        // Body
        g.fillOval(dx + 5, dy + 12, 16, 14);
        // Head (big)
        g.fillOval(dx + 3, dy + 1, 20, 18);
        // Ears
        g.fillOval(dx, dy + 6, 6, 8);
        g.fillOval(dx + 20, dy + 6, 6, 8);
        // Eyes (yellow)
        g.setColor(new Color(240, 200, 30));
        g.fillOval(dx + 7, dy + 6, 6, 5);
        g.fillOval(dx + 13, dy + 6, 6, 5);
        g.setColor(Color.BLACK);
        g.fillOval(dx + 9, dy + 7, 3, 3);
        g.fillOval(dx + 15, dy + 7, 3, 3);
        // Teeth
        g.setColor(Color.WHITE);
        g.fillRect(dx + 9, dy + 13, 3, 4);
        g.fillRect(dx + 14, dy + 13, 3, 4);
        // Legs
        g.setColor(new Color(60, 110, 40));
        g.fillRect(dx + 7, dy + 24, 5, 6);
        g.fillRect(dx + 14, dy + 24, 5, 6);
        // Dagger
        g.setColor(new Color(200, 200, 200));
        g.fillRect(dx + 22, dy + 14, 3, 10);
    }

    private void renderOrc(Graphics2D g, int dx, int dy) {
        // Big green brute
        g.setColor(new Color(60, 130, 50));
        // Body (wide)
        g.fillRoundRect(dx + 1, dy + 11, 24, 16, 4, 4);
        // Head
        g.fillOval(dx + 3, dy + 1, 20, 18);
        // Horns
        g.setColor(new Color(40, 90, 30));
        g.fillPolygon(new int[]{dx+5,dx+2,dx+9}, new int[]{dy+4,dy-4,dy+4}, 3);
        g.fillPolygon(new int[]{dx+21,dx+18,dx+24}, new int[]{dy+4,dy-4,dy+4}, 3);
        // Eyes (red)
        g.setColor(new Color(220, 50, 50));
        g.fillOval(dx + 7, dy + 6, 5, 5);
        g.fillOval(dx + 14, dy + 6, 5, 5);
        g.setColor(Color.BLACK);
        g.fillOval(dx + 9, dy + 7, 2, 3);
        g.fillOval(dx + 16, dy + 7, 2, 3);
        // Tusks
        g.setColor(Color.WHITE);
        g.fillRect(dx + 8, dy + 14, 4, 5);
        g.fillRect(dx + 14, dy + 14, 4, 5);
        // Legs
        g.setColor(new Color(40, 90, 30));
        g.fillRect(dx + 5, dy + 25, 7, 6);
        g.fillRect(dx + 14, dy + 25, 7, 6);
        // Club
        g.setColor(new Color(120, 80, 40));
        g.fillRect(dx + 25, dy + 8, 5, 18);
        g.fillOval(dx + 22, dy + 5, 11, 11);
        g.setColor(new Color(80, 50, 20));
        g.drawOval(dx + 22, dy + 5, 11, 11);
    }

    private void renderDeath(Graphics2D g) {
        if (deathTimer > DEATH_DURATION) return;
        float alpha = 1f - (float)deathTimer / DEATH_DURATION;
        g.setColor(new Color(1f, 0f, 0f, alpha * 0.7f));
        g.fillOval((int)x - 5, (int)y - 5, width + 10, height + 10);
        g.setColor(new Color(1f, 1f, 1f, alpha));
        g.setFont(new Font("SansSerif", Font.BOLD, 14));
        g.drawString("+" + (type == EnemyType.ORC ? 30 : 10), (int)x + 4, (int)y - deathTimer);
    }

    public boolean isDeathAnimDone() { return !alive && deathTimer > DEATH_DURATION; }
    public EnemyType getType() { return type; }
}
