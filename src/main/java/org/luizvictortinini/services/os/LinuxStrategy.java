package org.luizvictortinini.services.os;

import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;


public class LinuxStrategy implements OperatingSystemStrategy {

    private static final String OS_NAME = "Linux";
    private boolean usingHeadset = true;

    @Override
    public void showNotification(String title, String message) {
        try {
            String[] cmd = new String[]{"notify-send", title, message};
            Runtime.getRuntime().exec(cmd);
        } catch (IOException e) {
            System.out.println(title + ": " + message);
        }
    }

    @Override
    public boolean toggleAudioOutput() {
        try {
            String headsetSink = getHeadsetSink();
            String defaultSink = getDefaultSink();
            
            if (headsetSink == null || defaultSink == null) {
                return false;
            }
            
            String command;
            if (usingHeadset && !headsetSink.equals(defaultSink)) {
                command = "pactl set-default-sink " + defaultSink;
            } else {
                command = "pactl set-default-sink " + headsetSink;
            }
            
            Process process = Runtime.getRuntime().exec(command);
            int exitCode = process.waitFor();
            
            if (exitCode == 0) {
                usingHeadset = !usingHeadset;
                return true;
            }
            return false;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    private String getHeadsetSink() {
        try {
            Process process = Runtime.getRuntime().exec("pactl list sinks | grep -B 2 'HyperX Cloud Flight'");
            BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.contains("Name: ")) {
                    return line.substring(line.indexOf("Name: ") + 6).trim();
                }
            }
            return null;
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    private String getDefaultSink() {
        try {
            Process process = Runtime.getRuntime().exec("pactl info | grep 'Default Sink'");
            BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
            String line = reader.readLine();
            if (line != null) {
                return line.substring(line.indexOf("Default Sink: ") + 14).trim();
            }
            return null;
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    @Override
    public void playSound(String soundFile) {
        try {
            AudioInputStream audioInputStream = AudioSystem.getAudioInputStream(
                    getClass().getResource("/sounds/" + soundFile));
            Clip clip = AudioSystem.getClip();
            clip.open(audioInputStream);
            clip.start();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}