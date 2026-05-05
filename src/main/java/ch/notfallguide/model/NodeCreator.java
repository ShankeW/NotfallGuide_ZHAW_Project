package ch.notfallguide.model;

import java.util.Optional;

/**
 * Interface for creating Nodes
 */
public interface NodeCreator {
    /**
     * Creates and Returns a Node based on the given NodeID
     * @param nodeID Node ID used in Node creation
     * @return New Node with Information for a Title, Text Content, and button content. Can potentially be empty
     */
    Optional<Node> getNode(String nodeID);
}
