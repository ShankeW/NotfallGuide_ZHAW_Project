package org.example.model;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

public class LanguageSelector {

    private static Locale currentLocale = Locale.GERMAN;
    private static final List<Locale> supportedLocales = new ArrayList<>(
            Arrays.asList(Locale.GERMAN, Locale.ENGLISH)
    );

    public static void switchLocale(Locale locale) {
        if (locale != null && supportedLocales.contains(locale)){
            currentLocale = locale;
        }
    }

    public static void cycleLocale(){
        int currentPosition = supportedLocales.indexOf(currentLocale);
        currentPosition++;
        if (currentPosition >= supportedLocales.size()){
            currentPosition = 0;
        }
        switchLocale(supportedLocales.get(currentPosition));
    }

    private static void updateCurrentLocale(){

    }

    public static List<Locale> getSupportedLanguages(){
        return supportedLocales;
    }

    public static Locale getCurrentLocale() {
        return currentLocale;
    }
}