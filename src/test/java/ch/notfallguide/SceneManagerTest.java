package ch.notfallguide;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

class SceneManagerTest {

    @BeforeEach
    void setUp() {
        SceneManager.setStage(null);
    }

    @Test
    void sm01SwitchToHomeWithoutStageDoesNotThrow() {
        assertDoesNotThrow(SceneManager::switchToHome);
    }

    @Test
    void sm02SwitchToGuideWithoutStageDoesNotThrow() {
        assertDoesNotThrow(() -> SceneManager.switchToGuide("start.self"));
    }
}
