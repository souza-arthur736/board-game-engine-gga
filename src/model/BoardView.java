package model;

import exception.InvalidPositionException;

public interface BoardView {
    int getRows();
    int getColumns();
    boolean isInsideBoard(Position position);
    Piece getPieceAt(Position position) throws InvalidPositionException;
    Piece getPieceAt(int row, int column);
    boolean isEmpty(Position position) throws InvalidPositionException;
    boolean isFull();
    int countPieces(Piece piece);
}
