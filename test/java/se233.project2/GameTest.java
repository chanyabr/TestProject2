package se233.project2;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import se233.project2.model.Game;
import se233.project2.model.exception.OutOfLivesException;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for Game class with minion system
 */
public class GameTest {
    private Game game;

    @BeforeEach
    public void setUp() {
        game = new Game();
    }

    @Test
    @DisplayName("Game should initialize with 3 lives")
    public void testInitialLives() {
        assertEquals(3, game.getLives());
    }

    @Test
    @DisplayName("Game should initialize with 0 score")
    public void testInitialScore() {
        assertEquals(0, game.getScore());
    }

    @Test
    @DisplayName("Game should have 3 stages")
    public void testTotalStages() {
        assertEquals(3, game.getTotalStages());
    }

    @Test
    @DisplayName("Game should start at stage 1")
    public void testStartingStage() {
        game.startNewGame();
        assertEquals(1, game.getCurrentStageNumber());
    }

    @Test
    @DisplayName("Game should add score correctly")
    public void testAddScore() {
        game.addScore(100);
        assertEquals(100, game.getScore());

        game.addScore(50);
        assertEquals(150, game.getScore());
    }

    @Test
    @DisplayName("Game should lose life correctly")
    public void testLoseLife() throws OutOfLivesException {
        game.loseLife();
        assertEquals(2, game.getLives());
    }

    @Test
    @DisplayName("Game should throw exception when out of lives")
    public void testOutOfLives() {
        assertThrows(OutOfLivesException.class, () -> {
            game.loseLife();
            game.loseLife();
            game.loseLife();
            game.loseLife(); // This should throw
        });
    }

    @Test
    @DisplayName("Game should gain life correctly")
    public void testGainLife() {
        game.gainLife();
        assertEquals(4, game.getLives());
    }

    @Test
    @DisplayName("Game should progress to next stage")
    public void testNextStage() {
        game.startNewGame();
        assertEquals(1, game.getCurrentStageNumber());

        game.nextStage();
        assertEquals(2, game.getCurrentStageNumber());
    }

    @Test
    @DisplayName("Game should check if has next stage")
    public void testHasNextStage() {
        game.startNewGame();
        assertTrue(game.hasNextStage()); // Stage 1 → 2

        game.nextStage();
        assertTrue(game.hasNextStage()); // Stage 2 → 3

        game.nextStage();
        assertFalse(game.hasNextStage()); // Stage 3 → No more
    }

    @Test
    @DisplayName("Game should get current stage")
    public void testGetCurrentStage() {
        game.startNewGame();
        assertNotNull(game.getCurrentStage());
        assertEquals(1, game.getCurrentStage().getStageNumber());
    }

    @Test
    public void testGameOver() {
        Game game = new Game();

        try {
            game.loseLife();
            game.loseLife();
            game.loseLife(); // คาดว่าจะเกิด exception
            fail("Expected OutOfLivesException to be thrown");
        } catch (OutOfLivesException e) {
            assertEquals("No lives remaining", e.getMessage());
        }
    }


    @Test
    @DisplayName("New game should reset lives and score")
    public void testStartNewGame() throws OutOfLivesException {
        game.addScore(500);
        game.loseLife();

        game.startNewGame();

        assertEquals(3, game.getLives());
        assertEquals(0, game.getScore());
    }

    @Test
    @DisplayName("Game should track minion kills in score")
    public void testMinionScoreTracking() {
        int initialScore = game.getScore();

        game.addScore(50); // One minion
        assertEquals(initialScore + 50, game.getScore());

        game.addScore(50); // Another minion
        assertEquals(initialScore + 100, game.getScore());
    }

    @Test
    @DisplayName("Score should accumulate across stages")
    public void testScoreAccumulation() {
        game.startNewGame();

        game.addScore(100); // Stage 1 minions
        game.addScore(500); // Stage 1 boss

        game.nextStage();

        assertEquals(600, game.getScore());

        game.addScore(150); // Stage 2 minions
        assertEquals(750, game.getScore());
    }
}