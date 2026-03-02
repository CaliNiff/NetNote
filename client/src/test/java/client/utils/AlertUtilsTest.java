package client.utils;

import org.junit.jupiter.api.Test;
import org.testfx.framework.junit5.ApplicationTest;

import static org.testfx.matcher.control.LabeledMatchers.hasText;
import static org.testfx.api.FxAssert.verifyThat;

public class AlertUtilsTest extends ApplicationTest {

    @Test
    public void testNoteRemovedAlert() {
        AlertUtils alertUtils = new AlertUtils();

        // Trigger the alert.
        interact(alertUtils::noteRemovedAlert);
        // Verify alert title and content text.
        verifyThat(".alert", hasText("Note Does Not Exist Anymore"));
        verifyThat(".alert-content", hasText("Please select another note."));
    }
}
