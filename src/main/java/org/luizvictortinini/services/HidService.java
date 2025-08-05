package org.luizvictortinini.services;

import org.luizvictortinini.helper.DeviceFinder;
import org.luizvictortinini.listeners.GlobalHidListener;
import org.luizvictortinini.models.HeadsetStatus;
import purejavahidapi.HidDevice;
import purejavahidapi.PureJavaHidApi;

import java.io.IOException;


public class HidService {

    private final HeadsetStatus headsetStatus;
    private final AudioService audioService;
    private final DeviceDetectionService deviceDetectionService;
    private HidDevice hidDevice;

    public HidService() {
        this.headsetStatus = new HeadsetStatus();
        this.audioService = new AudioService();
        this.deviceDetectionService = new DeviceDetectionService(headsetStatus, audioService);
    }

    public void run() {
        try {
            // Inicializar serviços
            audioService.initializeAudioDevices();
            deviceDetectionService.startMonitoring();
            
            // Tentar conectar inicialmente
            connectToDevice();
            
            System.out.println("Driver HyperX Cloud Flight iniciado com sucesso!");
            System.out.println("Aguardando conexão do headset...");
            
        } catch (Exception e) {
            System.err.println("Erro ao inicializar o driver: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void connectToDevice() {
        try {
            hidDevice = PureJavaHidApi.openDevice(DeviceFinder.findHeadsetInfo());
            if (hidDevice != null && hidDevice.isOpen()) {
                final GlobalHidListener globalHidListener = new GlobalHidListener(headsetStatus, audioService);
                hidDevice.setInputReportListener(globalHidListener);
                hidDevice.setDeviceRemovalListener(globalHidListener);
                
                headsetStatus.setHeadsetConnected(true);
                headsetStatus.setHeadsetOn(true);
                
                System.out.println("Headset HyperX Cloud Flight conectado!");
                
                // Configurar áudio se disponível
                if (audioService.isHeadsetAvailable()) {
                    audioService.switchToHeadsetAudio();
                }
            }
        } catch (IOException e) {
            System.out.println("Headset não encontrado. Aguardando conexão...");
        } catch (Exception e) {
            System.err.println("Erro ao conectar com o headset: " + e.getMessage());
        }
    }

    public void stop() {
        deviceDetectionService.stopMonitoring();
        if (hidDevice != null) {
            try {
                hidDevice.close();
            } catch (IOException e) {
                System.err.println("Erro ao fechar dispositivo: " + e.getMessage());
            }
        }
    }
}







