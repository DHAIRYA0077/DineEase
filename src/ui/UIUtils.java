package ui;

import utils.AppConstants;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.*;

/**
 * Utility class for creating modern, consistent UI components in Java Swing.
 */
public class UIUtils {

    public static JButton createPrimaryButton(String text) {
        return createStyledButton(text, AppConstants.COLOR_PRIMARY, Color.WHITE, AppConstants.COLOR_PRIMARY_HOVER);
    }

    public static JButton createSuccessButton(String text) {
        return createStyledButton(text, AppConstants.COLOR_SUCCESS, Color.WHITE, new Color(5, 150, 105));
    }

    public static JButton createDangerButton(String text) {
        return createStyledButton(text, AppConstants.COLOR_DANGER, Color.WHITE, new Color(220, 38, 38));
    }

    public static JButton createWarningButton(String text) {
        return createStyledButton(text, AppConstants.COLOR_WARNING, Color.WHITE, new Color(217, 119, 6));
    }

    public static JButton createSecondaryButton(String text) {
        return createStyledButton(text, new Color(241, 245, 249), AppConstants.COLOR_TEXT_PRIMARY, new Color(226, 232, 240));
    }

    private static JButton createStyledButton(String text, Color bg, Color fg, Color hoverBg) {
        JButton btn = new JButton(text);
        btn.setFont(AppConstants.FONT_REGULAR_BOLD);
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setMargin(new Insets(8, 16, 8, 16));

        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btn.setBackground(hoverBg);
            }
            @Override
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btn.setBackground(bg);
            }
        });
        return btn;
    }

    public static JTextField createStyledTextField(int columns) {
        JTextField tf = new JTextField(columns);
        tf.setFont(AppConstants.FONT_REGULAR);
        tf.setBackground(Color.WHITE);
        tf.setForeground(AppConstants.COLOR_TEXT_PRIMARY);
        tf.setCaretColor(AppConstants.COLOR_PRIMARY);
        Border line = new LineBorder(AppConstants.COLOR_CARD_BORDER, 1, true);
        Border margin = new EmptyBorder(6, 10, 6, 10);
        tf.setBorder(new CompoundBorder(line, margin));
        return tf;
    }

    public static <T> JComboBox<T> createStyledComboBox(T[] items) {
        JComboBox<T> cb = new JComboBox<>(items);
        cb.setFont(AppConstants.FONT_REGULAR);
        cb.setBackground(Color.WHITE);
        cb.setForeground(AppConstants.COLOR_TEXT_PRIMARY);
        cb.setBorder(new LineBorder(AppConstants.COLOR_CARD_BORDER, 1));
        return cb;
    }

    public static void styleTable(JTable table) {
        table.setRowHeight(36);
        table.setFont(AppConstants.FONT_REGULAR);
        table.setGridColor(new Color(241, 245, 249));
        table.setShowVerticalLines(false);
        table.setSelectionBackground(new Color(224, 231, 255));
        table.setSelectionForeground(AppConstants.COLOR_TEXT_PRIMARY);

        JTableHeader header = table.getTableHeader();
        header.setFont(AppConstants.FONT_REGULAR_BOLD);
        header.setBackground(new Color(241, 245, 249));
        header.setForeground(AppConstants.COLOR_TEXT_PRIMARY);
        header.setPreferredSize(new Dimension(header.getWidth(), 38));
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, AppConstants.COLOR_CARD_BORDER));

        // Default cell padding
        DefaultTableCellRenderer renderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                if (!isSelected) {
                    c.setBackground(row % 2 == 0 ? Color.WHITE : new Color(248, 250, 252));
                }
                setBorder(new EmptyBorder(0, 10, 0, 10));
                return c;
            }
        };
        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(renderer);
        }
    }

    public static JPanel createCardPanel() {
        JPanel panel = new JPanel();
        panel.setBackground(AppConstants.COLOR_CARD_BG);
        panel.setBorder(new CompoundBorder(
                new LineBorder(AppConstants.COLOR_CARD_BORDER, 1, true),
                new EmptyBorder(16, 16, 16, 16)
        ));
        return panel;
    }

    public static JPanel createMetricCard(String title, String value, Color accentColor, String footerText) {
        JPanel card = createCardPanel();
        card.setLayout(new BorderLayout(5, 8));

        // Left accent stripe
        card.setBorder(new CompoundBorder(
                BorderFactory.createMatteBorder(0, 4, 0, 0, accentColor),
                new CompoundBorder(
                        new LineBorder(AppConstants.COLOR_CARD_BORDER, 1, true),
                        new EmptyBorder(12, 16, 12, 16)
                )
        ));

        JLabel lblTitle = new JLabel(title.toUpperCase());
        lblTitle.setFont(AppConstants.FONT_SMALL);
        lblTitle.setForeground(AppConstants.COLOR_TEXT_MUTED);

        JLabel lblValue = new JLabel(value);
        lblValue.setFont(AppConstants.FONT_CARD_METRIC);
        lblValue.setForeground(AppConstants.COLOR_TEXT_PRIMARY);

        JLabel lblFooter = new JLabel(footerText);
        lblFooter.setFont(AppConstants.FONT_SMALL);
        lblFooter.setForeground(AppConstants.COLOR_TEXT_MUTED);

        card.add(lblTitle, BorderLayout.NORTH);
        card.add(lblValue, BorderLayout.CENTER);
        card.add(lblFooter, BorderLayout.SOUTH);

        return card;
    }

    public static void showSuccess(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Success", JOptionPane.INFORMATION_MESSAGE);
    }

    public static void showError(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    public static void showWarning(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Warning", JOptionPane.WARNING_MESSAGE);
    }
}
