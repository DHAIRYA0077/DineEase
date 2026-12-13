package ui;

import utils.AppConstants;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.print.PrinterException;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;

/**
 * Printable Receipt Dialog for customer bills.
 * Provides live receipt preview, system printing, and file export.
 */
public class ReceiptDialog extends JDialog {
    private final String receiptText;

    public ReceiptDialog(Frame parent, String receiptText, String billNumber) {
        super(parent, "Receipt - " + billNumber, true);
        this.receiptText = receiptText;

        setSize(520, 680);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout());
        getContentPane().setBackground(AppConstants.COLOR_BACKGROUND);

        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(AppConstants.COLOR_CARD_BG);
        headerPanel.setBorder(new EmptyBorder(16, 20, 16, 20));

        JLabel titleLabel = new JLabel("Official Dining Receipt");
        titleLabel.setFont(AppConstants.FONT_TITLE);
        titleLabel.setForeground(AppConstants.COLOR_TEXT_PRIMARY);

        JLabel subLabel = new JLabel("Invoice #" + billNumber);
        subLabel.setFont(AppConstants.FONT_SMALL);
        subLabel.setForeground(AppConstants.COLOR_TEXT_MUTED);

        headerPanel.add(titleLabel, BorderLayout.NORTH);
        headerPanel.add(subLabel, BorderLayout.SOUTH);
        add(headerPanel, BorderLayout.NORTH);

        // Receipt Content Area
        JTextArea textArea = new JTextArea(receiptText);
        textArea.setFont(AppConstants.FONT_RECEIPT);
        textArea.setEditable(false);
        textArea.setBackground(Color.WHITE);
        textArea.setForeground(Color.BLACK);
        textArea.setMargin(new Insets(15, 20, 15, 20));

        JScrollPane scrollPane = new JScrollPane(textArea);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        add(scrollPane, BorderLayout.CENTER);

        // Bottom Action Bar
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 16));
        buttonPanel.setBackground(AppConstants.COLOR_CARD_BG);

        JButton printBtn = UIUtils.createPrimaryButton("Print Receipt");
        JButton saveBtn = UIUtils.createSuccessButton("Save As File");
        JButton closeBtn = UIUtils.createSecondaryButton("Close");

        printBtn.addActionListener(e -> {
            try {
                boolean complete = textArea.print();
                if (complete) {
                    UIUtils.showSuccess(this, "Receipt sent to printer successfully.");
                }
            } catch (PrinterException ex) {
                UIUtils.showError(this, "Printing failed: " + ex.getMessage());
            }
        });

        saveBtn.addActionListener(e -> {
            JFileChooser fileChooser = new JFileChooser();
            fileChooser.setSelectedFile(new File(billNumber + ".txt"));
            int userSelection = fileChooser.showSaveDialog(this);
            if (userSelection == JFileChooser.APPROVE_OPTION) {
                File fileToSave = fileChooser.getSelectedFile();
                try (FileWriter fw = new FileWriter(fileToSave)) {
                    fw.write(receiptText);
                    UIUtils.showSuccess(this, "Receipt saved successfully to " + fileToSave.getName());
                } catch (IOException ex) {
                    UIUtils.showError(this, "Failed to save file: " + ex.getMessage());
                }
            }
        });

        closeBtn.addActionListener(e -> dispose());

        buttonPanel.add(saveBtn);
        buttonPanel.add(printBtn);
        buttonPanel.add(closeBtn);
        add(buttonPanel, BorderLayout.SOUTH);
    }
}
