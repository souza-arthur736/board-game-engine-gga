package rulesconditions;

import model.Board;
import model.Piece;
import model.Move;
import exception.InvalidMoveException;
import exception.InvalidPositionException;

public class NoCaptureRule implements CaptureRule {

    @Override
    public void applyCapture(Board board, Piece piece, Move move)
            throws InvalidPositionException, InvalidMoveException {
    }

    @Override
    public boolean supportsJump() {
        return false;
    }
}
