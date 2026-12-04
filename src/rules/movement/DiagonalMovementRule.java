package rules.movement;

import model.Board;
import model.Move;
import model.Piece;
import rules.capture.CaptureRule;

/**
 * Regra "DIAGONAL": movimentação pelas diagonais (ex.: Bispo no Xadrez e Dama nas Damas).
 */
public class DiagonalMovementRule extends BaseMovementRule {

    @Override
    public boolean isValidMove(Board board, Move move, Piece piece, CaptureRule captureRule) {
        if (!isValidEndpoints(board, move, piece)) {
            return false;
        }
        int dr = Math.abs(move.getTarget().getRow() - move.getOrigin().getRow());
        int dc = Math.abs(move.getTarget().getColumn() - move.getOrigin().getColumn());

        if (dr != dc) {
            return false;
        }
        if (!isWithinDistance(dr, piece)) {
            return false;
        }
        return validateSlidingDestination(board, move, piece, captureRule);
    }

    @Override
    public String getDescription() {
        return "Diagonal (em qualquer sentido diagonal)";
    }
}
