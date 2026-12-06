package rulesconditions;

public class DiagonalMovementRule extends MovementRule {

    public DiagonalMovementRule(CaptureRule captureRule) {
        super(captureRule);
    }

    @Override
    protected boolean isValidStep(int dr, int dc, boolean supportsJump) {
        boolean isSingleDiagonal = dr == 1 && dc == 1;
        boolean isJumpDiagonal = supportsJump && dr == 2 && dc == 2;
        return isSingleDiagonal || isJumpDiagonal;
    }

    @Override
    protected String getInvalidStepMessage() {
        return "Movimento inválido: o deslocamento deve ser na diagonal.";
    }
}
