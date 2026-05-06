package ch.notfallguide.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class NodeTest {

    @Test
    void nodeStoresTitleContentAndGuideOptions() {
        Node node = new Node("start");
        GuideOption option = new GuideOption("Yes", "next");

        node.setTitle("start.title");
        node.addContent("start.content");
        node.addGuideOption(option);

        assertEquals("start", node.getNodeID());
        assertEquals("start.title", node.getTitle());
        assertEquals("start.content", node.getContentList().getFirst());
        assertEquals(option, node.getGuideOptionList().getFirst());
    }

    @Test
    void nodeRejectsEmptyNodeId() {
        assertThrows(IllegalArgumentException.class, () -> new Node(""));
        assertThrows(IllegalArgumentException.class, () -> new Node(null));
    }

    @Test
    void nodeRejectsEmptyTitle() {
        Node node = new Node("start");

        assertThrows(IllegalArgumentException.class, () -> node.setTitle(""));
        assertThrows(IllegalArgumentException.class, () -> node.setTitle(null));
    }

    @Test
    void nodeRejectsEmptyContent() {
        Node node = new Node("start");

        assertThrows(IllegalArgumentException.class, () -> node.addContent(""));
        assertThrows(IllegalArgumentException.class, () -> node.addContent(null));
    }

    @Test
    void nodeRejectsNullGuideOption() {
        Node node = new Node("start");

        assertThrows(NullPointerException.class, () -> node.addGuideOption(null));
    }

    @Test
    void nodeReturnsReadOnlyLists() {
        Node node = new Node("start");
        GuideOption option = new GuideOption("Yes", "next");
        node.addContent("start.content");
        node.addGuideOption(option);

        assertThrows(UnsupportedOperationException.class, () -> node.getContentList().add("external"));
        assertThrows(UnsupportedOperationException.class, () -> node.getGuideOptionList().add(option));
    }
}
