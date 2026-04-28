package gui;

import service.ParkingManager;
import service.ReservationService;
import util.UITheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * ReservationPanel – Reserve a slot for a vehicle.
 * Uses the singleton ReservationService so reservations
 * persist across opens/closes for the entire app session.
 */
public class ReservationPanel extends JFrame {

    // Singleton service – data survives window close/reopen
    private final ReservationService service = ReservationService.getInstance();
    private DefaultListModel<String> listModel;

    public ReservationPanel(ParkingManager manager) {
        setTitle("SmartParkX — Slot Reservation");
        setSize(480, 540);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UITheme.BG);
        setContentPane(root);

        root.add(buildHeader(), BorderLayout.NORTH);
        root.add(buildBody(),   BorderLayout.CENTER);

        setVisible(true);
    }

    // ── Header ────────────────────────────────────────────────────────────────
    private JPanel buildHeader() {
        JPanel h = new JPanel(new BorderLayout());
        h.setBackground(UITheme.EV_BLUE);
        h.setBorder(new EmptyBorder(16, 24, 16, 24));

        JLabel t = new JLabel("Slot Reservation");
        t.setFont(new Font("Segoe UI", Font.BOLD, 18));
        t.setForeground(Color.WHITE);

        JLabel sub = new JLabel("Reserve a parking slot for your vehicle in advance");
        sub.setFont(UITheme.FONT_SMALL);
        sub.setForeground(new Color(199, 210, 254));

        JPanel vbox = new JPanel();
        vbox.setBackground(UITheme.EV_BLUE);
        vbox.setLayout(new BoxLayout(vbox, BoxLayout.Y_AXIS));
        vbox.add(t);
        vbox.add(Box.createVerticalStrut(3));
        vbox.add(sub);

        h.add(vbox, BorderLayout.WEST);
        return h;
    }

    // ── Body ──────────────────────────────────────────────────────────────────
    private JPanel buildBody() {
        JPanel outer = new JPanel(new BorderLayout(0, 14));
        outer.setBackground(UITheme.BG);
        outer.setBorder(new EmptyBorder(18, 22, 18, 22));

        // ── Form Card ──
        JPanel card = new JPanel();
        card.setBackground(UITheme.CARD_BG);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UITheme.BORDER_COLOR),
            new EmptyBorder(22, 28, 22, 28)
        ));
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));

        JLabel numLbl = fieldLabel("Vehicle Number");
        JTextField numField = UITheme.makeTextField(20);
        numField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        numField.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        btnRow.setBackground(UITheme.CARD_BG);
        btnRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton reserveBtn = UITheme.makePrimaryBtn("  Reserve Slot  ");
        reserveBtn.setBackground(UITheme.EV_BLUE);
        JButton clearBtn   = UITheme.makeOutlineBtn("Clear");

        btnRow.add(reserveBtn);
        btnRow.add(Box.createHorizontalStrut(10));
        btnRow.add(clearBtn);

        JLabel statusLbl = new JLabel(" ");
        statusLbl.setFont(UITheme.FONT_LABEL);
        statusLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        card.add(numLbl);
        card.add(Box.createVerticalStrut(6));
        card.add(numField);
        card.add(Box.createVerticalStrut(20));
        card.add(btnRow);
        card.add(Box.createVerticalStrut(10));
        card.add(statusLbl);

        // ── Reservation List ──
        JLabel listHeading = UITheme.makeHeading("Current Reservations");
        listHeading.setBorder(new EmptyBorder(4, 0, 6, 0));

        listModel = new DefaultListModel<>();

        // ── Load existing reservations from the singleton on every open ──
        for (String plate : service.getAll()) {
            listModel.addElement("  " + plate + "  —  Reserved");
        }

        JList<String> resList = new JList<>(listModel);
        resList.setFont(UITheme.FONT_LABEL);
        resList.setSelectionBackground(new Color(199, 210, 254));
        resList.setFixedCellHeight(32);
        resList.setBorder(new EmptyBorder(4, 8, 4, 8));

        JScrollPane sp = new JScrollPane(resList);
        sp.setPreferredSize(new Dimension(400, 130));
        sp.setBorder(BorderFactory.createLineBorder(UITheme.BORDER_COLOR));

        // ── Actions ──
        clearBtn.addActionListener(e -> {
            numField.setText("");
            statusLbl.setText(" ");
        });

        reserveBtn.addActionListener(e -> {
            String plate = numField.getText().trim().toUpperCase();
            if (plate.isEmpty()) {
                showStatus(statusLbl, "Please enter a vehicle number.", false);
                return;
            }
            if (plate.length() < 4) {
                showStatus(statusLbl, "Enter a valid vehicle number (min 4 chars).", false);
                return;
            }
            boolean added = service.reserve(plate);
            if (!added) {
                showStatus(statusLbl, plate + " is already reserved.", false);
                return;
            }
            listModel.addElement("  " + plate + "  —  Reserved");
            showStatus(statusLbl, "Slot reserved for " + plate, true);
            JOptionPane.showMessageDialog(this,
                "<html><body style='font-family:Segoe UI; width:220px'>"
                + "<b style='color:#3730a3'>Reservation Confirmed</b><br><br>"
                + "Vehicle <b>" + plate + "</b> has been reserved.<br>"
                + "Please arrive within 30 minutes.</body></html>",
                "Reservation Confirmed", JOptionPane.INFORMATION_MESSAGE);
            numField.setText("");
        });

        outer.add(card, BorderLayout.NORTH);

        JPanel bottom = new JPanel(new BorderLayout(0, 6));
        bottom.setBackground(UITheme.BG);
        bottom.add(listHeading, BorderLayout.NORTH);
        bottom.add(sp, BorderLayout.CENTER);

        outer.add(bottom, BorderLayout.SOUTH);
        return outer;
    }

    // ── Helpers ───────────────────────────────────────────────────────────────
    private JLabel fieldLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(UITheme.FONT_LABEL);
        l.setForeground(UITheme.TEXT_DARK);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    private void showStatus(JLabel lbl, String msg, boolean ok) {
        lbl.setForeground(ok ? UITheme.SUCCESS : UITheme.DANGER);
        lbl.setText(msg);
    }
}
