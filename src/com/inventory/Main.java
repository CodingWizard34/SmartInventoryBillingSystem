package com.inventory;

import javax.swing.SwingUtilities;
import java.sql.Connection;

public class Main {
    public static void main(String[] args) {
        // Ensure DB and tables exist, then launch UI on EDT
        try (Connection conn = DBConnection.getConnection()) {
            DBSetup.setupTables(conn);
        } catch (Exception e) {
            e.printStackTrace();
        }

        SwingUtilities.invokeLater(() -> {
            LoginForm login = new LoginForm();
            login.setVisible(true);
        });
    }
}
