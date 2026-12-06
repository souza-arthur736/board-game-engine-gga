package rulesconditions;

import model.Board;
import model.Piece;
import model.Position;
import model.Move;
import exception.InvalidMoveException;
import exception.InvalidPositionException;

public class GravityPositioningRule implements MoveRule {

    @Override
    public void execute(Board board, Piece piece, Move move)
            throws InvalidPositionException, InvalidMoveException {
        int column = move.getTo().getColumn();
        if (column < 0 || column >= board.getColumns()) {
            throw new InvalidPositionException("Coluna fora dos limites do tabuleiro.");
        }
        for (int row = board.getRows() - 1; row >= 0; row--) {
            if (board.getPieceAt(row, column) == null) {
                board.placePiece(piece, new Position(row, column));
                return;
            }
        }
        throw new InvalidMoveException("Esta coluna já está cheia.");
    }

    @Override
    public boolean requiresRow() {
        return false;
    }

    @Override
    public boolean requiresOrigin() {
        return false;
    }
}
