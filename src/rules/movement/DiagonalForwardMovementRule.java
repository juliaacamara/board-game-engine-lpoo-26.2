package rules.movement;

import model.Board;
import model.Move;
import model.Piece;
import model.Position;
import rules.capture.CaptureRule;

/**
 * Regra "DIAGONAL_FORWARD": movimento simples de 1 casa na diagonal para frente,
 * ou salto de 2 casas na diagonal capturando peça adversária (utilizada para Pedra nas Damas).
 */
public class DiagonalForwardMovementRule extends BaseMovementRule {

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

        // Movimento simples diagonal para frente
        if (dr == dir && Math.abs(dc) == 1 && isDestinationEmpty(board, target)) {
            return true;
        }

        // Captura por salto diagonal (suporta captura para frente e para trás sobre peça adversária)
        if (Math.abs(dr) == 2 && Math.abs(dc) == 2 && captureRule != null && captureRule.isJumpCapture()) {
            return isDestinationEmpty(board, target) && captureRule.canCaptureAt(board, move, piece);
        }

        return false;
    }

    @Override
    public String getDescription() {
        return "Diagonal frontal de 1 casa (ou salto diagonal para captura)";
    }
}
