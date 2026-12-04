package rules.movement;

import model.Board;
import model.Move;
import model.Piece;
import model.Position;
import rules.capture.CaptureRule;

/**
 * Regra "PAWN": avança 1 casa à frente (ou 2 na primeira jogada se configurado) para casa vazia,
 * e captura 1 casa na diagonal frontal (ex.: Peão no Xadrez, Mini Xadrez e Hexapawn).
 */
public class PawnMovementRule extends BaseMovementRule {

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

        // Avanço simples de 1 casa
        if (dr == dir && dc == 0 && isDestinationEmpty(board, target)) {
            return true;
        }

        // Avanço duplo opcional no primeiro movimento do peão
        if (piece.getType() != null
                && piece.getType().isAllowDoubleFirstStep()
                && !piece.hasMoved()
                && dr == 2 * dir
                && dc == 0) {
            Position middle = new Position(origin.getRow() + dir, origin.getColumn());
            if (isDestinationEmpty(board, middle) && isDestinationEmpty(board, target)) {
                return true;
            }
        }

        // Captura diagonal frontal
        if (dr == dir && Math.abs(dc) == 1) {
            return isOpponentAt(board, target, piece.getOwner())
                    && captureRule != null
                    && !captureRule.isJumpCapture()
                    && captureRule.canCaptureAt(board, move, piece);
        }

        return false;
    }

    @Override
    public String getDescription() {
        return "Peão (avança à frente, captura na diagonal frontal)";
    }
}
