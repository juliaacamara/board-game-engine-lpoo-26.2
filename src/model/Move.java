package model;

/**
 * Representa a intenção de jogada de um jogador:
 * - Posicionamento: origin == null, target != null
 * - Movimentação: origin != null, target != null
 */
public class Move {
    private final Player player;
    private final Position origin;
    private final Position target;

    public Move(Player player, Position target) {
        this(player, null, target);
    }

    public Move(Player player, Position origin, Position target) {
        this.player = player;
        this.origin = origin;
        this.target = target;
    }

    public Player getPlayer() {
        return this.player;
    }

    public Position getOrigin() {
        return this.origin;
    }

    public Position getTarget() {
        return this.target;
    }

    public boolean isMovement() {
        return this.origin != null;
    }

    public Piece createPiece() {
        return new Piece(player);
    }

    public Piece createPiece(PieceType type) {
        return new Piece(player, type);
    }
}
