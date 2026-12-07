package loader;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import com.google.gson.JsonSyntaxException;
import com.google.gson.Strictness;
import com.google.gson.stream.JsonReader;
import exception.InvalidConfigurationException;
import exception.InvalidMoveException;
import exception.InvalidPositionException;
import model.Board;
import model.Game;
import model.Piece;
import model.Player;
import model.Position;
import rulesconditions.DrawCondition;
import rulesconditions.MoveRule;
import rulesconditions.WinCondition;

import java.io.IOException;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class GameLoader {

    private final ConfigValidator validator;
    private final RuleRegistry ruleRegistry;

    public GameLoader() {
        this.validator = new ConfigValidator();
        this.ruleRegistry = new RuleRegistry();
    }

    public Game loadFromFile(Path filePath) throws InvalidConfigurationException {
        String content;
        try {
            content = Files.readString(filePath, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new InvalidConfigurationException("Não foi possível ler o arquivo de configuração: " + filePath.getFileName(), e);
        }

        if (content == null || content.isBlank()) {
            throw new InvalidConfigurationException("O arquivo de configuração JSON está vazio.");
        }

        JsonObject root;
        try {
            JsonReader reader = new JsonReader(new StringReader(content));
            reader.setStrictness(Strictness.STRICT);
            JsonElement parsed = JsonParser.parseReader(reader);
            if (parsed == null || !parsed.isJsonObject()) {
                throw new InvalidConfigurationException("O arquivo de configuração deve conter um objeto JSON na raiz.");
            }
            root = parsed.getAsJsonObject();
        } catch (JsonSyntaxException e) {
            throw new InvalidConfigurationException(formatJsonError(e));
        } catch (JsonParseException e) {
            throw new InvalidConfigurationException("Arquivo JSON mal formatado: verifique a sintaxe do arquivo.");
        }

        validator.validate(root);

        String gameName = root.get("game").getAsString().trim();
        JsonObject boardObj = root.getAsJsonObject("board");
        int rows = boardObj.get("rows").getAsInt();
        int columns = boardObj.get("columns").getAsInt();
        Board board = new Board(rows, columns);

        JsonObject playersObj = root.getAsJsonObject("players");
        int playerCount = playersObj.get("count").getAsInt();
        JsonArray symbols = playersObj.getAsJsonArray("symbols");
        JsonArray names = (playersObj.has("names") && !playersObj.get("names").isJsonNull())
                ? playersObj.getAsJsonArray("names")
                : null;

        List<Player> players = new ArrayList<>();
        Map<Character, Piece> piecesBySymbol = new HashMap<>();
        for (int i = 0; i < playerCount; i++) {
            char symbol = symbols.get(i).getAsString().trim().charAt(0);
            String playerName = (names != null) ? names.get(i).getAsString().trim() : "Jogador " + (i + 1);
            Piece piece = new Piece(symbol);
            players.add(new Player(playerName, piece));
            piecesBySymbol.put(symbol, piece);
        }

        if (boardObj.has("initialSetup") && !boardObj.get("initialSetup").isJsonNull()) {
            applyInitialSetup(board, boardObj.getAsJsonArray("initialSetup"), piecesBySymbol);
        }

        JsonObject rulesObj = root.getAsJsonObject("rules");
        MoveRule moveRule = ruleRegistry.createMoveRule(rulesObj);
        WinCondition winCondition = ruleRegistry.createWinCondition(rulesObj.getAsJsonObject("winCondition"), rows, columns);
        DrawCondition drawCondition = ruleRegistry.createDrawCondition(rulesObj);

        return new Game(gameName, board, players, moveRule, winCondition, drawCondition);
    }

    private String formatJsonError(JsonSyntaxException e) {
        String raw = e.getMessage() != null ? e.getMessage() : "";
        if (raw.contains("EOFException") || raw.contains("End of input")) {
            return "Arquivo JSON incompleto ou mal formatado: fim inesperado do arquivo (verifique chaves e colchetes fechados).";
        }
        if (raw.contains("Unterminated string")) {
            return "Arquivo JSON mal formatado: texto com aspas não fechadas.";
        }
        if (raw.contains("Unterminated object") || raw.contains("Unterminated array")) {
            return "Arquivo JSON mal formatado: falta vírgula ou fechamento de bloco.";
        }
        if (raw.contains("Expected name")) {
            return "Arquivo JSON mal formatado: nome de campo ausente ou vírgula sobrando.";
        }
        return "Arquivo JSON mal formatado: verifique vírgulas, aspas e chaves na sintaxe do arquivo.";
    }

    private void applyInitialSetup(Board board, JsonArray setup, Map<Character, Piece> piecesBySymbol)
            throws InvalidConfigurationException {
        try {
            for (int r = 0; r < setup.size(); r++) {
                JsonArray row = setup.get(r).getAsJsonArray();
                for (int c = 0; c < row.size(); c++) {
                    JsonElement cellElem = row.get(c);
                    if (cellElem.isJsonNull()) {
                        continue;
                    }
                    String cell = cellElem.getAsString();
                    if (cell.isBlank() || cell.trim().equals(".")) {
                        continue;
                    }
                    char symbol = cell.trim().charAt(0);
                    board.placePiece(piecesBySymbol.get(symbol), new Position(r, c));
                }
            }
        } catch (InvalidPositionException | InvalidMoveException e) {
            throw new InvalidConfigurationException("Erro ao aplicar a configuração inicial do tabuleiro: " + e.getMessage(), e);
        }
    }
}
