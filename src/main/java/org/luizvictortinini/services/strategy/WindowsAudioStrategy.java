package org.luizvictortinini.services.strategy;

import javax.sound.sampled.*;
import java.io.ByteArrayInputStream;
import java.io.IOException;

public class WindowsAudioStrategy implements AudioStrategy {
    private boolean initialized = false;

    @Override
    public void initialize() {
        try {
            // Verificar se o sistema de áudio está disponível
            AudioSystem.getMixerInfo();
            initialized = true;
        } catch (Exception e) {
            System.err.println("Erro ao inicializar sistema de áudio no Windows: " + e.getMessage());
        }
    }

    @Override
    public void playSound(String soundType) {
        if (!initialized) return;
        
        try {
            // Gerar um tom simples para feedback sonoro
            float sampleRate = 44100;
            int duration = 500; // 500ms
            int numSamples = (int) (sampleRate * duration / 1000);
            
            byte[] audioData = new byte[numSamples * 2];
            int frequency = soundType.equals("muted") ? 800 : 1200; // Frequências diferentes para mute/unmute
            
            for (int i = 0; i < numSamples; i++) {
                double angle = 2.0 * Math.PI * frequency * i / sampleRate;
                short sample = (short) (Math.sin(angle) * 32767 * 0.3); // Volume reduzido
                audioData[i * 2] = (byte) (sample & 0xFF);
                audioData[i * 2 + 1] = (byte) ((sample >> 8) & 0xFF);
            }
            
            AudioFormat format = new AudioFormat(sampleRate, 16, 1, true, false);
            AudioInputStream audioStream = new AudioInputStream(
                new ByteArrayInputStream(audioData), format, audioData.length / 2);
            
            Clip clip = AudioSystem.getClip();
            clip.open(audioStream);
            clip.start();
            
            // Aguardar o som terminar
            Thread.sleep(duration);
            clip.close();
            
        } catch (Exception e) {
            System.err.println("Erro ao reproduzir som no Windows: " + e.getMessage());
        }
    }

    @Override
    public boolean switchToHeadset() {
        try {
            // Usar PowerShell para alterar dispositivo de áudio no Windows
            String command = "powershell -Command \"$audio = Get-AudioDevice -Playback; " +
                           "$headset = Get-AudioDevice -Playback | Where-Object {$_.Name -like '*HyperX*' -or $_.Name -like '*Cloud Flight*'}; " +
                           "if ($headset) { Set-AudioDevice -ID $headset.ID }\"";
            
            Process process = Runtime.getRuntime().exec(command);
            int exitCode = process.waitFor();
            return exitCode == 0;
        } catch (Exception e) {
            System.err.println("Erro ao alternar para headset no Windows: " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean switchToSystem() {
        try {
            // Usar PowerShell para voltar ao dispositivo padrão
            String command = "powershell -Command \"$default = Get-AudioDevice -Playback | Where-Object {$_.Default -eq $true}; " +
                           "if ($default) { Set-AudioDevice -ID $default.ID }\"";
            
            Process process = Runtime.getRuntime().exec(command);
            int exitCode = process.waitFor();
            return exitCode == 0;
        } catch (Exception e) {
            System.err.println("Erro ao alternar para sistema no Windows: " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean isHeadsetAvailable() {
        try {
            String command = "powershell -Command \"Get-AudioDevice -Playback | Where-Object {$_.Name -like '*HyperX*' -or $_.Name -like '*Cloud Flight*'}\"";
            Process process = Runtime.getRuntime().exec(command);
            int exitCode = process.waitFor();
            return exitCode == 0;
        } catch (Exception e) {
            return false;
        }
    }
} 