package ui;

import service.*;
import ui.components.DropZone;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;

public class ExtractPanel extends JPanel {

    private final ArchieveService archiveService;

    private final JTextField archiveField = new JTextField();
    private final JTextField destinationField = new JTextField();

    private final JLabel statusLabel = new JLabel("Ready");
    private final JProgressBar progressBar = new JProgressBar(0, 100);

    private final JButton extractButton = new JButton("Extract archive");

    public ExtractPanel(ArchieveService archiveService) {

        this.archiveService = archiveService;

        setLayout(new BorderLayout());
        setBackground(new Color(246, 248, 251));
        setBorder(new EmptyBorder(35, 40, 35, 40));

        add(createHeader(), BorderLayout.NORTH);
        add(createContent(), BorderLayout.CENTER);

        progressBar.setStringPainted(true);
        progressBar.setForeground(new Color(45, 115, 85));

        extractButton.addActionListener(e -> startExtraction());
    }

    private JPanel createHeader() {

        JPanel panel = new JPanel();
        panel.setOpaque(false);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("Extract archive");
        title.setFont(new Font("Segoe UI", Font.BOLD, 27));
        title.setForeground(new Color(40, 50, 65));

        JLabel subtitle = new JLabel(
                "Restore files and folders from an MZip archive."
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
                "Drop an MZip archive here",
                "Only .mzip files are accepted",
                false,
                this::selectArchive
        );

        dropZone.setMaximumSize(new Dimension(Integer.MAX_VALUE, 165));

        panel.add(dropZone);
        panel.add(Box.createVerticalStrut(22));

        panel.add(createPathRow(
                "Selected archive",
                archiveField,
                this::browseArchive
        ));

        panel.add(Box.createVerticalStrut(15));

        panel.add(createPathRow(
                "Extract to",
                destinationField,
                this::browseDestination
        ));

        panel.add(Box.createVerticalStrut(28));

        JLabel progressTitle = new JLabel("Extraction progress");
        progressTitle.setFont(new Font("Segoe UI", Font.BOLD, 14));

        statusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        statusLabel.setForeground(new Color(115, 125, 140));

        panel.add(progressTitle);
        panel.add(Box.createVerticalStrut(8));
        panel.add(progressBar);
        panel.add(Box.createVerticalStrut(6));
        panel.add(statusLabel);
        panel.add(Box.createVerticalStrut(25));

        extractButton.setFont(new Font("Segoe UI", Font.BOLD, 13));
        extractButton.setForeground(Color.WHITE);
        extractButton.setBackground(new Color(45, 93, 145));
        extractButton.setFocusPainted(false);
        extractButton.setBorder(new EmptyBorder(13, 25, 13, 25));
        extractButton.setCursor(Cursor.getPredefinedCursor(
                Cursor.HAND_CURSOR
        ));
        extractButton.setAlignmentX(Component.LEFT_ALIGNMENT);

        panel.add(extractButton);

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

    private void browseArchive() {

        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Select MZip archive");

        chooser.setFileFilter(
                new javax.swing.filechooser.FileNameExtensionFilter(
                        "MZip archives (*.mzip)",
                        "mzip"
                )
        );

        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            selectArchive(chooser.getSelectedFile());
        }
    }

    private void browseDestination() {

        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Select extraction destination");
        chooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);

        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            destinationField.setText(
                    chooser.getSelectedFile().getAbsolutePath()
            );
        }
    }

    private void selectArchive(File archive) {

        if (!archive.isFile()
                || !archive.getName().toLowerCase().endsWith(".mzip")) {
            return;
        }

        archiveField.setText(archive.getAbsolutePath());

        File parent = archive.getAbsoluteFile().getParentFile();

        if (parent != null) {
            destinationField.setText(parent.getAbsolutePath());
        }

        progressBar.setValue(0);
        statusLabel.setText("Ready to extract.");
    }

    private void startExtraction() {

        if (archiveField.getText().isBlank()
                || destinationField.getText().isBlank()) {
            showError("Select an archive and destination first.");
            return;
        }

        Path archive = Path.of(archiveField.getText());
        Path destination = Path.of(destinationField.getText());

        if (!Files.isRegularFile(archive)) {
            showError("The selected archive does not exist.");
            return;
        }

        if (!Files.isDirectory(destination)) {
            showError("The destination folder does not exist.");
            return;
        }

        int choice = JOptionPane.showConfirmDialog(
                this,
                "Extract this archive into:\n" + destination
                        + "\n\nChoose a destination where existing files "
                        + "will not be overwritten.",
                "Confirm extraction",
                JOptionPane.OK_CANCEL_OPTION
        );

        if (choice != JOptionPane.OK_OPTION) {
            return;
        }

        extractButton.setEnabled(false);
        progressBar.setValue(0);
        statusLabel.setText("Starting extraction...");

        SwingWorker<ExtractionResult, Void> worker = new SwingWorker<>() {

            @Override
            protected ExtractionResult doInBackground() throws Exception {

                return archiveService.extract(
                        archive,
                        destination,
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

                extractButton.setEnabled(true);

                try {

                    ExtractionResult result = get();

                    progressBar.setValue(100);
                    statusLabel.setText("Extraction completed.");

                    JOptionPane.showMessageDialog(
                            ExtractPanel.this,
                            "Extraction completed successfully.\n\n"
                                    + "Destination: " + result.destination()
                                    + "\nTime: " + result.elapsedMillis()
                                    + " ms",
                            "Extraction complete",
                            JOptionPane.INFORMATION_MESSAGE
                    );

                } catch (Exception ex) {

                    statusLabel.setText("Extraction failed.");

                    Throwable cause = ex.getCause();

                    String message = cause != null
                            ? cause.getMessage()
                            : ex.getMessage();

                    showError(message == null
                            ? "An unexpected error occurred."
                            : message);
                }
            }
        };

        worker.execute();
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