package ui.components;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.datatransfer.DataFlavor;
import java.io.File;
import java.util.List;
import java.util.function.Consumer;

public class DropZone extends JPanel {

    private final JLabel descriptionLabel;
    private final boolean acceptDirectories;
    private final Consumer<File> onFileSelected;

    public DropZone(
            String title,
            String description,
            boolean acceptDirectories,
            Consumer<File> onFileSelected
    ) {

        this.acceptDirectories = acceptDirectories;
        this.onFileSelected = onFileSelected;

        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBackground(new Color(250, 251, 253));

        setBorder(new CompoundBorder(
                new LineBorder(new Color(210, 219, 230), 1, true),
                new EmptyBorder(28, 20, 28, 20)
        ));

        setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel icon = new JLabel(acceptDirectories ? "▰" : "⇧");
        icon.setFont(new Font("Segoe UI", Font.PLAIN, 32));
        icon.setForeground(new Color(70, 105, 150));
        icon.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 15));
        titleLabel.setForeground(new Color(40, 50, 65));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        descriptionLabel = new JLabel(description);
        descriptionLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        descriptionLabel.setForeground(new Color(115, 125, 140));
        descriptionLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        add(icon);
        add(Box.createVerticalStrut(10));
        add(titleLabel);
        add(Box.createVerticalStrut(7));
        add(descriptionLabel);

        setTransferHandler(new TransferHandler() {

            @Override
            public boolean canImport(TransferSupport support) {
                return support.isDataFlavorSupported(
                        DataFlavor.javaFileListFlavor
                );
            }

            @Override
            public boolean importData(TransferSupport support) {

                if (!canImport(support)) {
                    return false;
                }

                try {

                    List<File> files = (List<File>) support
                            .getTransferable()
                            .getTransferData(DataFlavor.javaFileListFlavor);

                    if (files.isEmpty()) {
                        return false;
                    }

                    File selected = files.get(0);

                    boolean valid = acceptDirectories
                            ? selected.isDirectory()
                            : selected.isFile()
                            && selected.getName().toLowerCase().endsWith(".mzip");

                    if (valid) {
                        onFileSelected.accept(selected);
                        return true;
                    }

                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(
                            DropZone.this,
                            "Unable to read dropped item.",
                            "Drop error",
                            JOptionPane.ERROR_MESSAGE
                    );
                }

                return false;
            }
        });
    }

    public void setDescription(String description) {
        descriptionLabel.setText(description);
    }
}