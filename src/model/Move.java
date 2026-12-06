package model;

import java.util.Objects;

public class Move {
    private final Position from;
    private final Position to;

    public Move(Position to) {
        this.from = null;
        this.to = Objects.requireNonNull(to, "Posicao de destino obrigatoria.");
    }

    public Move(Position from, Position to) {
        this.from = from;
        this.to = Objects.requireNonNull(to, "Posicao de destino obrigatoria.");
    }

    public Position getFrom() {
        return from;
    }

    public Position getTo() {
        return to;
    }

    public boolean hasOrigin() {
        return from != null;
    }
}
