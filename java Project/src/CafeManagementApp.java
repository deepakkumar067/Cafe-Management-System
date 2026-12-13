import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Vector;
import java.util.regex.Pattern;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.RowFilter;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableModel;
import javax.swing.table.TableRowSorter;

public class CafeManagementApp {
    static final String PROJECT_TITLE = "Café Management System";
    static final String STUDENT_NAME = "Deepak Kumar";
    static final String STUDENT_ID = "2444536";

    private static final Color ESPRESSO_HEADER = new Color(46, 32, 24);
    private static final Color WARM_CREAM = new Color(250, 247, 242);
    private static final Color CARD_WHITE = Color.WHITE;
    private static final Color ROW_ALT = new Color(252, 249, 245);
    private static final Color ROW_SELECTED = new Color(243, 226, 206);
    private static final Color ROAST_BUTTON = new Color(128, 68, 34);
    private static final Color BORDER_SOFT = new Color(216, 206, 194);
    private static final Color GRID_LINE = new Color(196, 184, 170);
    private static final Color TEXT_PRIMARY = new Color(36, 28, 22);

    JScrollPane scrollPane;
    JTable table;
    private JTextField tfSearch;
    private TableRowSorter<TableModel> sorter;

    String connectionUrl ="jdbc:sqlserver://localhost:1433;"
    + "DatabaseName=Café Management System;encrypt=true;"
    + "trustServerCertificate=true;user=sa;password=infdb@dm1n";
    

