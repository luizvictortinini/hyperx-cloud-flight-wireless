package org.luizvictortinini.services;

import org.luizvictortinini.helper.Constants;
import org.luizvictortinini.helper.DeviceFinder;
import org.luizvictortinini.helper.EventEnum;
import org.luizvictortinini.listeners.GlobalHidListener;
import org.luizvictortinini.services.os.OperatingSystemFactory;
import org.luizvictortinini.services.os.OperatingSystemStrategy;
import purejavahidapi.HidDevice;
import purejavahidapi.HidDeviceInfo;
import purejavahidapi.PureJavaHidApi;

import java.io.IOException;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;


public class HidService {

    private final GlobalHidListener globalHidListener;
    private final OperatingSystemStrategy osStrategy;
    private HidDevice hidDevice;
    private final ScheduledExecutorService scheduler;
    private boolean isRunning = false;
    
    public HidService() {
        this.globalHidListener = new GlobalHidListener();
        this.osStrategy = OperatingSystemFactory.getStrategy();
        this.scheduler = Executors.newScheduledThreadPool(1);
    }

    public void run() {
        connectToHeadset();
        startReconnectionScheduler();
        isRunning = true;
    }
    
    private void connectToHeadset() {
        try {
            HidDeviceInfo headsetInfo = DeviceFinder.findHeadsetInfo();
            if (headsetInfo != null) {
                hidDevice = PureJavaHidApi.openDevice(headsetInfo);
                hidDevice.setInputReportListener(globalHidListener);
                hidDevice.setDeviceRemovalListener(globalHidListener);
                System.out.println("Fone conectado: " + headsetInfo.getProductString());
            } else {
                System.out.println("Fone não encontrado. Aguardando conexão...");
            }
        } catch (IOException e) {
            System.err.println("Erro ao conectar ao fone: " + e.getMessage());
        }
    }
    
    private void startReconnectionScheduler() {
        scheduler.scheduleAtFixedRate(() -> {
            if (hidDevice == null) {
                connectToHeadset();
            }
        }, 5, 5, TimeUnit.SECONDS);
    }
    
    public void stop() {
        isRunning = false;
        if (hidDevice != null) {
            hidDevice.close();
        }
        scheduler.shutdown();
    }
}







