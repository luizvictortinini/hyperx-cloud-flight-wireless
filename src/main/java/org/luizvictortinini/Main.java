package org.luizvictortinini;

import org.luizvictortinini.services.HidService;

public class Main {

    public static void main(String[] args) {
        HidService hidService = new HidService();
        
        // Adicionar shutdown hook para limpeza adequada
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            System.out.println("Encerrando driver HyperX Cloud Flight...");
            hidService.stop();
        }));
        
        try {
            hidService.run();
            
            // Manter a aplicação rodando
            while (true) {
                Thread.sleep(1000);
            }
        } catch (InterruptedException e) {
            System.out.println("Aplicação interrompida");
        } catch (Exception e) {
            System.err.println("Erro na aplicação: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
