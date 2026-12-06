package rulesconditions;

import model.Board;
import model.Piece;
import model.Position;
import model.Move;
import exception.InvalidMoveException;
import exception.InvalidPositionException;

public class JumpCaptureRule implements CaptureRule {

    @Override
    public void applyCapture(Board board, Piece piece, Move move)
            throws InvalidPositionException, InvalidMoveException {
        Position from = move.getFrom();
        Position to = move.getTo();
        int dr = Math.abs(to.getRow() - from.getRow());
        int dc = Math.abs(to.getColumn() - from.getColumn());

        if (dr == 2 || dc == 2) {
            if (!board.isEmpty(to)) {
                throw new InvalidMoveException("A posição de destino já está ocupada.");
            }
            Position mid = new Position((from.getRow() + to.getRow()) / 2, (from.getColumn() + to.getColumn()) / 2);
            Piece midPiece = board.getPieceAt(mid);
            if (midPiece == null || piece.equals(midPiece)) {
                throw new InvalidMoveException("Não há peça adversária para capturar no salto.");
            }
            board.removePiece(mid);
        }
    }

    @Override
    public boolean supportsJump() {
        return true;
    }
}
