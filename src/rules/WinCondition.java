package rules;

import java.util.List;
import model.Board;
import model.Player;
import model.Position;

/**
 * Contrato polimórfico para verificação de condições de vitória.
 */
public interface WinCondition {

    /**
     * Verifica se o jogador atual atingiu a condição de vitória (winCondition) após a jogada.
     */
    boolean winCondition(Board board, Position lastPlacedPosition, Player currentPlayer);

    /**
     * Sobrecarga que recebe a lista completa de jogadores (para condições que avaliam adversários, como eliminação).
     */
    default boolean winCondition(Board board, Position lastPlacedPosition, Player currentPlayer, List<Player> allPlayers) {
        return winCondition(board, lastPlacedPosition, currentPlayer);
    }

    /**
     * Indica se esta condição deve ser avaliada apenas ao término da partida (ex.: maior número de peças).
     */
    default boolean evaluatesOnGameEndOnly() {
        return false;
    }

    /**
     * Determina o vencedor ao fim do jogo para condições baseadas em contagem final (retorna null em caso de empate).
     */
    default Player determineWinner(Board board, List<Player> allPlayers) {
        return null;
    }

    /**
     * Retorna uma descrição legível da condição de vitória.
     */
    String getDescription();
}
