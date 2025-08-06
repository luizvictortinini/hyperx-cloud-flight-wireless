package org.luizvictortinini.helper;

import org.luizvictortinini.models.Event;

public enum EventEnum {
    MIC_OPEN("101 1 0", Constants.MSG_MIC_UNMUTED),
    MIC_CLOSED("101 1 4", Constants.MSG_MIC_MUTED),
    HEADSET_ON("100 1 1", Constants.MSG_HEADSET_ON),
    HEADSET_OFF("100 1 3", Constants.MSG_HEADSET_OFF),
    VOLUME_UP("1 4 1000", "Volume aumentado"), //0x01
    HEADSET_DOWN("1 4 2000", "Volume diminuído"), //0x02
    HEADSET_DISCONNECTED("XXXX", Constants.MSG_HEADSET_DISCONNECTED),
    HEADSET_CONNECTED("CONN", Constants.MSG_HEADSET_CONNECTED),
    NEW_EVENT("", "Novo evento:"),
    BATTERY_STATUS("1 4 0000", "Status da bateria:");


    private final String value;
    private final String message;

    EventEnum(String value, String message) {
        this.value = value;
        this.message = message;
    }

    public static EventEnum getEventEnum(Event event) {
        for (EventEnum i : EventEnum.values()) {
            if (i.value.equals(event.getCode())) {
                return i;
            }
        }
        return EventEnum.NEW_EVENT;
    }

    public String getValue() {
        return value;
    }

    public String getMessage() {
        return message;
    }
}
