package rulesconditions;

import model.BoardView;
import model.Piece;
import model.Player;
import java.util.List;

public class LineWinCondition implements WinCondition {
    private final int quantity;

    public LineWinCondition(int quantity) {
        this.quantity = quantity;
    }

    @Override
    public boolean hasWon(BoardView board, Player currentPlayer, List<Player> players) {
        Piece piece = currentPlayer.getPiece();
        int[][] directions = { {0, 1}, {1, 0}, {1, 1}, {1, -1} };

        for (int r = 0; r < board.getRows(); r++) {
            for (int c = 0; c < board.getColumns(); c++) {
                for (int[] d : directions) {
                    if (countSequence(board, piece, r, c, d[0], d[1]) >= quantity) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    private int countSequence(BoardView board, Piece piece, int row, int col, int dRow, int dCol) {
        int count = 0;
        while (piece.equals(board.getPieceAt(row, col))) {
            count++;
            row += dRow;
            col += dCol;
        }
        return count;
    }
}
