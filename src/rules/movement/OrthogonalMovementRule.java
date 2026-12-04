package rules.movement;

import model.Board;
import model.Move;
import model.Piece;
import rules.capture.CaptureRule;

/**
 * Regra "ORTHOGONAL": movimentação em linhas ou colunas (ex.: Torre no Xadrez).
 */
public class OrthogonalMovementRule extends BaseMovementRule {

    @Override
    public boolean isValidMove(Board board, Move move, Piece piece, CaptureRule captureRule) {
        if (!isValidEndpoints(board, move, piece)) {
            return false;
        }
        int dr = Math.abs(move.getTarget().getRow() - move.getOrigin().getRow());
        int dc = Math.abs(move.getTarget().getColumn() - move.getOrigin().getColumn());

        if (dr != 0 && dc != 0) {
            return false;
        }
        int distance = Math.max(dr, dc);
        if (!isWithinDistance(distance, piece)) {
            return false;
        }
        return validateSlidingDestination(board, move, piece, captureRule);
    }

    @Override
    public String getDescription() {
        return "Ortogonal (linhas e colunas)";
    }
}
