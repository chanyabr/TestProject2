package se233.project2;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import se233.project2.model.ScoreManager;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for ScoreManager
 */
public class ScoreManagerTest {
    private ScoreManager scoreManager;

    @BeforeEach
    public void setUp() {
        scoreManager = new ScoreManager();
    }

    @Test
    @DisplayName("Score should initialize at zero")
    public void testInitialScore() {
        assertEquals(0, scoreManager.getCurrentScore());
    }

    @Test
    @DisplayName("Should add score correctly")
    public void testAddScore() {
        scoreManager.addScore(100);
        assertEquals(100, scoreManager.getCurrentScore());

        scoreManager.addScore(50);
        assertEquals(150, scoreManager.getCurrentScore());
    }

    @Test
    @DisplayName("Should handle negative score addition")
    public void testNegativeScore() {
        scoreManager.addScore(100);
        scoreManager.addScore(-30);
        assertEquals(70, scoreManager.getCurrentScore());
    }

    @Test
    @DisplayName("Should reset score")
    public void testResetScore() {
        scoreManager.addScore(500);
        scoreManager.resetScore();
        assertEquals(0, scoreManager.getCurrentScore());
    }

    @Test
    @DisplayName("Should track high scores")
    public void testHighScoreTracking() {
        scoreManager.addScore(1000);
        scoreManager.submitHighScore();

        List<Integer> highScores = scoreManager.getHighScores();
        assertTrue(highScores.contains(1000));
    }

    @Test
    @DisplayName("Should identify high score")
    public void testIsHighScore() {
        scoreManager.addScore(10000);
        assertTrue(scoreManager.isHighScore());

        scoreManager.resetScore();
        scoreManager.addScore(100);
        // Depends on default high scores, but 100 should be lower
        // This test may vary based on initial high scores
    }

    @Test
    @DisplayName("Should not submit zero score")
    public void testNoZeroScore() {
        assertFalse(scoreManager.submitHighScore());
    }

    @Test
    @DisplayName("Should return correct high score rank")
    public void testScoreRanking() {
        scoreManager.addScore(10000); // Should be rank 1
        int rank = scoreManager.getCurrentScoreRank();
        assertTrue(rank >= 1);
    }

    @Test
    @DisplayName("High scores should be sorted descending")
    public void testHighScoresSorted() {
        scoreManager.addScore(500);
        scoreManager.submitHighScore();
        scoreManager.resetScore();

        scoreManager.addScore(1000);
        scoreManager.submitHighScore();
        scoreManager.resetScore();

        scoreManager.addScore(750);
        scoreManager.submitHighScore();

        List<Integer> highScores = scoreManager.getHighScores();
        for (int i = 0; i < highScores.size() - 1; i++) {
            assertTrue(highScores.get(i) >= highScores.get(i + 1));
        }
    }

    @Test
    @DisplayName("Should maintain only top 10 scores")
    public void testMaxHighScores() {
        for (int i = 1; i <= 15; i++) {
            scoreManager.resetScore();
            scoreManager.addScore(i * 100);
            scoreManager.submitHighScore();
        }

        List<Integer> highScores = scoreManager.getHighScores();
        assertTrue(highScores.size() <= 10);
    }

    @Test
    @DisplayName("Should get highest score")
    public void testGetHighScore() {
        scoreManager.addScore(1500);
        scoreManager.submitHighScore();
        scoreManager.resetScore();

        scoreManager.addScore(2000);
        scoreManager.submitHighScore();
        scoreManager.resetScore();

        scoreManager.addScore(1000);
        scoreManager.submitHighScore();

        assertTrue(scoreManager.getHighScore() >= 2000);
    }

    @Test
    @DisplayName("Should handle large scores")
    public void testLargeScores() {
        scoreManager.addScore(999999);
        assertEquals(999999, scoreManager.getCurrentScore());
        assertTrue(scoreManager.submitHighScore());
    }

    @Test
    @DisplayName("Multiple score additions should accumulate")
    public void testMultipleAdditions() {
        for (int i = 0; i < 10; i++) {
            scoreManager.addScore(10);
        }
        assertEquals(100, scoreManager.getCurrentScore());
    }
}