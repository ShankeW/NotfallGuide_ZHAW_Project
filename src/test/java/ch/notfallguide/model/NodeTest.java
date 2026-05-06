package ch.notfallguide.model;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class NodeTest {

    @Test
    void constructorValidNodeIDTest() {
        Node node = new Node("valid_id");
        assertEquals("valid_id", node.getNodeID());
    }

    @Test
    void constructorNullNodeIDTest() {
        assertThrows(IllegalArgumentException.class, () -> new Node(null));
    }

    @Test
    void constructorEmptyNodeIDTest() {
        assertThrows(IllegalArgumentException.class, () -> new Node(""));
        assertThrows(IllegalArgumentException.class, () -> new Node(" "));
    }

    @Test
    void titleTest() {
        Node node = new Node("id_1");
        assertNull(node.getTitle());
        node.setTitle("Title A");
        assertEquals("Title A", node.getTitle());
    }

    @Test
    void addContentTest() {
        Node node = new Node("id_1");
        assertTrue(node.getContentList().isEmpty());
        
        node.addContent("Content 1");
        assertEquals(1, node.getContentList().size());
        assertEquals("Content 1", node.getContentList().get(0));
        
        node.addContent(null);
        assertEquals(1, node.getContentList().size());
    }

    @Test
    void unmodifiableContentListTest() {
        Node node = new Node("id_1");
        node.addContent("Content 1");
        List<String> contents = node.getContentList();
        assertThrows(UnsupportedOperationException.class, () -> contents.add("External"));
    }

    @Test
    void addGuideOptionTest() {
        Node node = new Node("id_1");
        assertTrue(node.getGuideOptionList().isEmpty());
        
        GuideOption opt = new GuideOption("Option 1", "target_id");
        node.addGuideOption(opt);
        assertEquals(1, node.getGuideOptionList().size());
        assertEquals(opt, node.getGuideOptionList().get(0));
        
        node.addGuideOption(null);
        assertEquals(1, node.getGuideOptionList().size());
    }

    @Test
    void unmodifiableGuideOptionListTest() {
        Node node = new Node("id_1");
        node.addGuideOption(new GuideOption("Option 1", "target_id"));
        List<GuideOption> options = node.getGuideOptionList();
        assertThrows(UnsupportedOperationException.class, () -> options.add(new GuideOption("Hack", "target")));
    }
}
