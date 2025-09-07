package com.inventory;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.time.LocalDateTime;

public class BillingPanel extends JPanel {
    private JComboBox<CustomerItem> cbCustomers;
    private DefaultTableModel modelProducts;
    private JTable tblProducts;
    private DefaultTableModel modelCart;
    private JTable tblCart;
    private JLabel lblTotal;

    public BillingPanel() {
        setLayout(new BorderLayout(8,8));
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        cbCustomers = new JComboBox<>();
        top.add(new JLabel("Customer:"));
        top.add(cbCustomers);
        JButton btnRefresh = new JButton("Refresh Customers");
        top.add(btnRefresh);
        add(top, BorderLayout.NORTH);

        modelProducts = new DefaultTableModel(new Object[]{"ID","Name","Price","Qty"},0) {
            public boolean isCellEditable(int r,int c){ return false; }
        };
        tblProducts = new JTable(modelProducts);
        modelCart = new DefaultTableModel(new Object[]{"ProductID","Name","Price","Qty","Subtotal"},0) {
            public boolean isCellEditable(int r,int c){ return false; }
        };
        tblCart = new JTable(modelCart);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, new JScrollPane(tblProducts), new JScrollPane(tblCart));
        split.setResizeWeight(0.6);
        add(split, BorderLayout.CENTER);

        JPanel south = new JPanel();
        var btnAdd = new JButton("Add to Cart");
        var btnRemove = new JButton("Remove");
        var btnCheckout = new JButton("Checkout");
        lblTotal = new JLabel("Total: 0.00");
        south.add(btnAdd); south.add(btnRemove); south.add(btnCheckout); south.add(lblTotal);
        add(south, BorderLayout.SOUTH);

        loadProducts();
        loadCustomers();

        btnRefresh.addActionListener(e -> loadCustomers());
        btnAdd.addActionListener(e -> {
            int r = tblProducts.getSelectedRow();
            if (r==-1) { JOptionPane.showMessageDialog(this,"Select a product"); return; }
            Integer pid = (Integer) modelProducts.getValueAt(r,0);
            String name = (String) modelProducts.getValueAt(r,1);
            Double price = (Double) modelProducts.getValueAt(r,2);
            String qtyStr = JOptionPane.showInputDialog(this,"Quantity:");
            if (qtyStr==null) return;
            int q = Integer.parseInt(qtyStr);
            modelCart.addRow(new Object[]{pid,name,price,q, price*q});
            updateTotal();
        });

        btnRemove.addActionListener(e -> {
            int r = tblCart.getSelectedRow();
            if (r!=-1) modelCart.removeRow(r);
            updateTotal();
        });

        btnCheckout.addActionListener(e -> {
            if (cbCustomers.getSelectedItem()==null) { JOptionPane.showMessageDialog(this,"Select customer"); return; }
            if (modelCart.getRowCount()==0) { JOptionPane.showMessageDialog(this,"Cart empty"); return; }
            CustomerItem ci = (CustomerItem) cbCustomers.getSelectedItem();
            double total = 0;
            try (Connection conn = DBConnection.getConnection()) {
                conn.setAutoCommit(false);
                try (PreparedStatement psInv = conn.prepareStatement("INSERT INTO invoices(customer_id,total,created_at) VALUES(?,?,?)", Statement.RETURN_GENERATED_KEYS)) {
                    for (int i=0;i<modelCart.getRowCount();i++) total += (Double) modelCart.getValueAt(i,4);
                    psInv.setInt(1, ci.id);
                    psInv.setDouble(2, total);
                    psInv.setString(3, LocalDateTime.now().toString());
                    psInv.executeUpdate();
                    try (ResultSet gen = psInv.getGeneratedKeys()) {
                        if (gen.next()) {
                            int invId = gen.getInt(1);
                            try (PreparedStatement psItem = conn.prepareStatement("INSERT INTO invoice_items(invoice_id,product_id,qty,price) VALUES(?,?,?,?)");
                                 PreparedStatement psUpd = conn.prepareStatement("UPDATE products SET qty = qty - ? WHERE id = ?")) {
                                for (int i=0;i<modelCart.getRowCount();i++) {
                                    int pid = (Integer) modelCart.getValueAt(i,0);
                                    int q = (Integer) modelCart.getValueAt(i,3);
                                    double pr = (Double) modelCart.getValueAt(i,2);
                                    psItem.setInt(1, invId);
                                    psItem.setInt(2, pid);
                                    psItem.setInt(3, q);
                                    psItem.setDouble(4, pr);
                                    psItem.executeUpdate();

                                    psUpd.setInt(1, q);
                                    psUpd.setInt(2, pid);
                                    psUpd.executeUpdate();
                                }
                            }
                        }
                    }
                }
                conn.commit();
                JOptionPane.showMessageDialog(this,"Checkout successful. Total: "+total);
                modelCart.setRowCount(0);
                updateTotal();
                loadProducts();
            } catch (Exception ex) { ex.printStackTrace(); JOptionPane.showMessageDialog(this,"Error during checkout: "+ex.getMessage()); }
        });
    }

    private void loadProducts() {
        modelProducts.setRowCount(0);
        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT id,name,price,qty FROM products")) {
            while (rs.next()) {
                modelProducts.addRow(new Object[]{rs.getInt(1), rs.getString(2), rs.getDouble(3), rs.getInt(4)});
            }
        } catch (Exception e) { e.printStackTrace(); }
    }

    private void loadCustomers() {
        cbCustomers.removeAllItems();
        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT id,name FROM customers")) {
            while (rs.next()) {
                cbCustomers.addItem(new CustomerItem(rs.getInt(1), rs.getString(2)));
            }
        } catch (Exception e) { e.printStackTrace(); }
    }

    private void updateTotal() {
        double total = 0;
        for (int i=0;i<modelCart.getRowCount();i++) total += (Double) modelCart.getValueAt(i,4);
        lblTotal.setText(String.format("Total: %.2f", total));
    }

    static class CustomerItem {
        int id; String name;
        CustomerItem(int id,String name){ this.id=id; this.name=name; }
        public String toString(){ return name + " (id:"+id+")"; }
    }
}
