package rules.capture;

import exceptions.InvalidPositionException;
import java.util.Collections;
import java.util.List;
import model.Board;
import model.Move;
import model.Piece;
import model.Position;

/**
 * Regra de captura "REPLACE": captura a peça adversária ao ocupar sua casa de destino
 * (utilizada em Xadrez, Mini Xadrez, Breakthrough, Hexapawn e Guerra dos Cavalos).
 */
public class ReplaceCaptureRule implements CaptureRule {

    @Override
    public boolean canCaptureAt(Board board, Move move, Piece movingPiece) {
        if (board == null || move == null || movingPiece == null || move.getTarget() == null) {
            return false;
        }
        try {
            Piece targetPiece = board.getPiece(move.getTarget());
            return targetPiece != null && !movingPiece.getOwner().equals(targetPiece.getOwner());
        } catch (InvalidPositionException e) {
            return false;
        }
    }

    @Override
    public boolean isJumpCapture() {
        return false;
    }

    @Override
    public List<Position> executeCapture(Board board, Move move, Piece movingPiece) {
        if (canCaptureAt(board, move, movingPiece)) {
            return Collections.singletonList(move.getTarget());
        }
        return Collections.emptyList();
    }

    @Override
    public String getDescription() {
        return "Substituição (captura ao ocupar a casa da peça adversária)";
    }
}
