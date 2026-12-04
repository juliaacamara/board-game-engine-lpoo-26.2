package rules.movement;

import model.Board;
import model.Move;
import model.Piece;
import rules.capture.CaptureRule;

/**
 * Regra "OMNIDIRECTIONAL": movimentação ortogonal e diagonal com alcance configurável
 * (ex.: Rainha com alcance ilimitado ou Rei com maxDistance = 1).
 */
public class OmnidirectionalMovementRule extends BaseMovementRule {

    @Override
    public boolean isValidMove(Board board, Move move, Piece piece, CaptureRule captureRule) {
        if (!isValidEndpoints(board, move, piece)) {
            return false;
        }
        int dr = Math.abs(move.getTarget().getRow() - move.getOrigin().getRow());
        int dc = Math.abs(move.getTarget().getColumn() - move.getOrigin().getColumn());

        if (dr != 0 && dc != 0 && dr != dc) {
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
        return "Omnidirecional (linhas, colunas e diagonais)";
    }
}
