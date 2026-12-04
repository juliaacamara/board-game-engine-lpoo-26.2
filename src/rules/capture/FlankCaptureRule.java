package rules.capture;

import exceptions.InvalidPositionException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import model.Board;
import model.Move;
import model.Piece;
import model.Player;
import model.Position;

/**
 * Regra de captura "FLANK": converte todas as peças adversárias cercadas em linha reta ou diagonal
 * entre a posição da nova peça e outra peça do mesmo jogador (utilizada no Othello / Reversi).
 */
public class FlankCaptureRule implements CaptureRule {

    private static final int[][] DIRECTIONS = {
            {-1, 0}, {1, 0}, {0, -1}, {0, 1},
            {-1, -1}, {-1, 1}, {1, -1}, {1, 1}
    };

    /**
     * Retorna todas as posições adversárias que seriam flanqueadas ao jogar em target.
     */
    public List<Position> findFlankedPositions(Board board, Position target, Player player) {
        if (board == null || target == null || player == null || !board.isValidPosition(target)) {
            return Collections.emptyList();
        }

        List<Position> flanked = new ArrayList<>();
        try {
            for (int[] dir : DIRECTIONS) {
                List<Position> lineCandidates = new ArrayList<>();
                int r = target.getRow() + dir[0];
                int c = target.getColumn() + dir[1];

                while (board.isValidPosition(r, c)) {
                    Piece current = board.getPiece(r, c);
                    if (current == null) {
                        lineCandidates.clear();
                        break;
                    }
                    if (player.equals(current.getOwner())) {
                        flanked.addAll(lineCandidates);
                        break;
                    }
                    lineCandidates.add(new Position(r, c));
                    r += dir[0];
                    c += dir[1];
                }
            }
        } catch (InvalidPositionException ignored) {
            return Collections.emptyList();
        }

        return flanked;
    }

    @Override
    public boolean canCaptureAt(Board board, Move move, Piece movingPiece) {
        if (move == null || movingPiece == null) {
            return false;
        }
        return !findFlankedPositions(board, move.getTarget(), movingPiece.getOwner()).isEmpty();
    }

    @Override
    public boolean isJumpCapture() {
        return false;
    }

    @Override
    public List<Position> executeCapture(Board board, Move move, Piece movingPiece)
            throws InvalidPositionException {
        if (move == null || movingPiece == null) {
            return Collections.emptyList();
        }
        List<Position> flanked = findFlankedPositions(board, move.getTarget(), movingPiece.getOwner());
        for (Position pos : flanked) {
            board.replacePiece(pos, new Piece(movingPiece.getOwner(), movingPiece.getType()));
        }
        return flanked;
    }

    @Override
    public String getDescription() {
        return "Flanqueamento (converte peças adversárias cercadas entre peças próprias)";
    }
}
