package model;

import exception.InvalidMoveException;
import exception.InvalidPositionException;

public class Board implements BoardView {

    private final int rows;
    private final int columns;
    private final Piece[][] grid;

    public Board(int rows, int columns) {
        if (rows <= 0 || columns <= 0) {
            throw new IllegalArgumentException("Dimensoes do tabuleiro devem ser positivas.");
        }
        this.rows = rows;
        this.columns = columns;
        this.grid = new Piece[rows][columns];
    }

    @Override
    public int getRows() {
        return rows;
    }

    @Override
    public int getColumns() {
        return columns;
    }

    @Override
    public boolean isInsideBoard(Position position) {
        return position != null
                && position.getRow() >= 0 && position.getRow() < rows
                && position.getColumn() >= 0 && position.getColumn() < columns;
    }

    @Override
    public Piece getPieceAt(Position position) throws InvalidPositionException {
        if (!isInsideBoard(position)) {
            throw new InvalidPositionException("A posição está fora do tabuleiro.");
        }
        return grid[position.getRow()][position.getColumn()];
    }

    @Override
    public Piece getPieceAt(int row, int column) {
        if (row < 0 || row >= rows || column < 0 || column >= columns) {
            return null;
        }
        return grid[row][column];
    }

    @Override
    public boolean isEmpty(Position position) throws InvalidPositionException {
        return getPieceAt(position) == null;
    }

    public void placePiece(Piece piece, Position position)
            throws InvalidPositionException, InvalidMoveException {
        if (piece == null) {
            throw new InvalidMoveException("A peça não pode ser nula.");
        }
        if (!isEmpty(position)) {
            throw new InvalidMoveException("Essa posição já está ocupada.");
        }
        grid[position.getRow()][position.getColumn()] = piece;
    }

    public void removePiece(Position position) throws InvalidPositionException {
        if (!isInsideBoard(position)) {
            throw new InvalidPositionException("A posição está fora do tabuleiro.");
        }
        grid[position.getRow()][position.getColumn()] = null;
    }

    public void movePiece(Position from, Position to)
            throws InvalidPositionException, InvalidMoveException {
        Piece piece = getPieceAt(from);
        if (piece == null) {
            throw new InvalidMoveException("Não há peça na posição de origem.");
        }
        if (!isEmpty(to)) {
            throw new InvalidMoveException("A posição de destino já está ocupada.");
        }
        grid[from.getRow()][from.getColumn()] = null;
        grid[to.getRow()][to.getColumn()] = piece;
    }

    @Override
    public boolean isFull() {
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < columns; c++) {
                if (grid[r][c] == null) {
                    return false;
                }
            }
        }
        return true;
    }

    @Override
    public int countPieces(Piece piece) {
        if (piece == null) {
            return 0;
        }
        int count = 0;
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < columns; c++) {
                if (piece.equals(grid[r][c])) {
                    count++;
                }
            }
        }
        return count;
    }
}
