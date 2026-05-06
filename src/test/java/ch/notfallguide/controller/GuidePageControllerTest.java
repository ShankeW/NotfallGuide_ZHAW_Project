package ch.notfallguide.controller;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;

import ch.notfallguide.AppConstants;
import ch.notfallguide.IO.FileNodeCreator;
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
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.mockito.Mockito;
import static org.mockito.Mockito.when;

public class GuidePageControllerTest {

    NodeCreator MockNodeCreator;
    GuidePageController GPcontroller;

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
        MockNodeCreator = Mockito.mock(FileNodeCreator.class);
        GPcontroller = new GuidePageController(MockNodeCreator);
        GPcontroller.setContent(new VBox());
        GPcontroller.initialize();
    }

    @Test
    public void validStartNodeTest() {
        Node startNode = new Node("2");
        startNode.setTitle("2");
        startNode.addContent("Start node content");
        startNode.addGuideOption(new GuideOption("Start node content on the button", "2"));
        when(MockNodeCreator.getNode("2")).thenReturn(Optional.of(startNode));
        VBox content = GPcontroller.getContent();

        GPcontroller.buildPage(startNode.getNodeID(), true);

        assertEquals(5, content.getChildren().size());
        assertTrue(containsLabelWithText(content, startNode.getNodeID()));
        assertTrue(containsTextWithValue(content, startNode.getContentList().getFirst()));
        assertEquals(startNode.getGuideOptionList().getFirst().content(), findButtons(content).getFirst().getAccessibleText());
    }

    @Test
    public void validDestinationNodeTest() {
        Node startNode = new Node("1");
        startNode.setTitle("1");
        startNode.addContent("Line");
        startNode.addGuideOption(new GuideOption("Next", "2"));
        Node nextNode = new Node("2");
        nextNode.setTitle("Next Title");
        nextNode.addContent("Next content");
        when(MockNodeCreator.getNode("1")).thenReturn(Optional.of(startNode));
        when(MockNodeCreator.getNode("2")).thenReturn(Optional.of(nextNode));

        GPcontroller.buildPage("1", false);

        Button button = findButtons(GPcontroller.getContent()).getFirst();
        button.fire(); // Simulate button click
        assertTrue(containsLabelWithText(GPcontroller.getContent(), "Next Title"));
    }

    @Test
    public void unknownNodeIDReturnsErrorInfoTest() {
        when(MockNodeCreator.getNode("missing")).thenReturn(Optional.empty());

        GPcontroller.setResourceBundle(ResourceBundle.getBundle("guide", java.util.Locale.ENGLISH));
        GPcontroller.buildPage("missing", true);

        VBox content = GPcontroller.getContent();
        assertEquals(1, content.getChildren().size());
        Label message = (Label) content.getChildren().getFirst();
        assertEquals(ResourceBundle.getBundle("guide", java.util.Locale.ENGLISH).getString("guide.error"), message.getText());
    }

    @Test
    public void emptyNodeIDReturnsErrorInfotTest() {
        when(MockNodeCreator.getNode("")).thenReturn(Optional.empty());

        GPcontroller.setResourceBundle(ResourceBundle.getBundle("guide", java.util.Locale.ENGLISH));
        GPcontroller.buildPage("", false);

        VBox content = GPcontroller.getContent();
        assertEquals(1, content.getChildren().size());
        Label message = (Label) content.getChildren().getFirst();
        assertEquals(ResourceBundle.getBundle("guide", java.util.Locale.ENGLISH).getString("guide.error"), message.getText());
    }

    @Test
    public void guideOptionPointsToUnknownTargetNodeTest() {
        Node startNode = new Node("1");
        startNode.setTitle("1");
        startNode.addContent("Line");
        startNode.addGuideOption(new GuideOption("Next", "2")); // Fixed node ID to not be empty
        when(MockNodeCreator.getNode("1")).thenReturn(Optional.of(startNode));
        when(MockNodeCreator.getNode("2")).thenReturn(Optional.empty());

        GPcontroller.setResourceBundle(ResourceBundle.getBundle("guide", java.util.Locale.ENGLISH));
        GPcontroller.buildPage("1", false);
        Button button = findButtons(GPcontroller.getContent()).getFirst();
        button.fire();

        VBox content = GPcontroller.getContent();
        assertEquals(1, content.getChildren().size());
        Label message = (Label) content.getChildren().getFirst();
        assertEquals(ResourceBundle.getBundle("guide", java.util.Locale.ENGLISH).getString("guide.error"), message.getText());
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
  
}
