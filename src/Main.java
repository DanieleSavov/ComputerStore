import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class Main {

    static final String URL =
        "jdbc:sqlserver://localhost:1433;"
        + "databaseName=ComputerStore;"
        + "integratedSecurity=true;"
        + "encrypt=true;"
        + "trustServerCertificate=true;";

    public static void main(String[] args) {
        SwingUtilities.invokeLater(Main::createGUI);
    }

    static void createGUI() {
        JFrame frame = new JFrame("ComputerStore");
        frame.setSize(1000, 600);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocationRelativeTo(null);
        frame.setLayout(new BorderLayout(10, 10));

        JLabel title = new JLabel(
            "Система за управление на компютърни компоненти",
            SwingConstants.CENTER
        );

        title.setFont(new Font("Arial", Font.BOLD, 22));
        title.setBorder(
            BorderFactory.createEmptyBorder(20, 10, 20, 10)
        );

        JPanel header = new JPanel(new BorderLayout());

JLabel author = new JLabel(
    "Изготвил: Даниеле Савов | Факултетен номер: 24180077",
    SwingConstants.CENTER
);

author.setFont(new Font("Arial", Font.PLAIN, 16));
author.setBorder(
    BorderFactory.createEmptyBorder(0, 0, 15, 0)
);

header.add(title, BorderLayout.NORTH);
header.add(author, BorderLayout.SOUTH);

frame.add(header, BorderLayout.NORTH);

        String[] columns = {
            "ID", "Компонент", "Категория",
            "Производител", "Цена", "Количество"
        };

        DefaultTableModel model =
            new DefaultTableModel(columns, 0) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };

        JTable table = new JTable(model);
        table.setRowHeight(30);
        table.setFont(new Font("Arial", Font.PLAIN, 14));

        frame.add(new JScrollPane(table), BorderLayout.CENTER);

        try (Connection conn = DriverManager.getConnection(URL);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(
                 "SELECT * FROM components ORDER BY id")) {

            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt("id"),
                    rs.getString("name"),
                    rs.getString("category"),
                    rs.getString("manufacturer"),
                    rs.getBigDecimal("price"),
                    rs.getInt("quantity")
                });
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(frame, e.getMessage());
        }
JPanel buttons = new JPanel();

JButton addButton = new JButton("Добави");
JButton deleteButton = new JButton("Изтрий");
JButton refreshButton = new JButton("Обнови");

buttons.add(addButton);
buttons.add(deleteButton);
buttons.add(refreshButton);

frame.add(buttons, BorderLayout.SOUTH);

frame.setVisible(true);

refreshButton.addActionListener(e -> {
    try (Connection conn = DriverManager.getConnection(URL);
         Statement stmt = conn.createStatement();
         ResultSet rs = stmt.executeQuery(
             "SELECT * FROM components ORDER BY id")) {

        model.setRowCount(0);

        while (rs.next()) {
            model.addRow(new Object[]{
                rs.getInt("id"),
                rs.getString("name"),
                rs.getString("category"),
                rs.getString("manufacturer"),
                rs.getBigDecimal("price"),
                rs.getInt("quantity")
            });
        }

    } catch (SQLException ex) {
        JOptionPane.showMessageDialog(frame, ex.getMessage());
    }
});

addButton.addActionListener(e -> {

    JTextField nameField = new JTextField();
    JTextField categoryField = new JTextField();
    JTextField manufacturerField = new JTextField();
    JTextField priceField = new JTextField();
    JTextField quantityField = new JTextField();

    Object[] fields = {
        "Име:", nameField,
        "Категория:", categoryField,
        "Производител:", manufacturerField,
        "Цена:", priceField,
        "Количество:", quantityField
    };

    int result = JOptionPane.showConfirmDialog(
        frame, fields, "Добавяне на компонент",
        JOptionPane.OK_CANCEL_OPTION
    );

    if (result == JOptionPane.OK_OPTION) {
        try {
            String name = nameField.getText().trim();
            String category = categoryField.getText().trim();
            String manufacturer = manufacturerField.getText().trim();

            java.math.BigDecimal price =
                new java.math.BigDecimal(priceField.getText().trim());

            int quantity =
                Integer.parseInt(quantityField.getText().trim());

            if (name.isEmpty() || category.isEmpty()
                    || manufacturer.isEmpty()
                    || price.signum() < 0 || quantity < 0) {
                JOptionPane.showMessageDialog(
                    frame, "Въведете валидни данни!"
                );
                return;
            }

            String sql = "INSERT INTO components "
                + "(name, category, manufacturer, price, quantity) "
                + "VALUES (?, ?, ?, ?, ?)";

            try (Connection conn = DriverManager.getConnection(URL);
                 PreparedStatement ps = conn.prepareStatement(sql)) {

                ps.setString(1, name);
                ps.setString(2, category);
                ps.setString(3, manufacturer);
                ps.setBigDecimal(4, price);
                ps.setInt(5, quantity);

                ps.executeUpdate();
            }

            refreshButton.doClick();

            JOptionPane.showMessageDialog(
                frame, "Компонентът е добавен успешно!"
            );

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(
                frame, "Грешка: " + ex.getMessage()
            );
        }
    }
});

deleteButton.addActionListener(e -> {

    int selectedRow = table.getSelectedRow();

    if (selectedRow == -1) {
        JOptionPane.showMessageDialog(
            frame, "Моля, изберете компонент!"
        );
        return;
    }

    int id = (int) model.getValueAt(selectedRow, 0);

    int confirm = JOptionPane.showConfirmDialog(
        frame,
        "Сигурни ли сте, че искате да изтриете компонента?",
        "Потвърждение",
        JOptionPane.YES_NO_OPTION
    );

    if (confirm == JOptionPane.YES_OPTION) {

        String sql = "DELETE FROM components WHERE id = ?";

        try (Connection conn = DriverManager.getConnection(URL);
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            ps.executeUpdate();

            refreshButton.doClick();

            JOptionPane.showMessageDialog(
                frame, "Компонентът е изтрит успешно!"
            );

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(
                frame, "Грешка: " + ex.getMessage()
            );
        }
    }
});

        frame.setVisible(true);
    }
}