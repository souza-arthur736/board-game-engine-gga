package model;

import java.util.Objects;

public class Piece {

    private final char symbol;

    public Piece(char symbol) {
        this.symbol = symbol;
    }

    public char getSymbol() {
        return symbol;
    }

    @Override
    public String toString() {
        return String.valueOf(symbol);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Piece)) {
            return false;
        }
        Piece other = (Piece) o;
        return symbol == other.symbol;
    }

    @Override
    public int hashCode() {
        return Objects.hash(symbol);
    }
}
