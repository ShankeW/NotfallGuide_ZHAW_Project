package ch.notfallguide.model;

import ch.notfallguide.AppConstants;

import java.util.Objects;

/**
 * Model Object that saves the Information used in creating a javafx button on the Guide page.
 * @param content Text in the Button.
 * @param nodeID NodeID that the button will link to.
 */
public record GuideOption(String content, String nodeID) {
    public GuideOption {
        Objects.requireNonNull(content, "Content must not be null");
        Objects.requireNonNull(nodeID, "NodeID must not be null");
        if(content.isBlank()){
            throw new IllegalArgumentException("Content must not be empty");
        }
        if (nodeID.isEmpty()){
            nodeID = AppConstants.DEFAULT_NODE_ID;
        }
    }
}
