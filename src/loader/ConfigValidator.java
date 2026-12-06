package loader;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import exception.InvalidConfigurationException;

import java.util.HashSet;
import java.util.Set;

public class ConfigValidator {

    public static final int MIN_BOARD_SIZE = 1;
    public static final int MAX_BOARD_SIZE = 50;
    public static final int MIN_PLAYERS = 2;
    public static final int MAX_PLAYERS = 10;

    public void validate(JsonObject root) throws InvalidConfigurationException {
        if (root == null) {
            throw new InvalidConfigurationException("O arquivo de configuração está vazio.");
        }

        String gameName = getOptionalString(root, "game");
        if (gameName == null || gameName.isBlank()) {
            throw new InvalidConfigurationException("O nome do jogo ('game') não foi definido no arquivo.");
        }

        JsonObject boardObj = getRequiredObject(root, "board", "A configuração do tabuleiro ('board') é obrigatória.");
        int rows = getRequiredInt(boardObj, "rows", "Parâmetro 'board.rows' ausente ou inválido.");
        int columns = getRequiredInt(boardObj, "columns", "Parâmetro 'board.columns' ausente ou inválido.");
        if (rows < MIN_BOARD_SIZE || columns < MIN_BOARD_SIZE) {
            throw new InvalidConfigurationException(
                    "Dimensões inválidas para o tabuleiro (" + rows + "x" + columns + "). Linhas e colunas devem ser maiores que zero.");
        }
        if (rows > MAX_BOARD_SIZE || columns > MAX_BOARD_SIZE) {
            throw new InvalidConfigurationException(
                    "Dimensões excedem o limite máximo suportado pela Engine (" + MAX_BOARD_SIZE + "x" + MAX_BOARD_SIZE + ").");
        }

        JsonObject playersObj = getRequiredObject(root, "players", "A configuração de jogadores ('players') é obrigatória.");
        int playerCount = getRequiredInt(playersObj, "count", "Parâmetro 'players.count' ausente ou inválido.");
        if (playerCount < MIN_PLAYERS || playerCount > MAX_PLAYERS) {
            throw new InvalidConfigurationException(
                    "Quantidade de jogadores inválida (" + playerCount + "). Deve estar entre " + MIN_PLAYERS + " e " + MAX_PLAYERS + ".");
        }

        JsonArray symbols = getRequiredArray(playersObj, "symbols", "Lista 'players.symbols' ausente ou inválida.");
        if (symbols.size() < playerCount) {
            throw new InvalidConfigurationException(
                    "Configuração de jogadores inválida. A lista 'symbols' deve conter pelo menos " + playerCount + " símbolos.");
        }

        Set<Character> usedSymbols = new HashSet<>();
        for (int i = 0; i < playerCount; i++) {
            JsonElement elem = symbols.get(i);
            if (!elem.isJsonPrimitive() || !elem.getAsJsonPrimitive().isString()) {
                throw new InvalidConfigurationException("Símbolo inválido para o Jogador " + (i + 1) + ".");
            }
            String rawSymbol = elem.getAsString();
            if (rawSymbol.trim().length() != 1) {
                throw new InvalidConfigurationException("Símbolo inválido para o Jogador " + (i + 1) + ". Deve conter exatamente 1 caractere.");
            }
            char symbol = rawSymbol.trim().charAt(0);
            if (!usedSymbols.add(symbol)) {
                throw new InvalidConfigurationException("Símbolo duplicado ('" + symbol + "') encontrado na configuração de jogadores.");
            }
        }

        if (playersObj.has("names") && !playersObj.get("names").isJsonNull()) {
            JsonArray names = getRequiredArray(playersObj, "names", "Campo 'players.names' deve ser uma lista.");
            if (names.size() < playerCount) {
                throw new InvalidConfigurationException("Quantidade de nomes de jogadores menor que 'count'.");
            }
            for (int i = 0; i < playerCount; i++) {
                JsonElement elem = names.get(i);
                if (!elem.isJsonPrimitive() || !elem.getAsJsonPrimitive().isString() || elem.getAsString().isBlank()) {
                    throw new InvalidConfigurationException("Nome inválido para o Jogador " + (i + 1) + ".");
                }
            }
        }

        if (boardObj.has("initialSetup") && !boardObj.get("initialSetup").isJsonNull()) {
            JsonArray setup = getRequiredArray(boardObj, "initialSetup", "Campo 'board.initialSetup' deve ser uma matriz.");
            validateInitialSetup(setup, rows, columns, usedSymbols);
        }

        JsonObject rulesObj = getRequiredObject(root, "rules", "A seção de regras ('rules') não foi informada.");
        String placement = getOptionalString(rulesObj, "placement");
        String movement = getOptionalString(rulesObj, "movement");
        boolean hasPlacement = placement != null && !placement.isBlank();
        boolean hasMovement = movement != null && !movement.isBlank();
        if (!hasPlacement && !hasMovement) {
            throw new InvalidConfigurationException("Informe uma regra de posicionamento ('placement') ou movimentação ('movement').");
        }

        JsonObject winObj = getRequiredObject(rulesObj, "winCondition", "A condição de vitória ('winCondition') não foi informada.");
        String winType = getOptionalString(winObj, "type");
        if (winType == null || winType.isBlank()) {
            throw new InvalidConfigurationException("A condição de vitória ('winCondition.type') não foi informada.");
        }
    }

