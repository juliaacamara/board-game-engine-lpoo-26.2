package rules;

import model.Board;
import model.Player;
import model.Position;

/**
 * Condição de vitória "REACH_POSITION":
 * O jogador vence quando uma de suas peças alcança a linha oposta do tabuleiro
 * (utilizada em Breakthrough e Hexapawn).
 */
public class ReachPositionWinCondition implements WinCondition {

    @Override
    public boolean winCondition(Board board, Position lastPlacedPosition, Player currentPlayer) {
        if (board == null || lastPlacedPosition == null || currentPlayer == null) {
            return false;
        }
        return lastPlacedPosition.getRow() == currentPlayer.getTargetRow(board.getRows());
    }

    @Override
    public String getDescription() {
        return "Alcançar a linha oposta do tabuleiro com qualquer peça";
    }
}
