package org.luizvictortinini.services.os;


public interface OperatingSystemStrategy {

    void showNotification(String title, String message);

    boolean toggleAudioOutput();

    void playSound(String soundFile);
}