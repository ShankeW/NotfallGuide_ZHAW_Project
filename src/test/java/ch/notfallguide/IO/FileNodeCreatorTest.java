package ch.notfallguide.IO;

import ch.notfallguide.model.Node;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class FileNodeCreatorTest {

    private FileNodeCreator fileNodeCreator;

    @BeforeEach
    void setUp() {
        fileNodeCreator = new FileNodeCreator("test/nodes.csv");
    }

    @Test
    void fnc01FindNodePositionReturnsIndexForValidNodeId() throws IOException {
        assertEquals(Optional.of(0), fileNodeCreator.findNodePosition("start.self"));
        assertEquals(Optional.of(6), fileNodeCreator.findNodePosition("start.other"));
    }

    @Test
    void fnc02FindNodePositionReturnsEmptyForUnknownNodeId() throws IOException {
        assertEquals(Optional.empty(), fileNodeCreator.findNodePosition("missing.node"));
    }

    @Test
    void fnc01GetNodeReturnsCompleteNodeForValidId() {
        Optional<Node> result = fileNodeCreator.getNode("start.self");

        assertTrue(result.isPresent());
        Node node = result.get();
        assertEquals("start.self", node.getNodeID());
        assertEquals("start.self.title", node.getTitle());
        assertEquals(1, node.getContentList().size());
        assertEquals(1, node.getGuideOptionList().size());
    }

    @Test
    void fnc02GetNodeReturnsEmptyForUnknownId() {
        Optional<Node> result = fileNodeCreator.getNode("missing.node");

        assertTrue(result.isEmpty());
    }

    @Test
    void fnc03GetNodeReturnsEmptyForEmptyId() {
        Optional<Node> result = fileNodeCreator.getNode("");

        assertTrue(result.isEmpty());
    }

    @Test
    void fnc04GetNodeReturnsEmptyForNullId() {
        Optional<Node> result = fileNodeCreator.getNode(null);

        assertTrue(result.isEmpty());
    }

    @Test
    void fnc05GetNodeReturnsEmptyWhenFileIsMissing() {
        FileNodeCreator missingFileCreator = new FileNodeCreator("src/main/resources/test/missing.csv");
        Optional<Node> result = missingFileCreator.getNode("start.self");

        assertTrue(result.isEmpty());
    }

    @Test
    void fnc06GetNodeReturnsEmptyForWrongDelimiter() throws IOException {
        File file = createTempNodeFile(
                "Node,InvalidNodeID\n",
                "Title,Invalid title\n",
                "End\n"
        );

        FileNodeCreator invalidCreator = new FileNodeCreator(file.getAbsolutePath());
        Optional<Node> result = invalidCreator.getNode("InvalidNodeID");

        assertTrue(result.isEmpty());
    }

    @Test
    void fnc07GetNodeReturnsEmptyForMalformedOptionLine() throws IOException {
        File file = createTempNodeFile(
                "Node;start\n",
                "Title;start.title\n",
                "Option;option.without.target\n",
                "End\n"
        );

        FileNodeCreator invalidCreator = new FileNodeCreator(file.getAbsolutePath());
        Optional<Node> result = invalidCreator.getNode("start");

        assertTrue(result.isEmpty());
    }

    @Test
    void fnc08GetNodeReturnsEmptyForMissingTitle() throws IOException {
        File file = createTempNodeFile(
                "Node;start\n",
                "Content;start.content\n",
                "End\n"
        );

        FileNodeCreator invalidCreator = new FileNodeCreator(file.getAbsolutePath());
        Optional<Node> result = invalidCreator.getNode("start");

        assertTrue(result.isEmpty());
    }

    @Test
    void fnc09GetNodeReturnsEmptyForMalformedContentLine() throws IOException {
        File file = createTempNodeFile(
                "Node;start\n",
                "Title;start.title\n",
                "Content\n",
                "End\n"
        );

        FileNodeCreator invalidCreator = new FileNodeCreator(file.getAbsolutePath());
        Optional<Node> result = invalidCreator.getNode("start");

        assertTrue(result.isEmpty());
    }

    @Test
    void fnc10GetNodeReturnsEmptyWhenEndMarkerIsMissing() throws IOException {
        File file = createTempNodeFile(
                "Node;start\n",
                "Title;start.title\n",
                "Content;start.content\n"
        );

        FileNodeCreator invalidCreator = new FileNodeCreator(file.getAbsolutePath());
        Optional<Node> result = invalidCreator.getNode("start");

        assertTrue(result.isEmpty());
    }

    @Test
    void fnc11GetNodeReturnsEmptyWhenContentIsMissing() throws IOException {
        File file = createTempNodeFile(
                "Node;start\n",
                "Title;start.title\n",
                "End;\n"
        );

        FileNodeCreator invalidCreator = new FileNodeCreator(file.getAbsolutePath());
        Optional<Node> result = invalidCreator.getNode("start");

        assertTrue(result.isEmpty());
    }

    @Test
    void fnc12GetNodeReturnsEmptyForMalformedNodeLine() throws IOException {
        File file = createTempNodeFile(
                "Node;start;unexpected\n",
                "Title;start.title\n",
                "Content;start.content\n",
                "End;\n"
        );

        FileNodeCreator invalidCreator = new FileNodeCreator(file.getAbsolutePath());

        assertEquals(Optional.empty(), invalidCreator.findNodePosition("start"));
        assertTrue(invalidCreator.getNode("start").isEmpty());
    }

    @Test
    void fnc13GetNodeReturnsEmptyForMalformedEndLine() throws IOException {
        File file = createTempNodeFile(
                "Node;start\n",
                "Title;start.title\n",
                "Content;start.content\n",
                "End;unexpected\n"
        );

        FileNodeCreator invalidCreator = new FileNodeCreator(file.getAbsolutePath());
        Optional<Node> result = invalidCreator.getNode("start");

        assertTrue(result.isEmpty());
    }

    @Test
    void fnc14GetNodeReturnsEmptyForBlankOptionTarget() throws IOException {
        File file = createTempNodeFile(
                "Node;stat\n",
                "Title;start.title\n",
                "Content;start.content\n",
                "Option;option.blank; \n",
                "End;\n"
        );

        FileNodeCreator invalidCreator = new FileNodeCreator(file.getAbsolutePath());
        Optional<Node> result = invalidCreator.getNode("start");

        assertTrue(result.isEmpty());
    }

    private File createTempNodeFile(String... lines) throws IOException {
        File tempFile = File.createTempFile("nodes", ".csv");
        tempFile.deleteOnExit();

        try (FileWriter writer = new FileWriter(tempFile)) {
            for (String line : lines) {
                writer.write(line);
            }
        }

        return tempFile;
    }
}
