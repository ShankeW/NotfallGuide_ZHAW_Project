package ch.notfallguide.controller;

import ch.notfallguide.AppConstants;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import ch.notfallguide.IO.FileNodeCreator;
import ch.notfallguide.SceneManager;
import ch.notfallguide.model.GuideOption;
import ch.notfallguide.model.Node;
import ch.notfallguide.model.NodeCreator;

import java.util.*;

/**
 * Controls the guide page by loading a node and rendering its content and guide options.
 */
public class GuidePageController {

    @FXML private VBox content;
    @FXML private Button backButton = new Button();
    @FXML private ResourceBundle resourceBundle;

    private Optional<Node> currentNode = Optional.empty();
    private final Stack<Node> history = new Stack<>();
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
            showError(resourceBundle.getString("guide.error"));
            return;
        }
        if (saveInHistory) {
            currentNode.ifPresent(history::add);
        }
        showNode(optionalNode.get());
        currentNode = optionalNode;
    }

    /**
     * Initializes spacing for the dynamically generated guide content.
     */
    public void initialize() {
        if (backButton != null) {
            backButton.setOnMouseClicked(mouseEvent -> backHistory());
        }
        content.setSpacing(10);
    }

    private void showNode(Node node) {
        content.getChildren().clear();

        if (node.getTitle() != null) {
            Label title = new Label(getResourceString(node.getTitle()));
            title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");
            content.getChildren().add(title);
        }

        for (String contentLine : node.getContentList()) {
            content.getChildren().add(new Label(getResourceString(contentLine)));
        }

        for (GuideOption guideOption : node.getGuideOptionList()) {
            Button button = new Button(getResourceString(guideOption.content()));
            button.setOnAction(event -> buildPage(guideOption.nodeID(), true));
            content.getChildren().add(button);
        }
    }

    private String getResourceString(String resourceID){
        try{
            String resourceString = this.resourceBundle.getString(resourceID);
            if (resourceString.isBlank()){
                return resourceID;
            }
            return resourceString;
        } catch (NullPointerException | MissingResourceException e){
            return resourceID;
        }
    }

    private void showError(String message) {
        content.getChildren().clear();
        content.getChildren().add(new Label(message));
    }

    private void backHistory(){
        if (history.isEmpty()){
            SceneManager.switchToHome();
            return;
        }
        buildPage(history.pop().getNodeID(), false);
    }

    public VBox getContent() {
        return content;
    }

    public void setContent(VBox content) {
        this.content = content;
    }

    public void setResourceBundle(ResourceBundle bundle){
        this.resourceBundle = bundle;
    }
}
