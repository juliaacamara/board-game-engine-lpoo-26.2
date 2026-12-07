package ui;

import exceptions.InvalidPositionException;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import model.Board;
import model.Piece;
import model.PieceType;
import model.Player;
import rules.PlacementRule;
import rules.PlacementTurnAction;
import rules.TurnAction;
import rules.WinCondition;

/**
 * Responsável pela apresentação visual da partida e do tabuleiro no terminal.
 * Suporta dinamicamente tabuleiros de qualquer dimensão e peças de 1 ou mais caracteres.
 */
public class ConsoleRenderer {

    public void renderHeader(String gameName, PlacementRule placementRule, WinCondition winCondition) {
        renderHeader(gameName, new PlacementTurnAction(placementRule),
                Collections.singletonList(winCondition), Collections.emptyMap());
    }

    public void renderHeader(
            String gameName,
            TurnAction turnAction,
            List<WinCondition> winConditions,
            Map<String, PieceType> pieceTypes
    ) {
        System.out.println("\n================================");
        System.out.println("          BOARD ENGINE          ");
        System.out.println("================================");
        System.out.println("Jogo: " + gameName);
        System.out.println("Mecânica: " + turnAction.getDescription());

        if (winConditions != null && !winConditions.isEmpty()) {
            String objectives = winConditions.stream()
                    .map(WinCondition::getDescription)
                    .collect(Collectors.joining(" OU "));
            System.out.println("Objetivo: " + objectives);
        }

        if (pieceTypes != null && !pieceTypes.isEmpty()) {
            String legend = pieceTypes.values().stream()
                    .map(pt -> pt.getCode() + "=" + pt.getName())
                    .collect(Collectors.joining(" | "));
            System.out.println("Peças: " + legend);
        }
    }

    public void display(Board board) {
        int rows = board.getRows();
        int cols = board.getColumns();
        int cellWidth = Math.max(1, board.getMaxSymbolLength());
        int slotWidth = cellWidth + 2;

        System.out.println();

        // Cabeçalho com índices das colunas (1 a cols)
        System.out.print("   ");
        for (int c = 1; c <= cols; c++) {
            System.out.print(" " + centerText(String.valueOf(c), slotWidth));
        }
        System.out.println();

        String horizontalBorder = buildHorizontalBorder(cols, slotWidth);
        System.out.println(horizontalBorder);

        for (int r = 0; r < rows; r++) {
            System.out.printf("%2d |", r + 1);
            for (int c = 0; c < cols; c++) {
                String symbol = "";
                try {
                    Piece piece = board.getPiece(r, c);
                    if (piece != null && piece.getSymbol() != null) {
                        symbol = piece.getSymbol();
                    }
                } catch (InvalidPositionException ignored) {
                }
                System.out.print(" " + padRight(symbol, cellWidth) + " |");
            }
            System.out.println();
            System.out.println(horizontalBorder);
        }
        System.out.println();
    }

    public void renderTurnPrompt(Player currentPlayer) {
        System.out.println(currentPlayer.getId() + " (" + currentPlayer.getSymbol() + "), sua vez.");
    }

    public void renderEvent(String message) {
        if (message != null && !message.isEmpty()) {
            System.out.println("[*] " + message);
        }
    }

    public void renderScoreboard(Board board, List<Player> players) {
        if (players == null || players.isEmpty()) {
            return;
        }
        System.out.println("Placar de peças:");
        for (Player player : players) {
            System.out.println("  - " + player.getId() + " (" + player.getSymbol() + "): "
                    + board.countPieces(player) + " peça(s)");
        }
    }

    public void renderWinner(Player winner) {
        System.out.println("========================================");
        System.out.println("Parabéns! " + winner.getId() + " (" + winner.getSymbol() + ") venceu!");
        System.out.println("========================================");
    }

    public void renderDraw() {
        System.out.println("========================================");
        System.out.println("Empate! Partida encerrada sem vencedor.");
        System.out.println("========================================");
    }

    public void renderAborted() {
        System.out.println("Partida encerrada pelo usuário. Voltando ao menu...");
    }

    public void renderError(String message) {
        System.out.println("[!] Jogada inválida! " + message);
    }

    private String buildHorizontalBorder(int cols, int slotWidth) {
        StringBuilder sb = new StringBuilder("   +");
        String dashSegment = "-".repeat(slotWidth);
        for (int c = 0; c < cols; c++) {
            sb.append(dashSegment).append("+");
        }
        return sb.toString();
    }

    private String padRight(String text, int width) {
        if (text == null) {
            text = "";
        }
        if (text.length() >= width) {
            return text.substring(0, width);
        }
        return text + " ".repeat(width - text.length());
    }

    private String centerText(String text, int width) {
        if (text.length() >= width) {
            return text;
        }
        int totalPad = width - text.length();
        int leftPad = totalPad / 2;
        int rightPad = totalPad - leftPad;
        return " ".repeat(leftPad) + text + " ".repeat(rightPad);
    }
}
