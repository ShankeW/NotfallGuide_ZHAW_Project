package org.example.IO;

import org.example.model.GuideOption;
import org.example.model.Node;
import org.example.model.NodeCreator;

import java.io.*;
import java.util.Optional;

/**
 * Creates Nodes based on a given File.
 * File Content follows the given rules:
 *      Files are csv with Semicolon: ';' delimiters.
 *      The First Element of a Line is used as a Marker.
 *          Node; defines a Node that can be created. the second Element must be a unique NodeID.
 *              A node will only be created if it is found in the file.
 *              When a Node with the given NodeID is found, its content will begin to be read.
 *          Title; defines Text to be a Nodes title. the second Element is the text.
 *          Content; defines Text to be added to a Node. the other Elements on the line will be added to the content list.
 *          Option; defines a GuideOption Record to be added to a Node. the second element is its content, the third a NodeID.
 *          End; defines the end of a Node. The File Reader will stop looking for more content when this marker has been found.
 *
 */
public class FileNodeCreator implements NodeCreator {

    private final File nodeFile;
    private final String delimiter = ";";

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
        BufferedReader reader;
        try {
            reader = new BufferedReader(new FileReader(nodeFile));
            int nodePosition = findNodePosition(nodeID);
            if (nodePosition < 0){
                return Optional.empty();
            }

            // Skips to line after first Node position
            for (int i = 0; i <= nodePosition; i++) {
                reader.readLine();
            }

            Node newNode = buildNode(reader, nodeID);
            reader.close();
            return Optional.of(newNode);
        } catch (IOException e){
            return Optional.empty();
        }
    }

    private Node buildNode(BufferedReader reader, String nodeID) throws IOException {
        Node newNode = new Node(nodeID);
        String currentLine;

        contentLoop: while ((currentLine = reader.readLine()) != null) {
            String[] stringList = getLineAsArray(currentLine);

            switch (stringList[0]) {
                case "Title":
                    newNode.setTitle(stringList[1]);
                    break;

                case "Content":
                    for (int i = 1; i < stringList.length; i++) {
                        newNode.addContent(stringList[i]);
                    }
                    break;

                case "Option":
                    GuideOption guideOption = new GuideOption(stringList[1], stringList[2]);
                    newNode.addGuideOption(guideOption);
                    break;

                case "End":
                    break contentLoop;
            }
        }
        return newNode;
    }

    /**
     * Finds the line where the specified Node id can be found in the file.
     * @param nodeID the Node ID.
     * @return if found, returns the Index of the Node; otherwise returns -1.
     * @throws IOException if file cannot be read by File Reader.
     */
    public int findNodePosition(String nodeID) throws IOException {
        BufferedReader reader = new BufferedReader(new FileReader(nodeFile));
        String currentLine;
        int currentPosition = 0;

        while ((currentLine = reader.readLine()) != null) {
            String[] stringList = getLineAsArray(currentLine);
            if (stringList[0].equals("Node") && stringList[1].equals(nodeID)) {
                reader.close();
                return currentPosition;
            }
            currentPosition++;
        }

        reader.close();
        return -1;
    }

    private String[] getLineAsArray(String fileLine) {
        return fileLine.split(delimiter, 0);
    }
}
