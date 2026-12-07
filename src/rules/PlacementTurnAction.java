package rules;

import exceptions.InvalidMoveException;
import exceptions.InvalidPositionException;
import model.Board;
import model.Move;
import model.Player;
import model.Position;

/**
 * Adapta uma PlacementRule ao contrato unificado TurnAction (jogos de posicionamento).
 */
public class PlacementTurnAction implements TurnAction {

    private final PlacementRule placementRule;

    public PlacementTurnAction(PlacementRule placementRule) {
        this.placementRule = placementRule;
    }

    public PlacementRule getPlacementRule() {
        return this.placementRule;
    }

    @Override
    public Position execute(Board board, Move move) throws InvalidPositionException, InvalidMoveException {
        return placementRule.makeMove(board, move);
    }

    @Override
    public boolean requiresOriginInput() {
        return false;
    }

    @Override
    public boolean requiresRowInput() {
        return placementRule.requiresRowInput();
    }

    @Override
    public boolean hasAnyValidMove(Board board, Player player) {
        return placementRule.hasAnyValidMove(board, player);
    }

    @Override
    public String getDescription() {
        return placementRule.getDescription();
    }

    @Override
    public String getLastEventMessage() {
        return null;
    }
}
