package config;

import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;
import engine.Game;
import engine.TurnManager;
import exceptions.InvalidConfigurationException;
import exceptions.InvalidPositionException;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;
import model.Board;
import model.Piece;
import model.PieceType;
import model.Player;
import model.Position;
import rules.AlignmentWinCondition;
import rules.CaptureTargetWinCondition;
import rules.EliminationWinCondition;
import rules.EmptyPositionPlacementRule;
import rules.FlankPlacementRule;
import rules.GravityPlacementRule;
import rules.MostPiecesWinCondition;
import rules.MovementTurnAction;
import rules.PlacementRule;
import rules.PlacementTurnAction;
import rules.ReachPositionWinCondition;
import rules.TurnAction;
import rules.WinCondition;
import rules.capture.CaptureRule;
import rules.capture.FlankCaptureRule;
import rules.capture.JumpCaptureRule;
import rules.capture.NoCaptureRule;
import rules.capture.ReplaceCaptureRule;
import rules.movement.DiagonalForwardMovementRule;
import rules.movement.DiagonalMovementRule;
import rules.movement.ForwardDiagonalMovementRule;
import rules.movement.KnightMovementRule;
import rules.movement.MovementRule;
import rules.movement.OmnidirectionalMovementRule;
import rules.movement.OrthogonalMovementRule;
import rules.movement.PawnMovementRule;
import ui.ConsoleRenderer;

/**
 * Responsável por carregar (usando a biblioteca Gson), validar e transformar um arquivo
 * de configuração JSON nos objetos polimórficos que compõem uma partida da Game Engine.
 */
public class GameLoader {

    @FunctionalInterface
    public interface WinConditionFactory {
        WinCondition create(GameConfig config, GameConfig.WinConditionConfig wcConfig) throws InvalidConfigurationException;
    }

    private final Gson gson;
    private final Map<String, Supplier<PlacementRule>> placementRuleRegistry;
    private final Map<String, Supplier<MovementRule>> movementRuleRegistry;
    private final Map<String, Supplier<CaptureRule>> captureRuleRegistry;
    private final Map<String, WinConditionFactory> winConditionRegistry;

    public GameLoader() {
        this.gson = new Gson();
        this.placementRuleRegistry = new HashMap<>();
        this.movementRuleRegistry = new HashMap<>();
        this.captureRuleRegistry = new HashMap<>();
        this.winConditionRegistry = new HashMap<>();
        registerDefaultRules();
    }

    private void registerDefaultRules() {
        // Regras de posicionamento
        registerPlacementRule("EMPTY_POSITION", EmptyPositionPlacementRule::new);
        registerPlacementRule("GRAVITY", GravityPlacementRule::new);
        registerPlacementRule("FLANK_CAPTURE", FlankPlacementRule::new);

        // Regras de movimentação
        registerMovementRule("ORTHOGONAL", OrthogonalMovementRule::new);
        registerMovementRule("DIAGONAL", DiagonalMovementRule::new);
        registerMovementRule("OMNIDIRECTIONAL", OmnidirectionalMovementRule::new);
        registerMovementRule("KNIGHT", KnightMovementRule::new);
        registerMovementRule("PAWN", PawnMovementRule::new);
        registerMovementRule("FORWARD_OR_DIAGONAL", ForwardDiagonalMovementRule::new);
        registerMovementRule("DIAGONAL_FORWARD", DiagonalForwardMovementRule::new);

        // Regras de captura
        registerCaptureRule("NONE", NoCaptureRule::new);
        registerCaptureRule("REPLACE", ReplaceCaptureRule::new);
        registerCaptureRule("JUMP", JumpCaptureRule::new);
        registerCaptureRule("FLANK", FlankCaptureRule::new);

        // Condições de vitória
        registerWinCondition("ALIGNMENT", this::createAlignmentWinCondition);
        registerWinCondition("ELIMINATION", (cfg, wc) -> new EliminationWinCondition());
        registerWinCondition("REACH_POSITION", (cfg, wc) -> new ReachPositionWinCondition());
        registerWinCondition("CAPTURE_TARGET", this::createCaptureTargetWinCondition);
        registerWinCondition("MOST_PIECES", (cfg, wc) -> new MostPiecesWinCondition());
    }

