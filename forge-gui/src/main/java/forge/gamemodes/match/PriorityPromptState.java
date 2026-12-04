package forge.gamemodes.match;

import forge.game.GameView;
import forge.game.player.PlayerView;
import forge.game.spellability.StackItemView;

/**
 * What a priority prompt is asking of its player, so the GUI can tell "your turn" apart from
 * "respond to this" and from "nothing is happening on your side of the table".
 */
public enum PriorityPromptState {
    /** Not a priority prompt (targeting, choices, waiting for an opponent...). */
    NONE,
    /** The player's own turn, stack empty: they can play lands and sorcery-speed spells. */
    YOUR_TURN,
    /** An opponent's turn, stack empty: only instant-speed actions are possible. */
    OPPONENT_TURN,
    /** An opponent's spell or ability is on top of the stack. */
    RESPOND,
    /** The player's (or a teammate's) own spell or ability is on top of the stack. */
    OWN_STACK;

    /** True for the states that should draw the player's eye. */
    public boolean needsAttention() {
        return this == YOUR_TURN || this == RESPOND;
    }

    public static PriorityPromptState classify(final boolean myTurn, final boolean stackEmpty, final boolean topIsMine) {
        if (!stackEmpty) {
            return topIsMine ? OWN_STACK : RESPOND;
        }
        return myTurn ? YOUR_TURN : OPPONENT_TURN;
    }

    public static PriorityPromptState classify(final GameView gameView, final PlayerView owner) {
        if (gameView == null || owner == null) {
            return NONE;
        }
        final PlayerView turnPlayer = gameView.getPlayerTurn();
        final boolean myTurn = turnPlayer != null && owner.sharesTeamWith(turnPlayer);
        final StackItemView top = gameView.peekStack();
        final PlayerView activator = top == null ? null : top.getActivatingPlayer();
        final boolean topIsMine = activator != null && owner.sharesTeamWith(activator);
        return classify(myTurn, top == null, topIsMine);
    }
}
