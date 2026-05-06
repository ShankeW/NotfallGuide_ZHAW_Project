package ch.notfallguide.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class GuideOptionTest {

    @Test
    void go01GuideOptionStoresContentAndNodeId() {
        GuideOption option = new GuideOption("Yes", "call.144");

        assertEquals("Yes", option.content());
        assertEquals("call.144", option.nodeID());
    }

    @Test
    void go02GuideOptionRejectsBlankContent() {
        assertThrows(IllegalArgumentException.class, () -> new GuideOption("", "1"));
        assertThrows(IllegalArgumentException.class, () -> new GuideOption(" ", "1"));
    }

    @Test
    void go04GuideOptionRejectsBlankNodeId() {
        assertThrows(IllegalArgumentException.class, () -> new GuideOption("Option", ""));
        assertThrows(IllegalArgumentException.class, () -> new GuideOption("Option", " "));
    }

    @Test
    void go03GuideOptionRejectsNullValues() {
        assertThrows(NullPointerException.class, () -> new GuideOption(null, "next"));
        assertThrows(NullPointerException.class, () -> new GuideOption("Option", null));
    }
}
