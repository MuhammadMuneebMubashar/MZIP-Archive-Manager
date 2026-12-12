package ui;

import service.*;
import ui.components.DropZone;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;

public class CompressPanel extends JPanel {

    private final ArchieveService archiveService;

    private final JTextField sourceField = new JTextField();
    private final JTextField outputField = new JTextField();

    private final JLabel statusLabel = new JLabel("Ready");
    private final JLabel resultLabel = new JLabel(
            "Your compression results will appear here."
    );

    private final JProgressBar progressBar = new JProgressBar(0, 100);
    private final JButton compressButton = new JButton("Start compression");

    public CompressPanel(ArchieveService archiveService) {

        this.archiveService = archiveService;

        setLayout(new BorderLayout());
        setBackground(new Color(246, 248, 251));
        setBorder(new EmptyBorder(35, 40, 35, 40));

        add(createHeader(), BorderLayout.NORTH);
        add(createContent(), BorderLayout.CENTER);

        progressBar.setStringPainted(true);
        progressBar.setForeground(new Color(45, 115, 85));

        compressButton.addActionListener(e -> startCompression());
    }

    private JPanel createHeader() {

        JPanel panel = new JPanel();
        panel.setOpaque(false);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("Compress folder");
        title.setFont(new Font("Segoe UI", Font.BOLD, 27));
        title.setForeground(new Color(40, 50, 65));

        JLabel subtitle = new JLabel(
                "Create a compressed MZip archive from your folder."
        );
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subtitle.setForeground(new Color(115, 125, 140));

        panel.add(title);
        panel.add(Box.createVerticalStrut(7));
        panel.add(subtitle);
        panel.add(Box.createVerticalStrut(25));

        return panel;
    }

    private JPanel createContent() {

        JPanel panel = new JPanel();
        panel.setOpaque(false);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        DropZone dropZone = new DropZone(
                "Drop a folder here",
                "Or browse to select a folder",
                true,
                this::selectSource
        );

        dropZone.setMaximumSize(new Dimension(Integer.MAX_VALUE, 165));

        panel.add(dropZone);
        panel.add(Box.createVerticalStrut(22));

        panel.add(createPathRow(
                "Selected folder",
                sourceField,
                this::browseFolder
        ));

        panel.add(Box.createVerticalStrut(15));

        panel.add(createPathRow(
                "Save archive as",
                outputField,
                this::browseOutput
        ));

        panel.add(Box.createVerticalStrut(25));

        JLabel progressTitle = new JLabel("Progress");
        progressTitle.setFont(new Font("Segoe UI", Font.BOLD, 14));

        statusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        statusLabel.setForeground(new Color(115, 125, 140));

        panel.add(progressTitle);
        panel.add(Box.createVerticalStrut(8));
        panel.add(progressBar);
        panel.add(Box.createVerticalStrut(6));
        panel.add(statusLabel);
        panel.add(Box.createVerticalStrut(25));

        panel.add(createResultPanel());
        panel.add(Box.createVerticalStrut(22));

        compressButton.setFont(new Font("Segoe UI", Font.BOLD, 13));
        compressButton.setForeground(Color.WHITE);
        compressButton.setBackground(new Color(45, 93, 145));
        compressButton.setFocusPainted(false);
        compressButton.setBorder(new EmptyBorder(13, 25, 13, 25));
        compressButton.setCursor(Cursor.getPredefinedCursor(
                Cursor.HAND_CURSOR
        ));
        compressButton.setAlignmentX(Component.LEFT_ALIGNMENT);

        panel.add(compressButton);

        return panel;
    }

