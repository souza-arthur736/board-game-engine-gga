package rulesconditions;

import model.Board;
import model.Piece;
import model.Move;
import exception.InvalidMoveException;
import exception.InvalidPositionException;

public interface CaptureRule {
    void applyCapture(Board board, Piece piece, Move move)
            throws InvalidPositionException, InvalidMoveException;

    boolean supportsJump();
}
