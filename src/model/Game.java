package model;

import exception.InvalidMoveException;
import exception.InvalidPositionException;
import rulesconditions.BoardFullDrawCondition;
import rulesconditions.DrawCondition;
import rulesconditions.MoveRule;
import rulesconditions.WinCondition;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class Game {
    private final String name;
    private final Board board;
    private final List<Player> players;
    private final MoveRule moveRule;
    private final WinCondition winCondition;
    private final DrawCondition drawCondition;
    private int currentPlayerIndex;
    private GameState state;
    private Player winner;

    public Game(String name, Board board, List<Player> players, MoveRule moveRule, WinCondition winCondition) {
        this(name, board, players, moveRule, winCondition, new BoardFullDrawCondition());
    }

    public Game(String name, Board board, List<Player> players, MoveRule moveRule, WinCondition winCondition, DrawCondition drawCondition) {
        this.name = Objects.requireNonNull(name, "Nome do jogo obrigatorio.");
        this.board = Objects.requireNonNull(board, "Tabuleiro obrigatorio.");
        Objects.requireNonNull(players, "Lista de jogadores obrigatoria.");
        if (players.size() < 2) {
            throw new IllegalArgumentException("Sao necessarios pelo menos 2 jogadores.");
        }
        this.players = new ArrayList<>(players);
        this.moveRule = Objects.requireNonNull(moveRule, "Regra de movimentacao obrigatoria.");
        this.winCondition = Objects.requireNonNull(winCondition, "Condicao de vitoria obrigatoria.");
        this.drawCondition = Objects.requireNonNull(drawCondition, "Condicao de empate obrigatoria.");
        this.currentPlayerIndex = 0;
        this.state = GameState.IN_PROGRESS;
        this.winner = null;
    }

    public void playTurn(Position targetPosition) throws InvalidMoveException, InvalidPositionException {
        playTurn(new Move(targetPosition));
    }

    public void playTurn(Move move) throws InvalidMoveException, InvalidPositionException {
        if (state != GameState.IN_PROGRESS) {
            throw new InvalidMoveException("A partida já foi encerrada.");
        }
        if (move == null) {
            throw new InvalidMoveException("A jogada não pode ser nula.");
        }

        Player currentPlayer = getCurrentPlayer();
        Piece piece = currentPlayer.getPiece();

        moveRule.execute(board, piece, move);

        if (winCondition.hasWon(board, currentPlayer, players)) {
            this.state = GameState.WON;
            this.winner = currentPlayer;
        } else if (drawCondition.isDraw(board, players)) {
            this.state = GameState.DRAW;
        } else {
            nextTurn();
        }
    }

    private void nextTurn() {
        currentPlayerIndex = (currentPlayerIndex + 1) % players.size();
    }

    public String getName() {
        return name;
    }

    public MoveRule getMoveRule() {
        return moveRule;
    }

    public BoardView getBoard() {
        return board;
    }

    public List<Player> getPlayers() {
        return Collections.unmodifiableList(players);
    }

    public Player getCurrentPlayer() {
        return players.get(currentPlayerIndex);
    }

    public GameState getState() {
        return state;
    }

    public Player getWinner() {
        return winner;
    }
}
