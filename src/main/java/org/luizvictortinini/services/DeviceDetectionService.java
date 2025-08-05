package org.luizvictortinini.services;

import org.luizvictortinini.helper.DeviceFinder;
import org.luizvictortinini.models.HeadsetStatus;
import purejavahidapi.HidDevice;
import purejavahidapi.PureJavaHidApi;

import java.io.IOException;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class DeviceDetectionService {
    private final HeadsetStatus headsetStatus;
    private final AudioService audioService;
    private HidDevice hidDevice;
    private final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);
    private boolean isMonitoring = false;

    public DeviceDetectionService(HeadsetStatus headsetStatus, AudioService audioService) {
        this.headsetStatus = headsetStatus;
        this.audioService = audioService;
    }

    public void startMonitoring() {
        if (isMonitoring) return;
        
        isMonitoring = true;
        
        // Tentar conectar imediatamente
        tryConnect();
        
        // Agendar verificação periódica a cada 5 segundos
        scheduler.scheduleAtFixedRate(this::tryConnect, 5, 5, TimeUnit.SECONDS);
    }

    public void stopMonitoring() {
        isMonitoring = false;
        scheduler.shutdown();
        if (hidDevice != null) {
            try {
                hidDevice.close();
            } catch (IOException e) {
                System.err.println("Erro ao fechar dispositivo: " + e.getMessage());
            }
        }
    }

    private void tryConnect() {
        if (hidDevice != null && hidDevice.isOpen()) {
            return; // Já conectado
        }

        try {
            hidDevice = PureJavaHidApi.openDevice(DeviceFinder.findHeadsetInfo());
            if (hidDevice != null && hidDevice.isOpen()) {
                headsetStatus.setHeadsetConnected(true);
                headsetStatus.setHeadsetOn(true);
                System.out.println("Headset HyperX Cloud Flight detectado e conectado!");
                
                // Inicializar áudio se disponível
                audioService.initializeAudioDevices();
                
                // Se o headset estiver disponível como dispositivo de áudio, configurar
                if (audioService.isHeadsetAvailable()) {
                    audioService.switchToHeadsetAudio();
                }
            }
        } catch (IOException e) {
            // Dispositivo não encontrado ou erro de conexão
            if (headsetStatus.isHeadsetConnected()) {
                headsetStatus.setHeadsetConnected(false);
                headsetStatus.setHeadsetOn(false);
                System.out.println("Headset desconectado");
            }
        } catch (Exception e) {
            System.err.println("Erro ao tentar conectar com o headset: " + e.getMessage());
        }
    }

    public HidDevice getHidDevice() {
        return hidDevice;
    }

    public boolean isConnected() {
        return hidDevice != null && hidDevice.isOpen();
    }

    public void reconnect() {
        if (hidDevice != null) {
            try {
                hidDevice.close();
            } catch (IOException e) {
                System.err.println("Erro ao fechar dispositivo para reconexão: " + e.getMessage());
            }
        }
        hidDevice = null;
        tryConnect();
    }
} 