    public void registerPlacementRule(String key, Supplier<PlacementRule> supplier) {
        placementRuleRegistry.put(key.toUpperCase(), supplier);
    }

    public void registerMovementRule(String key, Supplier<MovementRule> supplier) {
        movementRuleRegistry.put(key.toUpperCase(), supplier);
    }

    public void registerCaptureRule(String key, Supplier<CaptureRule> supplier) {
        captureRuleRegistry.put(key.toUpperCase(), supplier);
    }

    public void registerWinCondition(String key, WinConditionFactory factory) {
        winConditionRegistry.put(key.toUpperCase(), factory);
    }

    /**
     * Carrega um arquivo JSON de configuração e constrói uma instância completa de Game.
     */
    public Game loadFromFile(Path filePath) throws InvalidConfigurationException {
        if (filePath == null || !Files.exists(filePath)) {
            throw new InvalidConfigurationException("Arquivo de configuração não encontrado: " + filePath);
        }
        try {
            String jsonContent = Files.readString(filePath, StandardCharsets.UTF_8);
            GameConfig config = parseAndValidateConfig(jsonContent);
            return buildGame(config);
        } catch (IOException e) {
            throw new InvalidConfigurationException("Erro de leitura no arquivo: " + e.getMessage(), e);
        }
    }

    /**
     * Desserializa o texto JSON via Gson e valida todos os campos obrigatórios e restrições de domínio.
     */
    public GameConfig parseAndValidateConfig(String jsonContent) throws InvalidConfigurationException {
        if (jsonContent == null || jsonContent.trim().isEmpty()) {
            throw new InvalidConfigurationException("Arquivo de configuração está vazio.");
        }

        GameConfig config;
        try {
            config = gson.fromJson(jsonContent, GameConfig.class);
        } catch (JsonSyntaxException e) {
            throw new InvalidConfigurationException("Formato JSON inválido: " + e.getMessage(), e);
        }

        if (config == null) {
            throw new InvalidConfigurationException("Configuração JSON vazia ou inválida.");
        }

        if (config.getGameName() == null || config.getGameName().trim().isEmpty()) {
            throw new InvalidConfigurationException("Nome do jogo ('game') não informado.");
        }

        validateBoardConfig(config);
        validatePlayersConfig(config);
        validateRulesConfig(config);
        validatePiecesAndInitialBoard(config);

        return config;
    }

    private void validateBoardConfig(GameConfig config) throws InvalidConfigurationException {
        if (config.getBoard() == null || config.getBoard().getRows() == null || config.getBoard().getColumns() == null) {
            throw new InvalidConfigurationException("Seção 'board' (rows e columns) ausente ou incompleta na configuração.");
        }
        int rows = config.getRows();
        int columns = config.getColumns();
        if (rows <= 0 || columns <= 0) {
            throw new InvalidConfigurationException(
                    String.format("Dimensões do tabuleiro inválidas (%dx%d). Linhas e colunas devem ser maiores que zero.", rows, columns)
            );
        }
    }

