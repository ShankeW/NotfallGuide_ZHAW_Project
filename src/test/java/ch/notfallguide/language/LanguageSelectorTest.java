package ch.notfallguide.language;

import ch.notfallguide.LanguageSelector;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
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
    public void ls01SwitchLocaleChangesSupportedLocale() {
        LanguageSelector.switchLocale(Locale.ENGLISH);
        assertEquals(Locale.ENGLISH, LanguageSelector.getCurrentLocale());
    }

    @Test
    public void ls02SwitchLocaleIgnoresUnsupportedLocale() {
        Locale initialLocale = LanguageSelector.getCurrentLocale();
        LanguageSelector.switchLocale(Locale.FRENCH);
        assertEquals(initialLocale, LanguageSelector.getCurrentLocale());
    }

    @Test
    public void ls03SwitchLocaleIgnoresNull() {
        Locale initialLocale = LanguageSelector.getCurrentLocale();
        assertDoesNotThrow(() -> LanguageSelector.switchLocale(null));
        assertEquals(initialLocale, LanguageSelector.getCurrentLocale());
    }

    @Test
    public void ls04CycleLocaleCyclesThroughSupportedLocales() {
        LanguageSelector.cycleLocale();
        assertEquals(Locale.ENGLISH, LanguageSelector.getCurrentLocale());

        LanguageSelector.cycleLocale();
        assertEquals(Locale.GERMAN, LanguageSelector.getCurrentLocale());
    }

    @Test
    public void ls05GetSupportedLanguagesReturnsImmutableSupportedLocales() {
        assertEquals(List.of(Locale.GERMAN, Locale.ENGLISH), LanguageSelector.getSupportedLanguages());
        assertThrows(UnsupportedOperationException.class,
                () -> LanguageSelector.getSupportedLanguages().add(Locale.FRENCH));
    }

    @Test
    public void ls06MissingTranslationThrowsException() {
        // Use the existing "guide" resource bundle which has german and english translations.
        // Avoid attempting to load an invalid CSV path as a bundle.
        ResourceBundle bundle = ResourceBundle.getBundle("guide", LanguageSelector.getCurrentLocale());

        assertThrows(MissingResourceException.class,
                () -> bundle.getString("non.existent.key"));
    }
}
