package rulesconditions;

import model.BoardView;
import model.Player;
import java.util.List;

public interface WinCondition {
    boolean hasWon(BoardView board, Player currentPlayer, List<Player> players);
}