    private void validatePlayersConfig(GameConfig config) throws InvalidConfigurationException {
        if (config.getPlayers() == null || config.getPlayers().getCount() == null) {
            throw new InvalidConfigurationException("Quantidade de jogadores ('players.count') ausente na configuração.");
        }
        int playerCount = config.getPlayerCount();
        if (playerCount < 2) {
            throw new InvalidConfigurationException("O jogo deve possuir pelo menos 2 jogadores (recebido: " + playerCount + ").");
        }

        List<String> symbols = config.getPlayerSymbols();
        if (symbols == null || symbols.size() != playerCount) {
            throw new InvalidConfigurationException(
                    String.format("A quantidade de símbolos (%d) não corresponde à quantidade de jogadores (%d).",
                            symbols == null ? 0 : symbols.size(), playerCount)
            );
        }

        Set<String> uniqueSymbols = new HashSet<>();
        for (String symbol : symbols) {
            if (symbol == null || symbol.trim().isEmpty()) {
                throw new InvalidConfigurationException("Os símbolos dos jogadores não podem ser vazios.");
            }
            if (!uniqueSymbols.add(symbol.trim())) {
                throw new InvalidConfigurationException("Símbolo duplicado encontrado para jogadores: '" + symbol + "'.");
            }
        }

        List<Integer> directions = config.getPlayerDirections();
        if (directions != null) {
            if (directions.size() != playerCount) {
                throw new InvalidConfigurationException(
                        String.format("A quantidade de direções (%d) não corresponde à quantidade de jogadores (%d).",
                                directions.size(), playerCount)
                );
            }
            for (Integer dir : directions) {
                if (dir == null || (dir != 1 && dir != -1)) {
                    throw new InvalidConfigurationException("Direção de jogador inválida: deve ser 1 ou -1.");
                }
            }
        }
    }

    private void validateRulesConfig(GameConfig config) throws InvalidConfigurationException {
        if (config.getRules() == null) {
            throw new InvalidConfigurationException("Seção 'rules' ausente na configuração.");
        }

        String mode = config.getMode().trim().toUpperCase();
        if (!mode.equals("PLACEMENT") && !mode.equals("MOVEMENT")) {
            throw new InvalidConfigurationException("Modo de jogo ('rules.mode') não reconhecido: '" + config.getMode() + "'.");
        }

        if (mode.equals("PLACEMENT")) {
            if (config.getPlacementRuleType() == null || config.getPlacementRuleType().trim().isEmpty()) {
                throw new InvalidConfigurationException("Regra de posicionamento ('rules.placement') não informada.");
            }
        }

        List<GameConfig.WinConditionConfig> winConfigs = collectWinConditionConfigs(config);
        if (winConfigs.isEmpty()) {
            throw new InvalidConfigurationException("Nenhuma condição de vitória ('rules.winCondition' ou 'rules.winConditions') informada.");
        }
        for (GameConfig.WinConditionConfig wc : winConfigs) {
            if (wc == null || wc.getType() == null || wc.getType().trim().isEmpty()) {
                throw new InvalidConfigurationException("Tipo de condição de vitória ('type') não informado.");
            }
        }
    }

    private void validatePiecesAndInitialBoard(GameConfig config) throws InvalidConfigurationException {
        String mode = config.getMode().trim().toUpperCase();
        Map<String, GameConfig.PieceConfig> piecesMap = config.getPieces();

        if (mode.equals("MOVEMENT")) {
            if (piecesMap == null || piecesMap.isEmpty()) {
                throw new InvalidConfigurationException("Jogos em modo 'MOVEMENT' exigem a definição de peças em 'pieces'.");
            }
            if (config.getInitialBoard() == null) {
                throw new InvalidConfigurationException("Jogos em modo 'MOVEMENT' exigem 'initialBoard'.");
            }
        }

        if (piecesMap != null) {
            for (Map.Entry<String, GameConfig.PieceConfig> entry : piecesMap.entrySet()) {
                String code = entry.getKey();
                GameConfig.PieceConfig pc = entry.getValue();
                if (code == null || code.trim().isEmpty() || pc == null) {
                    throw new InvalidConfigurationException("Definição de peça inválida na seção 'pieces'.");
                }
                if (pc.getMovement() == null || pc.getMovement().trim().isEmpty()) {
                    throw new InvalidConfigurationException("Peça '" + code + "' sem regra de movimentação ('movement').");
                }
                if (!movementRuleRegistry.containsKey(pc.getMovement().trim().toUpperCase())) {
                    throw new InvalidConfigurationException(
                            "Regra de movimentação '" + pc.getMovement() + "' da peça '" + code + "' não reconhecida."
                    );
                }
                if (pc.getMaxDistance() != null && pc.getMaxDistance() < 0) {
                    throw new InvalidConfigurationException(
                            "Alcance máximo ('maxDistance') inválido para a peça '" + code + "': " + pc.getMaxDistance()
                    );
                }
                if (pc.getPromoteTo() != null && !pc.getPromoteTo().trim().isEmpty()) {
                    String promoteKey = pc.getPromoteTo().trim();
                    if (!piecesMap.containsKey(promoteKey)) {
                        throw new InvalidConfigurationException(
                                "Peça de promoção '" + promoteKey + "' referenciada por '" + code + "' não existe em 'pieces'."
                        );
                    }
                }
            }
        }

        List<List<String>> initialBoard = config.getInitialBoard();
        if (initialBoard != null) {
            if (initialBoard.size() != config.getRows()) {
                throw new InvalidConfigurationException(
                        String.format("Quantidade de linhas em 'initialBoard' (%d) difere de 'board.rows' (%d).",
                                initialBoard.size(), config.getRows())
                );
            }
            for (int r = 0; r < initialBoard.size(); r++) {
                List<String> rowCells = initialBoard.get(r);
                if (rowCells == null || rowCells.size() != config.getColumns()) {
                    throw new InvalidConfigurationException(
                            String.format("Quantidade de colunas na linha %d de 'initialBoard' difere de 'board.columns' (%d).",
                                    r + 1, config.getColumns())
                    );
                }
                for (int c = 0; c < rowCells.size(); c++) {
                    validateInitialCellToken(rowCells.get(c), r, c, config.getPlayerCount(), piecesMap);
                }
            }
        }
    }

