package com.mycompany.crsproject.ui.util;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.UIManager;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;

public final class UiTables {
    private UiTables() {} // utility class

    public static void applyStandard(JTable table) {
        table.setRowHeight(26); // consistent row height across the app
        table.setFillsViewportHeight(true); // nicer look when table has few rows
        table.setAutoCreateRowSorter(true); // enable default sorting by clicking headers

        table.setShowHorizontalLines(true);
        table.setShowVerticalLines(false);
        table.setIntercellSpacing(new Dimension(0, 0)); // remove gaps between cells for cleaner UI
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION); // keep selection logic simple

        JTableHeader header = table.getTableHeader();
        Font base = header.getFont();
        if (base != null) {
            header.setFont(base.deriveFont(Font.BOLD, base.getSize2D() + 1f)); // make header a bit more visible
        }
        header.setReorderingAllowed(false); // prevent users from dragging columns around

        // apply zebra striping renderer to common types
        table.setDefaultRenderer(Object.class, new ZebraRenderer());
        table.setDefaultRenderer(Number.class, new ZebraRenderer());
    }

    private static final class ZebraRenderer extends DefaultTableCellRenderer {
        @Override
        public java.awt.Component getTableCellRendererComponent(
                JTable table, Object value, boolean isSelected,
                boolean hasFocus, int row, int col
        ) {
            var c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, col);

            // only color stripes when the row isn't selected (so selection highlight stays clean)
            if (!isSelected) {
                Color base = table.getBackground();
                Color stripe = UIManager.getColor("Panel.background");
                if (stripe == null) stripe = new Color(245, 245, 245); // fallback if LAF doesn't provide it

                c.setBackground((row % 2 == 0) ? base : mix(base, stripe, 0.08f)); // light zebra effect
            }
            return c;
        }

        private static Color mix(Color a, Color b, float t) {
            // simple linear interpolation between two colors
            int r = (int) (a.getRed() * (1 - t) + b.getRed() * t);
            int g = (int) (a.getGreen() * (1 - t) + b.getGreen() * t);
            int bl = (int) (a.getBlue() * (1 - t) + b.getBlue() * t);
            return new Color(r, g, bl);
        }
    }
}
