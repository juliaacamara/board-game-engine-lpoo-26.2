package rules;

import java.util.List;
import model.Board;
import model.Player;
import model.Position;

/**
 * Condição de vitória "MOST_PIECES":
 * Avaliada quando a partida termina (tabuleiro cheio ou nenhum jogador com jogadas válidas);
 * vence o jogador que possuir mais peças no tabuleiro (Othello / Reversi).
 */
public class MostPiecesWinCondition implements WinCondition {

    @Override
    public boolean winCondition(Board board, Position lastPlacedPosition, Player currentPlayer) {
        return false;
    }

    @Override
    public boolean evaluatesOnGameEndOnly() {
        return true;
    }

    @Override
    public Player determineWinner(Board board, List<Player> allPlayers) {
        if (board == null || allPlayers == null || allPlayers.isEmpty()) {
            return null;
        }

        Player leader = null;
        int bestCount = -1;
        boolean tie = false;

        for (Player player : allPlayers) {
            int count = board.countPieces(player);
            if (count > bestCount) {
                bestCount = count;
                leader = player;
                tie = false;
            } else if (count == bestCount) {
                tie = true;
            }
        }

        return tie ? null : leader;
    }

    @Override
    public String getDescription() {
        return "Ter a maior quantidade de peças ao final da partida";
    }
}