    private void validateInitialCellToken(
            String token,
            int row,
            int col,
            int playerCount,
            Map<String, GameConfig.PieceConfig> piecesMap
    ) throws InvalidConfigurationException {
        if (token == null || token.trim().isEmpty()) {
            throw new InvalidConfigurationException(
                    String.format("Célula vazia/nula inválida em 'initialBoard' (%d, %d). Use '.' para casas vazias.", row + 1, col + 1)
            );
        }
        String trimmed = token.trim();
        if (trimmed.equals(".")) {
            return;
        }
        char playerChar = trimmed.charAt(0);
        if (!Character.isDigit(playerChar)) {
            throw new InvalidConfigurationException(
                    String.format("Token '%s' inválido em 'initialBoard' (%d, %d): deve iniciar com o número do jogador ou '.'.",
                            trimmed, row + 1, col + 1)
            );
        }
        int playerNumber = Character.getNumericValue(playerChar);
        if (playerNumber < 1 || playerNumber > playerCount) {
            throw new InvalidConfigurationException(
                    String.format("Jogador %d inexistente no token '%s' em 'initialBoard' (%d, %d).",
                            playerNumber, trimmed, row + 1, col + 1)
            );
        }
        String pieceCode = trimmed.substring(1);
        if (!pieceCode.isEmpty() && (piecesMap == null || !piecesMap.containsKey(pieceCode))) {
            throw new InvalidConfigurationException(
                    String.format("Código de peça '%s' não definido em 'pieces' (token '%s' em %d,%d).",
                            pieceCode, trimmed, row + 1, col + 1)
            );
        }
    }

    /**
     * Constrói o objeto Game e seus componentes polimórficos a partir de um GameConfig validado.
     */
    public Game buildGame(GameConfig config) throws InvalidConfigurationException {
        Map<String, PieceType> pieceTypes = buildPieceTypes(config);
        CaptureRule captureRule = buildCaptureRule(config);
        TurnAction turnAction = buildTurnAction(config, captureRule, pieceTypes);
        List<WinCondition> winConditions = buildWinConditions(config);
        List<Player> players = buildPlayers(config);
        Board board = buildBoard(config, players, pieceTypes);

        TurnManager turnManager = new TurnManager(players);
        ConsoleRenderer renderer = new ConsoleRenderer();

        boolean autoPass = Boolean.TRUE.equals(config.getRules().getAutoPassIfNoMoves());
        boolean winIfBlocked = Boolean.TRUE.equals(config.getRules().getWinIfOpponentBlocked());

        return new Game(
                config.getGameName().trim(),
                board,
                turnManager,
                turnAction,
                winConditions,
                pieceTypes,
                autoPass,
                winIfBlocked,
                renderer
        );
    }

