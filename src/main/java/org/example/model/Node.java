package org.example.model;

import java.util.ArrayList;
import java.util.List;

public class Node {

    private final String nodeID;
    private String title;
    private final List<String> contentList;
    private final List<Button> buttonList;

    public Node(String nodeID) {
        this.nodeID = nodeID;
        contentList = new ArrayList<>();
        buttonList = new ArrayList<>();
    }

    public String getNodeID() {
        return nodeID;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getTitle() {
        return title;
    }

    public void addContent(String content){
        contentList.add(content);
    }

    public void addButton(Button button){
        buttonList.add(button);
    }

    public List<Button> getButtonList() {
        return buttonList;
    }

    public List<String> getContentList() {
        return contentList;
    }
}
