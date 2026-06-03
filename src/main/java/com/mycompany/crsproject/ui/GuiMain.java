package com.mycompany.crsproject.ui;

import com.mycompany.crsproject.CRSproject;

import javax.swing.*;

public class GuiMain {

    public static void main(String[] args) {

        try {
            CRSproject.main(new String[]{"seed"}); // ensure data is migrated/seeded before launching UI
        } catch (Exception e) {
            e.printStackTrace(); // keep startup failures visible in console for debugging
        }

        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); // use native OS look & feel
        } catch (Exception ignored) {}

        SwingUtilities.invokeLater(() -> {
            new LoginFrame().setVisible(true); // start from login screen
        });
    }
}
