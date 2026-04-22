package org.example.model;

/**
 * Model Object that saves the Information used in creating a javafx button on the Guide page.
 * @param content Text in the Button.
 * @param nodeID NodeID that the button will link to.
 */
public record GuideOption(String content, String nodeID) {
}
