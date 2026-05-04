package ch.notfallguide.controller;
import java.util.Optional;
import java.util.ResourceBundle;

import ch.notfallguide.IO.FileNodeCreator;
import ch.notfallguide.model.GuideOption;
import ch.notfallguide.model.Node;
import ch.notfallguide.model.NodeCreator;

import javafx.application.Platform;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

import org.mockito.Mockito;
import static org.mockito.Mockito.when;

public class GuidePageControllerTest {

    NodeCreator MockNodeCreator;
    GuidePageController GPcontroller;

    @BeforeAll
    public static void initJavaFX() {
        Platform.startup(() -> {});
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
        int numChildren = 1 + startNode.getContentList().size() + startNode.getGuideOptionList().size(); // 1 = title
        VBox content = GPcontroller.getContent();

        GPcontroller.buildPage(startNode.getNodeID(), true);

        assertEquals(numChildren, content.getChildren().size());
        Label label1 = (Label) content.getChildren().get(0);
        Label label2 = (Label) content.getChildren().get(1);
        Button label3 = (Button) content.getChildren().get(2);
        assertEquals(startNode.getNodeID(), label1.getText());
        assertEquals(startNode.getContentList().getFirst(), label2.getText());
        assertEquals(startNode.getGuideOptionList().getFirst().content(), label3.getText());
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

        Button button = (Button) GPcontroller.getContent().getChildren().get(2);
        button.fire(); // Simulate button click
        Label title = (Label) GPcontroller.getContent().getChildren().get(0);
        assertEquals("Next Title", title.getText());
    }

    @Test
    public void unknownNodeIDReturnsErrorInfoTest() {
        when(MockNodeCreator.getNode("missing")).thenReturn(Optional.empty());

        GPcontroller.setResourceBundle(ResourceBundle.getBundle("guide"));
        GPcontroller.buildPage("missing", true);

        VBox content = GPcontroller.getContent();
        assertEquals(1, content.getChildren().size());
        Label message = (Label) content.getChildren().getFirst();
        assertEquals(ResourceBundle.getBundle("guide").getString("guide.error"), message.getText());
    }

    @Test
    public void emptyNodeIDReturnsErrorInfotTest() {
        when(MockNodeCreator.getNode("")).thenReturn(Optional.empty());

        GPcontroller.setResourceBundle(ResourceBundle.getBundle("guide"));
        GPcontroller.buildPage("", false);

        VBox content = GPcontroller.getContent();
        assertEquals(1, content.getChildren().size());
        Label message = (Label) content.getChildren().getFirst();
        assertEquals(ResourceBundle.getBundle("guide").getString("guide.error"), message.getText());
    }

    @Test
    public void guideOptionPointsToUnknownTargetNodeTest() {
        Node startNode = new Node("1");
        startNode.setTitle("1");
        startNode.addContent("Line");
        startNode.addGuideOption(new GuideOption("Next", ""));
        when(MockNodeCreator.getNode("1")).thenReturn(Optional.of(startNode));
        when(MockNodeCreator.getNode("")).thenReturn(Optional.empty());

        GPcontroller.setResourceBundle(ResourceBundle.getBundle("guide"));
        GPcontroller.buildPage("1", false);
        Button button = (Button) GPcontroller.getContent().getChildren().get(2);
        button.fire();

        VBox content = GPcontroller.getContent();
        assertEquals(1, content.getChildren().size());
        Label message = (Label) content.getChildren().getFirst();
        assertEquals(ResourceBundle.getBundle("guide").getString("guide.error"), message.getText());
    }
  
}
