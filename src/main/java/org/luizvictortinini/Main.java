package org.luizvictortinini;

import org.luizvictortinini.services.HidService;
import org.luizvictortinini.services.os.OperatingSystemFactory;
import org.luizvictortinini.services.os.OperatingSystemStrategy;

import javax.swing.*;

public class Main {

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            System.err.println("Erro ao definir o look and feel: " + e.getMessage());
        }
        HidService hidService = new HidService();
        hidService.run();
        Runtime.getRuntime().addShutdownHook(new Thread(hidService::stop));
    }
}
