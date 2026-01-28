/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package util;

import java.util.prefs.Preferences;

/**
 *
 * @author GF63
 */
public class RememberMeUtil {
    private static final String PREF_USERNAME = "username";
    private static final String PREF_PASSWORD = "password";

    public static void saveCredentials(String username, String password) {
        Preferences prefs = Preferences.userRoot().node("myApp");
        prefs.put(PREF_USERNAME, username);
        prefs.put(PREF_PASSWORD, password);
    }

    public static String getSavedUsername() {
        Preferences prefs = Preferences.userRoot().node("myApp");
        return prefs.get(PREF_USERNAME, "");
    }

    public static String getSavedPassword() {
        Preferences prefs = Preferences.userRoot().node("myApp");
        return prefs.get(PREF_PASSWORD, "");
    }

    public static void clearCredentials() {
        Preferences prefs = Preferences.userRoot().node("myApp");
        prefs.remove(PREF_USERNAME);
        prefs.remove(PREF_PASSWORD);
    }
    
}
