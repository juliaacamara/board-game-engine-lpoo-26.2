package engine;

import exceptions.GameException;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import model.Board;
import model.Move;
import model.PieceType;
import model.Player;
import model.Position;
import rules.PlacementRule;
import rules.PlacementTurnAction;
import rules.TurnAction;
import rules.WinCondition;
import ui.ConsoleRenderer;

/**
 * Motor principal de execução de uma partida (Game Engine).
 * Opera de maneira totalmente genérica sobre abstrações (Board, TurnManager, TurnAction, WinCondition),
 * sem conhecer qual jogo específico está sendo executado.
 */
public class Game {
    private final String gameName;
    private final Board board;
    private final TurnManager turnManager;
    private Player currentPlayer;
    private final TurnAction turnAction;
    private final List<WinCondition> winConditions;
    private final Map<String, PieceType> pieceTypes;
    private final boolean autoPassIfNoMoves;
    private final boolean winIfOpponentBlocked;
    private final ConsoleRenderer renderer;
    private GameState state;
    private Player winner;
    private int consecutivePasses;
    private Scanner scanner;

    /**
     * Construtor compatível com configurações simples de 1 regra de posicionamento e 1 condição de vitória.
     */
    public Game(
            String gameName,
            Board board,
            TurnManager turnManager,
            PlacementRule placementRule,
            WinCondition winCondition,
            ConsoleRenderer renderer
    ) {
        this(
                gameName,
                board,
                turnManager,
                new PlacementTurnAction(placementRule),
                Collections.singletonList(winCondition),
                Collections.emptyMap(),
                false,
                false,
                renderer
        );
    }

    /**
     * Construtor completo da Engine para jogos de posicionamento, movimentação, captura e múltiplas condições.
     */
    public Game(
            String gameName,
            Board board,
            TurnManager turnManager,
            TurnAction turnAction,
            List<WinCondition> winConditions,
            Map<String, PieceType> pieceTypes,
            boolean autoPassIfNoMoves,
            boolean winIfOpponentBlocked,
            ConsoleRenderer renderer
    ) {
        this.gameName = gameName;
        this.board = board;
        this.turnManager = turnManager;
        this.currentPlayer = turnManager.getCurrentPlayer();
        this.turnAction = turnAction;
        this.winConditions = winConditions != null ? winConditions : Collections.emptyList();
        this.pieceTypes = pieceTypes != null ? pieceTypes : Collections.emptyMap();
        this.autoPassIfNoMoves = autoPassIfNoMoves;
        this.winIfOpponentBlocked = winIfOpponentBlocked;
        this.renderer = renderer;
        this.state = GameState.IN_PROGRESS;
        this.winner = null;
        this.consecutivePasses = 0;
        this.scanner = new Scanner(System.in);
    }

    public String getGameName() {
        return this.gameName;
    }

    public Board getBoard() {
        return this.board;
    }

    public TurnManager getTurnManager() {
        return this.turnManager;
    }

    public Player getCurrentPlayer() {
        return this.currentPlayer;
    }

    public TurnAction getTurnAction() {
        return this.turnAction;
    }

    public List<WinCondition> getWinConditions() {
        return Collections.unmodifiableList(this.winConditions);
    }

    public GameState getState() {
        return this.state;
    }

    public Player getWinner() {
        return this.winner;
    }

    /**
     * Executa uma jogada de posicionamento (apenas destino).
     */
    public Position playTurn(Position targetPosition) throws GameException {
        currentPlayer = turnManager.getCurrentPlayer();
        return executeMove(new Move(currentPlayer, targetPosition));
    }

    /**
     * Executa uma jogada de movimentação (origem -> destino).
     */
    public Position playTurn(Position originPosition, Position targetPosition) throws GameException {
        currentPlayer = turnManager.getCurrentPlayer();
        return executeMove(new Move(currentPlayer, originPosition, targetPosition));
    }

    private Position executeMove(Move move) throws GameException {
        Position placedPosition = turnAction.execute(board, move);
        this.consecutivePasses = 0;

        List<Player> allPlayers = turnManager.getPlayers();
        for (WinCondition condition : winConditions) {
            if (!condition.evaluatesOnGameEndOnly()
                    && condition.winCondition(board, placedPosition, currentPlayer, allPlayers)) {
                this.winner = currentPlayer;
                this.state = GameState.WIN;
                return placedPosition;
            }
        }

        if (board.isFull()) {
            resolveEndGameOutcome();
            return placedPosition;
        }

        changePlayer();
        return placedPosition;
    }

    private void resolveEndGameOutcome() {
        List<Player> allPlayers = turnManager.getPlayers();
        for (WinCondition condition : winConditions) {
            if (condition.evaluatesOnGameEndOnly()) {
                Player endWinner = condition.determineWinner(board, allPlayers);
                if (endWinner != null) {
                    this.winner = endWinner;
                    this.state = GameState.WIN;
                } else {
                    this.winner = null;
                    this.state = GameState.DRAW;
                }
                return;
            }
        }
        this.winner = null;
        this.state = GameState.DRAW;
    }

    private boolean hasEndGameScoreCondition() {
        for (WinCondition condition : winConditions) {
            if (condition.evaluatesOnGameEndOnly()) {
                return true;
            }
        }
        return false;
    }

