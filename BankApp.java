import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.util.*;
// ===== Database Connection =====
import java.sql.Connection;
import java.sql.DriverManager;

// Constants
class Constants {
    static final String CURRENCY = "₹";
    static final Insets INSETS = new Insets(5, 5, 5, 5);
}

public class DatabaseConnection {
    private static final String URL = "jdbc:postgresql://localhost:5432/bankdb";
    private static final String USER = "postgres";
    private static final String PASSWORD = "newpass1";
    // <-- Must match your new password

    public static Connection getConnection() {
        try {
            Class.forName("org.postgresql.Driver");
            return DriverManager.getConnection(URL, USER, PASSWORD);
        } catch (Exception e) {
            System.out.println("? Database connection failed: " + e.getMessage());
            return null;
        }
    }
}

// ===== Bank Logic =====
class Bank {

    public boolean register(String name, String email, String password, double balance) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            if (conn == null)
                return false;
            String sql = "INSERT INTO users (name, email, password, balance) VALUES (?, ?, ?, ?)";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, name);
            ps.setString(2, email);
            ps.setString(3, password);
            ps.setDouble(4, balance);
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error: " + e.getMessage());
            return false;
        }
    }

    public User login(String email, String password) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            if (conn == null)
                return null;
            String sql = "SELECT * FROM users WHERE email = ? AND password = ?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, email);
            ps.setString(2, password);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return new User(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("email"),
                        rs.getString("password"),
                        rs.getDouble("balance"));
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Login error: " + e.getMessage());
        }
        return null;
    }

    public boolean deposit(User user, double amount) {
        if (amount <= 0)
            return false;
        user.balance += amount;
        return updateBalance(user);
    }

    public boolean withdraw(User user, double amount) {
        if (amount <= 0 || user.balance < amount)
            return false;
        user.balance -= amount;
        return updateBalance(user);
    }

    private boolean updateBalance(User user) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            if (conn == null)
                return false;
            String sql = "UPDATE users SET balance = ? WHERE id = ?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setDouble(1, user.balance);
            ps.setInt(2, user.id);
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Update error: " + e.getMessage());
            return false;
        }
    }
}

// ===== User Class =====
class User {
    int id;
    String name, email, password;
    double balance;

    public User(int id, String name, String email, String password, double balance) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.password = password;
        this.balance = balance;
    }
}

// ====== Main Application ======
public class BankApp {
    private static Bank bank = new Bank();

    public static void main(String[] args) {
        SwingUtilities.invokeLater(LoginFrame::new);
    }

    // ---------- LOGIN FRAME ----------
    static class LoginFrame extends JFrame {
        JTextField emailField;
        JPasswordField passField;

        LoginFrame() {
            setTitle("Bank Login");
            setSize(350, 220);
            setLayout(new GridBagLayout());
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.insets = Constants.INSETS;

            gbc.gridx = 0;
            gbc.gridy = 0;
            add(new JLabel("Email:"), gbc);
            gbc.gridx = 1;
            emailField = new JTextField(20);
            add(emailField, gbc);

            gbc.gridx = 0;
            gbc.gridy = 1;
            add(new JLabel("Password:"), gbc);
            gbc.gridx = 1;
            passField = new JPasswordField(20);
            add(passField, gbc);

            JButton loginBtn = new JButton("Login");
            JButton regBtn = new JButton("Register");
            gbc.gridx = 0;
            gbc.gridy = 2;
            add(loginBtn, gbc);
            gbc.gridx = 1;
            add(regBtn, gbc);

            loginBtn.addActionListener(e -> {
                String email = emailField.getText().trim();
                String pass = new String(passField.getPassword());
                User u = bank.login(email, pass);
                if (u != null) {
                    JOptionPane.showMessageDialog(this, "Login successful!");
                    dispose();
                    new Dashboard(u);
                } else {
                    JOptionPane.showMessageDialog(this, "Invalid credentials!");
                }
            });

            regBtn.addActionListener(e -> {
                dispose();
                new RegisterFrame();
            });

            setDefaultCloseOperation(EXIT_ON_CLOSE);
            setVisible(true);
        }
    }

