package rules;

import exceptions.InvalidMoveException;
import exceptions.InvalidPositionException;
import model.Board;
import model.Move;
import model.Player;
import model.Position;

/**
 * Contrato unificado de ação de turno (Strategy) para desacoplar o motor Game
 * da distinção entre jogos de posicionamento e jogos de movimentação/captura.
 */
public interface TurnAction {

    /**
     * Executa a jogada no tabuleiro e retorna a posição final ocupada pela peça.
     */
    Position execute(Board board, Move move) throws InvalidPositionException, InvalidMoveException;

    /**
     * Indica se a jogada exige coordenada de origem (movimentação) ou apenas destino (posicionamento).
     */
    boolean requiresOriginInput();

    /**
     * Indica se a jogada exige informar a linha além da coluna.
     */
    boolean requiresRowInput();

    /**
     * Verifica se o jogador possui ao menos uma jogada válida disponível.
     */
    boolean hasAnyValidMove(Board board, Player player);

    /**
     * Descrição legível da mecânica de turno do jogo.
     */
    String getDescription();

    /**
     * Mensagem opcional gerada pela última ação executada (ex.: promoção de peça ou peças capturadas).
     */
    String getLastEventMessage();
}
