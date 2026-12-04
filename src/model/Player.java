package model;

import java.util.Objects;

/**
 * Representa um jogador participante da partida.
 */
public class Player {
    private final String id;
    private final String symbol;
    private final int direction;

    public Player(String id, String symbol) {
        this(id, symbol, -1);
    }

    public Player(String id, String symbol, int direction) {
        this.id = id;
        this.symbol = symbol;
        this.direction = direction;
    }

    public String getId() {
        return this.id;
    }

    public String getSymbol() {
        return this.symbol;
    }

    /**
     * Direção vertical de avanço do jogador no tabuleiro (-1 = sobe rumo à linha 0; +1 = desce rumo à última linha).
     */
    public int getDirection() {
        return this.direction;
    }

    /**
     * Retorna o índice da linha final (borda oposta do tabuleiro) para condições de alcance e promoção.
     */
    public int getTargetRow(int totalRows) {
        return direction < 0 ? 0 : totalRows - 1;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Player)) return false;
        Player player = (Player) o;
        return Objects.equals(id, player.id) && Objects.equals(symbol, player.symbol);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, symbol);
    }

    @Override
    public String toString() {
        return id + " (" + symbol + ")";
    }
}