    private Map<String, PieceType> buildPieceTypes(GameConfig config) throws InvalidConfigurationException {
        Map<String, PieceType> result = new LinkedHashMap<>();
        Map<String, GameConfig.PieceConfig> piecesConfig = config.getPieces();
        if (piecesConfig == null) {
            return result;
        }

        for (Map.Entry<String, GameConfig.PieceConfig> entry : piecesConfig.entrySet()) {
            String code = entry.getKey().trim();
            GameConfig.PieceConfig pc = entry.getValue();
            String moveKey = pc.getMovement().trim().toUpperCase();
            Supplier<MovementRule> moveSupplier = movementRuleRegistry.get(moveKey);
            if (moveSupplier == null) {
                throw new InvalidConfigurationException("Regra de movimentação '" + pc.getMovement() + "' não reconhecida.");
            }
            String name = (pc.getName() != null && !pc.getName().trim().isEmpty()) ? pc.getName().trim() : code;
            int maxDist = pc.getMaxDistance() != null ? pc.getMaxDistance() : 0;
            boolean doubleStep = Boolean.TRUE.equals(pc.getAllowDoubleFirstStep());
            boolean isTarget = Boolean.TRUE.equals(pc.getTarget());
            String promoteTo = pc.getPromoteTo() != null ? pc.getPromoteTo().trim() : null;
            boolean displayCode = pc.getDisplayCode() == null || pc.getDisplayCode();

            result.put(code.toUpperCase(), new PieceType(
                    code,
                    name,
                    moveSupplier.get(),
                    maxDist,
                    doubleStep,
                    isTarget,
                    promoteTo,
                    displayCode
            ));
        }
        return result;
    }

    private CaptureRule buildCaptureRule(GameConfig config) throws InvalidConfigurationException {
        String captureKey = config.getCaptureRuleType().trim().toUpperCase();
        Supplier<CaptureRule> captureSupplier = captureRuleRegistry.get(captureKey);
        if (captureSupplier == null) {
            throw new InvalidConfigurationException(
                    "Regra de captura '" + config.getCaptureRuleType() + "' não reconhecida."
            );
        }
        return captureSupplier.get();
    }

    private TurnAction buildTurnAction(
            GameConfig config,
            CaptureRule captureRule,
            Map<String, PieceType> pieceTypes
    ) throws InvalidConfigurationException {
        String mode = config.getMode().trim().toUpperCase();
        if (mode.equals("MOVEMENT")) {
            return new MovementTurnAction(captureRule, pieceTypes);
        }

        String placementKey = config.getPlacementRuleType().trim().toUpperCase();
        Supplier<PlacementRule> placementSupplier = placementRuleRegistry.get(placementKey);
        if (placementSupplier == null) {
            throw new InvalidConfigurationException(
                    "Regra de posicionamento '" + config.getPlacementRuleType() + "' não reconhecida."
            );
        }
        return new PlacementTurnAction(placementSupplier.get());
    }

    private List<WinCondition> buildWinConditions(GameConfig config) throws InvalidConfigurationException {
        List<GameConfig.WinConditionConfig> wcConfigs = collectWinConditionConfigs(config);
        List<WinCondition> result = new ArrayList<>();
        for (GameConfig.WinConditionConfig wc : wcConfigs) {
            String winKey = wc.getType().trim().toUpperCase();
            WinConditionFactory factory = winConditionRegistry.get(winKey);
            if (factory == null) {
                throw new InvalidConfigurationException(
                        "Regra de vitória '" + wc.getType() + "' não reconhecida."
                );
            }
            result.add(factory.create(config, wc));
        }
        return result;
    }

