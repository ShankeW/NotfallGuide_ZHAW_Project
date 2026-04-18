package org.example.model;

import java.util.ArrayList;
import java.util.List;

public class Node {

    private final String nodeID;
    private String title;
    private final List<String> contentList;
    private final List<Button> buttonList;

    /**
     * Creates a Node Model object.
     * @param nodeID Sets the Node ID to the given String.
     */
    public Node(String nodeID) {
        this.nodeID = nodeID;
        contentList = new ArrayList<>();
        buttonList = new ArrayList<>();
    }

    /**
     * Gets the Node ID.
     * @return the Node ID.
     */
    public String getNodeID() {
        return nodeID;
    }

    /**
     * Sets the title to a given String.
     * @param title the new title string.
     */
    public void setTitle(String title) {
        this.title = title;
    }

    /**
     * Gets the title from the node.
      * @return the title.
     */
    public String getTitle() {
        return title;
    }

    /**
     * Adds a String to the Content List.
     * @param content the content to be added.
     */
    public void addContent(String content){
        contentList.add(content);
    }

    /**
     * Adds a Button Record to the Button list.
     * @param button the button to be added.
     */
    public void addButton(Button button){
        buttonList.add(button);
    }

    /**
     * Returns the Button list from the Node.
     * @return button list.
     */
    public List<Button> getButtonList() {
        return buttonList;
    }

    /**
     * Returns the Content list from the Node.
     * @return content list.
     */
    public List<String> getContentList() {
        return contentList;
    }
}
