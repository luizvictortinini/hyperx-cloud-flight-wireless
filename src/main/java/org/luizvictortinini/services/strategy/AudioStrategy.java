package org.luizvictortinini.services.strategy;

public interface AudioStrategy {
    void initialize();
    void playSound(String soundType);
    boolean switchToHeadset();
    boolean switchToSystem();
    boolean isHeadsetAvailable();
} 