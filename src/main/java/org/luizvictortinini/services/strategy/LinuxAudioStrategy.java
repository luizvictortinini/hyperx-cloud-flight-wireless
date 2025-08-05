package org.luizvictortinini.services.strategy;

import javax.sound.sampled.*;
import java.io.ByteArrayInputStream;

public class LinuxAudioStrategy implements AudioStrategy {
    private boolean initialized = false;

    @Override
    public void initialize() {
        try {
            // Verificar se o sistema de áudio está disponível
            AudioSystem.getMixerInfo();
            initialized = true;
        } catch (Exception e) {
            System.err.println("Erro ao inicializar sistema de áudio no Linux: " + e.getMessage());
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
            System.err.println("Erro ao reproduzir som no Linux: " + e.getMessage());
        }
    }

    @Override
    public boolean switchToHeadset() {
        try {
            // Usar pactl para alterar dispositivo de áudio no Linux
            String command = "pactl set-default-sink $(pactl list short sinks | grep -i 'hyperx\\|cloud\\|flight' | cut -f1 | head -1)";
            Process process = Runtime.getRuntime().exec(new String[]{"/bin/bash", "-c", command});
            int exitCode = process.waitFor();
            return exitCode == 0;
        } catch (Exception e) {
            System.err.println("Erro ao alternar para headset no Linux: " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean switchToSystem() {
        try {
            // Usar pactl para voltar ao dispositivo padrão
            String command = "pactl set-default-sink $(pactl list short sinks | grep -v -i 'hyperx\\|cloud\\|flight' | cut -f1 | head -1)";
            Process process = Runtime.getRuntime().exec(new String[]{"/bin/bash", "-c", command});
            int exitCode = process.waitFor();
            return exitCode == 0;
        } catch (Exception e) {
            System.err.println("Erro ao alternar para sistema no Linux: " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean isHeadsetAvailable() {
        try {
            String command = "pactl list short sinks | grep -i 'hyperx\\|cloud\\|flight'";
            Process process = Runtime.getRuntime().exec(new String[]{"/bin/bash", "-c", command});
            int exitCode = process.waitFor();
            return exitCode == 0;
        } catch (Exception e) {
            return false;
        }
    }
} 