package org.luizvictortinini.services;

import org.luizvictortinini.helper.DeviceFinder;
import org.luizvictortinini.models.HeadsetStatus;
import purejavahidapi.HidDevice;
import purejavahidapi.PureJavaHidApi;

import java.io.IOException;
import java.util.Optional;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.logging.Level;
import java.util.logging.Logger;

public class DeviceDetectionService {
    private static final Logger LOGGER = Logger.getLogger(DeviceDetectionService.class.getName());
    private final HeadsetStatus headsetStatus;
    private final AudioService audioService;
    private HidDevice hidDevice;
    private final ScheduledExecutorService scheduler;
    private volatile boolean isMonitoring = false;

    public DeviceDetectionService(HeadsetStatus headsetStatus, AudioService audioService) {
        this.headsetStatus = headsetStatus;
        this.audioService = audioService;
        this.scheduler = Executors.newSingleThreadScheduledExecutor();
    }

    public synchronized void startMonitoring() {
        if (isMonitoring) return;
        isMonitoring = true;
        // Check immediately
        scheduler.submit(this::tryConnect);
        // Schedule periodic check every 5 seconds
        scheduler.scheduleAtFixedRate(this::tryConnect, 5, 5, TimeUnit.SECONDS);
    }

    public synchronized void stopMonitoring() {
        if (!isMonitoring) return;
        isMonitoring = false;
        scheduler.shutdownNow();
        if (hidDevice != null) {
            hidDevice.close();
            hidDevice = null;
        }
    }

    private void tryConnect() {
        try {
            Optional.ofNullable(DeviceFinder.findHeadsetInfo()).ifPresentOrElse(info -> {
                if (hidDevice != null) {
                    // Já está aberto (considera conectado)
                    return;
                }
                // Fechar anterior se houver
                closeCurrentDevice();
                // Tentar abrir
                try {
                    HidDevice device = PureJavaHidApi.openDevice(info);
                    if (device != null) {
                        hidDevice = device;
                        headsetStatus.setHeadsetConnected(true);
                        headsetStatus.setHeadsetOn(true);
                        LOGGER.info("Headset HyperX Cloud Flight detectado e conectado!");
                        audioService.initializeAudioDevices();
                        if (audioService.isHeadsetAvailable()) {
                            audioService.switchToHeadsetAudio();
                        }
                    }
                } catch (IOException e) {
                    LOGGER.log(Level.WARNING, "Erro ao abrir dispositivo HID: {0}", e.getMessage());
                }
            }, this::handleDisconnected);
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Erro ao tentar conectar com o headset", e);
        }
    }

    private void handleDisconnected() {
        if (headsetStatus.isHeadsetConnected()) {
            headsetStatus.setHeadsetConnected(false);
            headsetStatus.setHeadsetOn(false);
            LOGGER.info("Headset desconectado");
        }
        closeCurrentDevice();
    }

    private void closeCurrentDevice() {
        if (hidDevice != null) {
            hidDevice.close();
            hidDevice = null;
        }
    }
}
