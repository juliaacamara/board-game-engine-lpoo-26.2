package rules.capture;

import java.util.Collections;
import java.util.List;
import model.Board;
import model.Move;
import model.Piece;
import model.Position;

/**
 * Regra de captura "NONE": o jogo não permite capturar peças adversárias.
 */
public class NoCaptureRule implements CaptureRule {

    @Override
    public boolean canCaptureAt(Board board, Move move, Piece movingPiece) {
        return false;
    }

    @Override
    public boolean isJumpCapture() {
        return false;
    }

    @Override
    public List<Position> executeCapture(Board board, Move move, Piece movingPiece) {
        return Collections.emptyList();
    }

    @Override
    public String getDescription() {
        return "Sem captura";
    }
}
