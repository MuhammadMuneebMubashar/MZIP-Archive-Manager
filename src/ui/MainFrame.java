package ui;

import service.ArchieveService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class MainFrame extends JFrame {

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel contentPanel = new JPanel(cardLayout);

    private static final Color SIDEBAR = Color.WHITE;
    private static final Color BACKGROUND = new Color(246, 248, 251);
    private static final Color TEXT = new Color(40, 50, 65);
    private static final Color ACCENT = new Color(45, 93, 145);

    public MainFrame(ArchieveService archiveService) {
        setTitle("MZip | File Compression");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1050, 700);
        setMinimumSize(new Dimension(850, 600));
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(BACKGROUND);
        add(createSidebar(), BorderLayout.WEST);
        contentPanel.setBackground(BACKGROUND);
        contentPanel.add(new CompressPanel(archiveService), "compress");
        contentPanel.add(new ExtractPanel(archiveService), "extract");
        contentPanel.add(new SettingsPanel(), "settings");
        add(contentPanel, BorderLayout.CENTER);

        cardLayout.show(contentPanel, "compress");
    }

    private JPanel createSidebar() {

        JPanel sidebar = new JPanel();
        sidebar.setPreferredSize(new Dimension(220, 0));
        sidebar.setBackground(SIDEBAR);
        sidebar.setBorder(new EmptyBorder(25, 18, 20, 18));
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));

        JLabel logo = new JLabel("MZIP");
        logo.setFont(new Font("Segoe UI", Font.BOLD, 25));
        logo.setForeground(ACCENT);

        JLabel subtitle = new JLabel("File Compression Utility");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        subtitle.setForeground(new Color(120, 130, 145));

        sidebar.add(logo);
        sidebar.add(Box.createVerticalStrut(5));
        sidebar.add(subtitle);
        sidebar.add(Box.createVerticalStrut(45));

        sidebar.add(createNavButton("Compress", "compress"));
        sidebar.add(Box.createVerticalStrut(8));
        sidebar.add(createNavButton("Extract", "extract"));
        sidebar.add(Box.createVerticalStrut(8));
        sidebar.add(createNavButton("Settings", "settings"));

        sidebar.add(Box.createVerticalGlue());

        JLabel footer = new JLabel("MZip  •  Version 1.0");
        footer.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        footer.setForeground(new Color(130, 140, 150));

        sidebar.add(footer);

        return sidebar;
    }

    private JButton createNavButton(String text, String page) {

        JButton button = new JButton(text);

        button.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        button.setForeground(TEXT);
        button.setBackground(SIDEBAR);
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setFocusPainted(false);
        button.setBorder(new EmptyBorder(12, 12, 12, 12));
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        button.addActionListener(e -> cardLayout.show(contentPanel, page));

        return button;
    }
}