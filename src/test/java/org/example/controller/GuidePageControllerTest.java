package org.example.controller;

import javafx.application.Platform;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import org.example.model.GuideOption;
import org.example.model.NodeCreator;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GuidePageControllerTest {

    private static final String ERROR_TEXT = "Die Seite konnte nicht geladen werden.";

    @BeforeAll
    static void startJavaFx() throws InterruptedException {
        CountDownLatch latch = new CountDownLatch(1);
        Platform.startup(latch::countDown);
        latch.await();
    }

    @Test
    void gp01_buildPage_existingNode_showsTitleContentAndOptions() throws Exception {
        runOnFxThread(() -> {
            ControllerFixture fixture = createControllerFixture();
            fixture.controller().buildPage("start");

            assertEquals("Start title", getLabelText(fixture.content(), 0));
            assertEquals("Start content", getLabelText(fixture.content(), 1));
            assertEquals("Weiter", getButtonText(fixture.content(), 2));
        });
    }

    @Test
    void gp02_buildPage_validGuideOption_loadsTargetNode() throws Exception {
        runOnFxThread(() -> {
            ControllerFixture fixture = createControllerFixture();
            fixture.controller().buildPage("start");

            Button nextButton = (Button) fixture.content().getChildren().get(2);
            nextButton.fire();

            assertEquals("Target title", getLabelText(fixture.content(), 0));
        });
    }

    @Test
    void gp03_buildPage_unknownNode_showsErrorMessage() throws Exception {
        runOnFxThread(() -> {
            ControllerFixture fixture = createControllerFixture();
            fixture.controller().buildPage("missing");

            assertEquals(ERROR_TEXT, getLabelText(fixture.content(), 0));
        });
    }

    @Test
    void gp04_buildPage_emptyNodeId_showsErrorMessage() throws Exception {
        runOnFxThread(() -> {
            ControllerFixture fixture = createControllerFixture();
            fixture.controller().buildPage("");

            assertEquals(ERROR_TEXT, getLabelText(fixture.content(), 0));
        });
    }

    @Test
    void gp05_buildPage_guideOptionWithMissingTarget_showsErrorMessage() throws Exception {
        runOnFxThread(() -> {
            ControllerFixture fixture = createControllerFixture();
            fixture.controller().buildPage("broken");

            Button brokenButton = (Button) fixture.content().getChildren().get(0);
            brokenButton.fire();

            assertEquals(ERROR_TEXT, getLabelText(fixture.content(), 0));
        });
    }

    private static ControllerFixture createControllerFixture() {
        VBox content = new VBox();
        GuidePageController controller = new GuidePageController(createNodeCreator());
        controller.setContent(content);
        controller.initialize();
        return new ControllerFixture(controller, content);
    }

    private static NodeCreator createNodeCreator() {
        org.example.model.Node start = new org.example.model.Node("start");
        start.setTitle("Start title");
        start.addContent("Start content");
        start.addGuideOption(new GuideOption("Weiter", "target"));

        org.example.model.Node target = new org.example.model.Node("target");
        target.setTitle("Target title");
        target.addContent("Target content");

        org.example.model.Node broken = new org.example.model.Node("broken");
        broken.addGuideOption(new GuideOption("Kaputter Pfad", "missing"));

        Map<String, org.example.model.Node> nodes = Map.of(
                start.getNodeID(), start,
                target.getNodeID(), target,
                broken.getNodeID(), broken
        );

        return nodeID -> Optional.ofNullable(nodes.get(nodeID));
    }

    private static String getLabelText(VBox content, int index) {
        Node node = content.getChildren().get(index);
        assertTrue(node instanceof Label);
        return ((Label) node).getText();
    }

    private static String getButtonText(VBox content, int index) {
        Node node = content.getChildren().get(index);
        assertTrue(node instanceof Button);
        return ((Button) node).getText();
    }

    private static void runOnFxThread(ThrowingRunnable runnable) throws Exception {
        AtomicReference<Exception> exception = new AtomicReference<>();
        CountDownLatch latch = new CountDownLatch(1);

        Platform.runLater(() -> {
            try {
                runnable.run();
            } catch (Exception caughtException) {
                exception.set(caughtException);
            } finally {
                latch.countDown();
            }
        });

        latch.await();

        if (exception.get() != null) {
            throw exception.get();
        }
    }

    private interface ThrowingRunnable {
        void run() throws Exception;
    }

    private record ControllerFixture(GuidePageController controller, VBox content) {
    }
}
