package rules;

import java.util.List;
import model.Board;
import model.Player;
import model.Position;

/**
 * Condição de vitória "ELIMINATION":
 * O jogador vence quando todos os adversários ficam sem peças no tabuleiro (Damas, Hexapawn, etc.).
 */
public class EliminationWinCondition implements WinCondition {

    @Override
    public boolean winCondition(Board board, Position lastPlacedPosition, Player currentPlayer) {
        return false;
    }

    @Override
    public boolean winCondition(Board board, Position lastPlacedPosition, Player currentPlayer, List<Player> allPlayers) {
        if (board == null || currentPlayer == null || allPlayers == null || allPlayers.size() < 2) {
            return false;
        }
        for (Player player : allPlayers) {
            if (!currentPlayer.equals(player) && board.countPieces(player) > 0) {
                return false;
            }
        }
        return true;
    }

    @Override
    public String getDescription() {
        return "Eliminar todas as peças adversárias";
    }
}
