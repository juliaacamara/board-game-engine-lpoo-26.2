package model;

import rules.movement.MovementRule;

/**
 * Descreve um tipo de peça configurável via JSON (ex.: Rei, Rainha, Peão, Pedra, Dama),
 * associando-o à sua estratégia polimórfica de movimentação e propriedades de jogo.
 */
public class PieceType {
    private final String code;
    private final String name;
    private final MovementRule movementRule;
    private final int maxDistance;
    private final boolean allowDoubleFirstStep;
    private final boolean targetPiece;
    private final String promoteTo;
    private final boolean displayCode;

    public PieceType(
            String code,
            String name,
            MovementRule movementRule,
            int maxDistance,
            boolean allowDoubleFirstStep,
            boolean targetPiece,
            String promoteTo,
            boolean displayCode
    ) {
        this.code = code;
        this.name = name;
        this.movementRule = movementRule;
        this.maxDistance = maxDistance;
        this.allowDoubleFirstStep = allowDoubleFirstStep;
        this.targetPiece = targetPiece;
        this.promoteTo = promoteTo;
        this.displayCode = displayCode;
    }

    public String getCode() {
        return this.code;
    }

    public String getName() {
        return this.name;
    }

    public MovementRule getMovementRule() {
        return this.movementRule;
    }

    public int getMaxDistance() {
        return this.maxDistance;
    }

    public boolean isAllowDoubleFirstStep() {
        return this.allowDoubleFirstStep;
    }

    public boolean isTargetPiece() {
        return this.targetPiece;
    }

    public String getPromoteTo() {
        return this.promoteTo;
    }

    public boolean isDisplayCode() {
        return this.displayCode;
    }

    public String formatSymbolForPlayer(Player player) {
        if (!displayCode || code == null || code.isEmpty()) {
            return player.getSymbol();
        }
        return player.getSymbol() + code;
    }
}
