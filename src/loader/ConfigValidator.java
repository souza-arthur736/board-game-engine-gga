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
            throw new InvalidConfigurationException("O arquivo de configuração JSON está vazio ou inválido.");
        }

        String gameName = getRequiredString(root, "game", "O nome do jogo ('game') é obrigatório.");
        if (gameName.isBlank()) {
            throw new InvalidConfigurationException("O nome do jogo ('game') não pode estar em branco.");
        }

        JsonObject boardObj = getRequiredObject(root, "board", "O bloco 'board' é obrigatório na configuração.");
        int rows = getRequiredInt(boardObj, "rows", "O campo numérico 'board.rows' é obrigatório.");
        int columns = getRequiredInt(boardObj, "columns", "O campo numérico 'board.columns' é obrigatório.");

        if (rows < MIN_BOARD_SIZE || columns < MIN_BOARD_SIZE) {
            throw new InvalidConfigurationException(
                    "Dimensões inválidas para o tabuleiro (" + rows + "x" + columns + "): linhas e colunas devem ser maiores que zero."
            );
        }
        if (rows > MAX_BOARD_SIZE || columns > MAX_BOARD_SIZE) {
            throw new InvalidConfigurationException(
                    "Dimensões máximas excedidas (" + rows + "x" + columns + "): o limite suportado é " + MAX_BOARD_SIZE + "x" + MAX_BOARD_SIZE + "."
            );
        }

        JsonObject playersObj = getRequiredObject(root, "players", "O bloco 'players' é obrigatório na configuração.");
        int playerCount = getRequiredInt(playersObj, "count", "O campo numérico 'players.count' é obrigatório.");
        if (playerCount < MIN_PLAYERS || playerCount > MAX_PLAYERS) {
            throw new InvalidConfigurationException(
                    "Quantidade de jogadores inválida (" + playerCount + "): deve estar entre " + MIN_PLAYERS + " e " + MAX_PLAYERS + "."
            );
        }

        JsonArray symbolsArr = getRequiredArray(playersObj, "symbols", "A lista 'players.symbols' é obrigatória.");
        if (symbolsArr.size() < playerCount) {
            throw new InvalidConfigurationException(
                    "A lista 'players.symbols' deve conter pelo menos " + playerCount + " símbolos."
            );
        }

        Set<Character> validSymbols = new HashSet<>();
        for (int i = 0; i < playerCount; i++) {
            JsonElement elem = symbolsArr.get(i);
            if (elem == null || !elem.isJsonPrimitive() || !elem.getAsJsonPrimitive().isString()) {
                throw new InvalidConfigurationException("Todos os símbolos em 'players.symbols' devem ser textos.");
            }
            String symStr = elem.getAsString().trim();
            if (symStr.length() != 1) {
                throw new InvalidConfigurationException(
                        "Símbolo inválido '" + symStr + "' para o Jogador " + (i + 1) + ": deve ter exatamente 1 caractere."
                );
            }
            char sym = symStr.charAt(0);
            if (!validSymbols.add(sym)) {
                throw new InvalidConfigurationException(
                        "Símbolo duplicado '" + sym + "' encontrado em 'players.symbols'."
                );
            }
        }

        if (playersObj.has("names") && !playersObj.get("names").isJsonNull()) {
            JsonArray namesArr = getRequiredArray(playersObj, "names", "O campo 'players.names' deve ser uma lista.");
            if (namesArr.size() < playerCount) {
                throw new InvalidConfigurationException(
                        "A lista 'players.names' deve conter pelo menos " + playerCount + " nomes."
                );
            }
            for (int i = 0; i < playerCount; i++) {
                JsonElement nameElem = namesArr.get(i);
                if (nameElem == null || !nameElem.isJsonPrimitive() || !nameElem.getAsJsonPrimitive().isString()
                        || nameElem.getAsString().isBlank()) {
                    throw new InvalidConfigurationException("Todos os nomes em 'players.names' devem ser textos não vazios.");
                }
            }
        }

        boolean hasInitialPieces = validateInitialSetup(boardObj, rows, columns, validSymbols);
        validateRules(root, rows, columns, hasInitialPieces);
    }

    private boolean validateInitialSetup(JsonObject boardObj, int rows, int columns, Set<Character> validSymbols)
            throws InvalidConfigurationException {
        if (!boardObj.has("initialSetup") || boardObj.get("initialSetup").isJsonNull()) {
            return false;
        }
        JsonArray setup = getRequiredArray(boardObj, "initialSetup", "O campo 'board.initialSetup' deve ser uma matriz.");
        if (setup.size() != rows) {
            throw new InvalidConfigurationException(
                    "A matriz 'initialSetup' deve ter exatamente " + rows + " linhas."
            );
        }

        int pieceCount = 0;
        for (int r = 0; r < rows; r++) {
            JsonElement rowElem = setup.get(r);
            if (rowElem == null || !rowElem.isJsonArray()) {
                throw new InvalidConfigurationException("Cada linha de 'initialSetup' deve ser uma lista.");
            }
            JsonArray rowArr = rowElem.getAsJsonArray();
            if (rowArr.size() != columns) {
                throw new InvalidConfigurationException(
                        "A linha " + (r + 1) + " de 'initialSetup' deve ter exatamente " + columns + " colunas."
                );
            }
            for (int c = 0; c < columns; c++) {
                JsonElement cellElem = rowArr.get(c);
                if (cellElem == null || cellElem.isJsonNull()) {
                    continue;
                }
                if (!cellElem.isJsonPrimitive() || !cellElem.getAsJsonPrimitive().isString()) {
                    throw new InvalidConfigurationException("Cada célula de 'initialSetup' deve ser um texto.");
                }
                String cell = cellElem.getAsString().trim();
                if (cell.isEmpty() || cell.equals(".")) {
                    continue;
                }
                if (cell.length() != 1 || !validSymbols.contains(cell.charAt(0))) {
                    throw new InvalidConfigurationException(
                            "Símbolo desconhecido '" + cell + "' na posição (" + (r + 1) + ", " + (c + 1) + ") de 'initialSetup'."
                    );
                }
                pieceCount++;
            }
        }
        return pieceCount > 0;
    }

    private void validateRules(JsonObject root, int rows, int columns, boolean hasInitialPieces)
            throws InvalidConfigurationException {
        JsonObject rulesObj = getRequiredObject(root, "rules", "O bloco 'rules' é obrigatório na configuração.");

        String placement = getOptionalString(rulesObj, "placement");
        String movement = getOptionalString(rulesObj, "movement");

        boolean hasPlacement = placement != null && !placement.isBlank() && !"NONE".equalsIgnoreCase(placement.trim());
        boolean hasMovement = movement != null && !movement.isBlank() && !"NONE".equalsIgnoreCase(movement.trim());

        if (hasPlacement && hasMovement) {
            throw new InvalidConfigurationException(
                    "Configuração inválida: não é permitido definir 'placement' e 'movement' simultaneamente."
            );
        }
        if (!hasPlacement && !hasMovement) {
            throw new InvalidConfigurationException(
                    "Configuração inválida: o jogo deve definir uma regra de 'placement' ou de 'movement'."
            );
        }

        JsonObject winObj = getRequiredObject(rulesObj, "winCondition", "O bloco 'rules.winCondition' é obrigatório.");
        String rawWinType = getRequiredString(winObj, "type", "O campo 'winCondition.type' é obrigatório.");
        if (rawWinType.isBlank()) {
            throw new InvalidConfigurationException("O campo 'winCondition.type' não pode estar em branco.");
        }

        String winType = rawWinType.trim().toUpperCase();
        if ("ALIGNMENT".equals(winType)) {
            Integer quantity = getOptionalInt(winObj, "quantity");
            if (quantity == null) {
                throw new InvalidConfigurationException(
                        "A condição de vitória 'ALIGNMENT' exige o campo numérico 'quantity'."
                );
            }
            int maxDim = Math.max(rows, columns);
            if (quantity <= 1 || quantity > maxDim) {
                throw new InvalidConfigurationException(
                        "Quantidade para vitória por alinhamento (" + quantity + ") incompatível com o tabuleiro " + rows + "x" + columns + "."
                );
            }
        } else if ("ELIMINATION".equals(winType) || "REACH_POSITION".equals(winType)) {
            if (!hasMovement) {
                throw new InvalidConfigurationException(
                        "A condição de vitória '" + winType + "' exige uma regra de movimentação ('movement') e não pode ser usada com posicionamento ('placement')."
                );
            }
            if (!hasInitialPieces) {
                throw new InvalidConfigurationException(
                        "A condição de vitória '" + winType + "' exige peças iniciais configuradas em 'board.initialSetup'."
                );
            }
        }
    }

    public static String getOptionalString(JsonObject obj, String key) {
        if (obj == null || !obj.has(key) || obj.get(key).isJsonNull()) {
            return null;
        }
        JsonElement elem = obj.get(key);
        if (!elem.isJsonPrimitive() || !elem.getAsJsonPrimitive().isString()) {
            return null;
        }
        return elem.getAsString();
    }

    public static Integer getOptionalInt(JsonObject obj, String key) throws InvalidConfigurationException {
        if (obj == null || !obj.has(key) || obj.get(key).isJsonNull()) {
            return null;
        }
        JsonElement elem = obj.get(key);
        if (!elem.isJsonPrimitive() || !elem.getAsJsonPrimitive().isNumber()) {
            throw new InvalidConfigurationException("O campo '" + key + "' deve ser um número inteiro.");
        }
        try {
            double val = elem.getAsDouble();
            if (val != Math.rint(val) || val < Integer.MIN_VALUE || val > Integer.MAX_VALUE) {
                throw new InvalidConfigurationException("Valor numérico inválido ou fora do limite em '" + key + "'.");
            }
            return (int) val;
        } catch (NumberFormatException | ArithmeticException e) {
            throw new InvalidConfigurationException("Valor numérico inválido ou fora do limite em '" + key + "'.");
        }
    }

    private JsonObject getRequiredObject(JsonObject obj, String key, String errorMsg) throws InvalidConfigurationException {
        if (!obj.has(key) || !obj.get(key).isJsonObject()) {
            throw new InvalidConfigurationException(errorMsg);
        }
        return obj.getAsJsonObject(key);
    }

    private JsonArray getRequiredArray(JsonObject obj, String key, String errorMsg) throws InvalidConfigurationException {
        if (!obj.has(key) || !obj.get(key).isJsonArray()) {
            throw new InvalidConfigurationException(errorMsg);
        }
        return obj.getAsJsonArray(key);
    }

    private String getRequiredString(JsonObject obj, String key, String errorMsg) throws InvalidConfigurationException {
        if (!obj.has(key) || !obj.get(key).isJsonPrimitive() || !obj.get(key).getAsJsonPrimitive().isString()) {
            throw new InvalidConfigurationException(errorMsg);
        }
        return obj.get(key).getAsString();
    }

    private int getRequiredInt(JsonObject obj, String key, String errorMsg) throws InvalidConfigurationException {
        Integer value = getOptionalInt(obj, key);
        if (value == null) {
            throw new InvalidConfigurationException(errorMsg);
        }
        return value;
    }
}
