package org.luizvictortinini.services;

import org.luizvictortinini.services.strategy.AudioStrategy;
import org.luizvictortinini.services.strategy.LinuxAudioStrategy;
import org.luizvictortinini.services.strategy.WindowsAudioStrategy;

import java.util.concurrent.CompletableFuture;

public class AudioService {
    private final AudioStrategy audioStrategy;
    private String currentOutputDevice = "system";
    private boolean isHeadsetOutput = false;

    public AudioService() {
        String os = System.getProperty("os.name").toLowerCase();
        if (os.contains("win")) {
            this.audioStrategy = new WindowsAudioStrategy();
        } else {
            this.audioStrategy = new LinuxAudioStrategy();
        }
    }

    public void playMuteSound() {
        CompletableFuture.runAsync(() -> {
            audioStrategy.playSound("muted");
        });
    }

    public void playUnmuteSound() {
        CompletableFuture.runAsync(() -> {
            audioStrategy.playSound("unmuted");
        });
    }

    public void toggleAudioOutput() {
        if (isHeadsetOutput) {
            switchToSystemAudio();
        } else {
            switchToHeadsetAudio();
        }
    }

    public void switchToHeadsetAudio() {
        if (audioStrategy.switchToHeadset()) {
            isHeadsetOutput = true;
            currentOutputDevice = "headset";
        }
    }

    public void switchToSystemAudio() {
        if (audioStrategy.switchToSystem()) {
            isHeadsetOutput = false;
            currentOutputDevice = "system";
        }
    }

    public String getCurrentOutputDevice() {
        return currentOutputDevice;
    }

    public boolean isHeadsetOutput() {
        return isHeadsetOutput;
    }

    public boolean isHeadsetAvailable() {
        return audioStrategy.isHeadsetAvailable();
    }

    public void initializeAudioDevices() {
        audioStrategy.initialize();
    }
} 