package ch.notfallguide.controller;

import ch.notfallguide.AppConstants;
import ch.notfallguide.IO.FileNodeCreator;
import ch.notfallguide.SceneManager;
import ch.notfallguide.model.GuideOption;
import ch.notfallguide.model.Node;
import ch.notfallguide.model.NodeCreator;
import ch.notfallguide.view.StepInstructionCard;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ContentDisplay;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import java.util.MissingResourceException;
import java.util.Optional;
import java.util.ResourceBundle;

/**
 * Controls the guide page by loading a node and rendering its content and guide options.
 */
public class GuidePageController {

    @FXML private VBox content;
    @FXML private Button backButton = new Button();
    @FXML private ScrollPane guideScrollPane;
    @FXML private ResourceBundle resourceBundle;

    private Node currentNode;
    private final Deque<Node> history = new ArrayDeque<>();
    private final NodeCreator nodeCreator;

    /**
     * Creates a guide page controller that reads nodes from the default node resource file.
     */
    public GuidePageController() {
        this(new FileNodeCreator(AppConstants.NODE_FILE_PATH));
    }

    /**
     * Creates a guide page controller with a given NodeCreator Object.
     * @param nodeCreator Node Creator Object
     */
    GuidePageController(NodeCreator nodeCreator) {
        this.nodeCreator = nodeCreator;
    }

    /**
     * Builds the guide page for the given node ID.
     *
     * @param nodeID ID of the node that should be shown.
     * @param saveInHistory Whether the current node should be saved in the history stack for back navigation.
     */
    public void buildPage(String nodeID, boolean saveInHistory) {
        Optional<Node> optionalNode = nodeCreator.getNode(nodeID);
        if (optionalNode.isEmpty()) {
            showError(getResourceString("guide.error"));
            return;
        }
        if (saveInHistory && currentNode != null) {
            history.push(currentNode);
        }
        showNode(optionalNode.get());
        currentNode = optionalNode.get();
        Platform.runLater(this::resetScrollPosition);
    }

    /**
     * Initializes spacing for the dynamically generated guide content.
     */
    public void initialize() {
        if (backButton != null) {
            backButton.setOnAction(event -> backHistory());
        }
        content.setSpacing(22);
    }

    /**
     * Clears the current guide content and renders all visible sections of the given node.
     *
     * @param node node whose title, instructions, and guide options should be displayed.
     */
    private void showNode(Node node) {
        content.getChildren().clear();

        if (node.getTitle() != null) {
            content.getChildren().add(createHero(node));
        }

        if (!node.getContentList().isEmpty()) {
            content.getChildren().add(createInfoCard(node));
        }

        if (!node.getGuideOptionList().isEmpty()) {
            Label sectionTitle = new Label(getResourceString("guide.chooseTopic"));
            sectionTitle.getStyleClass().addAll("section-heading", "option-section-title");
            sectionTitle.setLineSpacing(5);
            content.getChildren().add(sectionTitle);
            content.getChildren().add(createOptionGrid(node));
            content.getChildren().add(createSupportCard());
        }
    }

    /**
     * Creates the header area for a guide node.
     *
     * @param node node that provides the localized title resource key.
     * @return hero section containing the step label and node title.
     */
    private StackPane createHero(Node node) {
        StackPane hero = new StackPane();
        hero.getStyleClass().add("guide-hero");
        hero.setMaxWidth(Double.MAX_VALUE);

        HBox heroContent = new HBox(16);
        heroContent.setAlignment(Pos.CENTER_LEFT);
        heroContent.setFillHeight(false);
        heroContent.getStyleClass().add("guide-hero-content");

        StackPane icon = new StackPane();
        icon.getStyleClass().add("hero-icon");
        icon.setMinSize(58, 58);
        icon.setPrefSize(58, 58);
        icon.setMaxSize(58, 58);
        Label iconSymbol = new Label("!");
        iconSymbol.getStyleClass().add("hero-icon-symbol");
        icon.getChildren().add(iconSymbol);

        VBox text = new VBox(6);
        text.setAlignment(Pos.CENTER_LEFT);
        text.setMaxWidth(Double.MAX_VALUE);
        Label step = new Label(getResourceString("guide.step"));
        step.getStyleClass().add("hero-step");
        step.setLineSpacing(4);
        Label title = new Label(getResourceString(node.getTitle()));
        title.getStyleClass().addAll("subpage-title", "hero-title");
        title.setMinWidth(0);
        title.setMaxWidth(Double.MAX_VALUE);
        title.setLineSpacing(6);
        title.setWrapText(true);
        text.getChildren().addAll(step, title);
        HBox.setHgrow(text, Priority.ALWAYS);

        heroContent.getChildren().addAll(icon, text);
        hero.getChildren().add(heroContent);
        return hero;
    }

    /**
     * Creates an instruction card from the content entries of a node.
     *
     * @param node node whose content resource keys should be resolved and displayed.
     * @return instruction card containing the localized content lines.
     */
    private VBox createInfoCard(Node node) {
        List<String> contentLines = node.getContentList().stream()
                .map(this::getResourceString)
                .toList();
        return new StepInstructionCard(contentLines);
    }

