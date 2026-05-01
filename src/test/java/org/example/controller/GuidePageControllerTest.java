package org.example.controller;
import java.util.Optional;

import javafx.application.Platform;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

import org.example.IO.FileNodeCreator;
import org.example.model.GuideOption;
import org.example.model.Node;
import org.example.model.NodeCreator;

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
    }

    @Test
    public void validStartNodeTest() {
        // Initialization one node as destination for back button and one node for the current node.
        Node startNode = new Node("2");
        startNode.setTitle("2");
        startNode.addContent("Start node content");
        startNode.addGuideOption(new GuideOption("Start node content on the button", "2"));
        when(MockNodeCreator.getNode("2")).thenReturn(Optional.of(startNode));
        int numChildren = 1 + startNode.getContentList().size() + startNode.getGuideOptionList().size();
        
        Node previousNode = new Node("1");
        previousNode.setTitle("1");
        previousNode.addContent("Previous node content");
        previousNode.addGuideOption(new GuideOption("Previous node content on the button", "1"));

        GPcontroller = new GuidePageController(MockNodeCreator);
        GPcontroller.setContent(new VBox());
        GPcontroller.addHistory(previousNode);
        GPcontroller.initialize();

        // Action
        GPcontroller.buildPage(startNode.getNodeID(), true);

        // Check
        assertEquals(numChildren, GPcontroller.getContent().getChildren().size());
        Label label1 = (Label) GPcontroller.getContent().getChildren().get(0);
        Label label2 = (Label) GPcontroller.getContent().getChildren().get(1);
        Button label3 = (Button) GPcontroller.getContent().getChildren().get(2);
        assertEquals(startNode.getNodeID(), label1.getText());
        assertEquals(startNode.getContentList().getFirst(), label2.getText());
        assertEquals(startNode.getGuideOptionList().getFirst().content(), label3.getText());
    }

    @Test
    public void validDestinationNodeTest() {
        
    }
}
