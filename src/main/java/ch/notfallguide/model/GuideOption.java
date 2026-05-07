package ch.notfallguide.model;

import java.util.Objects;

/**
 * Describes one selectable guide option and the target node it opens.
 * @param content resource key for the option text
 * @param nodeID target node ID
 */
public record GuideOption(String content, String nodeID) {
    /**
     * Validates the option label key and the target node ID.
     *
     * @throws NullPointerException if content or nodeID is null
     * @throws IllegalArgumentException if content or nodeID is blank
     */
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
