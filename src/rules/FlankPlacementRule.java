package rules;

import exceptions.InvalidMoveException;
import exceptions.InvalidPositionException;
import java.util.List;
import model.Board;
import model.Move;
import model.Player;
import model.Position;
import rules.capture.FlankCaptureRule;

/**
 * Regra de posicionamento "FLANK_CAPTURE":
 * Permite posicionar uma peça apenas em uma casa vazia que flanqueie ao menos uma peça adversária,
 * convertendo todas as peças flanqueadas para o jogador atual (Othello / Reversi).
 */
public class FlankPlacementRule implements PlacementRule {

    private final FlankCaptureRule flankCaptureRule;

    public FlankPlacementRule() {
        this(new FlankCaptureRule());
    }

    public FlankPlacementRule(FlankCaptureRule flankCaptureRule) {
        this.flankCaptureRule = flankCaptureRule;
    }

    @Override
    public Position makeMove(Board board, Move move) throws InvalidPositionException, InvalidMoveException {
        Position target = move.getTarget();
        board.validatePosition(target);

        if (!board.isEmpty(target)) {
            throw new InvalidMoveException(
                    String.format("A posição (%d, %d) já está ocupada! Escolha uma casa vazia.",
                            target.getRow() + 1, target.getColumn() + 1)
            );
        }

        List<Position> flanked = flankCaptureRule.findFlankedPositions(board, target, move.getPlayer());
        if (flanked.isEmpty()) {
            throw new InvalidMoveException(
                    String.format("A posição (%d, %d) não flanqueia nenhuma peça adversária!",
                            target.getRow() + 1, target.getColumn() + 1)
            );
        }

        board.makeMove(move);
        flankCaptureRule.executeCapture(board, move, move.createPiece());
        return target;
    }

    @Override
    public boolean requiresRowInput() {
        return true;
    }

    @Override
    public boolean hasAnyValidMove(Board board, Player player) {
        int rows = board.getRows();
        int cols = board.getColumns();
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                try {
                    Position candidate = new Position(r, c);
                    if (board.isEmpty(candidate)
                            && !flankCaptureRule.findFlankedPositions(board, candidate, player).isEmpty()) {
                        return true;
                    }
                } catch (InvalidPositionException ignored) {
                }
            }
        }
        return false;
    }

    @Override
    public String getDescription() {
        return "Flanqueamento (posiciona cercando peças adversárias para convertê-las)";
    }
}
