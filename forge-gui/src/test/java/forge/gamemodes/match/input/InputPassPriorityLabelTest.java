package forge.gamemodes.match.input;

import static org.assertj.core.api.Assertions.assertThat;

import org.testng.annotations.Test;

import forge.gamemodes.match.PriorityPromptState;

public class InputPassPriorityLabelTest {

    @Test
    public void okButtonSaysWhatPassingDoes() {
        assertThat(InputPassPriority.getOkLabelKey(PriorityPromptState.YOUR_TURN)).isEqualTo("lblPromptBtnNextPhase");
        assertThat(InputPassPriority.getOkLabelKey(PriorityPromptState.OPPONENT_TURN)).isEqualTo("lblPromptBtnPass");
        assertThat(InputPassPriority.getOkLabelKey(PriorityPromptState.RESPOND)).isEqualTo("lblPromptBtnPass");
        assertThat(InputPassPriority.getOkLabelKey(PriorityPromptState.OWN_STACK)).isEqualTo("lblPromptBtnResolve");
        assertThat(InputPassPriority.getOkLabelKey(PriorityPromptState.NONE)).isEqualTo("lblOK");
    }
}
