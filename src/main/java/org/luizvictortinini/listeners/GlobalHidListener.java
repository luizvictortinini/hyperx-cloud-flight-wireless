package org.luizvictortinini.listeners;

import org.luizvictortinini.helper.EventEnum;
import org.luizvictortinini.models.Event;
import org.luizvictortinini.models.HeadsetStatus;
import org.luizvictortinini.services.AudioService;
import org.luizvictortinini.services.UiService;
import purejavahidapi.DeviceRemovalListener;
import purejavahidapi.HidDevice;
import purejavahidapi.InputReportListener;

public class GlobalHidListener implements InputReportListener, DeviceRemovalListener {

    private final HeadsetStatus headsetStatus;
    private final UiService uiService;
    private final AudioService audioService;

    public GlobalHidListener(HeadsetStatus headsetStatus, AudioService audioService) {
        this.headsetStatus = headsetStatus;
        this.audioService = audioService;
        this.uiService = new UiService(headsetStatus, audioService);
    }

    @Override
    public void onDeviceRemoval(HidDevice hidDevice) {
        headsetStatus.setHeadsetConnected(false);
        headsetStatus.setHeadsetOn(false);
        uiService.showMessage(EventEnum.HEADSET_DISCONNECTED.getMessage(), true);
        uiService.loadScreenValues();
        System.out.println("Headset removido fisicamente do sistema");
    }

    @Override
    public void onInputReport(HidDevice hidDevice, byte b, byte[] bytes, int i) {
        try {
            Event event = new Event(b, bytes, i);
            setHeadsetConnectedAndOn(event);
            EventEnum eventEnum = EventEnum.getEventEnum(event);
            
            switch (eventEnum) {
                case HEADSET_ON -> headsetOn();
                case HEADSET_OFF -> headsetOff();
                case MIC_OPEN -> micOpen();
                case MIC_CLOSED -> micClosed();
            }
            
            uiService.loadScreenValues();
        } catch (Exception e) {
            System.err.println("Erro ao processar evento do headset: " + e.getMessage());
        }
    }

    private void setHeadsetConnectedAndOn(Event event) {
        if (!EventEnum.HEADSET_OFF.getValue().equals(event.getCode())) {
            headsetStatus.setHeadsetConnected(true);
            headsetStatus.setHeadsetOn(true);
        }
    }

    private void micOpen() {
        headsetStatus.setMicrophoneOpen(true);
        uiService.showMessage(EventEnum.MIC_OPEN.getMessage());
        audioService.playUnmuteSound();
        System.out.println("Microfone aberto - Som de confirmação reproduzido");
    }

    private void micClosed() {
        headsetStatus.setMicrophoneOpen(false);
        uiService.showMessage(EventEnum.MIC_CLOSED.getMessage());
        audioService.playMuteSound();
        System.out.println("Microfone mutado - Som de confirmação reproduzido");
    }

    private void headsetOn() {
        headsetStatus.setHeadsetOn(true);
        uiService.showMessage(EventEnum.HEADSET_ON.getMessage());
        System.out.println("Headset ligado");
    }

    private void headsetOff() {
        headsetStatus.setHeadsetOn(false);
        uiService.showMessage(EventEnum.HEADSET_OFF.getMessage());
        System.out.println("Headset desligado");
    }
}
