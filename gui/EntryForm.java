package gui;

import model.*;
import service.ParkingManager;
import service.ReservationService;
import util.FileUtil;
import util.TimeUtil;
import util.UITheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * EntryForm – Park a vehicle.
 * Validates input, shows a formatted ticket on success, logs to file.
 */
public class EntryForm extends JFrame {

    private final ParkingManager  manager;
    private final DashboardFrame  dashboard;

    public EntryForm(ParkingManager manager, DashboardFrame dashboard) {
        this.manager   = manager;
        this.dashboard = dashboard;

        setTitle("SmartParkX — Vehicle Entry");
        setSize(480, 520);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UITheme.BG);
        setContentPane(root);

        root.add(buildHeader(), BorderLayout.NORTH);
        root.add(buildForm(),   BorderLayout.CENTER);

        setVisible(true);
    }

    // ── Header ────────────────────────────────────────────────────────────────
    private JPanel buildHeader() {
        JPanel h = new JPanel(new BorderLayout());
        h.setBackground(UITheme.PRIMARY);
        h.setBorder(new EmptyBorder(16, 24, 16, 24));

        JLabel t = new JLabel("Vehicle Entry");
        t.setFont(new Font("Segoe UI", Font.BOLD, 18));
        t.setForeground(Color.WHITE);

        JLabel sub = new JLabel("Register a new vehicle and assign a parking slot");
        sub.setFont(UITheme.FONT_SMALL);
        sub.setForeground(new Color(191, 219, 254));

        JPanel vbox = new JPanel();
        vbox.setBackground(UITheme.PRIMARY);
        vbox.setLayout(new BoxLayout(vbox, BoxLayout.Y_AXIS));
        vbox.add(t);
        vbox.add(Box.createVerticalStrut(3));
        vbox.add(sub);

        h.add(vbox, BorderLayout.WEST);
        return h;
    }

    // ── Form ──────────────────────────────────────────────────────────────────
    private JPanel buildForm() {
        JPanel card = new JPanel();
        card.setBackground(UITheme.CARD_BG);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UITheme.BORDER_COLOR),
            new EmptyBorder(28, 36, 28, 36)
        ));
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));

        // Vehicle Number
        JLabel numLbl = fieldLabel("Vehicle Number  (e.g. MH12AB1234)");
        JTextField numField = UITheme.makeTextField(20);
        numField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        numField.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Vehicle Type
        JLabel typeLbl = fieldLabel("Vehicle Type");
        String[] types = {"Car", "Bike", "EV (Electric Vehicle)"};
        JComboBox<String> typeBox = UITheme.makeCombo(types);
        typeBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        typeBox.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Info box
        JLabel infoBox = new JLabel("<html><body style='width:320px; padding:6px'>"
            + "ℹ  EV vehicles are allocated to dedicated EV slots (11–15).<br>"
            + "   Cars and Bikes use standard slots (1–10).</body></html>");
        infoBox.setFont(UITheme.FONT_SMALL);
        infoBox.setForeground(new Color(30, 64, 175));
        infoBox.setBackground(new Color(219, 234, 254));
        infoBox.setOpaque(true);
        infoBox.setBorder(new EmptyBorder(8, 10, 8, 10));
        infoBox.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Buttons row
        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        btnRow.setBackground(UITheme.CARD_BG);
        btnRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton parkBtn  = UITheme.makePrimaryBtn("  Park Vehicle  ");
        JButton clearBtn = UITheme.makeOutlineBtn("Clear");

        btnRow.add(parkBtn);
        btnRow.add(Box.createHorizontalStrut(10));
        btnRow.add(clearBtn);

        // Status label
        JLabel statusLbl = new JLabel(" ");
        statusLbl.setFont(UITheme.FONT_LABEL);
        statusLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        // ── Assemble ──
        card.add(numLbl);
        card.add(Box.createVerticalStrut(6));
        card.add(numField);
        card.add(Box.createVerticalStrut(18));
        card.add(typeLbl);
        card.add(Box.createVerticalStrut(6));
        card.add(typeBox);
        card.add(Box.createVerticalStrut(14));
        card.add(infoBox);
        card.add(Box.createVerticalStrut(24));
        card.add(btnRow);
        card.add(Box.createVerticalStrut(14));
        card.add(statusLbl);

        // ── Actions ──
        clearBtn.addActionListener(e -> {
            numField.setText("");
            typeBox.setSelectedIndex(0);
            statusLbl.setText(" ");
        });

        parkBtn.addActionListener(e -> {
            String plate = numField.getText().trim().toUpperCase();

            // Validation
            if (plate.isEmpty()) {
                showError(statusLbl, "❌  Vehicle number cannot be empty.");
                numField.requestFocus();
                return;
            }
            if (plate.length() < 4) {
                showError(statusLbl, "❌  Enter a valid vehicle number.");
                return;
            }
            if (manager.isParked(plate)) {
                showError(statusLbl, "❌  This vehicle is already parked.");
                return;
            }

            // Build vehicle object
            String sel = (String) typeBox.getSelectedItem();
            Vehicle v;
            if      (sel.startsWith("Bike")) v = new Bike(plate);
            else if (sel.startsWith("EV"))   v = new EVCar(plate);
            else                             v = new Car(plate);

            // Park
            model.Ticket ticket = manager.parkVehicle(v);
            if (ticket == null) {
                showError(statusLbl, "❌  No slots available for this vehicle type.");
                return;
            }

            // Log to file
            FileUtil.logEntry(ticket.getTxnId(), plate, v.getType(), ticket.getSlotId());

            // Auto-cancel reservation if this vehicle had one
            ReservationService.getInstance().cancel(plate);

            // Refresh dashboard stats
            if (dashboard != null) dashboard.refreshStats();

            // Show success popup
            String msg = "<html><body style='font-family:Segoe UI; width:280px'>"
                + "<b style='color:#166534'>✅ Vehicle Parked Successfully!</b><br><br>"
                + "<table>"
                + "<tr><td><b>Ticket ID</b></td><td>&nbsp;:&nbsp;</td><td>" + ticket.getTxnId() + "</td></tr>"
                + "<tr><td><b>Vehicle</b></td><td>&nbsp;:&nbsp;</td><td>" + plate + "</td></tr>"
                + "<tr><td><b>Type</b></td><td>&nbsp;:&nbsp;</td><td>" + v.getType() + "</td></tr>"
                + "<tr><td><b>Slot</b></td><td>&nbsp;:&nbsp;</td><td><b>Slot " + ticket.getSlotId() + "</b></td></tr>"
                + "<tr><td><b>Entry Time</b></td><td>&nbsp;:&nbsp;</td><td>" + TimeUtil.format(ticket.getEntryTime()) + "</td></tr>"
                + "</table></body></html>";

            JOptionPane.showMessageDialog(this, msg, "Parked Successfully", JOptionPane.INFORMATION_MESSAGE);

            showSuccess(statusLbl, "✅  " + plate + " parked at Slot " + ticket.getSlotId());
            numField.setText("");
            typeBox.setSelectedIndex(0);
        });

        // Wrap card in BG panel
        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setBackground(UITheme.BG);
        wrap.setBorder(new EmptyBorder(20, 24, 20, 24));
        wrap.add(card, BorderLayout.CENTER);
        return wrap;
    }

    // ── Helpers ───────────────────────────────────────────────────────────────
    private JLabel fieldLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(UITheme.FONT_LABEL);
        l.setForeground(UITheme.TEXT_DARK);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    private void showError(JLabel lbl, String msg) {
        lbl.setForeground(UITheme.DANGER);
        lbl.setText(msg);
    }

    private void showSuccess(JLabel lbl, String msg) {
        lbl.setForeground(UITheme.SUCCESS);
        lbl.setText(msg);
    }
}
