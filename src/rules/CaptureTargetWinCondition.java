package rules;

import java.util.List;
import model.Board;
import model.Player;
import model.Position;

/**
 * Condição de vitória "CAPTURE_TARGET":
 * O jogador vence quando captura a peça-alvo (ex.: Rei "K") de todos os adversários
 * (utilizada no Xadrez e no Mini Xadrez).
 */
public class CaptureTargetWinCondition implements WinCondition {

    private final String targetPieceCode;

    public CaptureTargetWinCondition(String targetPieceCode) {
        this.targetPieceCode = targetPieceCode;
    }

    public String getTargetPieceCode() {
        return this.targetPieceCode;
    }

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
            if (!currentPlayer.equals(player) && board.hasPieceOfType(player, targetPieceCode)) {
                return false;
            }
        }
        return true;
    }

    @Override
    public String getDescription() {
        return "Capturar a peça-alvo '" + targetPieceCode + "' do adversário";
    }
}
