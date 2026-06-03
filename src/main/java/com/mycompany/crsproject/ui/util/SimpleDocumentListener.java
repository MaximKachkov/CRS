package com.mycompany.crsproject.ui.util;

import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

@FunctionalInterface
public interface SimpleDocumentListener extends DocumentListener {
    void update(DocumentEvent e); // single hook so we can write lambda-based listeners easily

    @Override default void insertUpdate(DocumentEvent e) { update(e); }  // treat insert as "update"
    @Override default void removeUpdate(DocumentEvent e) { update(e); }  // treat remove as "update"
    @Override default void changedUpdate(DocumentEvent e) { update(e); } // treat style/attr change as "update"
}
