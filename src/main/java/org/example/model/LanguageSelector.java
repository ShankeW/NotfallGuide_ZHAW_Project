package org.example.model;

import java.util.Locale;

public class LanguageSelector {

    private Locale currentLocale = Locale.GERMAN;

    public void switchLocale(Locale locale) {
        if (locale != null) {
            currentLocale = locale;
        }
    }

    public Locale getCurrentLocale() {
        return currentLocale;
    }
}