package rulesconditions;

import model.Board;
import model.Piece;
import model.Move;
import exception.InvalidMoveException;
import exception.InvalidPositionException;

public class ReplaceCaptureRule implements CaptureRule {

    @Override
    public void applyCapture(Board board, Piece piece, Move move)
            throws InvalidPositionException, InvalidMoveException {
        Piece target = board.getPieceAt(move.getTo());
        if (target != null) {
            if (piece.equals(target)) {
                throw new InvalidMoveException("Você não pode capturar sua própria peça.");
            }
            board.removePiece(move.getTo());
        }
    }

    @Override
    public boolean supportsJump() {
        return false;
    }
}
