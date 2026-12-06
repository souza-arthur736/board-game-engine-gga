package rulesconditions;

import model.Board;
import model.Piece;
import model.Move;
import exception.InvalidMoveException;
import exception.InvalidPositionException;

public interface MoveRule {

    void execute(Board board, Piece piece, Move move)
            throws InvalidPositionException, InvalidMoveException;

    boolean requiresRow();

    boolean requiresOrigin();
}
