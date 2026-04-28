package gui;

import model.ParkingSlot;
import service.ParkingManager;
import util.UITheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.List;

/**
 * SlotPanel – Visual grid showing all 15 parking slots.
 *   Green  = Available (NORMAL)
 *   Red    = Occupied
 *   Blue   = EV slot (available)
 *   Indigo = EV slot (occupied)
 *
 * Clicking any slot shows a status popup.
 * A "Refresh" button reloads the live grid.
 */
public class SlotPanel extends JFrame {

    private final ParkingManager manager;
    private JPanel gridPanel;

    public SlotPanel(ParkingManager manager) {
        this.manager = manager;

        setTitle("SmartParkX — Parking Slot Map");
        setSize(520, 560);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel root = new JPanel(new BorderLayout(0, 0));
        root.setBackground(UITheme.BG);
        setContentPane(root);

        root.add(buildHeader(), BorderLayout.NORTH);
        root.add(buildBody(),   BorderLayout.CENTER);
        root.add(buildFooter(), BorderLayout.SOUTH);

        setVisible(true);
    }

    // ── Header ────────────────────────────────────────────────────────────────
    private JPanel buildHeader() {
        JPanel h = new JPanel(new BorderLayout());
        h.setBackground(UITheme.SUCCESS);
        h.setBorder(new EmptyBorder(16, 24, 16, 24));

        JLabel t = new JLabel("Parking Slot Map");
        t.setFont(new Font("Segoe UI", Font.BOLD, 18));
        t.setForeground(Color.WHITE);

        JLabel sub = new JLabel("Click any slot to view its status");
        sub.setFont(UITheme.FONT_SMALL);
        sub.setForeground(new Color(187, 247, 208));

        JButton refreshBtn = UITheme.makeLogoutBtn("Refresh");
        refreshBtn.addActionListener(e -> rebuildGrid());

        JPanel left = new JPanel();
        left.setBackground(UITheme.SUCCESS);
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        left.add(t);
        left.add(Box.createVerticalStrut(3));
        left.add(sub);

        h.add(left,       BorderLayout.WEST);
        h.add(refreshBtn, BorderLayout.EAST);
        return h;
    }

    // ── Body ──────────────────────────────────────────────────────────────────
    private JPanel buildBody() {
        JPanel body = new JPanel(new BorderLayout(0, 14));
        body.setBackground(UITheme.BG);
        body.setBorder(new EmptyBorder(16, 20, 10, 20));

        body.add(buildLegend(), BorderLayout.NORTH);

        gridPanel = new JPanel(new GridLayout(5, 3, 10, 10));
        gridPanel.setBackground(UITheme.BG);
        populateGrid();

        JScrollPane sp = new JScrollPane(gridPanel);
        sp.setBorder(null);
        sp.setBackground(UITheme.BG);
        body.add(sp, BorderLayout.CENTER);

        return body;
    }

