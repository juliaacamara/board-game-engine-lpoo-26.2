package rules.movement;

import model.Board;
import model.Move;
import model.Piece;
import model.Position;
import rules.capture.CaptureRule;

/**
 * Regra "KNIGHT": movimento em "L" (2x1 ou 1x2) podendo saltar sobre outras peças
 * (ex.: Cavalo no Xadrez e Guerra dos Cavalos).
 */
public class KnightMovementRule extends BaseMovementRule {

    @Override
    public boolean isValidMove(Board board, Move move, Piece piece, CaptureRule captureRule) {
        if (!isValidEndpoints(board, move, piece)) {
            return false;
        }
        Position origin = move.getOrigin();
        Position target = move.getTarget();
        int dr = Math.abs(target.getRow() - origin.getRow());
        int dc = Math.abs(target.getColumn() - origin.getColumn());

        boolean isLShape = (dr == 2 && dc == 1) || (dr == 1 && dc == 2);
        if (!isLShape) {
            return false;
        }

        if (isDestinationEmpty(board, target)) {
            return true;
        }
        return isOpponentAt(board, target, piece.getOwner())
                && captureRule != null
                && !captureRule.isJumpCapture()
                && captureRule.canCaptureAt(board, move, piece);
    }

    @Override
    public String getDescription() {
        return "Salto em L (2x1 ou 1x2, pula peças intermediárias)";
    }
}
