package ch.notfallguide.model;

import javafx.application.Platform;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.Optional;

import ch.notfallguide.AppConstants;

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
    void invalidNodeIDTest() {
        GuideOption option = new GuideOption("Option", "nonExistingNodeID");
        when(nodeCreator.getNode("nonExistingNodeID")).thenReturn(Optional.empty()); // null is returnd if next nodeID does not exist

        assertNotNull(option.nodeID());
    }
}
