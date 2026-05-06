package ch.notfallguide.IO;

import ch.notfallguide.AppConstants;
import ch.notfallguide.model.GuideOption;
import ch.notfallguide.model.Node;
import ch.notfallguide.model.NodeCreator;

import java.io.*;
import java.util.Optional;

/**
 * Creates Nodes based on a given File.
 * File Content follows the given rules:
 *  - Files are csv with Semicolon: ';' delimiters.
 *  - The First Element of a Line is used as a Marker.
 *  - Node; defines a Node that can be created. the second Element must be a unique NodeID.
 *    A node will only be created if it is found in the file.
 *    When a Node with the given NodeID is found, its content will begin to be read.
 *  - Title; defines Text to be a Nodes title. the second Element is the text.
 *  - Content; defines Text to be added to a Node. the other Elements on the line will be added to the content list.
 *  - Option; defines a GuideOption Record to be added to a Node. the second element is its content, the third a NodeID.
 *  - End; defines the end of a Node. The File Reader will stop looking for more content when this marker has been found.
 */
public class FileNodeCreator implements NodeCreator {

    private final File nodeFile;

    /**
     * Creates a new FileNodeCreator.
     * @param filePath The Path to the File that will be read.
     */
    public FileNodeCreator(String filePath) {
        nodeFile = new File(filePath);
    }

    /**
     * Creates a new Node based on the content of a given file.
     * @param nodeID Node ID used in Node creation.
     * @return A new Node based on the content of the file and Node ID.
     */
    @Override
    public Optional<Node> getNode(String nodeID) {
        if (nodeID == null || nodeID.isBlank()) return Optional.empty();

        try (BufferedReader reader = new BufferedReader(new FileReader(nodeFile))) {
            Optional<Integer> nodePosition = findNodePosition(nodeID);
            if (nodePosition.isEmpty()){
                return Optional.empty();
            }

            // Skips to line after first Node position
            for (int i = 0; i <= nodePosition.get(); i++) {
                reader.readLine();
            }

            Optional<Node> newNode = buildNode(reader, nodeID);
            reader.close();
            return newNode; 
        } catch (IOException e){
            return Optional.empty();
        }
    }

    private Optional<Node> buildNode(BufferedReader reader, String nodeID) throws IOException {
        Node newNode = new Node(nodeID);
        String currentLine;

        contentLoop: while ((currentLine = reader.readLine()) != null) {
            String[] currentLineContentArray = getLineAsArray(currentLine);
            if (currentLineContentArray.length == 0) continue;

            switch (currentLineContentArray[0]) {
                case "Title":
                    if (currentLineContentArray.length < 2) return Optional.empty();
                    newNode.setTitle(currentLineContentArray[1]);
                    break;

                case "Content":
                    if (currentLineContentArray.length < 2) return Optional.empty();
                    for (int i = 1; i < currentLineContentArray.length; i++) {
                        newNode.addContent(currentLineContentArray[i]);
                    }
                    break;

                case "Option":
                    if (currentLineContentArray.length < 3) return Optional.empty();
                    GuideOption guideOption = new GuideOption(currentLineContentArray[1], currentLineContentArray[2]);
                    newNode.addGuideOption(guideOption);
                    break;

                case "End":
                default:
                    break contentLoop;
            }
        }
        return Optional.of(newNode);
    }

    /**
     * Finds the line where the specified Node id can be found in the file.
     * @param nodeID the Node ID.
     * @return if found, returns the Index of the Node; otherwise returns -1.
     * @throws IOException if file cannot be read by File Reader.
     */
    public Optional<Integer> findNodePosition(String nodeID) throws IOException {
        try (BufferedReader reader = new BufferedReader(new FileReader(nodeFile))) {
            String currentLine;
            int currentPosition = 0;

            while ((currentLine = reader.readLine()) != null) {
                String[] stringList = getLineAsArray(currentLine);
                if (stringList.length > 1 && stringList[0].equals("Node") && stringList[1].equals(nodeID)) {
                    reader.close();
                    return Optional.of(currentPosition);
                }
                currentPosition++;
            }
            reader.close();
        }
        return Optional.empty();
    }

    private String[] getLineAsArray(String fileLine) {
        return fileLine.split(AppConstants.DELIMITER, 0);
    }
}
