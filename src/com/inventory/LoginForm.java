package com.inventory;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;

public class LoginForm extends JFrame {
    public LoginForm() {
        setTitle("Inventory - Login");
        setSize(320,180);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        init();
    }

    private void init() {
        var panel = new JPanel(new GridLayout(3,2,6,6));
        var lblUser = new JLabel("Username:");
        var txtUser = new JTextField();
        var lblPass = new JLabel("Password:");
        var txtPass = new JPasswordField();
        var btnLogin = new JButton("Login");

        panel.setBorder(BorderFactory.createEmptyBorder(10,10,10,10));
        panel.add(lblUser); panel.add(txtUser);
        panel.add(lblPass); panel.add(txtPass);
        panel.add(new JLabel()); panel.add(btnLogin);
        add(panel);

        btnLogin.addActionListener((ActionEvent e) -> {
            String u = txtUser.getText().trim();
            String p = new String(((JPasswordField)txtPass).getPassword());
            // simple hardcoded auth for demo
            if (u.equals("admin") && p.equals("admin")) {
                MainFrame mf = new MainFrame();
                mf.setVisible(true);
                this.dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Invalid credentials. Use admin/admin", "Login Failed", JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}
