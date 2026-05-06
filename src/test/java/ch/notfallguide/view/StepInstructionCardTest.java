package ch.notfallguide.view;

import javafx.application.Platform;
import javafx.scene.Parent;
import javafx.scene.text.Text;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class StepInstructionCardTest {

    @BeforeAll
    public static void initJavaFX() {
        try {
            Platform.startup(() -> {});
        } catch (IllegalStateException ignored) {
            // JavaFX toolkit is already running.
        }
    }

    @Test
    void sic01CreatesOneStepRowForEachInstructionLine() {
        StepInstructionCard card = new StepInstructionCard(List.of("First step", "Call 144", "Last step"));

        long rows = card.getChildren().stream()
                .filter(child -> child.getStyleClass().contains("step-row"))
                .count();

        assertEquals(3, rows);
        assertTrue(containsTextWithValue(card, "First step"));
        assertTrue(containsTextWithValue(card, "Call 144"));
        assertTrue(containsTextWithValue(card, "Last step"));
    }

    @Test
    void sic02HighlightsEmergencyNumberInstructions() {
        StepInstructionCard card = new StepInstructionCard(List.of("Call 144 now."));

        Text emergencyText = findText(card, "Call 144 now.");

        assertNotNull(emergencyText);
        assertTrue(emergencyText.getStyleClass().contains("step-text-emergency"));
    }

    private boolean containsTextWithValue(javafx.scene.Node root, String text) {
        return findText(root, text) != null;
    }

    private Text findText(javafx.scene.Node root, String text) {
        if (root instanceof Text textNode && text.equals(textNode.getText())) {
            return textNode;
        }
        if (root instanceof Parent parent) {
            for (javafx.scene.Node child : parent.getChildrenUnmodifiable()) {
                Text result = findText(child, text);
                if (result != null) {
                    return result;
                }
            }
        }
        return null;
    }
}
