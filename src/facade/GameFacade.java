package facade;

import model.Coin;
import singleton.GameManager;

public class GameFacade {

    private final Coin coin = new Coin();
    private final GameManager manager = GameManager.getInstance();

    public String play(String choice) {
        if (manager.isGameOver()) {
            return null;
        }

        String result = coin.flip();
        manager.registerAttempt(result.equals(choice));

        return result;
    }

    public int getScore() {
        return manager.getScore();
    }

    public int getAttempts() {
        return manager.getAttempts();
    }

    public boolean isGameOver() {
        return manager.isGameOver();
    }

    public void resetGame() {
        manager.reset();
    }
}