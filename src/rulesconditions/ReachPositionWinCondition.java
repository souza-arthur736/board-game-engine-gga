package rulesconditions;

import model.BoardView;
import model.Piece;
import model.Player;
import java.util.List;

public class ReachPositionWinCondition implements WinCondition {

    private final Integer targetRow;

    public ReachPositionWinCondition(Integer targetRow) {
        this.targetRow = targetRow;
    }

    @Override
    public boolean hasWon(BoardView board, Player currentPlayer, List<Player> players) {
        int destinationRow;
        if (targetRow != null) {
            destinationRow = targetRow;
        } else {
            int playerIndex = players.indexOf(currentPlayer);
            destinationRow = (playerIndex == 0) ? board.getRows() - 1 : 0;
        }

        if (destinationRow < 0 || destinationRow >= board.getRows()) {
            return false;
        }

        Piece piece = currentPlayer.getPiece();
        for (int c = 0; c < board.getColumns(); c++) {
            if (piece.equals(board.getPieceAt(destinationRow, c))) {
                return true;
            }
        }
        return false;
    }
}