    private void validateInitialSetup(JsonArray setup, int rows, int columns, Set<Character> validSymbols)
            throws InvalidConfigurationException {
        if (setup.size() != rows) {
            throw new InvalidConfigurationException("O 'initialSetup' deve possuir exatamente " + rows + " linhas.");
        }
        for (int r = 0; r < rows; r++) {
            JsonElement rowElem = setup.get(r);
            if (!rowElem.isJsonArray()) {
                throw new InvalidConfigurationException("A linha " + (r + 1) + " de 'initialSetup' deve ser uma lista.");
            }
            JsonArray row = rowElem.getAsJsonArray();
            if (row.size() != columns) {
                throw new InvalidConfigurationException("A linha " + (r + 1) + " de 'initialSetup' deve possuir exatamente " + columns + " colunas.");
            }
            for (int c = 0; c < columns; c++) {
                JsonElement cellElem = row.get(c);
                if (cellElem.isJsonNull()) {
                    continue;
                }
                if (!cellElem.isJsonPrimitive() || !cellElem.getAsJsonPrimitive().isString()) {
                    throw new InvalidConfigurationException("Valor inválido no 'initialSetup' em (" + (r + 1) + ", " + (c + 1) + ").");
                }
                String cell = cellElem.getAsString();
                if (cell.isBlank() || cell.trim().equals(".")) {
                    continue;
                }
                String trimmed = cell.trim();
                if (trimmed.length() != 1 || !validSymbols.contains(trimmed.charAt(0))) {
                    throw new InvalidConfigurationException("Símbolo '" + cell + "' inválido no 'initialSetup' em (" + (r + 1) + ", " + (c + 1) + ").");
                }
            }
        }
    }

    private JsonObject getRequiredObject(JsonObject obj, String key, String errorMessage)
            throws InvalidConfigurationException {
        if (!obj.has(key) || !obj.get(key).isJsonObject()) {
            throw new InvalidConfigurationException(errorMessage);
        }
        return obj.getAsJsonObject(key);
    }

    private JsonArray getRequiredArray(JsonObject obj, String key, String errorMessage)
            throws InvalidConfigurationException {
        if (!obj.has(key) || !obj.get(key).isJsonArray()) {
            throw new InvalidConfigurationException(errorMessage);
        }
        return obj.getAsJsonArray(key);
    }

    private int getRequiredInt(JsonObject obj, String key, String errorMessage)
            throws InvalidConfigurationException {
        if (!obj.has(key) || !obj.get(key).isJsonPrimitive() || !obj.get(key).getAsJsonPrimitive().isNumber()) {
            throw new InvalidConfigurationException(errorMessage);
        }
        try {
            return obj.get(key).getAsInt();
        } catch (RuntimeException e) {
            throw new InvalidConfigurationException("Valor numérico fora dos limites suportados no campo '" + key + "'.");
        }
    }

    public static Integer getOptionalInt(JsonObject obj, String key) throws InvalidConfigurationException {
        if (!obj.has(key) || obj.get(key).isJsonNull()) {
            return null;
        }
        if (!obj.get(key).isJsonPrimitive() || !obj.get(key).getAsJsonPrimitive().isNumber()) {
            throw new InvalidConfigurationException("Parâmetro numérico '" + key + "' mal formatado.");
        }
        try {
            return obj.get(key).getAsInt();
        } catch (RuntimeException e) {
            throw new InvalidConfigurationException("Valor numérico fora dos limites suportados no campo '" + key + "'.");
        }
    }

    public static String getOptionalString(JsonObject obj, String key) throws InvalidConfigurationException {
        if (!obj.has(key) || obj.get(key).isJsonNull()) {
            return null;
        }
        if (!obj.get(key).isJsonPrimitive() || !obj.get(key).getAsJsonPrimitive().isString()) {
            throw new InvalidConfigurationException("Parâmetro textual '" + key + "' mal formatado.");
        }
        return obj.get(key).getAsString();
    }
}
