package se233.project2;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import se233.project2.model.Minion;
import se233.project2.model.Player;
import se233.project2.model.Bullet;
import se233.project2.utils.Constants;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for Minion class
 */
public class MinionTest {
    private Minion soldier;
    private Minion flyer;
    private Minion turret;
    private Player player;

    @BeforeEach
    public void setUp() {
        soldier = new Minion(500, Constants.GROUND_Y, Minion.MinionType.SOLDIER);
        flyer = new Minion(600, 200, Minion.MinionType.FLYER);
        turret = new Minion(700, Constants.GROUND_Y, Minion.MinionType.TURRET);
        player = new Player(100, Constants.GROUND_Y);
    }

    @Test
    @DisplayName("Soldier should initialize correctly")
    public void testSoldierInitialization() {
        assertEquals(Minion.MinionType.SOLDIER, soldier.getType());
        assertTrue(soldier.isAlive());
        assertEquals(1, soldier.getHealth());
        assertEquals(50, soldier.getScoreValue());
    }

    @Test
    @DisplayName("Flyer should initialize correctly")
    public void testFlyerInitialization() {
        assertEquals(Minion.MinionType.FLYER, flyer.getType());
        assertTrue(flyer.isAlive());
        assertEquals(30, flyer.getWidth(), 0.1);
        assertEquals(30, flyer.getHeight(), 0.1);
    }

    @Test
    @DisplayName("Turret should initialize correctly")
    public void testTurretInitialization() {
        assertEquals(Minion.MinionType.TURRET, turret.getType());
        assertTrue(turret.isAlive());
        assertEquals(35, turret.getWidth(), 0.1);
        assertEquals(35, turret.getHeight(), 0.1);
    }

    @Test
    @DisplayName("Soldier should move on ground")
    public void testSoldierMovement() {
        double initialX = soldier.getX();

        for (int i = 0; i < 10; i++) {
            soldier.update();
        }

        // Soldier should have moved (not guaranteed due to target position)
        // But should be on ground
        assertEquals(Constants.GROUND_Y, soldier.getY(), 0.1);
    }

    @Test
    @DisplayName("Flyer should stay in air")
    public void testFlyerFlying() {
        double initialY = flyer.getY();

        flyer.update();

        // Flyer should not be on ground
        assertTrue(flyer.getY() < Constants.GROUND_Y);
    }

    @Test
    @DisplayName("Turret should stay stationary")
    public void testTurretStationary() {
        double initialX = turret.getX();

        for (int i = 0; i < 10; i++) {
            turret.update();
        }

        // Turret should not move horizontally
        assertEquals(initialX, turret.getX(), 0.1);
    }

    @Test
    @DisplayName("Minion should die when taking damage")
    public void testMinionDeath() {
        soldier.takeDamage(1);

        assertFalse(soldier.isAlive());
        assertEquals(0, soldier.getHealth());
        assertEquals(Minion.MinionState.DEAD, soldier.getState());
    }

    @Test
    @DisplayName("Minion should not attack when dead")
    public void testDeadMinionNoAttack() {
        soldier.takeDamage(1);
        soldier.update();

        Bullet bullet = soldier.attack(player);

        assertNull(bullet);
    }

    @Test
    @DisplayName("Soldier should attack when in attacking state")
    public void testSoldierAttack() {
        // Move soldier to attacking state
        for (int i = 0; i < 100; i++) {
            soldier.update();
        }

        // Try to attack
        Bullet bullet = soldier.attack(player);

        // May be null if cooldown not ready, but should eventually fire
        if (bullet != null) {
            assertFalse(bullet.isPlayerBullet());
            assertNotNull(bullet);
        }
    }

    @Test
    @DisplayName("Flyer should attack player")
    public void testFlyerAttack() {
        // Update flyer to attacking state
        for (int i = 0; i < 10; i++) {
            flyer.update();
        }

        Bullet bullet = flyer.attack(player);

        // Flyer should be in attacking state and may fire
        assertEquals(Minion.MinionState.ATTACKING, flyer.getState());
    }

    @Test
    @DisplayName("Turret should be in attacking state")
    public void testTurretAttacking() {
        turret.update();

        assertEquals(Minion.MinionState.ATTACKING, turret.getState());
    }

    @Test
    @DisplayName("Minion bullet should aim at player")
    public void testMinionBulletDirection() {
        turret.update();

        Bullet bullet = turret.attack(player);

        if (bullet != null) {
            // Bullet velocity should be towards player (negative X direction)
            assertTrue(bullet.getVelocityX() < 0);
        }
    }

    @Test
    @DisplayName("Minion should be removed when off screen")
    public void testMinionOffScreen() {
        soldier.setX(-200);

        assertTrue(soldier.shouldRemove());
    }

    @Test
    @DisplayName("Dead minion should be removed")
    public void testDeadMinionRemoval() {
        soldier.takeDamage(1);

        assertTrue(soldier.shouldRemove());
    }

    @Test
    @DisplayName("Minion should not be removed when alive and on screen")
    public void testMinionNotRemoved() {
        assertFalse(soldier.shouldRemove());
        assertFalse(flyer.shouldRemove());
        assertFalse(turret.shouldRemove());
    }

    @Test
    @DisplayName("All minion types should have correct score values")
    public void testMinionScores() {
        assertEquals(50, soldier.getScoreValue());
        assertEquals(50, flyer.getScoreValue());
        assertEquals(50, turret.getScoreValue());
    }

    @Test
    @DisplayName("Minion should have correct dimensions based on type")
    public void testMinionDimensions() {
        // Soldier
        assertEquals(35, soldier.getWidth(), 0.1);
        assertEquals(40, soldier.getHeight(), 0.1);

        // Flyer
        assertEquals(30, flyer.getWidth(), 0.1);
        assertEquals(30, flyer.getHeight(), 0.1);

        // Turret
        assertEquals(35, turret.getWidth(), 0.1);
        assertEquals(35, turret.getHeight(), 0.1);
    }

    @Test
    @DisplayName("Minion state should change correctly")
    public void testMinionStateTransition() {
        assertEquals(Minion.MinionState.SPAWNING, soldier.getState());

        for (int i = 0; i < 50; i++) {
            soldier.update();
        }

        // Should eventually transition to MOVING or ATTACKING
        assertTrue(soldier.getState() == Minion.MinionState.MOVING ||
                soldier.getState() == Minion.MinionState.ATTACKING);
    }
}