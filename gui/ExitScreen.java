package gui;

import model.Ticket;
import model.Vehicle;
import service.BillingService;
import service.ParkingManager;
import strategy.CashPayment;
import strategy.PaymentStrategy;
import strategy.UPIPayment;
import util.FileUtil;
import util.TimeUtil;
import util.UITheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.time.LocalDateTime;

/**
 * ExitScreen – Process vehicle exit and display a proper bill.
 * Calculates actual duration + peak-hour pricing.
 */
public class ExitScreen extends JFrame {

    private final ParkingManager manager;
    private final DashboardFrame dashboard;
    private final BillingService billing = new BillingService();

    public ExitScreen(ParkingManager manager, DashboardFrame dashboard) {
        this.manager   = manager;
        this.dashboard = dashboard;

        setTitle("SmartParkX — Vehicle Exit & Billing");
        setSize(480, 500);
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
        h.setBackground(UITheme.DANGER);
        h.setBorder(new EmptyBorder(16, 24, 16, 24));

        JLabel t = new JLabel("Vehicle Exit & Billing");
        t.setFont(new Font("Segoe UI", Font.BOLD, 18));
        t.setForeground(Color.WHITE);

        JLabel sub = new JLabel("Enter vehicle number to calculate bill and free the slot");
        sub.setFont(UITheme.FONT_SMALL);
        sub.setForeground(new Color(254, 202, 202));

        JPanel vbox = new JPanel();
        vbox.setBackground(UITheme.DANGER);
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

        JLabel numLbl = fieldLabel("Vehicle Number");
        JTextField numField = UITheme.makeTextField(20);
        numField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        numField.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel payLbl = fieldLabel("Payment Method");
        String[] payModes = {"UPI", "Cash"};
        JComboBox<String> payBox = UITheme.makeCombo(payModes);
        payBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        payBox.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Peak hour notice
        JLabel peakNotice = new JLabel(TimeUtil.isPeakHour()
            ? "⚠  Peak hour active — 50% surcharge will be applied"
            : "ℹ  Standard rates apply (no peak surcharge)");
        peakNotice.setFont(UITheme.FONT_SMALL);
        peakNotice.setForeground(TimeUtil.isPeakHour()
            ? new Color(146, 64, 14) : new Color(30, 64, 175));
        peakNotice.setBackground(TimeUtil.isPeakHour()
            ? new Color(254, 243, 199) : new Color(219, 234, 254));
        peakNotice.setOpaque(true);
        peakNotice.setBorder(new EmptyBorder(8, 10, 8, 10));
        peakNotice.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        btnRow.setBackground(UITheme.CARD_BG);
        btnRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton exitBtn  = UITheme.makeDangerBtn("  Process Exit & Bill  ");
        JButton clearBtn = UITheme.makeOutlineBtn("Clear");

        btnRow.add(exitBtn);
        btnRow.add(Box.createHorizontalStrut(10));
        btnRow.add(clearBtn);

        JLabel statusLbl = new JLabel(" ");
        statusLbl.setFont(UITheme.FONT_LABEL);
        statusLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        card.add(numLbl);
        card.add(Box.createVerticalStrut(6));
        card.add(numField);
        card.add(Box.createVerticalStrut(18));
        card.add(payLbl);
        card.add(Box.createVerticalStrut(6));
        card.add(payBox);
        card.add(Box.createVerticalStrut(14));
        card.add(peakNotice);
        card.add(Box.createVerticalStrut(24));
        card.add(btnRow);
        card.add(Box.createVerticalStrut(14));
        card.add(statusLbl);

        // ── Actions ──
        clearBtn.addActionListener(e -> {
            numField.setText("");
            payBox.setSelectedIndex(0);
            statusLbl.setText(" ");
        });

        exitBtn.addActionListener(e -> {
            String plate = numField.getText().trim().toUpperCase();

            if (plate.isEmpty()) {
                showStatus(statusLbl, "❌  Please enter a vehicle number.", false);
                numField.requestFocus();
                return;
            }
            if (!manager.isParked(plate)) {
                showStatus(statusLbl, "❌  Vehicle " + plate + " not found in the system.", false);
                return;
            }

            // Retrieve vehicle and ticket BEFORE removing
            Vehicle  v      = manager.getVehicle(plate);
            Ticket   ticket = manager.removeVehicle(plate);   // also frees the slot

            if (ticket == null || v == null) {
                showStatus(statusLbl, "❌  Could not retrieve parking data.", false);
                return;
            }

            // Calculate fee
            double fee = billing.calculateFee(v, ticket);

            // Payment strategy
            String payMode = (String) payBox.getSelectedItem();
            PaymentStrategy payment = payMode.equals("UPI") ? new UPIPayment() : new CashPayment();
            payment.pay(fee);

            // Log to file
            String exitTime = TimeUtil.format(LocalDateTime.now());
            FileUtil.logExit(ticket.getTxnId(), plate, ticket.getSlotId(),
                             TimeUtil.format(ticket.getEntryTime()), exitTime, fee);

            // Refresh dashboard
            if (dashboard != null) dashboard.refreshStats();

            // Build receipt text
            String receipt = billing.buildBillText(v, ticket, fee, payMode);

            // Show receipt in a scrollable dialog
            JTextArea ta = new JTextArea(receipt);
            ta.setFont(new Font("Courier New", Font.PLAIN, 13));
            ta.setEditable(false);
            ta.setBackground(new Color(248, 250, 252));
            ta.setBorder(new EmptyBorder(12, 14, 12, 14));

            JScrollPane sp = new JScrollPane(ta);
            sp.setPreferredSize(new Dimension(360, 360));
            sp.setBorder(null);

            JOptionPane.showMessageDialog(this, sp,
                "Payment Receipt — " + ticket.getTxnId(),
                JOptionPane.INFORMATION_MESSAGE);

            showStatus(statusLbl, "✅  " + plate + " exited. Rs." + String.format("%.2f", fee) + " collected.", true);
            numField.setText("");
            payBox.setSelectedIndex(0);
        });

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

    private void showStatus(JLabel lbl, String msg, boolean success) {
        lbl.setForeground(success ? UITheme.SUCCESS : UITheme.DANGER);
        lbl.setText(msg);
    }
}
