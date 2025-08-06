package org.luizvictortinini.services.os;


public class OperatingSystemFactory {


    public static OperatingSystemStrategy getStrategy() {
        String osName = System.getProperty("os.name").toLowerCase();
        
        if (osName.contains("windows")) {
            return new WindowsStrategy();
        } else if (osName.contains("linux")) {
            return new LinuxStrategy();
        } else {
            throw new UnsupportedOperationException("Sistema operacional não suportado: " + osName);
        }
    }
}