    private Player findLastActiveOpponent(Player blockedPlayer) {
        List<Player> players = turnManager.getPlayers();
        int idx = players.indexOf(blockedPlayer);
        if (idx < 0 || players.size() < 2) {
            return null;
        }
        int prevIdx = (idx - 1 + players.size()) % players.size();
        return players.get(prevIdx);
    }

    public void start() {
        start(this.scanner);
    }

    /**
     * Inicia o loop interativo da partida via terminal.
     */
    public void start(Scanner inputScanner) {
        this.scanner = inputScanner;
        renderer.renderHeader(gameName, turnAction, winConditions, pieceTypes);

        while (state == GameState.IN_PROGRESS) {
            renderer.display(board);
            currentPlayer = turnManager.getCurrentPlayer();

            if (!turnAction.hasAnyValidMove(board, currentPlayer)) {
                if (autoPassIfNoMoves) {
                    consecutivePasses++;
                    if (consecutivePasses >= turnManager.getPlayers().size()) {
                        renderer.renderEvent("Nenhum jogador possui jogadas válidas. Encerrando partida...");
                        resolveEndGameOutcome();
                        renderFinalOutcome();
                        break;
                    }
                    renderer.renderEvent(currentPlayer.getId() + " (" + currentPlayer.getSymbol()
                            + ") não possui jogadas válidas e passa a vez.");
                    changePlayer();
                    continue;
                }

                if (winIfOpponentBlocked) {
                    Player opponent = findLastActiveOpponent(currentPlayer);
                    renderer.renderEvent(currentPlayer.getId() + " (" + currentPlayer.getSymbol()
                            + ") não possui movimentos válidos!");
                    if (opponent != null) {
                        this.winner = opponent;
                        this.state = GameState.WIN;
                    } else {
                        this.state = GameState.DRAW;
                    }
                    renderFinalOutcome();
                    break;
                }

                renderer.renderEvent(currentPlayer.getId() + " (" + currentPlayer.getSymbol()
                        + ") está sem movimentos válidos.");
                this.state = GameState.DRAW;
                renderFinalOutcome();
                break;
            }

            renderer.renderTurnPrompt(currentPlayer);

            try {
                if (turnAction.requiresOriginInput()) {
                    Integer originRow = readCoordinateOrExit(scanner,
                            "Linha de origem (1-" + board.getRows() + ", ou 0 para sair): ");
                    if (originRow == null) {
                        renderer.renderAborted();
                        break;
                    }
                    Integer originCol = readCoordinateOrExit(scanner,
                            "Coluna de origem (1-" + board.getColumns() + ", ou 0 para sair): ");
                    if (originCol == null) {
                        renderer.renderAborted();
                        break;
                    }

                    Integer targetRow = readCoordinateOrExit(scanner,
                            "Linha de destino (1-" + board.getRows() + ", ou 0 para sair): ");
                    if (targetRow == null) {
                        renderer.renderAborted();
                        break;
                    }
                    Integer targetCol = readCoordinateOrExit(scanner,
                            "Coluna de destino (1-" + board.getColumns() + ", ou 0 para sair): ");
                    if (targetCol == null) {
                        renderer.renderAborted();
                        break;
                    }

                    playTurn(new Position(originRow - 1, originCol - 1), new Position(targetRow - 1, targetCol - 1));
                } else {
                    int row = 0;
                    if (turnAction.requiresRowInput()) {
                        Integer inputRow = readCoordinateOrExit(scanner,
                                "Informe a linha (1-" + board.getRows() + ", ou 0 para sair): ");
                        if (inputRow == null) {
                            renderer.renderAborted();
                            break;
                        }
                        row = inputRow - 1;
                    }
                    Integer inputCol = readCoordinateOrExit(scanner,
                            "Informe a coluna (1-" + board.getColumns() + ", ou 0 para sair): ");
                    if (inputCol == null) {
                        renderer.renderAborted();
                        break;
                    }

                    playTurn(new Position(row, inputCol - 1));
                }

                renderer.renderEvent(turnAction.getLastEventMessage());

                if (state != GameState.IN_PROGRESS) {
                    renderer.display(board);
                    renderFinalOutcome();
                }
            } catch (GameException e) {
                renderer.renderError(e.getMessage());
            }
        }
    }

    private void renderFinalOutcome() {
        if (hasEndGameScoreCondition()) {
            renderer.renderScoreboard(board, turnManager.getPlayers());
        }
        if (state == GameState.WIN && winner != null) {
            renderer.renderWinner(winner);
        } else {
            renderer.renderDraw();
        }
    }

    private void changePlayer() {
        turnManager.changePlayer();
        currentPlayer = turnManager.getCurrentPlayer();
    }

    private Integer readCoordinateOrExit(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            if (!scanner.hasNextLine()) {
                return null;
            }
            String line = scanner.nextLine().trim();
            if (line.equalsIgnoreCase("sair") || line.equalsIgnoreCase("exit")) {
                return null;
            }
            try {
                int value = Integer.parseInt(line);
                if (value == 0) {
                    return null;
                }
                return value;
            } catch (NumberFormatException e) {
                System.out.println("[!] Entrada inválida: digite um número inteiro (ou 0/sair para encerrar).");
            }
        }
    }
}
