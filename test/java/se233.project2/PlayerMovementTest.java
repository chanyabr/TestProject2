package se233.project2;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import se233.project2.model.Bullet;
import se233.project2.model.Player;
import se233.project2.model.Minion;
import se233.project2.model.Boss;
import se233.project2.utils.Constants;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for Player movement and actions
 */
public class PlayerMovementTest {
    private Player player;
    private List<Minion> minions;
    private Boss boss;
    private static final double DELTA = 0.01; // For double comparisons

    @BeforeEach
    public void setUp() {
        player = new Player(100, Constants.GROUND_Y);
        minions = new ArrayList<>();
        boss = null; // ไม่มี boss ในบาง test
    }

    @Test
    @DisplayName("Player should initialize at correct position")
    public void testPlayerInitialization() {
        assertEquals(100, player.getX(), DELTA);
        assertEquals(Constants.GROUND_Y, player.getY(), DELTA);
        assertTrue(player.isAlive());
        assertEquals(1, player.getHealth());
    }

    @Test
    @DisplayName("Player should shoot bullet")
    public void testShooting() {
        List<Bullet> bullets = Collections.singletonList(player.shoot(minions, boss));
        assertNotNull(bullets);
        assertFalse(bullets.isEmpty());
        assertTrue(bullets.get(0).isPlayerBullet());
    }

    @Test
    @DisplayName("Bullet should move in facing direction")
    public void testBulletDirection() {
        player.setFacingRight(true);
        List<Bullet> bullets = Collections.singletonList(player.shoot(minions, boss));
        assertFalse(bullets.isEmpty());
        assertTrue(bullets.get(0).getVelocityX() > 0);

        player.setFacingRight(false);
        bullets = Collections.singletonList(player.shoot(minions, boss));
        assertFalse(bullets.isEmpty());
        assertTrue(bullets.get(0).getVelocityX() < 0);
    }

    @Test
    @DisplayName("Player should use special spread shot")
    public void testSpecialShoot() {
        List<Bullet> bullets = player.specialShoot(minions, boss);
        assertNotNull(bullets);
        assertEquals(3, bullets.size()); // spread shot ยิง 3 นัด
    }

    // ====================== movement tests ======================

    @Test
    @DisplayName("Player should move left")
    public void testMoveLeft() {
        double initialX = player.getX();
        player.moveLeft();
        player.update();
        assertTrue(player.getX() < initialX);
        assertFalse(player.isFacingRight());
    }

    @Test
    @DisplayName("Player should move right")
    public void testMoveRight() {
        double initialX = player.getX();
        player.moveRight();
        player.update();
        assertTrue(player.getX() > initialX);
        assertTrue(player.isFacingRight());
    }

    @Test
    @DisplayName("Player should not move beyond left screen boundary")
    public void testLeftBoundary() {
        player.setX(0);
        player.moveLeft();
        player.update();
        assertTrue(player.getX() >= 0);
    }

    @Test
    @DisplayName("Player should not move beyond right screen boundary")
    public void testRightBoundary() {
        player.setX(Constants.SCREEN_WIDTH - player.getWidth());
        player.moveRight();
        player.update();
        assertTrue(player.getX() <= Constants.SCREEN_WIDTH - player.getWidth());
    }

    @Test
    @DisplayName("Player should jump when not already jumping")
    public void testJump() {
        assertFalse(player.isJumping());
        player.jump();
        assertTrue(player.isJumping());
        assertTrue(player.getVelocityY() < 0); // Moving upward
    }

    @Test
    @DisplayName("Player should not jump while already jumping")
    public void testNoDoubleJump() {
        player.jump();
        double firstVelocity = player.getVelocityY();
        player.jump(); // Try to jump again
        assertEquals(firstVelocity, player.getVelocityY(), DELTA);
    }

    @Test
    @DisplayName("Player should land on ground after jumping")
    public void testLanding() {
        player.jump();
        for (int i = 0; i < 100; i++) {
            player.update();
            if (!player.isJumping()) break;
        }
        assertEquals(Constants.GROUND_Y, player.getY(), DELTA);
        assertFalse(player.isJumping());
    }

    @Test
    @DisplayName("Player should be able to go prone")
    public void testProne() {
        double initialHeight = player.getHeight();
        player.setProne(true);
        player.update();
        assertTrue(player.isProne());
        assertTrue(player.getHeight() < initialHeight);
    }

    @Test
    @DisplayName("Player should not jump while prone")
    public void testNoJumpWhileProne() {
        player.setProne(true);
        player.jump();
        assertFalse(player.isJumping());
    }

    @Test
    @DisplayName("Player height should restore when standing up")
    public void testStandUp() {
        double proneHeight;
        player.setProne(true);
        player.update();
        proneHeight = player.getHeight();
        player.setProne(false);
        player.update();
        assertTrue(player.getHeight() > proneHeight);
    }

    @Test
    @DisplayName("Player should die when taking damage")
    public void testPlayerDeath() {
        player.takeDamage(1);
        assertFalse(player.isAlive());
        assertEquals(0, player.getHealth());
    }

    @Test
    @DisplayName("Player should respawn correctly")
    public void testRespawn() {
        player.moveRight();
        player.moveRight();
        player.takeDamage(1);
        assertFalse(player.isAlive());
        player.respawn();
        assertTrue(player.isAlive());
        assertEquals(1, player.getHealth());
        assertEquals(100, player.getX(), DELTA);
    }

    @Test
    @DisplayName("Gravity should affect player in air")
    public void testGravity() {
        player.setY(200);
        player.setVelocityY(-5);
        double initialY = player.getY();
        double initialVelocity = player.getVelocityY();
        player.update();
        assertTrue(player.getY() < initialY);
        assertTrue(player.getVelocityY() > initialVelocity);
    }

    @Test
    @DisplayName("Player should stay on ground when not jumping")
    public void testStayOnGround() {
        player.update();
        assertEquals(Constants.GROUND_Y, player.getY(), DELTA);
        assertEquals(0, player.getVelocityY(), DELTA);
    }
}
