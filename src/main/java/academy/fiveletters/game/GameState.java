package academy.fiveletters.game;

import academy.fiveletters.game.result.GameStatus;
import academy.fiveletters.game.result.GuessResult;

public interface GameState {
    GuessResult handleGuess(GameSession session, String guess);

    boolean isGameOver();

    GameStatus getStatus();
}
