package ch.notfallguide.view;

import javafx.application.Platform;
import javafx.scene.Parent;
import javafx.scene.control.Label;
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
        assertTrue(containsLabelWithText(card, "First step"));
        assertTrue(containsLabelWithText(card, "Call 144"));
        assertTrue(containsLabelWithText(card, "Last step"));
    }

    @Test
    void sic02HighlightsEmergencyNumberInstructions() {
        StepInstructionCard card = new StepInstructionCard(List.of("Call 144 now."));

        Label emergencyText = findLabel(card, "Call 144 now.");

        assertNotNull(emergencyText);
        assertTrue(emergencyText.getStyleClass().contains("step-text-emergency"));
    }

    private boolean containsLabelWithText(javafx.scene.Node root, String text) {
        return findLabel(root, text) != null;
    }

    private Label findLabel(javafx.scene.Node root, String text) {
        if (root instanceof Label label && text.equals(label.getText())) {
            return label;
        }
        if (root instanceof Parent parent) {
            for (javafx.scene.Node child : parent.getChildrenUnmodifiable()) {
                Label result = findLabel(child, text);
                if (result != null) {
                    return result;
                }
            }
        }
        return null;
    }
}
