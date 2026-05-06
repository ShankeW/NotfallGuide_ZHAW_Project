package ch.notfallguide.controller;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.ResourceBundle;

import ch.notfallguide.model.GuideOption;
import ch.notfallguide.model.Node;
import ch.notfallguide.model.NodeCreator;

import javafx.application.Platform;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.mockito.Mockito;
import static org.mockito.Mockito.when;

public class GuidePageControllerTest {

    private NodeCreator mockNodeCreator;
    private GuidePageController guidePageController;

    @BeforeAll
    public static void initJavaFX() {
        try {
            Platform.startup(() -> {});
        } catch (IllegalStateException ignored) {
            // JavaFX toolkit is already running.
        }
    }

    @BeforeEach
    public void setup() {
        mockNodeCreator = Mockito.mock(NodeCreator.class);
        guidePageController = new GuidePageController(mockNodeCreator);
        guidePageController.setContent(new VBox());
        guidePageController.initialize();
    }

    @Test
    public void gp01BuildPageShowsValidStartNode() {
        Node startNode = new Node("2");
        startNode.setTitle("2");
        startNode.addContent("Start node content");
        startNode.addGuideOption(new GuideOption("Start node content on the button", "2"));
        when(mockNodeCreator.getNode("2")).thenReturn(Optional.of(startNode));
        VBox content = guidePageController.getContent();

        guidePageController.buildPage(startNode.getNodeID(), true);

        assertEquals(5, content.getChildren().size());
        assertTrue(containsLabelWithText(content, startNode.getNodeID()));
        assertTrue(containsTextWithValue(content, startNode.getContentList().getFirst()));
        assertEquals(startNode.getGuideOptionList().getFirst().content(), findButtons(content).getFirst().getAccessibleText());
    }

    @Test
    public void gp02ClickingOptionShowsDestinationNode() {
        Node startNode = new Node("1");
        startNode.setTitle("1");
        startNode.addContent("Line");
        startNode.addGuideOption(new GuideOption("Next", "2"));
        Node nextNode = new Node("2");
        nextNode.setTitle("Next Title");
        nextNode.addContent("Next content");
        when(mockNodeCreator.getNode("1")).thenReturn(Optional.of(startNode));
        when(mockNodeCreator.getNode("2")).thenReturn(Optional.of(nextNode));

        guidePageController.buildPage("1", false);

        Button button = findButtons(guidePageController.getContent()).getFirst();
        button.fire();
        assertTrue(containsLabelWithText(guidePageController.getContent(), "Next Title"));
    }

    @Test
    public void gp03BuildPageShowsErrorForUnknownNodeId() {
        when(mockNodeCreator.getNode("missing")).thenReturn(Optional.empty());

        guidePageController.setResourceBundle(ResourceBundle.getBundle("guide", Locale.ENGLISH));
        guidePageController.buildPage("missing", true);

        VBox content = guidePageController.getContent();
        assertEquals(1, content.getChildren().size());
        Label message = (Label) content.getChildren().getFirst();
        assertEquals(ResourceBundle.getBundle("guide", Locale.ENGLISH).getString("guide.error"), message.getText());
    }

    @Test
    public void gp04BuildPageShowsErrorForEmptyNodeId() {
        when(mockNodeCreator.getNode("")).thenReturn(Optional.empty());

        guidePageController.setResourceBundle(ResourceBundle.getBundle("guide", Locale.ENGLISH));
        guidePageController.buildPage("", false);

        VBox content = guidePageController.getContent();
        assertEquals(1, content.getChildren().size());
        Label message = (Label) content.getChildren().getFirst();
        assertEquals(ResourceBundle.getBundle("guide", Locale.ENGLISH).getString("guide.error"), message.getText());
    }

    @Test
    public void gp05ClickingOptionWithMissingTargetShowsError() {
        Node startNode = new Node("1");
        startNode.setTitle("1");
        startNode.addContent("Line");
        startNode.addGuideOption(new GuideOption("Next", "missing"));
        when(mockNodeCreator.getNode("1")).thenReturn(Optional.of(startNode));
        when(mockNodeCreator.getNode("missing")).thenReturn(Optional.empty());

        guidePageController.setResourceBundle(ResourceBundle.getBundle("guide", Locale.ENGLISH));
        guidePageController.buildPage("1", false);
        Button button = findButtons(guidePageController.getContent()).getFirst();
        button.fire();

        VBox content = guidePageController.getContent();
        assertEquals(1, content.getChildren().size());
        Label message = (Label) content.getChildren().getFirst();
        assertEquals(ResourceBundle.getBundle("guide", Locale.ENGLISH).getString("guide.error"), message.getText());
    }

    @Test
    public void gp06BackButtonReturnsToPreviousNode() throws NoSuchFieldException, IllegalAccessException {
        Node startNode = new Node("1");
        startNode.setTitle("Start Title");
        startNode.addContent("Start content");
        startNode.addGuideOption(new GuideOption("Next", "2"));
        Node nextNode = new Node("2");
        nextNode.setTitle("Next Title");
        nextNode.addContent("Next content");
        when(mockNodeCreator.getNode("1")).thenReturn(Optional.of(startNode));
        when(mockNodeCreator.getNode("2")).thenReturn(Optional.of(nextNode));

        guidePageController.buildPage("1", false);
        findButtons(guidePageController.getContent()).getFirst().fire();
        assertTrue(containsLabelWithText(guidePageController.getContent(), "Next Title"));

        getBackButton().fire();

        assertTrue(containsLabelWithText(guidePageController.getContent(), "Start Title"));
    }

    private List<Button> findButtons(javafx.scene.Node root) {
        List<Button> buttons = new ArrayList<>();
        if (root instanceof Button button) {
            buttons.add(button);
        }
        if (root instanceof Parent parent) {
            for (javafx.scene.Node child : parent.getChildrenUnmodifiable()) {
                buttons.addAll(findButtons(child));
            }
        }
        return buttons;
    }

    private boolean containsLabelWithText(javafx.scene.Node root, String text) {
        if (root instanceof Label label && text.equals(label.getText())) {
            return true;
        }
        if (root instanceof Parent parent) {
            for (javafx.scene.Node child : parent.getChildrenUnmodifiable()) {
                if (containsLabelWithText(child, text)) {
                    return true;
                }
            }
        }
        return false;
    }

    private boolean containsTextWithValue(javafx.scene.Node root, String text) {
        if (root instanceof Text textNode && text.equals(textNode.getText())) {
            return true;
        }
        if (root instanceof Label label && text.equals(label.getText())) {
            return true;
        }
        if (root instanceof Parent parent) {
            for (javafx.scene.Node child : parent.getChildrenUnmodifiable()) {
                if (containsTextWithValue(child, text)) {
                    return true;
                }
            }
        }
        return false;
    }

    private Button getBackButton() throws NoSuchFieldException, IllegalAccessException {
        Field backButtonField = GuidePageController.class.getDeclaredField("backButton");
        backButtonField.setAccessible(true);
        return (Button) backButtonField.get(guidePageController);
    }
  
}
