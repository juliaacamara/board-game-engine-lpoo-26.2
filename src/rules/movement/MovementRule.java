package rules.movement;

import model.Board;
import model.Move;
import model.Piece;
import rules.capture.CaptureRule;

/**
 * Contrato polimórfico para regras de movimentação de peças no tabuleiro.
 */
public interface MovementRule {

    /**
     * Verifica se o movimento da peça é válido sob esta regra de movimento e regra de captura.
     */
    boolean isValidMove(Board board, Move move, Piece piece, CaptureRule captureRule);

    /**
     * Retorna uma descrição legível da regra de movimentação.
     */
    String getDescription();
}
