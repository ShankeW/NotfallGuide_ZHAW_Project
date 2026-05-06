package ch.notfallguide.language;

import ch.notfallguide.LanguageSelector;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Locale;
import java.util.MissingResourceException;
import java.util.ResourceBundle;

import static org.junit.jupiter.api.Assertions.*;

public class LanguageSelectorTest {

    @BeforeEach
    public void setUp() {
        // Reset to default before each test to guarantee isolation
        LanguageSelector.switchLocale(Locale.GERMAN);
    }

    @Test
    public void switchToSupportedLanguageTest() {
        LanguageSelector.switchLocale(Locale.ENGLISH);
        assertEquals(Locale.ENGLISH, LanguageSelector.getCurrentLocale());

        LanguageSelector.switchLocale(Locale.GERMAN);
        LanguageSelector.cycleLocale();
        assertEquals(Locale.ENGLISH, LanguageSelector.getCurrentLocale());
    }

    @Test
    public void switchToUnsupportedLanguageRejectedTest() {
        Locale initialLocale = LanguageSelector.getCurrentLocale();
        LanguageSelector.switchLocale(Locale.FRENCH);
        assertEquals(initialLocale, LanguageSelector.getCurrentLocale());
    }

    @Test
    public void switchToNullLanguageIgnoredTest() {
        Locale initialLocale = LanguageSelector.getCurrentLocale();
        assertDoesNotThrow(() -> LanguageSelector.switchLocale(null));
        assertEquals(initialLocale, LanguageSelector.getCurrentLocale());
    }

    @Test
    public void missingTranslationTest() {
        // Use the existing "guide" resource bundle which has german and english translations.
        // Avoid attempting to load an invalid CSV path as a bundle.
        ResourceBundle bundle = ResourceBundle.getBundle("guide", LanguageSelector.getCurrentLocale());

        assertThrows(MissingResourceException.class,
                () -> bundle.getString("non.existent.key"));
    }
}