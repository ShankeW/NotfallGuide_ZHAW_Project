package ch.notfallguide.view;

import javafx.geometry.Pos;
import javafx.geometry.VPos;
import javafx.scene.control.Label;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.util.List;
import java.util.Objects;

/**
 * Displays the ordered instruction lines for a guide node.
 */
public class StepInstructionCard extends VBox {

    private static final String EMERGENCY_NUMBER_PATTERN = ".*\\b(112|144|145)\\b.*";
    private static final double BADGE_COLUMN_WIDTH = 60;
    private static final double TEXT_COLUMN_GAP = 16;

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

    private GridPane createStepRow(int stepNumber, String instructionText) {
        GridPane row = new GridPane();
        row.getStyleClass().add("step-row");
        row.setAlignment(Pos.CENTER_LEFT);
        row.setHgap(TEXT_COLUMN_GAP);
        row.setMaxWidth(Double.MAX_VALUE);

        ColumnConstraints badgeColumn = new ColumnConstraints();
        badgeColumn.setMinWidth(BADGE_COLUMN_WIDTH);
        badgeColumn.setPrefWidth(BADGE_COLUMN_WIDTH);
        badgeColumn.setMaxWidth(BADGE_COLUMN_WIDTH);

        ColumnConstraints textColumn = new ColumnConstraints();
        textColumn.setHgrow(Priority.ALWAYS);
        textColumn.setFillWidth(true);

        row.getColumnConstraints().addAll(badgeColumn, textColumn);

        StackPane badgeWrapper = new StackPane();
        badgeWrapper.getStyleClass().add("step-badge-wrapper");

        StackPane badge = new StackPane();
        badge.getStyleClass().addAll("step-badge", "step-number-badge");

        Label number = new Label(String.valueOf(stepNumber));
        number.getStyleClass().addAll("step-badge-text", "step-number-text");
        badge.getChildren().add(number);
        badgeWrapper.getChildren().add(badge);

        Label text = new Label(instructionText);
        text.getStyleClass().add("step-text");
        if (instructionText.matches(EMERGENCY_NUMBER_PATTERN)) {
            text.getStyleClass().add("step-text-emergency");
        }
        text.setWrapText(true);
        text.setMaxWidth(Double.MAX_VALUE);
        text.setLineSpacing(6);
        text.setAlignment(Pos.CENTER_LEFT);

        StackPane textWrapper = new StackPane(text);
        textWrapper.getStyleClass().add("step-text-wrapper");
        textWrapper.setAlignment(Pos.CENTER_LEFT);
        textWrapper.setMaxWidth(Double.MAX_VALUE);
        GridPane.setHgrow(textWrapper, Priority.ALWAYS);
        GridPane.setValignment(textWrapper, VPos.CENTER);
        GridPane.setValignment(badgeWrapper, VPos.CENTER);

        row.add(badgeWrapper, 0, 0);
        row.add(textWrapper, 1, 0);
        return row;
    }

    private HBox createSeparatorRow() {
        HBox row = new HBox();
        row.getStyleClass().add("step-separator-row");

        Region offset = new Region();
        double offsetWidth = BADGE_COLUMN_WIDTH + TEXT_COLUMN_GAP;
        offset.setMinWidth(offsetWidth);
        offset.setPrefWidth(offsetWidth);
        offset.setMaxWidth(offsetWidth);

        Region line = new Region();
        line.getStyleClass().addAll("step-separator-line", "step-separator", "info-separator");
        HBox.setHgrow(line, Priority.ALWAYS);

        row.getChildren().addAll(offset, line);
        return row;
    }
}
