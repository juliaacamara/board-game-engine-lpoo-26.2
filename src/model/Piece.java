package model;

/**
 * Representa uma peça posicionada no tabuleiro, associada a um jogador, seu símbolo e tipo configurável.
 */
public class Piece {
    private final Player owner;
    private String symbol;
    private PieceType type;
    private boolean hasMoved;

    public Piece(Player owner) {
        this(owner, owner.getSymbol(), null);
    }

    public Piece(Player owner, String symbol) {
        this(owner, symbol, null);
    }

    public Piece(Player owner, PieceType type) {
        this(owner, type != null ? type.formatSymbolForPlayer(owner) : owner.getSymbol(), type);
    }

    public Piece(Player owner, String symbol, PieceType type) {
        this.owner = owner;
        this.symbol = symbol;
        this.type = type;
        this.hasMoved = false;
    }

    public Player getOwner() {
        return this.owner;
    }

    public String getSymbol() {
        return this.symbol;
    }

    public PieceType getType() {
        return this.type;
    }

    public String getTypeCode() {
        return this.type != null ? this.type.getCode() : "";
    }

    public boolean hasMoved() {
        return this.hasMoved;
    }

    public void markMoved() {
        this.hasMoved = true;
    }

    /**
     * Promove a peça para um novo PieceType configurado (ex.: Peão -> Rainha, Pedra -> Dama).
     */
    public void promote(PieceType newType) {
        if (newType != null) {
            this.type = newType;
            this.symbol = newType.formatSymbolForPlayer(this.owner);
        }
    }
}
