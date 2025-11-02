package se233.project2;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import se233.project2.model.GameStage;
import se233.project2.model.Minion;
import se233.project2.model.Boss;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for GameStage with minion system
 */
public class GameStageTest {
    private GameStage stage1;
    private GameStage stage2;
    private GameStage stage3;

    @BeforeEach
    public void setUp() {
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
        assertNotNull(stage1.getCurrentBoss()); // Boss is now spawned immediately
    }

    @Test
    @DisplayName("Minions should spawn according to stage number")
    public void testStageMinionCounts() {
        stage1.initialize();
        stage2.initialize();
        stage3.initialize();

        assertTrue(stage1.getMinions().size() > 0);
        assertTrue(stage2.getMinions().size() > 0);
        assertTrue(stage3.getMinions().size() > 0);
    }

    @Test
    @DisplayName("Boss should be initialized and alive")
    public void testBossInitialized() {
        stage1.initialize();
        assertNotNull(stage1.getCurrentBoss());
        assertTrue(stage1.getCurrentBoss().isAlive());
        assertFalse(stage1.areMinionsCleared());
    }

    @Test
    @DisplayName("Boss should remain until defeated even after minions removed")
    public void testBossRemainsAfterMinionClear() {
        stage1.initialize();

        // Remove all minions
        while (!stage1.getMinions().isEmpty()) {
            stage1.removeMinion(stage1.getMinions().get(0));
        }

        stage1.update();

        assertTrue(stage1.areMinionsCleared());
        assertNotNull(stage1.getCurrentBoss()); // Boss should still exist
    }

    @Test
    @DisplayName("Stage tracks minions defeated correctly")
    public void testMinionsDefeatedCount() {
        stage1.initialize();
        int initialCount = stage1.getMinionsRemaining();

        Minion minion = stage1.getMinions().get(0);
        stage1.removeMinion(minion);

        assertEquals(1, stage1.getMinionsDefeated());
        assertEquals(initialCount - 1, stage1.getMinionsRemaining());
    }

    @Test
    @DisplayName("Stage is not completed until boss defeated")
    public void testStageCompletionLogic() {
        stage1.initialize();

        // Remove minions
        while (!stage1.getMinions().isEmpty()) {
            stage1.removeMinion(stage1.getMinions().get(0));
        }
        stage1.update();

        Boss boss = stage1.getCurrentBoss();
        assertNotNull(boss);
        assertFalse(stage1.isCompleted());

        // Kill boss
        boss.takeDamage(boss.getMaxHealth());
        assertTrue(stage1.isCompleted());
    }

    @Test
    @DisplayName("Stage should have correct stage number and name")
    public void testStageNumberAndName() {
        assertEquals(1, stage1.getStageNumber());
        assertEquals("Stage 1", stage1.getStageName());
        assertEquals(2, stage2.getStageNumber());
        assertEquals("Stage 2", stage2.getStageName());
        assertEquals(3, stage3.getStageNumber());
        assertEquals("Stage 3", stage3.getStageName());
    }

    @Test
    @DisplayName("Player should be initialized in stage")
    public void testPlayerInitializationInStage() {
        stage1.initialize();

        assertNotNull(stage1.getPlayer());
        assertTrue(stage1.getPlayer().isAlive());
        assertEquals(100, stage1.getPlayer().getX(), 0.1);
    }
}
