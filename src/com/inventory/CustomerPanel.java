package com.inventory;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class CustomerPanel extends JPanel {
    private DefaultTableModel model;
    private JTable table;

    public CustomerPanel() {
        setLayout(new BorderLayout());
        model = new DefaultTableModel(new Object[]{"ID","Name","Phone"},0) {
            public boolean isCellEditable(int r,int c){ return false; }
        };
        table = new JTable(model);
        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel south = new JPanel();
        var btnAdd = new JButton("Add");
        var btnEdit = new JButton("Edit");
        var btnDelete = new JButton("Delete");
        south.add(btnAdd); south.add(btnEdit); south.add(btnDelete);
        add(south, BorderLayout.SOUTH);

        loadData();

        btnAdd.addActionListener(e -> showEditDialog(null));
        btnEdit.addActionListener(e -> {
            int r = table.getSelectedRow();
            if (r==-1) { JOptionPane.showMessageDialog(this,"Select a customer"); return; }
            Integer id = (Integer) model.getValueAt(r,0);
            showEditDialog(id);
        });
        btnDelete.addActionListener(e -> {
            int r = table.getSelectedRow();
            if (r==-1) { JOptionPane.showMessageDialog(this,"Select a customer"); return; }
            Integer id = (Integer) model.getValueAt(r,0);
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement("DELETE FROM customers WHERE id = ?")) {
                ps.setInt(1, id);
                ps.executeUpdate();
                loadData();
            } catch (Exception ex) { ex.printStackTrace(); }
        });
    }

    private void loadData() {
        model.setRowCount(0);
        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT id,name,phone FROM customers")) {
            while (rs.next()) {
                model.addRow(new Object[]{rs.getInt(1), rs.getString(2), rs.getString(3)});
            }
        } catch (Exception e) { e.printStackTrace(); }
    }

    private void showEditDialog(Integer id) {
        JTextField name = new JTextField();
        JTextField phone = new JTextField();
        if (id!=null) {
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement("SELECT name,phone FROM customers WHERE id = ?")) {
                ps.setInt(1,id);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        name.setText(rs.getString(1));
                        phone.setText(rs.getString(2));
                    }
                }
            } catch (Exception e) { e.printStackTrace(); }
        }
        Object[] fields = {"Name", name, "Phone", phone};
        int opt = JOptionPane.showConfirmDialog(this, fields, id==null ? "Add Customer" : "Edit Customer", JOptionPane.OK_CANCEL_OPTION);
        if (opt==JOptionPane.OK_OPTION) {
            try (Connection conn = DBConnection.getConnection()) {
                if (id==null) {
                    try (PreparedStatement ps = conn.prepareStatement("INSERT INTO customers(name,phone) VALUES(?,?)")) {
                        ps.setString(1, name.getText().trim());
                        ps.setString(2, phone.getText().trim());
                        ps.executeUpdate();
                    }
                } else {
                    try (PreparedStatement ps = conn.prepareStatement("UPDATE customers SET name=?,phone=? WHERE id=?")) {
                        ps.setString(1, name.getText().trim());
                        ps.setString(2, phone.getText().trim());
                        ps.setInt(3, id);
                        ps.executeUpdate();
                    }
                }
                loadData();
            } catch (Exception ex) { JOptionPane.showMessageDialog(this,"Error: "+ex.getMessage()); ex.printStackTrace(); }
        }
    }
}
