package com.kisii.examallocation;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class ExamRoomAllocation {

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            try {
                UIManager.setLookAndFeel(
                        UIManager.getSystemLookAndFeelClassName()
                );

            } catch (Exception e) {
                System.err.println(
                        "Unable to apply system appearance: "
                        + e.getMessage()
                );
            }

            new RoomForm().setVisible(true);
        });
    }
}