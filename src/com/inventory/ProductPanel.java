package com.inventory;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class ProductPanel extends JPanel {
    private DefaultTableModel model;
    private JTable table;

    public ProductPanel() {
        setLayout(new BorderLayout());
        model = new DefaultTableModel(new Object[]{"ID","Name","Price","Qty"},0) {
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
            if (r==-1) { JOptionPane.showMessageDialog(this,"Select a product"); return; }
            Integer id = (Integer) model.getValueAt(r,0);
            showEditDialog(id);
        });
        btnDelete.addActionListener(e -> {
            int r = table.getSelectedRow();
            if (r==-1) { JOptionPane.showMessageDialog(this,"Select a product"); return; }
            Integer id = (Integer) model.getValueAt(r,0);
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement("DELETE FROM products WHERE id = ?")) {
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
             ResultSet rs = st.executeQuery("SELECT id,name,price,qty FROM products")) {
            while (rs.next()) {
                model.addRow(new Object[]{rs.getInt(1), rs.getString(2), rs.getDouble(3), rs.getInt(4)});
            }
        } catch (Exception e) { e.printStackTrace(); }
    }

    private void showEditDialog(Integer id) {
        JTextField name = new JTextField();
        JTextField price = new JTextField();
        JTextField qty = new JTextField();
        if (id!=null) {
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement("SELECT name,price,qty FROM products WHERE id = ?")) {
                ps.setInt(1,id);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        name.setText(rs.getString(1));
                        price.setText(String.valueOf(rs.getDouble(2)));
                        qty.setText(String.valueOf(rs.getInt(3)));
                    }
                }
            } catch (Exception e) { e.printStackTrace(); }
        }
        Object[] fields = {"Name", name, "Price", price, "Qty", qty};
        int opt = JOptionPane.showConfirmDialog(this, fields, id==null ? "Add Product" : "Edit Product", JOptionPane.OK_CANCEL_OPTION);
        if (opt==JOptionPane.OK_OPTION) {
            try (Connection conn = DBConnection.getConnection()) {
                if (id==null) {
                    try (PreparedStatement ps = conn.prepareStatement("INSERT INTO products(name,price,qty) VALUES(?,?,?)")) {
                        ps.setString(1, name.getText().trim());
                        ps.setDouble(2, Double.parseDouble(price.getText().trim()));
                        ps.setInt(3, Integer.parseInt(qty.getText().trim()));
                        ps.executeUpdate();
                    }
                } else {
                    try (PreparedStatement ps = conn.prepareStatement("UPDATE products SET name=?,price=?,qty=? WHERE id=?")) {
                        ps.setString(1, name.getText().trim());
                        ps.setDouble(2, Double.parseDouble(price.getText().trim()));
                        ps.setInt(3, Integer.parseInt(qty.getText().trim()));
                        ps.setInt(4, id);
                        ps.executeUpdate();
                    }
                }
                loadData();
            } catch (Exception ex) { JOptionPane.showMessageDialog(this,"Error: "+ex.getMessage()); ex.printStackTrace(); }
        }
    }
}
