package ch.notfallguide.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Represents one step in the emergency guide.
 */
public class Node {

    private final String nodeID;
    private String title;
    private final List<String> contentList;
    private final List<GuideOption> guideOptionList;

    /**
     * Creates a Node Model object.
     * @param nodeID Sets the Node ID to the given String.
     */
    public Node(String nodeID) {
        if (nodeID == null || nodeID.isBlank()) {
            throw new IllegalArgumentException("Node ID must not be empty");
        }
        this.nodeID = nodeID;
        contentList = new ArrayList<>();
        guideOptionList = new ArrayList<>();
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
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Title must not be empty");
        }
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
    public void addContent(String content) {
        if (content == null || content.isBlank()) {
            throw new IllegalArgumentException("Content must not be empty");
        }
        contentList.add(content);
    }

    /**
     * Adds a GuideOption Record to the GuideOption list.
     * @param guideOption the guide option to be added.
     */
    public void addGuideOption(GuideOption guideOption) {
        guideOptionList.add(Objects.requireNonNull(guideOption, "Guide option must not be null"));
    }

    /**
     * Returns the GuideOption list from the Node.
     * @return guide option list.
     */
    public List<GuideOption> getGuideOptionList() {
        return Collections.unmodifiableList(guideOptionList);
    }

    /**
     * Returns the Content list from the Node.
     * @return content list.
     */
    public List<String> getContentList() {
        return Collections.unmodifiableList(contentList);
    }
}
