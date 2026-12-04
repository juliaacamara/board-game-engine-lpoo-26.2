package rules.capture;

import exceptions.InvalidPositionException;
import java.util.Collections;
import java.util.List;
import model.Board;
import model.Move;
import model.Piece;
import model.Position;

/**
 * Regra de captura "JUMP": captura exatamente uma peça adversária ao saltar sobre ela
 * para uma casa vazia em linha reta ou diagonal (utilizada nas Damas).
 */
public class JumpCaptureRule implements CaptureRule {

    /**
     * Localiza a única peça adversária saltada entre origem e destino, ou null caso o salto seja inválido.
     */
    public Position findJumpedOpponent(Board board, Move move, Piece movingPiece) {
        if (board == null || move == null || movingPiece == null
                || move.getOrigin() == null || move.getTarget() == null) {
            return null;
        }
        Position origin = move.getOrigin();
        Position target = move.getTarget();
        if (!board.isValidPosition(origin) || !board.isValidPosition(target)) {
            return null;
        }

        try {
            if (!board.isEmpty(target)) {
                return null;
            }

            int dr = target.getRow() - origin.getRow();
            int dc = target.getColumn() - origin.getColumn();
            int absR = Math.abs(dr);
            int absC = Math.abs(dc);

            boolean straightOrDiagonal = (dr == 0 || dc == 0 || absR == absC);
            int distance = Math.max(absR, absC);
            if (!straightOrDiagonal || distance < 2) {
                return null;
            }

            int stepR = Integer.compare(dr, 0);
            int stepC = Integer.compare(dc, 0);
            Position jumpedOpponent = null;

            for (int step = 1; step < distance; step++) {
                Position intermediate = new Position(origin.getRow() + step * stepR, origin.getColumn() + step * stepC);
                Piece midPiece = board.getPiece(intermediate);
                if (midPiece != null) {
                    if (movingPiece.getOwner().equals(midPiece.getOwner())) {
                        return null;
                    }
                    if (jumpedOpponent != null) {
                        return null;
                    }
                    jumpedOpponent = intermediate;
                }
            }

            return jumpedOpponent;
        } catch (InvalidPositionException e) {
            return null;
        }
    }

    @Override
    public boolean canCaptureAt(Board board, Move move, Piece movingPiece) {
        return findJumpedOpponent(board, move, movingPiece) != null;
    }

    @Override
    public boolean isJumpCapture() {
        return true;
    }

    @Override
    public List<Position> executeCapture(Board board, Move move, Piece movingPiece)
            throws InvalidPositionException {
        Position jumped = findJumpedOpponent(board, move, movingPiece);
        if (jumped != null) {
            board.removePiece(jumped);
            return Collections.singletonList(jumped);
        }
        return Collections.emptyList();
    }

    @Override
    public String getDescription() {
        return "Salto (captura a peça adversária ao saltar sobre ela para uma casa vazia)";
    }
}
