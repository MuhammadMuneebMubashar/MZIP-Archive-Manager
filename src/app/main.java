package app;

import service.ArchieveService;
import service.ZipArchieveService;
import ui.MainFrame;

import javax.swing.*;

public class main {

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            try {
                UIManager.setLookAndFeel(
                        UIManager.getSystemLookAndFeelClassName()
                );
            } catch (Exception ex) {
                System.err.println(
                        "Could not apply system look and feel."
                );
            }

            ArchieveService archiveService = new ZipArchieveService();

            MainFrame frame = new MainFrame(archiveService);

            frame.setVisible(true);
        });
    }
}