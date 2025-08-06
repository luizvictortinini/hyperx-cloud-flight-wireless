package org.luizvictortinini.services;

import org.luizvictortinini.helper.Constants;
import org.luizvictortinini.models.HeadsetStatus;
import org.luizvictortinini.services.os.OperatingSystemFactory;
import org.luizvictortinini.services.os.OperatingSystemStrategy;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.net.URL;


public class UiService extends JFrame {

    private final HeadsetStatus headsetStatus;
    private final JFrame jFrame = new JFrame(Constants.HEADSET_NAME);
    private final JLabel lblHeadsetConnected = new JLabel();
    private final JLabel lblHeadsetOn = new JLabel();
    private final JLabel lblMicrophoneOpen = new JLabel();
    private final JLabel lblCurrentAudioOutput = new JLabel();
    private final JButton btnChangeOutput = new JButton(Constants.BTN_CHANGE_OUTPUT_SOURCE);
    private final OperatingSystemStrategy osStrategy;
    private final SoundService soundService;
    private boolean usingHeadset = true;


    public UiService(HeadsetStatus headsetStatus) {
        this.headsetStatus = headsetStatus;
        this.osStrategy = OperatingSystemFactory.getStrategy();
        this.soundService = new SoundService();
        buildScreen();
    }

    public void showMessage(String message, boolean showAnyway) {
        if (!showAnyway && !headsetStatus.isShowMessages()) {
            return;
        }
        osStrategy.showNotification(Constants.HEADSET_NAME, message);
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
        jPanel.add(lblCurrentAudioOutput);
        jPanel.add(Box.createRigidArea(new Dimension(0, 20))); // Espaçamento
        jPanel.add(btnChangeOutput);

        btnChangeOutput.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                toggleAudioOutput();
            }
        });

        jFrame.setSize(350, 350);
        jFrame.setLocationRelativeTo(null);
        jFrame.setResizable(false);
        jFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        jFrame.add(jPanel);
        jFrame.setVisible(true);
        loadScreenValues();
    }
    
    private void toggleAudioOutput() {
        if (osStrategy.toggleAudioOutput()) {
            usingHeadset = !usingHeadset;
            showMessage(Constants.MSG_AUDIO_OUTPUT_CHANGED);
            updateAudioOutputLabel();
        }
    }

    public void loadScreenValues() {
        setLabel(lblHeadsetConnected, Constants.LBL_HEADSET_CONNECTED, headsetStatus.isHeadsetConnected());
        setLabel(lblHeadsetOn, Constants.LBL_HEADSET_ON, headsetStatus.isHeadsetOn());
        setLabel(lblMicrophoneOpen, Constants.LBL_MICROPHONE_OPEN, headsetStatus.isMicrophoneOpen());
        updateAudioOutputLabel();

        URL url = UiService.class.getResource(getIcon());
        if (url != null) {
            ImageIcon icon = new ImageIcon(url);
            jFrame.setIconImage(icon.getImage());
        }
        btnChangeOutput.setEnabled(headsetStatus.isHeadsetConnected() && headsetStatus.isHeadsetOn());
    }
    
    private void updateAudioOutputLabel() {
        String outputDevice = usingHeadset ? Constants.HEADSET_NAME : "Sistema";
        lblCurrentAudioOutput.setText(Constants.LBL_CURRENT_AUDIO_OUTPUT + " " + outputDevice);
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
