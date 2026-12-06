package rulesconditions;

public class AdjacentMovementRule extends MovementRule {

    public AdjacentMovementRule(CaptureRule captureRule) {
        super(captureRule);
    }

    @Override
    protected boolean isValidStep(int dr, int dc, boolean supportsJump) {
        boolean isSingleStep = dr <= 1 && dc <= 1;
        boolean isJumpStep = supportsJump && ((dr == 2 && dc == 0) || (dr == 0 && dc == 2) || (dr == 2 && dc == 2));
        return isSingleStep || isJumpStep;
    }

    @Override
    protected String getInvalidStepMessage() {
        return "Movimento inválido: só é permitido mover para casas adjacentes.";
    }
}
