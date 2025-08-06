package org.luizvictortinini.services;

import org.luizvictortinini.services.os.OperatingSystemFactory;
import org.luizvictortinini.services.os.OperatingSystemStrategy;

/**
 * Serviço para gerenciar a reprodução de sons de feedback
 */
public class SoundService {

    private static final String MUTED_SOUND = "muted.wav";
    private static final String UNMUTED_SOUND = "unmuted.wav";
    
    private final OperatingSystemStrategy osStrategy;
    
    public SoundService() {
        this.osStrategy = OperatingSystemFactory.getStrategy();
    }

    public void playMutedSound() {
        osStrategy.playSound(MUTED_SOUND);
    }
    

    public void playUnmutedSound() {
        osStrategy.playSound(UNMUTED_SOUND);
    }
}