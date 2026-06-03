package com.mycompany.crsproject.ui;

import com.mycompany.crsproject.util.EmailValidatorUtil;

import javax.swing.*;
import java.awt.*;

public final class UiValidators {

    private UiValidators() {} // utility class

    public static String requireText(Component parent, JTextField field, String label) {
        String v = field.getText() == null ? "" : field.getText().trim(); // normalize input
        if (v.isEmpty()) {
            UiDialogs.error(parent, label + " is required"); // block submission if missing
            field.requestFocus();
            return null;
        }
        return v;
    }

    public static String optionalText(JTextField field) {
        return field.getText() == null ? "" : field.getText().trim(); // null-safe optional field
    }

    public static Integer requireInt(Component parent, JTextField field, String label, int min) {
        String v = requireText(parent, field, label);
        if (v == null) return null;
        try {
            int n = Integer.parseInt(v);
            if (n < min) {
                UiDialogs.error(parent, label + " must be >= " + min); // enforce minimum constraint
                field.requestFocus();
                return null;
            }
            return n;
        } catch (NumberFormatException e) {
            UiDialogs.error(parent, label + " must be a number"); // simple numeric validation
            field.requestFocus();
            return null;
        }
    }

    public static Double requireDouble(Component parent, JTextField field, String label, double minExclusive, double maxInclusive) {
        String v = requireText(parent, field, label);
        if (v == null) return null;
        try {
            double n = Double.parseDouble(v);
            if (!(n > minExclusive && n <= maxInclusive)) {
                UiDialogs.error(parent, label + " must be > " + minExclusive + " and <= " + maxInclusive); // range check
                field.requestFocus();
                return null;
            }
            return n;
        } catch (NumberFormatException e) {
            UiDialogs.error(parent, label + " must be a number");
            field.requestFocus();
            return null;
        }
    }

    public static String optionalValidEmailOrBlank(Component parent, JTextField field, String label) {
        String e = optionalText(field);
        if (e.isEmpty()) return "";
        if (!EmailValidatorUtil.isValid(e)) {
            UiDialogs.error(parent, "Invalid " + label + " format"); // basic email validation hook
            field.requestFocus();
            return null;
        }
        return e;
    }

    public static String passwordFrom(Component parent, JPasswordField pf, String label, int minLen) {
        String pw = new String(pf.getPassword()); // read password chars into a string
        if (pw.trim().isEmpty()) {
            UiDialogs.error(parent, label + " is required");
            pf.requestFocus();
            return null;
        }
        if (pw.length() < minLen) {
            UiDialogs.error(parent, label + " must be at least " + minLen + " characters"); // minimal strength check
            pf.requestFocus();
            return null;
        }
        return pw;
    }
}
