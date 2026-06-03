package com.mycompany.crsproject.ui;

import javax.swing.*;
import java.awt.*;

public final class UiDialogs {

    private UiDialogs() {} // utility class

    public static void info(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Info", JOptionPane.INFORMATION_MESSAGE); // standard info popup
    }

    public static void warn(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Warning", JOptionPane.WARNING_MESSAGE); // standard warning popup
    }

    public static void error(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Error", JOptionPane.ERROR_MESSAGE); // standard error popup
    }

    public static void error(Component parent, String message, Throwable t) {
        // attach exception message as extra details (without dumping full stack trace into UI)
        String extra = (t == null || t.getMessage() == null) ? "" : ("\n\nDetails: " + t.getMessage());
        JOptionPane.showMessageDialog(parent, message + extra, "Error", JOptionPane.ERROR_MESSAGE);
    }

    public static boolean confirm(Component parent, String message) {
        int r = JOptionPane.showConfirmDialog(parent, message, "Confirm", JOptionPane.YES_NO_OPTION); // yes/no confirm dialog
        return r == JOptionPane.YES_OPTION;
    }
}
