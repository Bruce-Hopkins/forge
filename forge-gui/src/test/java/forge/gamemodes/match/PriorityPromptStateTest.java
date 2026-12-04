package forge.gamemodes.match;

import static org.assertj.core.api.Assertions.assertThat;

import org.testng.annotations.Test;

public class PriorityPromptStateTest {

    @Test
    public void emptyStackOnOwnTurnIsYourTurn() {
        assertThat(PriorityPromptState.classify(true, true, false)).isEqualTo(PriorityPromptState.YOUR_TURN);
    }

    @Test
    public void emptyStackOnOpponentTurnIsOpponentTurn() {
        assertThat(PriorityPromptState.classify(false, true, false)).isEqualTo(PriorityPromptState.OPPONENT_TURN);
    }

    @Test
    public void opponentSpellOnTopAsksForResponseOnEitherTurn() {
        assertThat(PriorityPromptState.classify(true, false, false)).isEqualTo(PriorityPromptState.RESPOND);
        assertThat(PriorityPromptState.classify(false, false, false)).isEqualTo(PriorityPromptState.RESPOND);
    }

    @Test
    public void ownSpellOnTopIsOwnStackOnEitherTurn() {
        assertThat(PriorityPromptState.classify(true, false, true)).isEqualTo(PriorityPromptState.OWN_STACK);
        assertThat(PriorityPromptState.classify(false, false, true)).isEqualTo(PriorityPromptState.OWN_STACK);
    }

    @Test
    public void onlyYourTurnAndRespondNeedAttention() {
        assertThat(PriorityPromptState.YOUR_TURN.needsAttention()).isTrue();
        assertThat(PriorityPromptState.RESPOND.needsAttention()).isTrue();
        assertThat(PriorityPromptState.OPPONENT_TURN.needsAttention()).isFalse();
        assertThat(PriorityPromptState.OWN_STACK.needsAttention()).isFalse();
        assertThat(PriorityPromptState.NONE.needsAttention()).isFalse();
    }

    @Test
    public void nullViewIsNone() {
        assertThat(PriorityPromptState.classify(null, null)).isEqualTo(PriorityPromptState.NONE);
    }
}