    private List<Player> buildPlayers(GameConfig config) {
        List<Player> players = new ArrayList<>();
        List<String> symbols = config.getPlayerSymbols();
        List<Integer> directions = config.getPlayerDirections();

        for (int i = 0; i < config.getPlayerCount(); i++) {
            int dir;
            if (directions != null) {
                dir = directions.get(i);
            } else {
                // Por padrão em tabuleiros verticais de 2 jogadores: Jogador 1 sobe (-1) e Jogador 2 desce (+1)
                dir = (i % 2 == 0) ? -1 : 1;
            }
            players.add(new Player("Jogador " + (i + 1), symbols.get(i).trim(), dir));
        }
        return players;
    }

    private Board buildBoard(
            GameConfig config,
            List<Player> players,
            Map<String, PieceType> pieceTypes
    ) throws InvalidConfigurationException {
        Board board = new Board(config.getRows(), config.getColumns());
        List<List<String>> initialBoard = config.getInitialBoard();
        if (initialBoard == null) {
            return board;
        }

        try {
            for (int r = 0; r < initialBoard.size(); r++) {
                List<String> rowCells = initialBoard.get(r);
                for (int c = 0; c < rowCells.size(); c++) {
                    String token = rowCells.get(c).trim();
                    if (token.equals(".")) {
                        continue;
                    }
                    int playerIndex = Character.getNumericValue(token.charAt(0)) - 1;
                    Player owner = players.get(playerIndex);
                    String pieceCode = token.substring(1);

                    Piece piece;
                    if (pieceCode.isEmpty()) {
                        piece = new Piece(owner);
                    } else {
                        PieceType type = pieceTypes.get(pieceCode.toUpperCase());
                        piece = new Piece(owner, type);
                    }
                    board.setInitialPiece(new Position(r, c), piece);
                }
            }
        } catch (InvalidPositionException e) {
            throw new InvalidConfigurationException("Erro ao inicializar tabuleiro: " + e.getMessage(), e);
        }

        return board;
    }

    private List<GameConfig.WinConditionConfig> collectWinConditionConfigs(GameConfig config) {
        List<GameConfig.WinConditionConfig> list = new ArrayList<>();
        if (config.getRules() == null) {
            return list;
        }
        if (config.getRules().getWinConditions() != null && !config.getRules().getWinConditions().isEmpty()) {
            list.addAll(config.getRules().getWinConditions());
        } else if (config.getRules().getWinCondition() != null) {
            list.add(config.getRules().getWinCondition());
        }
        return list;
    }

    private WinCondition createAlignmentWinCondition(
            GameConfig config,
            GameConfig.WinConditionConfig wcConfig
    ) throws InvalidConfigurationException {
        Integer quantity = wcConfig.getQuantity();
        if (quantity == null) {
            throw new InvalidConfigurationException("Parâmetro 'quantity' obrigatório para a condição de vitória 'ALIGNMENT'.");
        }

        int maxDimension = Math.max(config.getRows(), config.getColumns());
        if (quantity < 2 || quantity > maxDimension) {
            throw new InvalidConfigurationException(
                    String.format("Quantidade de alinhamento inválida (%d) para um tabuleiro %dx%d.",
                            quantity, config.getRows(), config.getColumns())
            );
        }
        return new AlignmentWinCondition(quantity);
    }

    private WinCondition createCaptureTargetWinCondition(
            GameConfig config,
            GameConfig.WinConditionConfig wcConfig
    ) throws InvalidConfigurationException {
        String target = wcConfig.getTarget();
        if (target == null || target.trim().isEmpty()) {
            throw new InvalidConfigurationException("Parâmetro 'target' obrigatório para a condição de vitória 'CAPTURE_TARGET'.");
        }
        Map<String, GameConfig.PieceConfig> pieces = config.getPieces();
        if (pieces == null || !pieces.containsKey(target.trim())) {
            throw new InvalidConfigurationException(
                    "Peça-alvo '" + target + "' definida em 'CAPTURE_TARGET' não existe em 'pieces'."
            );
        }
        return new CaptureTargetWinCondition(target.trim());
    }
}
