package config;

import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * Representa a estrutura do arquivo de configuração JSON mapeada diretamente via Gson.
 * Suporta tanto jogos simples de posicionamento (Checkpoint 2) quanto jogos completos
 * com peças configuráveis, tabuleiro inicial, movimentação, captura e múltiplas condições (Checkpoint 3).
 */
public class GameConfig {
    private String game;
    private BoardConfig board;
    private PlayersConfig players;
    private Map<String, PieceConfig> pieces;
    private List<List<String>> initialBoard;
    private RulesConfig rules;

    public static class BoardConfig {
        private Integer rows;
        private Integer columns;

        public Integer getRows() {
            return rows;
        }

        public Integer getColumns() {
            return columns;
        }
    }

    public static class PlayersConfig {
        private Integer count;
        private List<String> symbols;
        private List<Integer> directions;

        public Integer getCount() {
            return count;
        }

        public List<String> getSymbols() {
            return symbols != null ? Collections.unmodifiableList(symbols) : null;
        }

        public List<Integer> getDirections() {
            return directions != null ? Collections.unmodifiableList(directions) : null;
        }
    }

    public static class PieceConfig {
        private String name;
        private String movement;
        private Integer maxDistance;
        private Boolean allowDoubleFirstStep;
        private Boolean target;
        private String promoteTo;
        private Boolean displayCode;

        public String getName() {
            return name;
        }

        public String getMovement() {
            return movement;
        }

        public Integer getMaxDistance() {
            return maxDistance;
        }

        public Boolean getAllowDoubleFirstStep() {
            return allowDoubleFirstStep;
        }

        public Boolean getTarget() {
            return target;
        }

        public String getPromoteTo() {
            return promoteTo;
        }

        public Boolean getDisplayCode() {
            return displayCode;
        }
    }

    public static class RulesConfig {
        private String mode;
        private String placement;
        private String capture;
        private WinConditionConfig winCondition;
        private List<WinConditionConfig> winConditions;
        private Boolean autoPassIfNoMoves;
        private Boolean winIfOpponentBlocked;

        public String getMode() {
            return mode;
        }

        public String getPlacement() {
            return placement;
        }

        public String getCapture() {
            return capture;
        }

        public WinConditionConfig getWinCondition() {
            return winCondition;
        }

        public List<WinConditionConfig> getWinConditions() {
            return winConditions != null ? Collections.unmodifiableList(winConditions) : null;
        }

        public Boolean getAutoPassIfNoMoves() {
            return autoPassIfNoMoves;
        }

        public Boolean getWinIfOpponentBlocked() {
            return winIfOpponentBlocked;
        }
    }

    public static class WinConditionConfig {
        private String type;
        private Integer quantity;
        private String target;

        public String getType() {
            return type;
        }

        public Integer getQuantity() {
            return quantity;
        }

        public String getTarget() {
            return target;
        }
    }

    public String getGameName() {
        return game;
    }

    public BoardConfig getBoard() {
        return board;
    }

    public PlayersConfig getPlayers() {
        return players;
    }

    public Map<String, PieceConfig> getPieces() {
        return pieces != null ? Collections.unmodifiableMap(pieces) : null;
    }

    public List<List<String>> getInitialBoard() {
        return initialBoard != null ? Collections.unmodifiableList(initialBoard) : null;
    }

    public RulesConfig getRules() {
        return rules;
    }

    public int getRows() {
        return board != null && board.rows != null ? board.rows : 0;
    }

    public int getColumns() {
        return board != null && board.columns != null ? board.columns : 0;
    }

    public int getPlayerCount() {
        return players != null && players.count != null ? players.count : 0;
    }

    public List<String> getPlayerSymbols() {
        return players != null ? players.getSymbols() : null;
    }

    public List<Integer> getPlayerDirections() {
        return players != null ? players.getDirections() : null;
    }

    public String getMode() {
        return rules != null && rules.mode != null ? rules.mode : "PLACEMENT";
    }

    public String getPlacementRuleType() {
        return rules != null ? rules.placement : null;
    }

    public String getCaptureRuleType() {
        return rules != null && rules.capture != null ? rules.capture : "NONE";
    }

    public String getWinConditionType() {
        return rules != null && rules.winCondition != null ? rules.winCondition.type : null;
    }

    public Integer getWinConditionQuantity() {
        return rules != null && rules.winCondition != null ? rules.winCondition.quantity : null;
    }
}
