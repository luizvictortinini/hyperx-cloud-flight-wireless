package org.luizvictortinini.services.os;

import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import java.awt.*;
import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;

public class WindowsStrategy implements OperatingSystemStrategy {

    private static final String OS_NAME = "Windows";
    private boolean usingHeadset = true;

    @Override
    public void showNotification(String title, String message) {
        try {
            // Usando PowerShell para mostrar notificações no Windows 10+
            String script = String.format(
                    "[Windows.UI.Notifications.ToastNotificationManager, Windows.UI.Notifications, ContentType = WindowsRuntime] > $null; " +
                    "$template = [Windows.UI.Notifications.ToastNotificationManager]::GetTemplateContent([Windows.UI.Notifications.ToastTemplateType]::ToastText02); " +
                    "$toastXml = [xml] $template.GetXml(); " +
                    "$toastXml.GetElementsByTagName(\"text\")[0].AppendChild($toastXml.CreateTextNode(\"%s\")) > $null; " +
                    "$toastXml.GetElementsByTagName(\"text\")[1].AppendChild($toastXml.CreateTextNode(\"%s\")) > $null; " +
                    "$toast = [Windows.UI.Notifications.ToastNotification]::new($toastXml); " +
                    "[Windows.UI.Notifications.ToastNotificationManager]::CreateToastNotifier(\"HyperX Cloud Flight\").Show($toast);",
                    title, message);
            
            ProcessBuilder pb = new ProcessBuilder("powershell.exe", "-Command", script);
            pb.start();
        } catch (Exception e) {
            try {
                SystemTray tray = SystemTray.getSystemTray();
                Image image = Toolkit.getDefaultToolkit().createImage(getClass().getResource("/images/icon-blue.png"));
                TrayIcon trayIcon = new TrayIcon(image, "HyperX Cloud Flight");
                trayIcon.setImageAutoSize(true);
                tray.add(trayIcon);
                trayIcon.displayMessage(title, message, TrayIcon.MessageType.INFO);
                tray.remove(trayIcon);
            } catch (Exception ex) {
                System.out.println(title + ": " + message);
            }
        }
    }

    @Override
    public boolean toggleAudioOutput() {
        try {
            String command;
            if (usingHeadset) {
                command = "powershell.exe -Command \"Get-AudioDevice -List | Where-Object {$_.Type -eq 'Playback' -and $_.Default -eq $true} | Set-AudioDevice\"";
            } else {
                command = "powershell.exe -Command \"Get-AudioDevice -List | Where-Object {$_.Name -like '*HyperX Cloud Flight*' -and $_.Type -eq 'Playback'} | Set-AudioDevice\"";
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