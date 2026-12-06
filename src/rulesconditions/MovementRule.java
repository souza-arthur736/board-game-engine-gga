package rulesconditions;

import model.Board;
import model.Piece;
import model.Position;
import model.Move;
import exception.InvalidMoveException;
import exception.InvalidPositionException;

public abstract class MovementRule implements MoveRule {

    private final CaptureRule captureRule;

    protected MovementRule(CaptureRule captureRule) {
        this.captureRule = captureRule;
    }

    @Override
    public void execute(Board board, Piece piece, Move move)
            throws InvalidPositionException, InvalidMoveException {
        if (!move.hasOrigin()) {
            throw new InvalidMoveException("Posição de origem é obrigatória para este movimento.");
        }
        Position from = move.getFrom();
        Position to = move.getTo();
        if (!board.isInsideBoard(from) || !board.isInsideBoard(to)) {
            throw new InvalidPositionException("A posição está fora do tabuleiro.");
        }
        if (!piece.equals(board.getPieceAt(from))) {
            throw new InvalidMoveException("Você só pode mover uma peça sua.");
        }

        int dr = Math.abs(to.getRow() - from.getRow());
        int dc = Math.abs(to.getColumn() - from.getColumn());
        if (dr == 0 && dc == 0) {
            throw new InvalidMoveException("A posição de destino deve ser diferente da origem.");
        }

        if (!isValidStep(dr, dc, captureRule.supportsJump())) {
            throw new InvalidMoveException(getInvalidStepMessage());
        }

        captureRule.applyCapture(board, piece, move);
        board.movePiece(from, to);
    }

    protected abstract boolean isValidStep(int dr, int dc, boolean supportsJump);

    protected abstract String getInvalidStepMessage();

    @Override
    public boolean requiresRow() {
        return true;
    }

    @Override
    public boolean requiresOrigin() {
        return true;
    }
}
