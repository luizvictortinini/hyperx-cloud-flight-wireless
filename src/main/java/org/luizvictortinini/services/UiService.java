package org.luizvictortinini.services;


import org.luizvictortinini.helper.Constants;
import org.luizvictortinini.models.HeadsetStatus;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.io.IOException;
import java.net.URL;


public class UiService extends JFrame {

    private final HeadsetStatus headsetStatus;
    private final AudioService audioService;
    private final JFrame jFrame = new JFrame(Constants.HEADSET_NAME);
    private final JLabel lblHeadsetConnected = new JLabel();
    private final JLabel lblHeadsetOn = new JLabel();
    private final JLabel lblMicrophoneOpen = new JLabel();
    private final JLabel lblAudioOutput = new JLabel();
    private final JButton btnChangeOutput = new JButton();


    public UiService(HeadsetStatus headsetStatus, AudioService audioService) {
        this.headsetStatus = headsetStatus;
        this.audioService = audioService;
        buildScreen();
    }

    public void showMessage(String message, boolean showAnyway) {
        if (!showAnyway && !headsetStatus.isShowMessages()) {
            return;
        }
        String[] cmd = new String[]{"notify-send", Constants.HEADSET_NAME, message};
        try {
            Runtime.getRuntime().exec(cmd);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public void showMessage(String message) {
        showMessage(message, false);
    }


    private void buildScreen() {
        JPanel jPanel = new JPanel();
        BoxLayout boxlayout = new BoxLayout(jPanel, BoxLayout.Y_AXIS);
        jPanel.setLayout(boxlayout);
        jPanel.setBorder(new EmptyBorder(new Insets(30, 20, 30, 20)));
        jPanel.add(lblHeadsetConnected);
        jPanel.add(lblHeadsetOn);
        jPanel.add(lblMicrophoneOpen);
        jPanel.add(lblAudioOutput);
        jPanel.add(btnChangeOutput);
        
        // Configurar botão de alternância de saída de áudio
        btnChangeOutput.setText(Constants.BTN_CHANGE_OUTPUT_SOURCE);
        btnChangeOutput.addActionListener(e -> {
            audioService.toggleAudioOutput();
            loadScreenValues();
        });
        
        jFrame.setSize(350, 350);
        jFrame.setLocationRelativeTo(null);
        jFrame.setResizable(false);
        jFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        jFrame.add(jPanel);
        jFrame.setVisible(true);
        loadScreenValues();
    }

    public void loadScreenValues() {
        setLabel(lblHeadsetConnected, Constants.LBL_HEADSET_CONNECTED, headsetStatus.isHeadsetConnected());
        setLabel(lblHeadsetOn, Constants.LBL_HEADSET_ON, headsetStatus.isHeadsetOn());
        setLabel(lblMicrophoneOpen, Constants.LBL_MICROPHONE_OPEN, headsetStatus.isMicrophoneOpen());
        setLabel(lblAudioOutput, "Saída de Áudio:", audioService.isHeadsetOutput());
        lblAudioOutput.setText("Saída de Áudio: " + audioService.getCurrentOutputDevice().toUpperCase());
        
        URL url = UiService.class.getResource(getIcon());
        if (url != null) {
            ImageIcon icon = new ImageIcon(url);
            jFrame.setIconImage(icon.getImage());
        }
        
        // Atualizar estado do botão baseado na conectividade
        btnChangeOutput.setEnabled(headsetStatus.isHeadsetConnected());
    }

    private void setLabel(JLabel jLabel, String value, boolean isEnabled) {
        jLabel.setText(value + " " + String.valueOf(isEnabled).toUpperCase());
    }

    private String getIcon() {
        if (!headsetStatus.isHeadsetConnected()) {
            return Constants.ICON_BLACK;
        } else if (!headsetStatus.isHeadsetOn()) {
            return Constants.ICON_YELLOW;
        } else if (headsetStatus.isMicrophoneOpen()) {
            return Constants.ICON_BLUE;
        }
        return Constants.ICON_RED;
    }

}
