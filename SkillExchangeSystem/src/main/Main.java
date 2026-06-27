package main;

import ui.MainFrame;

import javax.swing.*;

/**
 * Application entry point.
 *
 * HOW TO COMPILE AND RUN:
 *
 *   From the SkillExchangeSystem/ directory:
 *
 *   1. Compile:
 *      javac -d out src/model/*.java src/util/*.java src/storage/*.java src/service/*.java src/ui/*.java src/main/*.java
 *
 *   2. Run:
 *      java -cp out main.Main
 *
 * The "data/" folder is created automatically on first run.
 */
public class Main {

    public static void main(String[] args) {
        // Use system look-and-feel for a native appearance on each OS
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            // Fall back to the default Swing look-and-feel if system one fails
            System.out.println("Using default Swing look-and-feel.");
        }

        // All Swing operations must run on the Event Dispatch Thread (EDT)
        SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame();
            frame.setVisible(true);
        });
    }
}
