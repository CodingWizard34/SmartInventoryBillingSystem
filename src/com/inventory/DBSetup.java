package com.inventory;

import java.sql.Connection;
import java.sql.Statement;

public class DBSetup {
    public static void setupTables(Connection conn) {
        try (Statement st = conn.createStatement()) {
            String products = "CREATE TABLE IF NOT EXISTS products (id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT NOT NULL, price REAL NOT NULL, qty INTEGER NOT NULL)";
            String customers = "CREATE TABLE IF NOT EXISTS customers (id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT NOT NULL, phone TEXT)";
            String invoices = "CREATE TABLE IF NOT EXISTS invoices (id INTEGER PRIMARY KEY AUTOINCREMENT, customer_id INTEGER, total REAL, created_at TEXT)";
            String invoice_items = "CREATE TABLE IF NOT EXISTS invoice_items (id INTEGER PRIMARY KEY AUTOINCREMENT, invoice_id INTEGER, product_id INTEGER, qty INTEGER, price REAL)";
            st.execute(products);
            st.execute(customers);
            st.execute(invoices);
            st.execute(invoice_items);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
