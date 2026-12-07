package rules;

import exceptions.InvalidMoveException;
import exceptions.InvalidPositionException;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import model.Board;
import model.Move;
import model.Piece;
import model.PieceType;
import model.Player;
import model.Position;
import rules.capture.CaptureRule;
import rules.movement.MovementRule;

/**
 * Implementação de TurnAction para jogos baseados em movimentação de peças e captura
 * (Xadrez, Mini Xadrez, Damas, Breakthrough, Hexapawn, Guerra dos Cavalos).
 */
public class MovementTurnAction implements TurnAction {

    private final CaptureRule captureRule;
    private final Map<String, PieceType> pieceTypes;
    private String lastEventMessage;

    public MovementTurnAction(CaptureRule captureRule, Map<String, PieceType> pieceTypes) {
        this.captureRule = captureRule;
        this.pieceTypes = pieceTypes != null ? pieceTypes : Collections.emptyMap();
    }

    public CaptureRule getCaptureRule() {
        return this.captureRule;
    }

    @Override
    public Position execute(Board board, Move move) throws InvalidPositionException, InvalidMoveException {
        this.lastEventMessage = null;

        Position origin = move.getOrigin();
        Position target = move.getTarget();
        board.validatePosition(origin);
        board.validatePosition(target);

        Piece piece = board.getPiece(origin);
        if (piece == null) {
            throw new InvalidMoveException(
                    String.format("Não há peça na posição de origem (%d, %d).", origin.getRow() + 1, origin.getColumn() + 1)
            );
        }

        if (!move.getPlayer().equals(piece.getOwner())) {
            throw new InvalidMoveException(
                    String.format("A peça em (%d, %d) pertence ao adversário!", origin.getRow() + 1, origin.getColumn() + 1)
            );
        }

        PieceType type = piece.getType();
        if (type == null || type.getMovementRule() == null) {
            throw new InvalidMoveException("Tipo de peça sem regra de movimentação configurada.");
        }

        MovementRule movementRule = type.getMovementRule();
        if (!movementRule.isValidMove(board, move, piece, captureRule)) {
            throw new InvalidMoveException(
                    String.format("Movimento inválido para %s (%s) de (%d, %d) para (%d, %d).",
                            type.getName(), piece.getSymbol(),
                            origin.getRow() + 1, origin.getColumn() + 1,
                            target.getRow() + 1, target.getColumn() + 1)
            );
        }

        List<Position> capturedPositions = captureRule.executeCapture(board, move, piece);
        board.movePiece(origin, target);

        StringBuilder event = new StringBuilder();
        if (!capturedPositions.isEmpty()) {
            event.append("Peça adversária capturada!");
        }

        if (type.getPromoteTo() != null && !type.getPromoteTo().isEmpty()
                && target.getRow() == move.getPlayer().getTargetRow(board.getRows())) {
            PieceType promotedType = pieceTypes.get(type.getPromoteTo().toUpperCase());
            if (promotedType != null) {
                piece.promote(promotedType);
                if (event.length() > 0) {
                    event.append(" ");
                }
                event.append("Peça promovida para ").append(promotedType.getName())
                        .append(" (").append(piece.getSymbol()).append(")!");
            }
        }

        if (event.length() > 0) {
            this.lastEventMessage = event.toString();
        }

        return target;
    }

    @Override
    public boolean requiresOriginInput() {
        return true;
    }

    @Override
    public boolean requiresRowInput() {
        return true;
    }

    @Override
    public boolean hasAnyValidMove(Board board, Player player) {
        List<Position> playerPositions = board.getPositionsByPlayer(player);
        int rows = board.getRows();
        int cols = board.getColumns();

        for (Position origin : playerPositions) {
            try {
                Piece piece = board.getPiece(origin);
                if (piece == null || piece.getType() == null || piece.getType().getMovementRule() == null) {
                    continue;
                }
                MovementRule rule = piece.getType().getMovementRule();
                for (int r = 0; r < rows; r++) {
                    for (int c = 0; c < cols; c++) {
                        Move candidate = new Move(player, origin, new Position(r, c));
                        if (rule.isValidMove(board, candidate, piece, captureRule)) {
                            return true;
                        }
                    }
                }
            } catch (InvalidPositionException ignored) {
            }
        }
        return false;
    }

    @Override
    public String getDescription() {
        return "Movimentação de peças | Captura: " + captureRule.getDescription();
    }

    @Override
    public String getLastEventMessage() {
        return this.lastEventMessage;
    }
}
