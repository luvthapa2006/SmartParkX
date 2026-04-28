package gui;

import service.ParkingManager;
import util.UITheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * DashboardFrame – Main hub after login.
 * Shows live stats (total / occupied / available) and navigation buttons.
 * Uses the Singleton ParkingManager so all screens share state.
 */
public class DashboardFrame extends JFrame {

    private final ParkingManager manager = ParkingManager.getInstance();

    // Stat labels we refresh on every visit
    private JLabel totalVal, occupiedVal, availableVal;

    public DashboardFrame() {
        setTitle("SmartParkX — Dashboard");
        setSize(560, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel root = new JPanel(new BorderLayout(0, 0));
        root.setBackground(UITheme.BG);
        setContentPane(root);

        root.add(buildHeader(),  BorderLayout.NORTH);
        root.add(buildCenter(),  BorderLayout.CENTER);
        root.add(buildFooter(),  BorderLayout.SOUTH);

        setVisible(true);
    }

    // ── Header ────────────────────────────────────────────────────────────────
    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UITheme.PRIMARY);
        header.setBorder(new EmptyBorder(18, 24, 18, 24));

        JLabel title = new JLabel("[ P ]  SmartParkX Dashboard");
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        title.setForeground(Color.WHITE);

        JButton logoutBtn = UITheme.makeLogoutBtn("Logout");
        logoutBtn.addActionListener(e -> {
            int ok = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to logout?", "Logout", JOptionPane.YES_NO_OPTION);
            if (ok == JOptionPane.YES_OPTION) {
                new LoginFrame();
                dispose();
            }
        });

        header.add(title,     BorderLayout.WEST);
        header.add(logoutBtn, BorderLayout.EAST);
        return header;
    }

    // ── Center ────────────────────────────────────────────────────────────────
    private JPanel buildCenter() {
        JPanel center = new JPanel();
        center.setBackground(UITheme.BG);
        center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));
        center.setBorder(new EmptyBorder(20, 24, 20, 24));

        center.add(buildStatsRow());
        center.add(Box.createVerticalStrut(24));
        center.add(buildSectionLabel("Quick Actions"));
        center.add(Box.createVerticalStrut(12));
        center.add(buildNavGrid());

        return center;
    }

    // ── Stats Cards Row ───────────────────────────────────────────────────────
    private JPanel buildStatsRow() {
        JPanel row = new JPanel(new GridLayout(1, 3, 12, 0));
        row.setBackground(UITheme.BG);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 90));
        row.setAlignmentX(Component.LEFT_ALIGNMENT);

        totalVal     = new JLabel(String.valueOf(manager.totalSlots()),     SwingConstants.CENTER);
        occupiedVal  = new JLabel(String.valueOf(manager.occupiedSlots()),  SwingConstants.CENTER);
        availableVal = new JLabel(String.valueOf(manager.availableSlots()), SwingConstants.CENTER);

        row.add(statCard("Total Slots",     totalVal,     UITheme.PRIMARY));
        row.add(statCard("Occupied",        occupiedVal,  UITheme.DANGER));
        row.add(statCard("Available",       availableVal, UITheme.SUCCESS));

        return row;
    }

    private JPanel statCard(String label, JLabel valueLabel, Color accent) {
        JPanel card = new JPanel();
        card.setBackground(UITheme.CARD_BG);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 4, 0, 0, accent),
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UITheme.BORDER_COLOR, 1),
                new EmptyBorder(12, 16, 12, 16)
            )
        ));
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));

        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        valueLabel.setForeground(accent);
        valueLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lbl = new JLabel(label, SwingConstants.CENTER);
        lbl.setFont(UITheme.FONT_SMALL);
        lbl.setForeground(UITheme.TEXT_MID);
        lbl.setAlignmentX(Component.CENTER_ALIGNMENT);

        card.add(valueLabel);
        card.add(Box.createVerticalStrut(4));
        card.add(lbl);
        return card;
    }

    // ── Navigation Grid ───────────────────────────────────────────────────────
    private JPanel buildNavGrid() {
        JPanel grid = new JPanel(new GridLayout(2, 2, 12, 12));
        grid.setBackground(UITheme.BG);
        grid.setAlignmentX(Component.LEFT_ALIGNMENT);
        grid.setMaximumSize(new Dimension(Integer.MAX_VALUE, 280));

        grid.add(navCard("Vehicle Entry",
                "Park a new vehicle",
                UITheme.PRIMARY,
                e -> { new EntryForm(manager, this); }));

        grid.add(navCard("Vehicle Exit",
                "Process exit & billing",
                UITheme.DANGER,
                e -> { new ExitScreen(manager, this); }));

        grid.add(navCard("View Slots",
                "See real-time slot status",
                UITheme.SUCCESS,
                e -> { new SlotPanel(manager); }));

        grid.add(navCard("Reservation",
                "Reserve a parking slot",
                UITheme.EV_BLUE,
                e -> { new ReservationPanel(manager); }));

        return grid;
    }

    private JPanel navCard(String title, String subtitle, Color accent,
                           java.awt.event.ActionListener action) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(UITheme.CARD_BG);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(3, 0, 0, 0, accent),
                BorderFactory.createLineBorder(UITheme.BORDER_COLOR, 1, false)
            ),
            new EmptyBorder(16, 20, 16, 20)
        ));
        card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        JLabel t = new JLabel(title);
        t.setFont(new Font("Segoe UI", Font.BOLD, 14));
        t.setForeground(accent);

        JLabel s = new JLabel(subtitle);
        s.setFont(UITheme.FONT_SMALL);
        s.setForeground(UITheme.TEXT_MID);

        JButton btn = UITheme.makePrimaryBtn("Open");
        btn.setBackground(accent);
        btn.addActionListener(action);

        JPanel text = new JPanel();
        text.setBackground(UITheme.CARD_BG);
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
        text.add(t);
        text.add(Box.createVerticalStrut(4));
        text.add(s);

        card.add(text, BorderLayout.CENTER);
        card.add(btn,  BorderLayout.SOUTH);
        return card;
    }

    private JLabel buildSectionLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(UITheme.FONT_HEADING);
        lbl.setForeground(UITheme.TEXT_DARK);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        return lbl;
    }

    // ── Footer ────────────────────────────────────────────────────────────────
    private JPanel buildFooter() {
        JPanel footer = new JPanel();
        footer.setBackground(UITheme.BORDER_COLOR);
        footer.setBorder(new EmptyBorder(8, 24, 8, 24));

        JLabel lbl = new JLabel("SmartParkX v1.0  |  College Demo Project  |  Data saved to data/parking_data.txt");
        lbl.setFont(UITheme.FONT_SMALL);
        lbl.setForeground(UITheme.TEXT_MID);
        footer.add(lbl);
        return footer;
    }

    /** Called by child screens to refresh stats after entry/exit */
    public void refreshStats() {
        totalVal.setText(String.valueOf(manager.totalSlots()));
        occupiedVal.setText(String.valueOf(manager.occupiedSlots()));
        availableVal.setText(String.valueOf(manager.availableSlots()));
    }
}
