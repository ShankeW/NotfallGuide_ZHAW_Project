package org.example.controller;
import java.util.Optional;

import javafx.application.Platform;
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

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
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
        Node startNode = new Node("1");
        startNode.setTitle("Start node title");
        startNode.addContent("Start node content");
        startNode.addGuideOption(new GuideOption("Start node content on the button", "2"));
        when(MockNodeCreator.getNode("1")).thenReturn(Optional.of(startNode));
        GPcontroller = new GuidePageController(MockNodeCreator);
        GPcontroller.setContent(new VBox());
        GPcontroller.initialize();

        GPcontroller.buildPage(startNode.getNodeID());

        assertNotNull(startNode.getTitle());
        assertNotNull(startNode.getContentList());
        assertNotNull(startNode.getGuideOptionList());
        assertEquals(3, GPcontroller.getContent().getChildren().size());
    }

    @Test
    public void validDestinationNodeTest() {

    }
}