    /**
     * Creates a one-column grid with a navigation button for each guide option.
     *
     * @param node node whose guide options should be rendered.
     * @return grid containing all option buttons.
     */
    private GridPane createOptionGrid(Node node) {
        GridPane grid = new GridPane();
        grid.getStyleClass().add("option-grid");
        grid.setVgap(14);
        grid.setMaxWidth(Double.MAX_VALUE);

        ColumnConstraints column = new ColumnConstraints();
        column.setPercentWidth(100);
        column.setHgrow(Priority.ALWAYS);
        grid.getColumnConstraints().add(column);

        List<GuideOption> options = node.getGuideOptionList();
        for (int i = 0; i < options.size(); i++) {
            GuideOption option = options.get(i);
            Button optionButton = createOptionButton(option);

            grid.add(optionButton, 0, i);
            GridPane.setHgrow(optionButton, Priority.ALWAYS);
        }

        return grid;
    }

    /**
     * Creates a button for one guide option and wires it to the target node.
     *
     * @param guideOption option that provides the label resource key and target node ID.
     * @return button that navigates to the option's target node.
     */
    private Button createOptionButton(GuideOption guideOption) {
        String text = getResourceString(guideOption.content());
        Button button = new Button();
        button.setAccessibleText(text);
        button.setMaxWidth(Double.MAX_VALUE);
        button.setMinHeight(84);
        button.setPrefHeight(84);
        button.setContentDisplay(ContentDisplay.GRAPHIC_ONLY);
        button.getStyleClass().addAll("topic-list-item", "option-card");

        HBox contentRow = new HBox(14);
        contentRow.setAlignment(Pos.CENTER_LEFT);
        contentRow.getStyleClass().addAll("topic-list-content", "option-card-content");
        contentRow.setMinWidth(0);
        contentRow.setMaxWidth(Double.MAX_VALUE);
        contentRow.prefWidthProperty().bind(button.widthProperty().subtract(54));

        Label label = new Label(text);
        label.getStyleClass().addAll("topic-list-text", "option-card-text");
        label.setMinWidth(0);
        label.setMaxWidth(Double.MAX_VALUE);
        label.setLineSpacing(5);
        label.setWrapText(true);
        HBox.setHgrow(label, Priority.ALWAYS);

        Label arrow = new Label("\u203a");
        arrow.getStyleClass().addAll("topic-list-chevron", "option-arrow");

        contentRow.getChildren().addAll(label, arrow);
        button.setGraphic(contentRow);
        button.setOnAction(event -> buildPage(guideOption.nodeID(), true));
        return button;
    }

    /**
     * Creates the static support note shown below the guide options.
     *
     * @return support card with localized title and text.
     */
    private HBox createSupportCard() {
        HBox supportCard = new HBox(12);
        supportCard.setAlignment(Pos.CENTER_LEFT);
        supportCard.getStyleClass().add("support-card");
        supportCard.setMaxWidth(Double.MAX_VALUE);

        StackPane icon = new StackPane();
        icon.getStyleClass().add("support-icon");
        Label iconSymbol = new Label("\u2713");
        iconSymbol.getStyleClass().add("support-icon-symbol");
        icon.getChildren().add(iconSymbol);

        VBox text = new VBox(2);
        Label title = new Label(getResourceString("guide.support.title"));
        title.getStyleClass().add("support-title");
        title.setLineSpacing(4);
        Label subtitle = new Label(getResourceString("guide.support.text"));
        subtitle.getStyleClass().add("support-text");
        subtitle.setLineSpacing(5);
        subtitle.setWrapText(true);
        text.getChildren().addAll(title, subtitle);
        HBox.setHgrow(text, Priority.ALWAYS);

        supportCard.getChildren().addAll(icon, text);
        return supportCard;
    }

    /**
     * Resolves a resource key through the configured resource bundle.
     *
     * @param resourceID key that should be looked up.
     * @return localized string, or the key itself when no usable resource exists.
     */
    private String getResourceString(String resourceID) {
        if (resourceID == null || resourceID.isBlank()) {
            return "";
        }
        if (resourceBundle == null) {
            return resourceID;
        }
        try {
            String resourceString = resourceBundle.getString(resourceID);
            if (resourceString.isBlank()) {
                return resourceID;
            }
            return resourceString;
        } catch (MissingResourceException e) {
            return resourceID;
        }
    }

    /**
     * Replaces the page content with a styled error message.
     *
     * @param message message that should be displayed to the user.
     */
    private void showError(String message) {
        content.getChildren().clear();
        Label errorMessage = new Label(message);
        errorMessage.getStyleClass().add("error-card");
        errorMessage.setMaxWidth(Double.MAX_VALUE);
        errorMessage.setLineSpacing(5);
        errorMessage.setWrapText(true);
        content.getChildren().add(errorMessage);
        Platform.runLater(this::resetScrollPosition);
    }

    private void resetScrollPosition() {
        if (guideScrollPane != null) {
            guideScrollPane.setVvalue(0);
        }
    }

    /**
     * Navigates to the previous guide node or back to the home screen when no history exists.
     */
    private void backHistory() {
        if (history.isEmpty()) {
            SceneManager.switchToHome();
            return;
        }
        buildPage(history.pop().getNodeID(), false);
    }

    /**
     * Returns the content container used by this controller.
     *
     * @return VBox that contains the dynamically generated guide content.
     */
    public VBox getContent() {
        return content;
    }

    /**
     * Sets the content container for this controller.
     *
     * @param content VBox that should contain the dynamically generated guide content.
     */
    public void setContent(VBox content) {
        this.content = content;
    }

    /**
     * Sets the resource bundle used to resolve visible guide text.
     *
     * @param bundle resource bundle for localized guide strings.
     */
    public void setResourceBundle(ResourceBundle bundle) {
        this.resourceBundle = bundle;
    }
}
