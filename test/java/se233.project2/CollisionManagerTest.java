package se233.project2;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import se233.project2.model.Bullet;
import se233.project2.model.Player;
import se233.project2.model.Boss1;
import se233.project2.unit.CollisionManager;
import se233.project2.utils.Constants;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for CollisionManager class
 */
class CollisionManagerTest {
    private CollisionManager collisionManager;
    private Player player;
    private Boss1 boss;

    @BeforeEach
    void setUp() {
        collisionManager = new CollisionManager();
        player = new Player(100, Constants.GROUND_Y);
        boss = new Boss1();
    }

    @Test
    void testBulletHitsBoss() {
        Bullet bullet = new Bullet(player.getX(), player.getY(), 5, 5, true);
        boss.setX(player.getX() + 10);
        boss.setY(player.getY());
        assertTrue(collisionManager.checkCollision(bullet, boss),
                "Bullet should collide with boss");
    }

    @Test
    void testBulletMissesBoss() {
        Bullet bullet = new Bullet(player.getX(), player.getY(), 5, 5, true);
        boss.setX(player.getX() + 300);
        boss.setY(player.getY());
        assertFalse(collisionManager.checkCollision(bullet, boss),
                "Bullet should not collide when far away");
    }

    @Test
    void testCharacterCollision() {
        Player another = new Player(110, Constants.GROUND_Y);
        assertTrue(collisionManager.checkCollision(player, another),
                "Characters should collide when close");
    }

    @Test
    void testBulletToBulletCollision() {
        Bullet b1 = new Bullet(100, 100, 10, 10, true);
        Bullet b2 = new Bullet(105, 105, 10, 10, false);
        assertTrue(collisionManager.checkCollision(b1, b2),
                "Bullets should collide when overlapping");
    }

    @Test
    void testCircularCollision() {
        assertTrue(collisionManager.checkCircularCollision(0, 0, 10, 5, 5, 10),
                "Should detect circular overlap");
        assertFalse(collisionManager.checkCircularCollision(0, 0, 5, 20, 20, 5),
                "Should not detect circular collision when far apart");
    }

    @Test
    void testPointInCharacter() {
        double x = player.getX() + 10;
        double y = player.getY() + 10;
        assertTrue(collisionManager.checkPointInCharacter(x, y, player),
                "Point should be inside player");
        assertFalse(collisionManager.checkPointInCharacter(999, 999, player),
                "Point should be outside player");
    }

    @Test
    void testGetDistance() {
        Player p2 = new Player(200, Constants.GROUND_Y);
        double distance = collisionManager.getDistance(player, p2);
        assertTrue(distance > 0, "Distance should be positive");
    }

    @Test
    void testIsWithinRange() {
        Player close = new Player(player.getX() + 10, player.getY());
        assertTrue(collisionManager.isWithinRange(player, close, 50),
                "Should be within 50 range");
        assertFalse(collisionManager.isWithinRange(player, close, 5),
                "Should not be within 5 range");
    }

    @Test
    void testGetCollisionSide() {
        Player stationary = new Player(200, player.getY());
        player.setX(100);
        String side = collisionManager.getCollisionSide(player, stationary);
        assertEquals("left", side, "Player should be to the left of stationary");
    }
}
