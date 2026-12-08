package singleton;

public class GameManager {

    private static final GameManager instance = new GameManager();

    private int score = 0;
    private int attempts = 0;
    private static final int MAX_ATTEMPTS = 5;

    private GameManager() {
    }

    public static GameManager getInstance() {
        return instance;
    }

    public void registerAttempt(boolean correct) {
        if (isGameOver()) {
            return;
        }

        attempts++;

        if (correct) {
            score++;
        }
    }

    public int getScore() {
        return score;
    }

    public int getAttempts() {
        return attempts;
    }

    public boolean isGameOver() {
        return attempts >= MAX_ATTEMPTS;
    }

    public void reset() {
        score = 0;
        attempts = 0;
    }
}