    public JMenuBar createMenuBar() {
        JMenuBar menuBar = new JMenuBar();
        menuBar.setBackground(CARD_WHITE);
        menuBar.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_SOFT));

        // File menu
        JMenu menu = new JMenu("File");
        menu.setMnemonic(KeyEvent.VK_F);

        JMenuItem menuItem = new JMenuItem("Exit", KeyEvent.VK_X);
        menuItem.addActionListener(e -> System.exit(0));
        menu.add(menuItem);
        menuBar.add(menu);

        // Data menu
        menu = new JMenu("Data");
        menu.setMnemonic(KeyEvent.VK_D);

        JMenuItem itemCreate = new JMenuItem("Create new", KeyEvent.VK_N);
        itemCreate.addActionListener(e -> createNew());
        menu.add(itemCreate);

        JMenuItem itemDelete = new JMenuItem("Delete row", KeyEvent.VK_D);
        itemDelete.addActionListener(e -> deleteRow());
        menu.add(itemDelete);

        JMenuItem itemRefresh = new JMenuItem("Refresh table", KeyEvent.VK_R);
        itemRefresh.addActionListener(e -> refreshTable());
        menu.add(itemRefresh);
        menuBar.add(menu);

        // Help menu with About dialog
        JMenu helpMenu = new JMenu("Help");
        helpMenu.setMnemonic(KeyEvent.VK_H);

        JMenuItem aboutItem = new JMenuItem("About", KeyEvent.VK_A);
        aboutItem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String aboutMessage =
                    PROJECT_TITLE + " (Version 1.0)\n"
                    + "------------------------------------------------------------\n\n"
                    + "Overview:\n"
                    + "A desktop point-of-sale and inventory management solution designed\n"
                    + "to streamline daily café operations. Built with Java Swing and\n"
                    + "Microsoft SQL Server (JDBC), it provides real-time menu tracking,\n"
                    + "stock level monitoring, and secure database record management.\n\n"
                    + "Key Features:\n"
                    + "• Live Inventory View: Sortable, real-time display of menu items.\n"
                    + "• Stock Management: Instant creation and removal of menu records.\n"
                    + "• Data Integrity: Parameterized SQL queries to prevent data corruption.\n\n"
                    + "Developed by: " + STUDENT_NAME + " (" + STUDENT_ID + ")";

                JOptionPane.showMessageDialog(
                    scrollPane,
                    aboutMessage,
                    "About " + PROJECT_TITLE,
                    JOptionPane.INFORMATION_MESSAGE
                );
            }
        });
        helpMenu.add(aboutItem);
        menuBar.add(helpMenu);

        return menuBar;
    }

    public Container createContentPane() {
        JPanel contentPane = new JPanel(new BorderLayout());
        contentPane.setBackground(WARM_CREAM);
        contentPane.setOpaque(true);

        // Top section: Centered bigger title, Name & ID below it, Search by item name & Clear below that
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(WARM_CREAM);

        JPanel bannerPanel = new JPanel(new GridLayout(2, 1, 0, 4));
        bannerPanel.setBackground(ESPRESSO_HEADER);
        bannerPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 2, 0, ROAST_BUTTON),
                BorderFactory.createEmptyBorder(10, 14, 10, 14)
        ));

        JLabel lblProject = new JLabel(PROJECT_TITLE, SwingConstants.CENTER);
        lblProject.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblProject.setForeground(Color.WHITE);

        JLabel lblStudent = new JLabel("Name: " + STUDENT_NAME + "  |  Student ID: " + STUDENT_ID,
                SwingConstants.CENTER);
        lblStudent.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblStudent.setForeground(new Color(238, 228, 216));

        bannerPanel.add(lblProject);
        bannerPanel.add(lblStudent);

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 8));
        searchPanel.setBackground(WARM_CREAM);
        searchPanel.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_SOFT));

        JLabel lblSearch = new JLabel("Item Name:");
        lblSearch.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblSearch.setForeground(TEXT_PRIMARY);
        searchPanel.add(lblSearch);

        tfSearch = new JTextField(20);
        tfSearch.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        searchPanel.add(tfSearch);

        JButton btnSearch = createButton("Search by item name", ROAST_BUTTON, Color.WHITE);
        JButton btnClear = createButton("Clear", CARD_WHITE, TEXT_PRIMARY);

        btnSearch.addActionListener(e -> filterByItemName());
        tfSearch.addActionListener(e -> filterByItemName());
        tfSearch.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                filterByItemName();
            }
        });
        btnClear.addActionListener(e -> {
            tfSearch.setText("");
            filterByItemName();
        });

        searchPanel.add(btnSearch);
        searchPanel.add(btnClear);

        topPanel.add(bannerPanel, BorderLayout.NORTH);
        topPanel.add(searchPanel, BorderLayout.SOUTH);
        contentPane.add(topPanel, BorderLayout.NORTH);

        // Center: Styled JTable inside a ScrollPane with visible row and column grid lines
        table = new JTable();
        table.setPreferredScrollableViewportSize(new Dimension(650, 200));
        table.setFillsViewportHeight(true);
        table.setRowHeight(26);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        table.setForeground(TEXT_PRIMARY);
        table.setSelectionBackground(ROW_SELECTED);
        table.setSelectionForeground(TEXT_PRIMARY);
        table.setGridColor(GRID_LINE);
        table.setShowHorizontalLines(true);
        table.setShowVerticalLines(true);
        table.setIntercellSpacing(new Dimension(1, 1));
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        table.getTableHeader().setBackground(new Color(241, 234, 225));
        table.getTableHeader().setForeground(TEXT_PRIMARY);
        table.getTableHeader().setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, GRID_LINE));

        refreshTable();

        scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createEmptyBorder(12, 12, 10, 12),
                BorderFactory.createLineBorder(BORDER_SOFT)
        ));
        scrollPane.getViewport().setBackground(CARD_WHITE);
        contentPane.add(scrollPane, BorderLayout.CENTER);

        // Bottom Toolbar: Quick-access buttons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 14, 10));
        buttonPanel.setBackground(WARM_CREAM);
        buttonPanel.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, BORDER_SOFT));

        JButton btnAdd = createButton("Add New Item", ROAST_BUTTON, Color.WHITE);
        JButton btnDelete = createButton("Delete Selected", CARD_WHITE, TEXT_PRIMARY);
        JButton btnRefresh = createButton("Refresh", CARD_WHITE, TEXT_PRIMARY);

        btnAdd.addActionListener(e -> createNew());
        btnDelete.addActionListener(e -> deleteRow());
        btnRefresh.addActionListener(e -> refreshTable());

        buttonPanel.add(btnAdd);
        buttonPanel.add(btnDelete);
        buttonPanel.add(btnRefresh);

        contentPane.add(buttonPanel, BorderLayout.SOUTH);

        return contentPane;
    }

    private JButton createButton(String text, Color bg, Color fg) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_SOFT),
                BorderFactory.createEmptyBorder(6, 14, 6, 14)
        ));
        return btn;
    }

    private void applyTableStyling() {
        DefaultTableCellRenderer cellRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(tbl, value, isSelected, hasFocus, row, column);
                if (!isSelected) {
                    c.setBackground(row % 2 == 0 ? CARD_WHITE : ROW_ALT);
                    c.setForeground(TEXT_PRIMARY);
                }
                setHorizontalAlignment((column == 0 || column == 3 || column == 4)
                        ? SwingConstants.CENTER : SwingConstants.LEFT);
                return c;
            }
        };

        for (int i = 0; i < table.getColumnModel().getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(cellRenderer);
        }
    }

    private void filterByItemName() {
        if (sorter == null || tfSearch == null) {
            return;
        }
        String query = tfSearch.getText().trim();
        if (query.isEmpty()) {
            sorter.setRowFilter(null);
        } else {
            // Column 1 is "Item Name"
            sorter.setRowFilter(RowFilter.regexFilter("(?i)" + Pattern.quote(query), 1));
        }
    }

    private TableModel selectData() {
        try (
            Connection conn = DriverManager.getConnection(connectionUrl);
            Statement stmt = conn.createStatement();
        ) {
            String strSelect = "SELECT id, item_name, category, price, stock_qty FROM menu_item ORDER BY id";
            ResultSet rset = stmt.executeQuery(strSelect);

            Vector<String> columnNames = new Vector<>();
            columnNames.add("ID");
            columnNames.add("Item Name");
            columnNames.add("Category");
            columnNames.add("Price ($)");
            columnNames.add("Stock Qty");

            Vector<Vector<String>> data = new Vector<>();

            while (rset.next()) {
                int id = rset.getInt("id");
                String itemName = rset.getString("item_name");
                String category = rset.getString("category");
                double price = rset.getDouble("price");
                int qty = rset.getInt("stock_qty");

                Vector<String> currentRow = new Vector<>();
                currentRow.add(String.valueOf(id));
                currentRow.add(itemName);
                currentRow.add(category);
                currentRow.add(String.format("%.2f", price));
                currentRow.add(String.valueOf(qty));

                data.add(currentRow);
            }

            return new DefaultTableModel(data, columnNames) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(scrollPane, "Database Error: " + ex.toString());
        }

        return new DefaultTableModel();
    }

    private void refreshTable() {
        if (table != null) {
            TableModel model = selectData();
            table.setModel(model);
            sorter = new TableRowSorter<>(model);
            table.setRowSorter(sorter);
            applyTableStyling();
            filterByItemName();
        }
    }

    private void createNew() {
        JFrame frame = new JFrame("Add New Menu Item");
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(WARM_CREAM);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        Font labelFont = new Font("Segoe UI", Font.BOLD, 12);
        Font inputFont = new Font("Segoe UI", Font.PLAIN, 13);

        JTextField tfId = new JTextField(15);
        JTextField tfItemName = new JTextField(15);
        JTextField tfCategory = new JTextField(15);
        JTextField tfPrice = new JTextField(15);
        JTextField tfQty = new JTextField(15);

        tfId.setFont(inputFont);
        tfItemName.setFont(inputFont);
        tfCategory.setFont(inputFont);
        tfPrice.setFont(inputFont);
        tfQty.setFont(inputFont);

        addFieldToForm(panel, gbc, "Item ID:", tfId, labelFont, 0);
        addFieldToForm(panel, gbc, "Item Name:", tfItemName, labelFont, 1);
        addFieldToForm(panel, gbc, "Category:", tfCategory, labelFont, 2);
        addFieldToForm(panel, gbc, "Price ($):", tfPrice, labelFont, 3);
        addFieldToForm(panel, gbc, "Stock Qty:", tfQty, labelFont, 4);

        JButton bInsert = createButton("Save Item", ROAST_BUTTON, Color.WHITE);

        bInsert.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                try {
                    int id = Integer.parseInt(tfId.getText().trim());
                    String itemName = tfItemName.getText().trim();
                    String category = tfCategory.getText().trim();
                    float price = Float.parseFloat(tfPrice.getText().trim());
                    int qty = Integer.parseInt(tfQty.getText().trim());

                    if (insertData(id, itemName, category, price, qty)) {
                        refreshTable();
                        frame.dispose();
                    }
                } catch (NumberFormatException nfe) {
                    JOptionPane.showMessageDialog(frame, "Please ensure ID, Price, and Qty are valid numbers.",
                            "Input Error", JOptionPane.ERROR_MESSAGE);
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(frame, ex.toString(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        gbc.gridx = 1;
        gbc.gridy = 5;
        gbc.anchor = GridBagConstraints.EAST;
        panel.add(bInsert, gbc);

        frame.add(panel);
        frame.pack();
        frame.setSize(380, 330);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    private void addFieldToForm(JPanel panel, GridBagConstraints gbc, String labelText, JTextField textField, Font font, int row) {
        gbc.gridx = 0;
        gbc.gridy = row;
        JLabel label = new JLabel(labelText);
        label.setFont(font);
        label.setForeground(TEXT_PRIMARY);
        panel.add(label, gbc);

        gbc.gridx = 1;
        panel.add(textField, gbc);
    }

    private boolean insertData(int id, String itemName, String category, float price, int qty) {
        String sqlInsert = "INSERT INTO menu_item (id, item_name, category, price, stock_qty) VALUES (?, ?, ?, ?, ?)";
        try (
            Connection conn = DriverManager.getConnection(connectionUrl);
            PreparedStatement pstmt = conn.prepareStatement(sqlInsert)
        ) {
            pstmt.setInt(1, id);
            pstmt.setString(2, itemName);
            pstmt.setString(3, category);
            pstmt.setFloat(4, price);
            pstmt.setInt(5, qty);
            pstmt.executeUpdate();
            return true;
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(scrollPane, "Database Error: " + ex.toString());
        }
        return false;
    }

    private void deleteRow() {
        if (table == null) return;
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(scrollPane, "Please select a row in the table to delete.");
            return;
        }

        int modelRow = table.convertRowIndexToModel(row);
        int id = Integer.parseInt(table.getModel().getValueAt(modelRow, 0).toString());
        Object nameObj = table.getModel().getValueAt(modelRow, 1);
        String itemName = nameObj != null ? nameObj.toString() : ("ID " + id);

        int confirm = JOptionPane.showConfirmDialog(
                scrollPane,
                "Are you sure you want to delete \"" + itemName + "\" (ID: " + id + ")?",
                "Delete",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        String sqlDelete = "DELETE FROM menu_item WHERE id=?";
        try (
            Connection conn = DriverManager.getConnection(connectionUrl);
            PreparedStatement pstmt = conn.prepareStatement(sqlDelete)
        ) {
            pstmt.setInt(1, id);
            pstmt.executeUpdate();
            refreshTable();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(scrollPane, "Database Error: " + ex.toString());
        }
    }

    private static void createAndShowGUI() {
        JFrame frame = new JFrame(PROJECT_TITLE);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        CafeManagementApp app = new CafeManagementApp();
        frame.setJMenuBar(app.createMenuBar());
        frame.setContentPane(app.createContentPane());

        frame.setSize(800, 480);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                createAndShowGUI();
            }
        });
    }
}