    // ---------- REGISTER FRAME ----------
    static class RegisterFrame extends JFrame {
        JTextField nameField, emailField, balField;
        JPasswordField passField;

        RegisterFrame() {
            setTitle("Register");
            setSize(400, 300);
            setLayout(new GridBagLayout());
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.insets = Constants.INSETS;

            gbc.gridx = 0;
            gbc.gridy = 0;
            add(new JLabel("Name:"), gbc);
            gbc.gridx = 1;
            nameField = new JTextField(20);
            add(nameField, gbc);

            gbc.gridx = 0;
            gbc.gridy = 1;
            add(new JLabel("Email:"), gbc);
            gbc.gridx = 1;
            emailField = new JTextField(20);
            add(emailField, gbc);

            gbc.gridx = 0;
            gbc.gridy = 2;
            add(new JLabel("Password:"), gbc);
            gbc.gridx = 1;
            passField = new JPasswordField(20);
            add(passField, gbc);

            gbc.gridx = 0;
            gbc.gridy = 3;
            add(new JLabel("Opening Balance:"), gbc);
            gbc.gridx = 1;
            balField = new JTextField(20);
            add(balField, gbc);

            JButton regBtn = new JButton("Register");
            gbc.gridx = 0;
            gbc.gridy = 4;
            gbc.gridwidth = 2;
            add(regBtn, gbc);

            regBtn.addActionListener(e -> {
                String name = nameField.getText();
                String email = emailField.getText();
                String pass = new String(passField.getPassword());
                double bal = Double.parseDouble(balField.getText());
                boolean ok = bank.register(name, email, pass, bal);
                if (ok) {
                    JOptionPane.showMessageDialog(this, "Registration successful!");
                    dispose();
                    new LoginFrame();
                } else {
                    JOptionPane.showMessageDialog(this, "Error during registration!");
                }
            });

            setDefaultCloseOperation(EXIT_ON_CLOSE);
            setVisible(true);
        }
    }

    // ---------- DASHBOARD ----------
    static class Dashboard extends JFrame {
        User user;
        JLabel balLabel;

        Dashboard(User u) {
            this.user = u;
            setTitle("Welcome " + u.name);
            setSize(400, 300);
            setLayout(new GridBagLayout());
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.insets = Constants.INSETS;

            gbc.gridx = 0;
            gbc.gridy = 0;
            add(new JLabel("User: " + u.email), gbc);
            gbc.gridy = 1;
            balLabel = new JLabel("Balance: " + Constants.CURRENCY + u.balance);
            add(balLabel, gbc);

            JButton depBtn = new JButton("Deposit");
            JButton withBtn = new JButton("Withdraw");
            gbc.gridy = 2;
            add(depBtn, gbc);
            gbc.gridy = 3;
            add(withBtn, gbc);

            depBtn.addActionListener(e -> {
                String amtStr = JOptionPane.showInputDialog("Amount to deposit:");
                if (amtStr != null) {
                    double amt = Double.parseDouble(amtStr);
                    if (bank.deposit(user, amt)) {
                        balLabel.setText("Balance: " + Constants.CURRENCY + user.balance);
                    }
                }
            });

            withBtn.addActionListener(e -> {
                String amtStr = JOptionPane.showInputDialog("Amount to withdraw:");
                if (amtStr != null) {
                    double amt = Double.parseDouble(amtStr);
                    if (bank.withdraw(user, amt)) {
                        balLabel.setText("Balance: " + Constants.CURRENCY + user.balance);
                    }
                }
            });

            setDefaultCloseOperation(EXIT_ON_CLOSE);
            setVisible(true);
        }
    }
}
