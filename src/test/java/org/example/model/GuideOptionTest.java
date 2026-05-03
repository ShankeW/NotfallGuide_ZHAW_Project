package org.example.model;

import javafx.application.Platform;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Optional;

import org.example.AppConstants;

class GuideOptionTest {

    private NodeCreator nodeCreator;

    @BeforeAll
    static void initJavaFX() {
        try {
            Platform.startup(() -> {});
        } catch (IllegalStateException ignored) {
        }
    }

    @BeforeEach
    void setUp() {
        nodeCreator = mock(NodeCreator.class);
    }

    @Test
    void guideOptionStoresContentAndNodeIdTest() {
        GuideOption option = new GuideOption("Yes", "call.144");

        assertEquals("Yes", option.content());
        assertEquals("call.144", option.nodeID());
    }

    @Test
    void emptyContentInvalidTest() {
        assertThrows(IllegalArgumentException.class, () -> new GuideOption("", "1"));
    }

    @Test
    void emptyNodeIDNotPointingToNullTest() {
        GuideOption option = new GuideOption("Option", "");

        assertEquals(AppConstants.DEFAULT_NODE_ID, option.nodeID());
    }

    @Test
    void invalidNodeIDTest(@TempDir Path tempDir) throws IOException {
        GuideOption option = new GuideOption("Option", "nonExistingNodeID");
        when(nodeCreator.getNode("nonExistingNodeID")).thenReturn(Optional.empty()); // null is returnd if next nodeID does not exist
        
        assertFalse(option.nodeID() == null);
    }
}
