package org.example.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import org.example.IO.FileNodeCreator;
import org.example.model.GuideOption;
import org.example.model.Node;
import org.example.model.NodeCreator;

import java.util.Optional;

/**
 * Controls the guide page by loading a node and rendering its content and guide options.
 */
public class GuidePageController {

    @FXML
    private VBox content;

    private final NodeCreator nodeCreator;

    /**
     * Creates a guide page controller that reads nodes from the default node resource file.
     */
    public GuidePageController() {
        this(new FileNodeCreator("src/main/resources/nodes.csv"));
    }

    GuidePageController(NodeCreator nodeCreator) {
        this.nodeCreator = nodeCreator;
    }

    /**
     * Builds the guide page for the given node ID.
     *
     * @param nodeID ID of the node that should be shown.
     */
    public void buildPage(String nodeID) {
        Optional<Node> optionalNode = nodeCreator.getNode(nodeID);
        if (optionalNode.isEmpty()) {
            showError("Die Seite konnte nicht geladen werden.");
            return;
        }

        showNode(optionalNode.get());
    }

    /**
     * Initializes spacing for the dynamically generated guide content.
     */
    public void initialize() {
        content.setSpacing(10);
    }

    void setContent(VBox content) {
        this.content = content;
    }

    private void showNode(Node node) {
        content.getChildren().clear();

        if (node.getTitle() != null) {
            Label title = new Label(node.getTitle());
            title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");
            content.getChildren().add(title);
        }

        for (String contentLine : node.getContentList()) {
            content.getChildren().add(new Label(contentLine));
        }

        for (GuideOption guideOption : node.getGuideOptionList()) {
            Button button = new Button(guideOption.content());
            button.setOnAction(event -> buildPage(guideOption.nodeID()));
            content.getChildren().add(button);
        }
    }

    private void showError(String message) {
        content.getChildren().clear();
        content.getChildren().add(new Label(message));
    }

    public VBox getContent() {
        return content;
    }
}
