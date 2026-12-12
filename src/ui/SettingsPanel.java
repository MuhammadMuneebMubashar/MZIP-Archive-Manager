package ui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class SettingsPanel extends JPanel {

    public SettingsPanel() {

        setLayout(new BorderLayout());
        setBackground(new Color(246, 248, 251));
        setBorder(new EmptyBorder(35, 40, 35, 40));

        JPanel content = new JPanel();
        content.setOpaque(false);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("Settings");
        title.setFont(new Font("Segoe UI", Font.BOLD, 27));
        title.setForeground(new Color(40, 50, 65));

        JLabel subtitle = new JLabel(
                "Application preferences and information."
        );
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subtitle.setForeground(new Color(115, 125, 140));

        content.add(title);
        content.add(Box.createVerticalStrut(7));
        content.add(subtitle);
        content.add(Box.createVerticalStrut(30));

        JCheckBox confirmOverwrite = new JCheckBox(
                "Ask before replacing an existing archive"
        );

        confirmOverwrite.setSelected(true);
        confirmOverwrite.setOpaque(false);
        confirmOverwrite.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        content.add(confirmOverwrite);
        content.add(Box.createVerticalStrut(12));

        JCheckBox notifications = new JCheckBox(
                "Show completion notifications"
        );

        notifications.setSelected(true);
        notifications.setOpaque(false);
        notifications.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        content.add(notifications);
        content.add(Box.createVerticalStrut(35));

        JPanel about = new JPanel();
        about.setLayout(new BoxLayout(about, BoxLayout.Y_AXIS));
        about.setBackground(Color.WHITE);
        about.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(225, 230, 237)),
                new EmptyBorder(20, 20, 20, 20)
        ));

        JLabel aboutTitle = new JLabel("About MZip");
        aboutTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));

        JLabel version = new JLabel("Version 1.0");
        JLabel algorithm = new JLabel(
                "Compression algorithm: Huffman Coding"
        );
        JLabel format = new JLabel(
                "Archive format: MZip (.mzip)"
        );

        for (JLabel label : new JLabel[]{
                version, algorithm, format
        }) {
            label.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        }

        about.add(aboutTitle);
        about.add(Box.createVerticalStrut(12));
        about.add(version);
        about.add(Box.createVerticalStrut(7));
        about.add(algorithm);
        about.add(Box.createVerticalStrut(7));
        about.add(format);

        about.setAlignmentX(Component.LEFT_ALIGNMENT);
        content.add(about);

        add(content, BorderLayout.NORTH);
    }
}