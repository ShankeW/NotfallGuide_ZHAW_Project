package org.example.IO;

import org.example.AppConstants;
import org.example.model.Node;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Optional;

public class FileNodeCreatorTest {

    FileNodeCreator fileNodeCreator;

    @BeforeEach
    void setUp(){
        fileNodeCreator = new FileNodeCreator(AppConstants.NODE_FILE_PATH);
    }

    @Test
    void findNodePositionTest() throws IOException {
        assertEquals(0,fileNodeCreator.findNodePosition("Nodeid"));
        assertEquals(6,fileNodeCreator.findNodePosition("Nodeid2"));
        assertEquals(-1,fileNodeCreator.findNodePosition("FakeNodexoxo"));
    }

    @Test
    void createMultipleValideNodesTest() {
        String node1 = "Nodeid";
        String node2 = "Nodeid2";
        Node newNode1 = fileNodeCreator.getNode(node1).get();
        Node newNode2 = fileNodeCreator.getNode(node2).get();

        assertEquals(node1,newNode1.getNodeID());
        assertEquals(node2,newNode2.getNodeID());
        assertNotNull(newNode1.getTitle());
        assertNotNull(newNode2.getTitle());
        assertNotNull(newNode1.getContentList());
        assertNotNull(newNode2.getContentList());
        assertNotNull(newNode1.getGuideOptionList());
        assertNotNull(newNode2.getGuideOptionList());
    }

    @Test
    void nodeNotFoundTest() {
        String node = "oaeriuögwegchcilcö";
        Optional<Node> emptyNode = fileNodeCreator.getNode(node);
        assertTrue(emptyNode.isEmpty());
    }

    @Test
    void getNodeWithEmptyIDTest() {
        Optional<Node> emptyNode = fileNodeCreator.getNode("");
        assertTrue(emptyNode.isEmpty());
    }

    @Test
    void getNodeWithNullIDTest() {
        Optional<Node> emptyNode = fileNodeCreator.getNode(null);
        assertTrue(emptyNode.isEmpty());
    }

    @Test
    void missingFileReturnsEmptyTest() {
        FileNodeCreator missingFileCreator = new FileNodeCreator("src/main/resources/test/missing.csv");
        Optional<Node> emptyNode = missingFileCreator.getNode("Nodeid");
        assertTrue(emptyNode.isEmpty());
    }

    @Test
    void fileWithWrongDelimiterOrMissingTitleTest() throws IOException {
        File tempFile = File.createTempFile("invalid_nodes", ".csv");
        tempFile.deleteOnExit();

        try (FileWriter writer = new FileWriter(tempFile)) {
            writer.write("Node,InvalidNodeID\n");
            writer.write("WrongDelimiter,Text\n");
            writer.write("End\n");
        }

        FileNodeCreator invalidCreator = new FileNodeCreator(tempFile.getAbsolutePath());
        Optional<Node> result = invalidCreator.getNode("InvalidNodeID");
        
        // Node, InvalidNodeID won't be split properly
        assertTrue(result.isEmpty());
    }
}
