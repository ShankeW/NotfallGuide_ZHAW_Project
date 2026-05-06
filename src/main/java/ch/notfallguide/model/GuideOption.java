package ch.notfallguide.model;

import java.util.Objects;

/**
 * Describes one selectable guide option and the target node it opens.
 * @param content resource key for the option text
 * @param nodeID target node ID
 */
public record GuideOption(String content, String nodeID) {
    public GuideOption {
        Objects.requireNonNull(content, "Content must not be null");
        Objects.requireNonNull(nodeID, "NodeID must not be null");
        if (content.isBlank()) {
            throw new IllegalArgumentException("Content must not be empty");
        }
        if (nodeID.isBlank()) {
            throw new IllegalArgumentException("NodeID must not be empty");
        }
    }
}
