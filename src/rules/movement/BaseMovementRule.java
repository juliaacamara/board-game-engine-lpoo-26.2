package rules.movement;

import exceptions.InvalidPositionException;
import model.Board;
import model.Move;
import model.Piece;
import model.Player;
import model.Position;
import rules.capture.CaptureRule;

/**
 * Classe base abstrata que concentra validações comuns de trajetória, limites,
 * alcance máximo e compatibilidade com a regra de captura (Herança).
 */
public abstract class BaseMovementRule implements MovementRule {

    protected boolean isValidEndpoints(Board board, Move move, Piece piece) {
        if (board == null || move == null || piece == null
                || move.getOrigin() == null || move.getTarget() == null) {
            return false;
        }
        Position origin = move.getOrigin();
        Position target = move.getTarget();
        if (origin.equals(target) || !board.isValidPosition(origin) || !board.isValidPosition(target)) {
            return false;
        }
        return !isAllyAt(board, target, piece.getOwner());
    }

    protected boolean isWithinDistance(int distance, Piece piece) {
        if (distance <= 0) {
            return false;
        }
        if (piece.getType() != null && piece.getType().getMaxDistance() > 0) {
            return distance <= piece.getType().getMaxDistance();
        }
        return true;
    }

    protected boolean isPathClear(Board board, Position origin, Position target) {
        int dr = target.getRow() - origin.getRow();
        int dc = target.getColumn() - origin.getColumn();
        int steps = Math.max(Math.abs(dr), Math.abs(dc));
        int stepR = Integer.compare(dr, 0);
        int stepC = Integer.compare(dc, 0);

        try {
            for (int step = 1; step < steps; step++) {
                if (!board.isEmpty(origin.getRow() + step * stepR, origin.getColumn() + step * stepC)) {
                    return false;
                }
            }
            return true;
        } catch (InvalidPositionException e) {
            return false;
        }
    }

    protected boolean isDestinationEmpty(Board board, Position target) {
        try {
            return board.isEmpty(target);
        } catch (InvalidPositionException e) {
            return false;
        }
    }

    protected boolean isAllyAt(Board board, Position position, Player player) {
        try {
            Piece p = board.getPiece(position);
            return p != null && player.equals(p.getOwner());
        } catch (InvalidPositionException e) {
            return false;
        }
    }

    protected boolean isOpponentAt(Board board, Position position, Player player) {
        try {
            Piece p = board.getPiece(position);
            return p != null && !player.equals(p.getOwner());
        } catch (InvalidPositionException e) {
            return false;
        }
    }

    /**
     * Valida movimentos deslizantes em linha reta ou diagonal de acordo com a regra de captura configurada.
     */
    protected boolean validateSlidingDestination(Board board, Move move, Piece piece, CaptureRule captureRule) {
        Position origin = move.getOrigin();
        Position target = move.getTarget();

        if (captureRule != null && captureRule.isJumpCapture()) {
            if (!isDestinationEmpty(board, target)) {
                return false;
            }
            return isPathClear(board, origin, target) || captureRule.canCaptureAt(board, move, piece);
        }

        if (!isPathClear(board, origin, target)) {
            return false;
        }
        if (isDestinationEmpty(board, target)) {
            return true;
        }
        return isOpponentAt(board, target, piece.getOwner())
                && captureRule != null
                && captureRule.canCaptureAt(board, move, piece);
    }
}
