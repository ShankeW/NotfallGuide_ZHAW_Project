package org.example.IO;

import org.example.model.Button;
import org.example.model.Node;
import org.example.model.NodeCreator;

import java.io.*;

public class FileNodeCreator implements NodeCreator {

    private final File nodeFile;
    private final String delimiter = ";";

    public FileNodeCreator(String filePath) {
        nodeFile = new File(filePath);
    }

    @Override
    public Node getNode(String nodeID) {
        BufferedReader reader;
        try {
            reader = new BufferedReader(new FileReader(nodeFile));
            int nodePosition = findNodePosition(nodeID);
            if (nodePosition < 0){
                return null;
            }
            //Skips to Line after first Node Position
            for (int i = 0; i <= nodePosition; i++) {
                reader.readLine();
            }
            Node newNode = buildNode(reader, nodeID);
            reader.close();
            return newNode;
        } catch (IOException e){
            return null;
        }
    }

    private Node buildNode(BufferedReader reader, String nodeID) throws IOException {
        Node newNode = new Node(nodeID);
        String currentLine;
        contentLoop: while ((currentLine = reader.readLine()) != null){
            String[] stringList = getLineAsArray(currentLine);
            switch (stringList[0]){
                case "Title":
                    newNode.setTitle(stringList[1]);
                case "Content":
                    for (int i = 1; i < stringList.length; i++) {
                        newNode.addContent(stringList[i]);
                    }
                    break;
                case "Button":
                    Button button = new Button(stringList[1],stringList[2]);
                    newNode.addButton(button);
                    break;
                case "End":
                    break contentLoop;

            }
        }
        return newNode;
    }

    public int findNodePosition(String nodeID) throws IOException {
        BufferedReader reader = new BufferedReader(new FileReader(nodeFile));
        String currentLine;
        int currentPosition = 0;
        while ((currentLine = reader.readLine()) != null){
            String[] stringList = getLineAsArray(currentLine);
            if (stringList[0].equals("Node") && stringList[1].equals(nodeID)){
                reader.close();
                return currentPosition;
            }
            currentPosition++;
        }
        reader.close();
        return -1;
    }

    private String[] getLineAsArray(String fileLine){
        return fileLine.split(delimiter,0);
    }
}