    private JPanel createPathRow(
            String labelText,
            JTextField field,
            Runnable browseAction
    ) {

        JPanel row = new JPanel(new BorderLayout(12, 5));
        row.setOpaque(false);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 65));

        JPanel left = new JPanel();
        left.setOpaque(false);
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));

        JLabel label = new JLabel(labelText);
        label.setFont(new Font("Segoe UI", Font.BOLD, 12));

        field.setEditable(false);
        field.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        field.setBackground(Color.WHITE);

        left.add(label);
        left.add(Box.createVerticalStrut(7));
        left.add(field);

        JButton browse = new JButton("Browse");
        browse.addActionListener(e -> browseAction.run());

        row.add(left, BorderLayout.CENTER);
        row.add(browse, BorderLayout.EAST);

        return row;
    }

    private JPanel createResultPanel() {

        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(225, 230, 237)),
                new EmptyBorder(15, 17, 15, 17)
        ));

        JLabel heading = new JLabel("Compression summary");
        heading.setFont(new Font("Segoe UI", Font.BOLD, 14));

        resultLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        resultLabel.setForeground(new Color(90, 100, 115));

        JPanel content = new JPanel();
        content.setOpaque(false);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));

        content.add(heading);
        content.add(Box.createVerticalStrut(8));
        content.add(resultLabel);

        panel.add(content, BorderLayout.CENTER);

        return panel;
    }

    private void browseFolder() {

        JFileChooser chooser = new JFileChooser();
        chooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);

        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            selectSource(chooser.getSelectedFile());
        }
    }

    private void browseOutput() {

        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Save MZip archive");
        chooser.setSelectedFile(new File("archive.mzip"));

        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {

            File selected = chooser.getSelectedFile();

            if (!selected.getName().toLowerCase().endsWith(".mzip")) {
                selected = new File(selected.getAbsolutePath() + ".mzip");
            }

            outputField.setText(selected.getAbsolutePath());
        }
    }

    private void selectSource(File folder) {

        if (!folder.isDirectory()) {
            return;
        }

        sourceField.setText(folder.getAbsolutePath());

        File parent = folder.getAbsoluteFile().getParentFile();

        if (parent != null) {
            outputField.setText(
                    new File(parent, folder.getName() + ".mzip").getAbsolutePath()
            );
        }

        resultLabel.setText("Ready to compress.");
        progressBar.setValue(0);
        statusLabel.setText("Ready");
    }

    private void startCompression() {

        if (sourceField.getText().isBlank()
                || outputField.getText().isBlank()) {
            showError("Select a source folder and output location first.");
            return;
        }

        Path source = Path.of(sourceField.getText());
        Path output = Path.of(outputField.getText());

        if (!Files.isDirectory(source)) {
            showError("The selected source folder does not exist.");
            return;
        }

        if (Files.exists(output)) {

            int choice = JOptionPane.showConfirmDialog(
                    this,
                    "This archive already exists. Replace it?",
                    "Confirm overwrite",
                    JOptionPane.YES_NO_OPTION
            );

            if (choice != JOptionPane.YES_OPTION) {
                return;
            }
        }

        compressButton.setEnabled(false);
        progressBar.setValue(0);
        statusLabel.setText("Starting compression...");
        resultLabel.setText("Compression is running...");

        SwingWorker<CompressionResult, Void> worker = new SwingWorker<>() {

            @Override
            protected CompressionResult doInBackground() throws Exception {

                return archiveService.compress(
                        source,
                        output,
                        (percentage, task) -> SwingUtilities.invokeLater(() -> {
                            progressBar.setValue(
                                    Math.max(0, Math.min(100, percentage))
                            );
                            statusLabel.setText(task);
                        })
                );
            }

            @Override
            protected void done() {

                compressButton.setEnabled(true);

                try {

                    CompressionResult result = get();

                    progressBar.setValue(100);
                    statusLabel.setText("Compression completed.");

                    String spaceResult;

                    if (result.savedBytes() >= 0) {
                        spaceResult = formatBytes(result.savedBytes())
                                + " saved ("
                                + String.format(
                                "%.2f",
                                result.savedPercentage()
                        )
                                + "%)";
                    } else {
                        spaceResult = formatBytes(-result.savedBytes())
                                + " larger than original";
                    }

                    resultLabel.setText(
                            "<html>"
                                    + "Original size: "
                                    + formatBytes(result.originalSize())
                                    + "<br>Archive size: "
                                    + formatBytes(result.compressedSize())
                                    + "<br>Space: " + spaceResult
                                    + "<br>Files processed: "
                                    + result.filesProcessed()
                                    + "<br>Compression ratio: "
                                    + String.format(
                                    "%.2f:1",
                                    result.compressionRatio()
                            )
                                    + "<br>Time: "
                                    + result.elapsedMillis() + " ms"
                                    + "</html>"
                    );

                    JOptionPane.showMessageDialog(
                            CompressPanel.this,
                            "Archive created successfully:\n"
                                    + result.archivePath(),
                            "Compression complete",
                            JOptionPane.INFORMATION_MESSAGE
                    );

                } catch (Exception ex) {

                    statusLabel.setText("Compression failed.");
                    resultLabel.setText("Could not complete compression.");

                    showError(getErrorMessage(ex));
                }
            }
        };

        worker.execute();
    }

    private String formatBytes(long bytes) {

        if (bytes < 1024) {
            return bytes + " B";
        }

        String[] units = {"KB", "MB", "GB", "TB"};

        double size = bytes;
        int unit = -1;

        do {
            size /= 1024;
            unit++;
        } while (size >= 1024 && unit < units.length - 1);

        return String.format("%.2f %s", size, units[unit]);
    }

    private String getErrorMessage(Exception ex) {

        Throwable cause = ex.getCause();

        if (cause != null && cause.getMessage() != null) {
            return cause.getMessage();
        }

        return ex.getMessage() == null
                ? "An unexpected error occurred."
                : ex.getMessage();
    }

    private void showError(String message) {

        JOptionPane.showMessageDialog(
                this,
                message,
                "MZip",
                JOptionPane.ERROR_MESSAGE
        );
    }
}