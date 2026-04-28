package gui;

import util.UITheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * LoginFrame – The entry point screen.
 * Clean card-style layout with credentials validation.
 */
public class LoginFrame extends JFrame {

    public LoginFrame() {
        setTitle("SmartParkX — Login");
        setSize(420, 480);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UITheme.BG);
        setContentPane(root);

        // ── Top Brand Banner ──────────────────────────────────────────────
        JPanel banner = new JPanel();
        banner.setBackground(UITheme.PRIMARY);
        banner.setPreferredSize(new Dimension(420, 100));
        banner.setLayout(new BoxLayout(banner, BoxLayout.Y_AXIS));
        banner.setBorder(new EmptyBorder(20, 0, 20, 0));

        JLabel logo = new JLabel("[ P ]  SmartParkX");
        logo.setFont(new Font("Segoe UI", Font.BOLD, 28));
        logo.setForeground(Color.WHITE);
        logo.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel tagline = new JLabel("Smart Parking Lot Management System");
        tagline.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        tagline.setForeground(new Color(191, 219, 254));
        tagline.setAlignmentX(Component.CENTER_ALIGNMENT);

        banner.add(logo);
        banner.add(Box.createVerticalStrut(6));
        banner.add(tagline);
        root.add(banner, BorderLayout.NORTH);

        // ── Login Card ────────────────────────────────────────────────────
        JPanel card = new JPanel();
        card.setBackground(UITheme.CARD_BG);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UITheme.BORDER_COLOR, 1),
            new EmptyBorder(30, 40, 30, 40)
        ));
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));

        JLabel heading = new JLabel("Administrator Login");
        heading.setFont(UITheme.FONT_HEADING);
        heading.setForeground(UITheme.TEXT_DARK);
        heading.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel sub = new JLabel("Enter your credentials to continue");
        sub.setFont(UITheme.FONT_SMALL);
        sub.setForeground(UITheme.TEXT_MID);
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel userLbl = UITheme.makeHeading("Username");
        userLbl.setFont(UITheme.FONT_LABEL);
        userLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        JTextField userField = UITheme.makeTextField(20);
        userField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        userField.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel passLbl = UITheme.makeHeading("Password");
        passLbl.setFont(UITheme.FONT_LABEL);
        passLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPasswordField passField = new JPasswordField(20);
        passField.setFont(UITheme.FONT_INPUT);
        passField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UITheme.BORDER_COLOR, 1, true),
            new EmptyBorder(6, 10, 6, 10)
        ));
        passField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        passField.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton loginBtn = UITheme.makePrimaryBtn("Login  →");
        loginBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        loginBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));

        JLabel hint = UITheme.makeSubLabel("Default credentials:  admin / admin");
        hint.setAlignmentX(Component.LEFT_ALIGNMENT);

        card.add(heading);
        card.add(Box.createVerticalStrut(4));
        card.add(sub);
        card.add(Box.createVerticalStrut(24));
        card.add(userLbl);
        card.add(Box.createVerticalStrut(6));
        card.add(userField);
        card.add(Box.createVerticalStrut(16));
        card.add(passLbl);
        card.add(Box.createVerticalStrut(6));
        card.add(passField);
        card.add(Box.createVerticalStrut(24));
        card.add(loginBtn);
        card.add(Box.createVerticalStrut(12));
        card.add(hint);

        JPanel centerWrap = new JPanel(new GridBagLayout());
        centerWrap.setBackground(UITheme.BG);
        centerWrap.setBorder(new EmptyBorder(24, 30, 24, 30));
        centerWrap.add(card);
        root.add(centerWrap, BorderLayout.CENTER);

        // ── Footer ────────────────────────────────────────────────────────
        JLabel footer = new JLabel("© 2025 SmartParkX  |  College Project", SwingConstants.CENTER);
        footer.setFont(UITheme.FONT_SMALL);
        footer.setForeground(UITheme.TEXT_LIGHT);
        footer.setBorder(new EmptyBorder(0, 0, 12, 0));
        root.add(footer, BorderLayout.SOUTH);

        // ── Login Action ──────────────────────────────────────────────────
        Runnable doLogin = () -> {
            String u = userField.getText().trim();
            String p = new String(passField.getPassword());
            if (u.equals("admin") && p.equals("admin")) {
                new DashboardFrame();
                dispose();
            } else {
                JOptionPane.showMessageDialog(this,
                    "Invalid username or password.\nUse admin / admin",
                    "Login Failed", JOptionPane.ERROR_MESSAGE);
                passField.setText("");
            }
        };

        loginBtn.addActionListener(e -> doLogin.run());
        passField.addActionListener(e -> doLogin.run()); // Enter key

        setVisible(true);
    }
}
