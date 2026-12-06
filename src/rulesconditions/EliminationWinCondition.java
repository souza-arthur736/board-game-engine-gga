package rulesconditions;

import model.BoardView;
import model.Player;
import java.util.List;

public class EliminationWinCondition implements WinCondition {

    @Override
    public boolean hasWon(BoardView board, Player currentPlayer, List<Player> players) {
        for (Player player : players) {
            if (!player.equals(currentPlayer) && board.countPieces(player.getPiece()) > 0) {
                return false;
            }
        }
        return true;
    }
}
