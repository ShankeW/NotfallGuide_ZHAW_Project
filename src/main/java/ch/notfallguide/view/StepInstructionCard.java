package ch.notfallguide.view;

import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import javafx.scene.text.TextFlow;

import java.util.List;
import java.util.Objects;

/**
 * Displays the ordered instruction lines for a guide node.
 */
public class StepInstructionCard extends VBox {

    private static final String EMERGENCY_NUMBER_PATTERN = ".*\\b(112|144|145)\\b.*";

    /**
     * Creates a card with one numbered row per instruction line.
     *
     * @param instructionLines lines that should be shown as emergency steps
     */
    public StepInstructionCard(List<String> instructionLines) {
        Objects.requireNonNull(instructionLines, "Instruction lines must not be null");

        getStyleClass().addAll("step-card", "info-card");
        setMaxWidth(Double.MAX_VALUE);

        for (int index = 0; index < instructionLines.size(); index++) {
            getChildren().add(createStepRow(index + 1, instructionLines.get(index)));
            if (index < instructionLines.size() - 1) {
                getChildren().add(createSeparatorRow());
            }
        }
    }

    private HBox createStepRow(int stepNumber, String instructionText) {
        HBox row = new HBox();
        row.getStyleClass().add("step-row");
        row.setAlignment(Pos.CENTER_LEFT);
        row.setMaxWidth(Double.MAX_VALUE);

        StackPane badgeWrapper = new StackPane();
        badgeWrapper.getStyleClass().add("step-badge-wrapper");

        StackPane badge = new StackPane();
        badge.getStyleClass().addAll("step-badge", "step-number-badge");

        Label number = new Label(String.valueOf(stepNumber));
        number.getStyleClass().addAll("step-badge-text", "step-number-text");
        badge.getChildren().add(number);
        badgeWrapper.getChildren().add(badge);

        StackPane textWrapper = new StackPane();
        textWrapper.getStyleClass().add("step-text-wrapper");
        textWrapper.setMaxWidth(Double.MAX_VALUE);

        Text text = new Text(instructionText);
        text.getStyleClass().add("step-text");
        if (instructionText.matches(EMERGENCY_NUMBER_PATTERN)) {
            text.getStyleClass().add("step-text-emergency");
        }

        TextFlow textFlow = new TextFlow(text);
        textFlow.getStyleClass().add("step-text-flow");
        textFlow.setMaxWidth(Double.MAX_VALUE);
        textWrapper.getChildren().add(textFlow);
        HBox.setHgrow(textWrapper, Priority.ALWAYS);

        row.getChildren().addAll(badgeWrapper, textWrapper);
        return row;
    }

    private HBox createSeparatorRow() {
        HBox row = new HBox();
        row.getStyleClass().add("step-separator-row");

        Region offset = new Region();
        offset.setMinWidth(78);
        offset.setPrefWidth(78);
        offset.setMaxWidth(78);

        Region line = new Region();
        line.getStyleClass().addAll("step-separator-line", "step-separator", "info-separator");
        HBox.setHgrow(line, Priority.ALWAYS);

        row.getChildren().addAll(offset, line);
        return row;
    }
}
