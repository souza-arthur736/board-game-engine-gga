package loader;

import com.google.gson.JsonObject;
import exception.InvalidConfigurationException;
import rulesconditions.AdjacentMovementRule;
import rulesconditions.BoardFullDrawCondition;
import rulesconditions.CaptureRule;
import rulesconditions.DiagonalMovementRule;
import rulesconditions.DrawCondition;
import rulesconditions.EliminationWinCondition;
import rulesconditions.FreePositioningRule;
import rulesconditions.GravityPositioningRule;
import rulesconditions.JumpCaptureRule;
import rulesconditions.LineWinCondition;
import rulesconditions.MoveRule;
import rulesconditions.NoCaptureRule;
import rulesconditions.ReachPositionWinCondition;
import rulesconditions.ReplaceCaptureRule;
import rulesconditions.WinCondition;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Supplier;

public class RuleRegistry {

    public interface WinConditionFactory {
        WinCondition create(JsonObject config, int rows, int cols) throws InvalidConfigurationException;
    }

    private final Map<String, Supplier<MoveRule>> placementRules;
    private final Map<String, Function<CaptureRule, MoveRule>> movementRules;
    private final Map<String, Supplier<CaptureRule>> captureRules;
    private final Map<String, WinConditionFactory> winConditions;
    private final Map<String, Supplier<DrawCondition>> drawConditions;

    public RuleRegistry() {
        this.placementRules = new HashMap<>();
        this.movementRules = new HashMap<>();
        this.captureRules = new HashMap<>();
        this.winConditions = new HashMap<>();
        this.drawConditions = new HashMap<>();
        registerDefaultRules();
    }

    private void registerDefaultRules() {
        registerPlacementRule("FREE_POSITIONING", () -> new FreePositioningRule());
        registerPlacementRule("EMPTY_POSITION", () -> new FreePositioningRule());
        registerPlacementRule("GRAVITY_POSITIONING", () -> new GravityPositioningRule());

        registerMovementRule("ADJACENT_MOVEMENT", capture -> new AdjacentMovementRule(capture));
        registerMovementRule("DIAGONAL_MOVEMENT", capture -> new DiagonalMovementRule(capture));

        registerCaptureRule("NONE", () -> new NoCaptureRule());
        registerCaptureRule("NO_CAPTURE", () -> new NoCaptureRule());
        registerCaptureRule("JUMP_CAPTURE", () -> new JumpCaptureRule());
        registerCaptureRule("REPLACE_CAPTURE", () -> new ReplaceCaptureRule());

        registerWinCondition("ALIGNMENT", (config, rows, cols) -> {
            Integer quantity = ConfigValidator.getOptionalInt(config, "quantity");
            if (quantity == null) {
                throw new InvalidConfigurationException("A condição de vitória 'ALIGNMENT' exige o campo numérico 'quantity'.");
            }
            if (quantity <= 1 || quantity > Math.max(rows, cols)) {
                throw new InvalidConfigurationException("Quantidade para vitória (" + quantity + ") incompatível com o tabuleiro.");
            }
            return new LineWinCondition(quantity);
        });

        registerWinCondition("ELIMINATION", (config, rows, cols) -> new EliminationWinCondition());

        registerWinCondition("REACH_POSITION", (config, rows, cols) -> {
            Integer targetRow = ConfigValidator.getOptionalInt(config, "targetRow");
            if (targetRow != null && (targetRow < 0 || targetRow >= rows)) {
                throw new InvalidConfigurationException("Linha alvo ('targetRow': " + targetRow + ") fora dos limites do tabuleiro.");
            }
            return new ReachPositionWinCondition(targetRow);
        });

        registerDrawCondition("BOARD_FULL", () -> new BoardFullDrawCondition());
    }

    public void registerPlacementRule(String key, Supplier<MoveRule> factory) {
        placementRules.put(key.toUpperCase(), factory);
    }

    public void registerMovementRule(String key, Function<CaptureRule, MoveRule> factory) {
        movementRules.put(key.toUpperCase(), factory);
    }

    public void registerCaptureRule(String key, Supplier<CaptureRule> factory) {
        captureRules.put(key.toUpperCase(), factory);
    }

    public void registerWinCondition(String key, WinConditionFactory factory) {
        winConditions.put(key.toUpperCase(), factory);
    }

    public void registerDrawCondition(String key, Supplier<DrawCondition> factory) {
        drawConditions.put(key.toUpperCase(), factory);
    }

    public CaptureRule createCaptureRule(String captureType) throws InvalidConfigurationException {
        if (captureType == null || captureType.isBlank()) {
            return new NoCaptureRule();
        }
        Supplier<CaptureRule> factory = captureRules.get(captureType.trim().toUpperCase());
        if (factory == null) {
            throw new InvalidConfigurationException("Regra de captura '" + captureType + "' não reconhecida pela Engine.");
        }
        return factory.get();
    }

    public MoveRule createMoveRule(JsonObject rulesObj) throws InvalidConfigurationException {
        String movementType = ConfigValidator.getOptionalString(rulesObj, "movement");
        if (movementType != null && !movementType.isBlank() && !"NONE".equalsIgnoreCase(movementType.trim())) {
            Function<CaptureRule, MoveRule> factory = movementRules.get(movementType.trim().toUpperCase());
            if (factory == null) {
                throw new InvalidConfigurationException("Regra de movimentação '" + movementType + "' não reconhecida pela Engine.");
            }
            CaptureRule captureRule = createCaptureRule(ConfigValidator.getOptionalString(rulesObj, "capture"));
            return factory.apply(captureRule);
        }

        String placementType = ConfigValidator.getOptionalString(rulesObj, "placement");
        if (placementType == null || placementType.isBlank()) {
            throw new InvalidConfigurationException("Regra de posicionamento ('placement') não informada.");
        }
        Supplier<MoveRule> factory = placementRules.get(placementType.trim().toUpperCase());
        if (factory == null) {
            throw new InvalidConfigurationException("Regra de posicionamento '" + placementType + "' não reconhecida pela Engine.");
        }
        return factory.get();
    }

    public WinCondition createWinCondition(JsonObject winObj, int rows, int cols) throws InvalidConfigurationException {
        String winType = ConfigValidator.getOptionalString(winObj, "type");
        if (winType == null || winType.isBlank()) {
            throw new InvalidConfigurationException("Condição de vitória ('type') não informada.");
        }
        WinConditionFactory factory = winConditions.get(winType.trim().toUpperCase());
        if (factory == null) {
            throw new InvalidConfigurationException("Regra de vitória '" + winType + "' não reconhecida pela Engine.");
        }
        return factory.create(winObj, rows, cols);
    }

    public DrawCondition createDrawCondition(JsonObject rulesObj) throws InvalidConfigurationException {
        String drawType = ConfigValidator.getOptionalString(rulesObj, "drawCondition");
        if (drawType == null || drawType.isBlank()) {
            return new BoardFullDrawCondition();
        }
        Supplier<DrawCondition> factory = drawConditions.get(drawType.trim().toUpperCase());
        if (factory == null) {
            throw new InvalidConfigurationException("Condição de empate '" + drawType + "' não reconhecida pela Engine.");
        }
        return factory.get();
    }
}
