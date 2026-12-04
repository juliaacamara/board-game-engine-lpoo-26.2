package rules.movement;

import model.Board;
import model.Move;
import model.Piece;
import model.Position;
import rules.capture.CaptureRule;

/**
 * Regra "FORWARD_OR_DIAGONAL": avança 1 casa à frente (vazia) ou 1 casa na diagonal frontal
 * (vazia ou capturando adversário na diagonal — utilizada no Breakthrough).
 */
public class ForwardDiagonalMovementRule extends BaseMovementRule {

    @Override
    public boolean isValidMove(Board board, Move move, Piece piece, CaptureRule captureRule) {
        if (!isValidEndpoints(board, move, piece)) {
            return false;
        }
        Position origin = move.getOrigin();
        Position target = move.getTarget();

        int dir = piece.getOwner().getDirection();
        int dr = target.getRow() - origin.getRow();
        int dc = target.getColumn() - origin.getColumn();

        if (dr != dir) {
            return false;
        }

        if (dc == 0) {
            return isDestinationEmpty(board, target);
        }

        if (Math.abs(dc) == 1) {
            if (isDestinationEmpty(board, target)) {
                return true;
            }
            return isOpponentAt(board, target, piece.getOwner())
                    && captureRule != null
                    && !captureRule.isJumpCapture()
                    && captureRule.canCaptureAt(board, move, piece);
        }

        return false;
    }

    @Override
    public String getDescription() {
        return "Frontal ou diagonal frontal (captura apenas na diagonal)";
    }
}
