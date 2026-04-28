package main;

import gui.LoginFrame;
import util.UITheme;

import javax.swing.*;

public class MainApp {
    public static void main(String[] args) {
        // Apply global look-and-feel tweaks before any window opens
        UITheme.applyGlobalDefaults();

        // Start on the Event Dispatch Thread (Swing best practice)
        SwingUtilities.invokeLater(LoginFrame::new);
    }
}
