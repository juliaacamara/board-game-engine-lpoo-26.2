package rules;

import exceptions.InvalidMoveException;
import exceptions.InvalidPositionException;
import model.Board;
import model.Move;
import model.Player;
import model.Position;

/**
 * Contrato polimórfico para regras de posicionamento de peças no tabuleiro.
 */
public interface PlacementRule {

    /**
     * Valida e executa a jogada (makeMove) no tabuleiro de acordo com a regra.
     */
    Position makeMove(Board board, Move move) throws InvalidPositionException, InvalidMoveException;

    /**
     * Indica se a regra exige que o jogador informe a linha além da coluna.
     */
    boolean requiresRowInput();

    /**
     * Indica se o jogador possui ao menos uma jogada válida disponível sob esta regra.
     */
    default boolean hasAnyValidMove(Board board, Player player) {
        return !board.isFull();
    }

    /**
     * Retorna uma descrição legível da regra de posicionamento.
     */
    String getDescription();
}
