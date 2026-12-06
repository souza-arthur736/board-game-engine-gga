package rulesconditions;

import model.Board;
import model.Piece;
import model.Move;
import exception.InvalidMoveException;
import exception.InvalidPositionException;

public class FreePositioningRule implements MoveRule {

    @Override
    public void execute(Board board, Piece piece, Move move) throws InvalidPositionException, InvalidMoveException {
        board.placePiece(piece, move.getTo());
    }

    @Override
    public boolean requiresRow() {
        return true;
    }

    @Override
    public boolean requiresOrigin() {
        return false;
    }
}