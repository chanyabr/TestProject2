package se233.project2;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import se233.project2.model.*;
import se233.project2.model.exception.OutOfLivesException;
import se233.project2.unit.CollisionManager;
import se233.project2.utils.Constants;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Combined unit tests for the game
 */
public class AllGameTests {

    // =================== GameStage Tests ===================
    private GameStage stage1;
    private GameStage stage2;
    private GameStage stage3;

    @BeforeEach
    public void setUpStages() {
        stage1 = new GameStage(1, "Stage 1");
        stage2 = new GameStage(2, "Stage 2");
        stage3 = new GameStage(3, "Stage 3");
    }

    @Test
    @DisplayName("Stage should initialize player and minions")
    public void testStageInitialization() {
        stage1.initialize();
        assertNotNull(stage1.getPlayer());
        assertFalse(stage1.getMinions().isEmpty());
        assertNotNull(stage1.getCurrentBoss());
    }

    @Test
    @DisplayName("Boss should remain until defeated even after minions removed")
    public void testBossRemainsAfterMinionClear() {
        stage1.initialize();
        while (!stage1.getMinions().isEmpty()) {
            stage1.removeMinion(stage1.getMinions().get(0));
        }
        stage1.update();
        assertTrue(stage1.areMinionsCleared());
        assertNotNull(stage1.getCurrentBoss());
    }

    @Test
    @DisplayName("Stage is not completed until boss defeated")
    public void testStageCompletionLogic() {
        stage1.initialize();
        while (!stage1.getMinions().isEmpty()) {
            stage1.removeMinion(stage1.getMinions().get(0));
        }
        stage1.update();
        Boss boss = stage1.getCurrentBoss();
        boss.takeDamage(boss.getMaxHealth());
        assertTrue(stage1.isCompleted());
    }

    // =================== Game Tests ===================
    private Game game;

    @BeforeEach
    public void setUpGame() {
        game = new Game();
    }

    @Test
    @DisplayName("Game should initialize with 3 lives and 0 score")
    public void testInitialGameValues() {
        assertEquals(3, game.getLives());
        assertEquals(0, game.getScore());
    }

    @Test
    @DisplayName("Game should progress through stages")
    public void testGameStageProgression() {
        game.startNewGame();
        assertEquals(1, game.getCurrentStageNumber());
        game.nextStage();
        assertEquals(2, game.getCurrentStageNumber());
    }

    @Test
    @DisplayName("Game should throw exception when out of lives")
    public void testOutOfLives() {
        assertThrows(OutOfLivesException.class, () -> {
            game.loseLife();
            game.loseLife();
            game.loseLife();
            game.loseLife();
        });
    }

    // =================== CollisionManager Tests ===================
    private CollisionManager collisionManager;
    private Player player;
    private Boss1 boss1;

    @BeforeEach
    public void setUpCollision() {
        collisionManager = new CollisionManager();
        player = new Player(100, Constants.GROUND_Y);
        boss1 = new Boss1();
    }

    @Test
    @DisplayName("Bullet should collide with boss")
    public void testBulletHitsBoss() {
        Bullet bullet = new Bullet(player.getX(), player.getY(), 5, 5, true);
        boss1.setX(player.getX() + 10);
        boss1.setY(player.getY());
        assertTrue(collisionManager.checkCollision(bullet, boss1));
    }

    @Test
    @DisplayName("Characters should collide when close")
    public void testCharacterCollision() {
        Player another = new Player(110, Constants.GROUND_Y);
        assertTrue(collisionManager.checkCollision(player, another));
    }

    // =================== Minion Tests ===================
    private Minion soldier;
    private Minion flyer;
    private Minion turret;

    @BeforeEach
    public void setUpMinions() {
        soldier = new Minion(500, Constants.GROUND_Y, Minion.MinionType.SOLDIER);
        flyer = new Minion(600, 200, Minion.MinionType.FLYER);
        turret = new Minion(700, Constants.GROUND_Y, Minion.MinionType.TURRET);
    }

    @Test
    @DisplayName("Minion should die when taking damage")
    public void testMinionDeath() {
        // กำหนด damage = health ของ soldier
        soldier.takeDamage(soldier.getHealth());

        // อัปเดต state ของ soldier เพื่อให้ DEAD
        for (int i = 0; i < 10; i++) {
            soldier.update();
        }

        // ตรวจสอบ state และ health
        assertFalse(soldier.isAlive(), "Soldier should be dead");
        assertEquals(0, soldier.getHealth(), "Health should be 0");
        assertEquals(Minion.MinionState.DEAD, soldier.getState(), "State should be DEAD");
    }


    @Test
    @DisplayName("Turret should remain stationary")
    public void testTurretStationary() {
        double initialX = turret.getX();
        for (int i = 0; i < 10; i++) turret.update();
        assertEquals(initialX, turret.getX(), 0.1);
    }

    // =================== Player Tests ===================
    private List<Minion> minions;
    private Boss boss;

    @BeforeEach
    public void setUpPlayer() {
        player = new Player(100, Constants.GROUND_Y);
        minions = new ArrayList<>();
        boss = null;
    }

    @Test
    @DisplayName("Player should shoot bullet")
    public void testPlayerShoot() {
        List<Bullet> bullets = Collections.singletonList(player.shoot(minions, boss));
        assertNotNull(bullets);
        assertTrue(bullets.get(0).isPlayerBullet());
    }

    @Test
    @DisplayName("Player should jump and land")
    public void testPlayerJump() {
        player.jump();
        for (int i = 0; i < 100; i++) {
            player.update();
            if (!player.isJumping()) break;
        }
        assertEquals(Constants.GROUND_Y, player.getY(), 0.01);
        assertFalse(player.isJumping());
    }

    // =================== ScoreManager Tests ===================
    private ScoreManager scoreManager;

    @BeforeEach
    public void setUpScoreManager() {
        scoreManager = new ScoreManager();
    }

    @Test
    @DisplayName("ScoreManager should add and reset scores correctly")
    public void testScoreManager() {
        scoreManager.addScore(100);
        assertEquals(100, scoreManager.getCurrentScore());
        scoreManager.resetScore();
        assertEquals(0, scoreManager.getCurrentScore());
    }
}
