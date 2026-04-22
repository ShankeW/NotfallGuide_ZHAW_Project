package org.example.IO;

import org.example.model.Node;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.io.IOException;
import java.util.Optional;

public class FileNodeCreatorTest {

    FileNodeCreator fileNodeCreator;

    @BeforeEach
    void setUp(){
        fileNodeCreator = new FileNodeCreator("src/main/resources/test/nodes.csv");
    }

    @Test
    void FindNodePositionTest() throws IOException {
        assertEquals(0,fileNodeCreator.findNodePosition("Nodeid"));
        assertEquals(5,fileNodeCreator.findNodePosition("Nodeid2"));
        assertEquals(-1,fileNodeCreator.findNodePosition("FakeNodexoxo"));
    }

    @Test
    void CreateNodeTest(){
        Node newNode = fileNodeCreator.getNode("Nodeid2").get();
        assertEquals("Nodeid2", newNode.getNodeID());
        assertEquals(2,newNode.getContentList().size());
        assertEquals("$textid",newNode.getContentList().getFirst());
        assertEquals("$textid2",newNode.getContentList().get(1));
        assertEquals(2,newNode.getGuideOptionList().size());
        assertEquals("$textid",newNode.getGuideOptionList().getFirst().content());
        assertEquals("Nodeid",newNode.getGuideOptionList().getFirst().nodeID());
    }

    @Test
    void CreateMultipleNodesTest() {
        String node1 = "Nodeid";
        String node2 = "Nodeid2";
        Node newNode1 = fileNodeCreator.getNode(node1).get();
        Node newNode2 = fileNodeCreator.getNode(node2).get();
        assertEquals(node1,newNode1.getNodeID());
        assertEquals(node2,newNode2.getNodeID());
    }

    @Test
    void NodeNotFoundTest() {
        String node = "oaeriuögwegchcilcö";
        Optional<Node> emptyNode = fileNodeCreator.getNode(node);
        assertTrue(emptyNode.isEmpty());
    }
}
