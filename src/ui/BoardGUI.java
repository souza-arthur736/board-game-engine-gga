package ui;

import exception.InvalidConfigurationException;
import exception.InvalidMoveException;
import exception.InvalidPositionException;
import loader.GameLoader;
import model.BoardView;
import model.Game;
import model.GameState;
import model.Move;
import model.Piece;
import model.Position;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class BoardGUI extends JFrame {

    private final GameLoader loader;
    private final JComboBox<String> gameSelector;
    private final JLabel statusLabel;
    private final JLabel hintLabel;
    private final JPanel boardPanel;
    private final Map<String, Path> availableGames;

    private Game currentGame;
    private Path currentGamePath;
    private Position selectedOrigin;
    private JButton[][] cellButtons;

    public BoardGUI(Path initialGamePath) {
        this.loader = new GameLoader();
        this.availableGames = new HashMap<>();

        setTitle("Board Game Engine");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));
        getContentPane().setBackground(new Color(244, 247, 251));

        JPanel topPanel = new JPanel(new BorderLayout(8, 10));
        topPanel.setBackground(new Color(30, 58, 95));
        topPanel.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));

        JLabel titleLabel = new JLabel("BOARD GAME ENGINE");
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 18));
        topPanel.add(titleLabel, BorderLayout.NORTH);

        JPanel controlsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        controlsPanel.setOpaque(false);

        JLabel gameLabel = new JLabel("Jogo:");
        gameLabel.setForeground(Color.WHITE);
        gameLabel.setFont(new Font("SansSerif", Font.BOLD, 13));

        gameSelector = new JComboBox<>();
        gameSelector.setPreferredSize(new Dimension(220, 28));
        populateGameSelector();

        JButton loadButton = new JButton("Carregar");
        loadButton.addActionListener(e -> loadSelectedFromCombo());

        JButton browseButton = new JButton("Abrir JSON...");
        browseButton.addActionListener(e -> openJsonChooser());

        JButton restartButton = new JButton("Reiniciar");
        restartButton.addActionListener(e -> restartGame());

        controlsPanel.add(gameLabel);
        controlsPanel.add(gameSelector);
        controlsPanel.add(loadButton);
        controlsPanel.add(browseButton);
        controlsPanel.add(restartButton);
        topPanel.add(controlsPanel, BorderLayout.SOUTH);

        add(topPanel, BorderLayout.NORTH);

        boardPanel = new JPanel();
        boardPanel.setBackground(new Color(244, 247, 251));
        boardPanel.setBorder(BorderFactory.createEmptyBorder(12, 20, 12, 20));
        add(boardPanel, BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new GridLayout(2, 1, 2, 2));
        bottomPanel.setBackground(new Color(230, 236, 245));
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));

        statusLabel = new JLabel("Selecione um jogo para começar.", SwingConstants.CENTER);
        statusLabel.setFont(new Font("SansSerif", Font.BOLD, 15));
        statusLabel.setForeground(new Color(31, 41, 55));

        hintLabel = new JLabel(" ", SwingConstants.CENTER);
        hintLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        hintLabel.setForeground(new Color(75, 85, 99));

        bottomPanel.add(statusLabel);
        bottomPanel.add(hintLabel);
        add(bottomPanel, BorderLayout.SOUTH);

        setMinimumSize(new Dimension(680, 620));
        setLocationRelativeTo(null);

        if (initialGamePath != null) {
            loadGame(initialGamePath);
        } else if (gameSelector.getItemCount() > 0) {
            loadSelectedFromCombo();
        }
    }

    private void populateGameSelector() {
        Path gamesDir = Paths.get("games");
        if (!Files.exists(gamesDir) || !Files.isDirectory(gamesDir)) {
            return;
        }
        try (Stream<Path> paths = Files.list(gamesDir)) {
            List<Path> jsonFiles = paths
                    .filter(Files::isRegularFile)
                    .filter(p -> p.toString().endsWith(".json"))
                    .sorted()
                    .collect(Collectors.toList());
            for (Path path : jsonFiles) {
                String name = path.getFileName().toString();
                availableGames.put(name, path);
                gameSelector.addItem(name);
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Erro ao listar os arquivos da pasta 'games/'.", "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadSelectedFromCombo() {
        String selected = (String) gameSelector.getSelectedItem();
        if (selected != null && availableGames.containsKey(selected)) {
            loadGame(availableGames.get(selected));
        }
    }

    private void openJsonChooser() {
        JFileChooser chooser = new JFileChooser(Paths.get(".").toFile());
        chooser.setFileFilter(new FileNameExtensionFilter("Arquivos JSON (*.json)", "json"));
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            loadGame(chooser.getSelectedFile().toPath());
        }
    }

    private void restartGame() {
        if (currentGamePath != null) {
            loadGame(currentGamePath);
        }
    }

    private void loadGame(Path filePath) {
        try {
            currentGame = loader.loadFromFile(filePath);
            currentGamePath = filePath;
            selectedOrigin = null;
            setTitle("Board Game Engine — " + currentGame.getName());
            buildBoardGrid();
            refreshView();
        } catch (InvalidConfigurationException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Erro ao carregar o jogo", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void buildBoardGrid() {
        boardPanel.removeAll();
        BoardView board = currentGame.getBoard();
        int rows = board.getRows();
        int cols = board.getColumns();

        boardPanel.setLayout(new GridLayout(rows, cols, 6, 6));
        cellButtons = new JButton[rows][cols];

        int fontSize = Math.max(18, Math.min(34, 240 / Math.max(rows, cols)));
        Font pieceFont = new Font("SansSerif", Font.BOLD, fontSize);

        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                final int row = r;
                final int col = c;
                JButton button = new JButton();
                button.setFont(pieceFont);
                button.setFocusPainted(false);
                button.addActionListener(e -> handleCellClick(row, col));
                cellButtons[r][c] = button;
                boardPanel.add(button);
            }
        }

        boardPanel.revalidate();
        boardPanel.repaint();
    }

    private void handleCellClick(int row, int col) {
        if (currentGame == null || currentGame.getState() != GameState.IN_PROGRESS) {
            return;
        }

        try {
            if (currentGame.getMoveRule().requiresOrigin()) {
                Position clicked = new Position(row, col);
                if (selectedOrigin == null) {
                    Piece pieceAtClicked = currentGame.getBoard().getPieceAt(clicked);
                    if (pieceAtClicked == null) {
                        throw new InvalidMoveException("Selecione primeiro uma casa com a sua peça.");
                    }
                    if (!pieceAtClicked.equals(currentGame.getCurrentPlayer().getPiece())) {
                        throw new InvalidMoveException("Selecione uma peça do jogador atual.");
                    }
                    selectedOrigin = clicked;
                    refreshView();
                    return;
                }
                if (selectedOrigin.equals(clicked)) {
                    selectedOrigin = null;
                    refreshView();
                    return;
                }
                Move move = new Move(selectedOrigin, clicked);
                selectedOrigin = null;
                currentGame.playTurn(move);
            } else {
                int targetRow = currentGame.getMoveRule().requiresRow() ? row : 0;
                currentGame.playTurn(new Move(new Position(targetRow, col)));
            }
            refreshView();
        } catch (InvalidMoveException | InvalidPositionException e) {
            selectedOrigin = null;
            refreshView();
            JOptionPane.showMessageDialog(this, e.getMessage(), "Jogada inválida", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void refreshView() {
        BoardView board = currentGame.getBoard();
        int rows = board.getRows();
        int cols = board.getColumns();
        boolean checkerboard = currentGame.getMoveRule().requiresOrigin();

        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                JButton btn = cellButtons[r][c];
                Piece p = board.getPieceAt(r, c);
                btn.setText(p != null ? String.valueOf(p.getSymbol()) : "");
                btn.setForeground(resolvePieceColor(p));

                Color baseBg = Color.WHITE;
                if (checkerboard && (r + c) % 2 == 1) {
                    baseBg = new Color(226, 232, 240);
                }

                if (selectedOrigin != null && selectedOrigin.getRow() == r && selectedOrigin.getColumn() == c) {
                    btn.setBackground(new Color(254, 240, 138));
                    btn.setBorder(BorderFactory.createLineBorder(new Color(217, 119, 6), 3));
                } else {
                    btn.setBackground(baseBg);
                    btn.setBorder(BorderFactory.createLineBorder(new Color(203, 213, 225), 1));
                }
            }
        }

        if (currentGame.getState() == GameState.WON) {
            statusLabel.setText("FIM DE JOGO! Vencedor: " + currentGame.getWinner().getName() + " (" + currentGame.getWinner().getPiece().getSymbol() + ")");
            statusLabel.setForeground(new Color(21, 128, 61));
            hintLabel.setText("Clique em Reiniciar ou escolha outro jogo acima.");
        } else if (currentGame.getState() == GameState.DRAW) {
            statusLabel.setText("FIM DE JOGO! A partida terminou em EMPATE.");
            statusLabel.setForeground(new Color(180, 83, 9));
            hintLabel.setText("Clique em Reiniciar ou escolha outro jogo acima.");
        } else {
            statusLabel.setText("Vez de: " + currentGame.getCurrentPlayer().getName() + " (" + currentGame.getCurrentPlayer().getPiece().getSymbol() + ")");
            statusLabel.setForeground(new Color(31, 41, 55));
            if (currentGame.getMoveRule().requiresOrigin()) {
                hintLabel.setText(selectedOrigin == null
                        ? "Clique na peça que deseja mover."
                        : "Origem selecionada (" + (selectedOrigin.getRow() + 1) + ", " + (selectedOrigin.getColumn() + 1) + "). Clique no destino.");
            } else if (!currentGame.getMoveRule().requiresRow()) {
                hintLabel.setText("Clique em qualquer casa da coluna onde deseja soltar a peça.");
            } else {
                hintLabel.setText("Clique em uma casa vazia para posicionar a peça.");
            }
        }
    }

    private Color resolvePieceColor(Piece piece) {
        if (piece == null) {
            return Color.BLACK;
        }
        return switch (Character.toUpperCase(piece.getSymbol())) {
            case 'X', 'A', 'B' -> new Color(29, 78, 216);
            case 'O', 'V', 'R' -> new Color(185, 28, 28);
            case 'Y' -> new Color(202, 138, 4);
            case 'P' -> new Color(17, 24, 39);
            default -> new Color(15, 118, 110);
        };
    }

    public static void launch(Path initialGamePath) {
        SwingUtilities.invokeLater(() -> {
            BoardGUI gui = new BoardGUI(initialGamePath);
            gui.setVisible(true);
        });
    }
}
