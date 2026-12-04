package rules.capture;

import exceptions.InvalidMoveException;
import exceptions.InvalidPositionException;
import java.util.List;
import model.Board;
import model.Move;
import model.Piece;
import model.Position;

/**
 * Contrato polimórfico para regras de captura de peças adversárias.
 */
public interface CaptureRule {

    /**
     * Indica se a jogada informada resulta em captura válida sob esta regra.
     */
    boolean canCaptureAt(Board board, Move move, Piece movingPiece);

    /**
     * Indica se esta regra realiza captura por salto sobre peças intermediárias (ex.: Damas).
     */
    boolean isJumpCapture();

    /**
     * Executa os efeitos da captura no tabuleiro e retorna a lista de posições das peças capturadas/convertidas.
     */
    List<Position> executeCapture(Board board, Move move, Piece movingPiece)
            throws InvalidPositionException, InvalidMoveException;

    /**
     * Retorna uma descrição legível da regra de captura.
     */
    String getDescription();
}