    // ── Legend ────────────────────────────────────────────────────────────────
    private JPanel buildLegend() {
        JPanel legend = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 4));
        legend.setBackground(UITheme.BG);

        legend.add(legendItem(UITheme.SLOT_FREE,  "Available (Normal)"));
        legend.add(legendItem(UITheme.SLOT_OCC,   "Occupied"));
        legend.add(legendItem(UITheme.SLOT_EV,    "EV Slot (Free)"));
        legend.add(legendItem(new Color(167,139,250), "EV Slot (Occupied)"));

        return legend;
    }

    private JPanel legendItem(Color color, String label) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        p.setBackground(UITheme.BG);

        JLabel box = new JLabel("   ");
        box.setOpaque(true);
        box.setBackground(color);
        box.setBorder(BorderFactory.createLineBorder(color.darker(), 1));
        box.setPreferredSize(new Dimension(16, 16));

        JLabel txt = UITheme.makeSubLabel(label);
        p.add(box);
        p.add(txt);
        return p;
    }

    // ── Grid ──────────────────────────────────────────────────────────────────
    private void populateGrid() {
        gridPanel.removeAll();
        List<ParkingSlot> slots = manager.getSlots();

        for (ParkingSlot slot : slots) {
            boolean isEV  = slot.getType().equals("EV");
            boolean occ   = slot.isOccupied();

            // Colors
            Color bg, fg, border;
            String typeTag;
            if (isEV && occ)  { bg = new Color(167,139,250); fg = Color.WHITE; border = new Color(124,58,237); typeTag = "EV"; }
            else if (isEV)    { bg = UITheme.SLOT_EV;         fg = new Color(49,46,129); border = UITheme.EV_BLUE; typeTag = "EV"; }
            else if (occ)     { bg = UITheme.SLOT_OCC;        fg = new Color(127,29,29); border = UITheme.DANGER; typeTag = "CAR/BIKE"; }
            else              { bg = UITheme.SLOT_FREE;        fg = new Color(20,83,45);  border = UITheme.SUCCESS; typeTag = "CAR/BIKE"; }

            JButton btn = new JButton();
            btn.setLayout(new BoxLayout(btn, BoxLayout.Y_AXIS));

            JLabel slotNum = new JLabel("Slot " + slot.getSlotId(), SwingConstants.CENTER);
            slotNum.setFont(new Font("Segoe UI", Font.BOLD, 14));
            slotNum.setForeground(fg);
            slotNum.setAlignmentX(Component.CENTER_ALIGNMENT);

            JLabel slotType = new JLabel(typeTag, SwingConstants.CENTER);
            slotType.setFont(UITheme.FONT_SMALL);
            slotType.setForeground(fg);
            slotType.setAlignmentX(Component.CENTER_ALIGNMENT);

            JLabel slotStatus = new JLabel(occ ? "OCCUPIED" : "FREE", SwingConstants.CENTER);
            slotStatus.setFont(new Font("Segoe UI", Font.BOLD, 11));
            slotStatus.setForeground(fg);
            slotStatus.setAlignmentX(Component.CENTER_ALIGNMENT);

            btn.add(Box.createVerticalGlue());
            btn.add(slotNum);
            btn.add(Box.createVerticalStrut(3));
            btn.add(slotType);
            btn.add(Box.createVerticalStrut(3));
            btn.add(slotStatus);
            btn.add(Box.createVerticalGlue());

            btn.setBackground(bg);
            btn.setOpaque(true);
            btn.setBorder(BorderFactory.createLineBorder(border, 2, true));
            btn.setFocusPainted(false);
            btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            btn.setPreferredSize(new Dimension(130, 80));

            final ParkingSlot s = slot;
            btn.addActionListener(e -> {
                String statusStr = s.isOccupied() ? "🔴 OCCUPIED" : "🟢 FREE";
                String evStr     = s.getType().equals("EV") ? "⚡ EV Charging Slot" : "🚗 Standard Slot";
                JOptionPane.showMessageDialog(this,
                    "<html><body style='font-family:Segoe UI; width:220px; padding:4px'>"
                    + "<b>Slot " + s.getSlotId() + "</b><br><br>"
                    + "Type &nbsp;&nbsp;: " + evStr + "<br>"
                    + "Status : " + statusStr + "</body></html>",
                    "Slot " + s.getSlotId() + " Info",
                    JOptionPane.INFORMATION_MESSAGE);
            });

            gridPanel.add(btn);
        }

        gridPanel.revalidate();
        gridPanel.repaint();
    }

    private void rebuildGrid() {
        populateGrid();
    }

    // ── Footer ────────────────────────────────────────────────────────────────
    private JPanel buildFooter() {
        int occ  = manager.occupiedSlots();
        int avail= manager.availableSlots();

        JPanel f = new JPanel();
        f.setBackground(UITheme.BORDER_COLOR);
        f.setBorder(new EmptyBorder(8, 20, 8, 20));

        JLabel lbl = new JLabel(
            "Occupied: " + occ + "  |  Available: " + avail + "  |  Total: " + manager.totalSlots());
        lbl.setFont(UITheme.FONT_SMALL);
        lbl.setForeground(UITheme.TEXT_MID);
        f.add(lbl);
        return f;
    }
}
