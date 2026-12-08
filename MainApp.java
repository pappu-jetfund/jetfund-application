// Combined app: Login tab (default) + Register tab
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.net.*;
import javax.net.ssl.HttpsURLConnection;

public class MainApp extends JFrame {

    // Login tab fields
    JTextField     tfLoginUsername;
    JPasswordField tfLoginPassword;
    JLabel         lbLoginStatus;

    // Register tab fields
    JTextField     tfRegUsername, tfRegEmail;
    JPasswordField tfRegPassword;
    JLabel         lbRegStatus;

    public void initialize() {
        tfLoginUsername = Theme.textField();
        tfLoginPassword = Theme.passwordField();
        lbLoginStatus   = Theme.statusLabel();

        tfRegUsername = Theme.textField();
        tfRegPassword = Theme.passwordField();
        tfRegEmail    = Theme.textField();
        lbRegStatus   = Theme.statusLabel();

        // ---- Login tab ----
        JButton btnLogin      = Theme.primaryButton("Sign In");
        JButton btnLoginClear = Theme.secondaryButton("Clear");

        btnLogin.addActionListener(e -> {
            String username   = tfLoginUsername.getText();
            String password   = new String(tfLoginPassword.getPassword());
            String macAddress = MainFrame.getMacAddress();
            if (username.length() > 0 && password.length() > 0) {
                btnLogin.setEnabled(false);
                new Thread(() -> {
                    callLoginAPI(username, password, macAddress);
                    SwingUtilities.invokeLater(() -> btnLogin.setEnabled(true));
                }).start();
            } else {
                JOptionPane.showMessageDialog(this, "Enter Username and Password");
            }
        });

        btnLoginClear.addActionListener(e -> {
            tfLoginUsername.setText(""); tfLoginPassword.setText("");
            Theme.setStatus(lbLoginStatus, "", Theme.MUTED);
        });

        JPanel loginForm = new Theme.Form()
                .field("Username", tfLoginUsername)
                .field("Password", tfLoginPassword)
                .status(lbLoginStatus)
                .buttons(btnLogin, btnLoginClear)
                .build();

        // ---- Register tab ----
        JButton btnRegister = Theme.primaryButton("Register");
        JButton btnRegClear  = Theme.secondaryButton("Clear");

        btnRegister.addActionListener(e -> {
            String username   = tfRegUsername.getText();
            String password   = new String(tfRegPassword.getPassword());
            String email      = tfRegEmail.getText();
            String macAddress = MainFrame.getMacAddress();
            if (username.length() > 0 && password.length() > 0 && email.length() > 0) {
                btnRegister.setEnabled(false);
                new Thread(() -> {
                    callRegisterAPI(username, password, email, macAddress);
                    SwingUtilities.invokeLater(() -> btnRegister.setEnabled(true));
                }).start();
            } else {
                JOptionPane.showMessageDialog(this, "Enter valid Username, Password and Email");
            }
        });

        btnRegClear.addActionListener(e -> {
            tfRegUsername.setText(""); tfRegPassword.setText(""); tfRegEmail.setText("");
            Theme.setStatus(lbRegStatus, "", Theme.MUTED);
        });

        JPanel regForm = new Theme.Form()
                .field("Username", tfRegUsername)
                .field("Password", tfRegPassword)
                .field("Email", tfRegEmail)
                .status(lbRegStatus)
                .buttons(btnRegister, btnRegClear)
                .build();

        // ---- Tabbed pane ----
        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(Theme.font(Font.BOLD, 14));
        tabs.setForeground(Theme.NAVY);
        tabs.setBackground(Theme.PAGE_BG);
        tabs.addTab("  Login  ",    wrapInCard(loginForm));
        tabs.addTab("  Register  ", wrapInCard(regForm));

        // ---- Root layout ----
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Theme.PAGE_BG);
        root.add(Theme.header("JetFund CRM", "Login or register your device"), BorderLayout.NORTH);
        root.add(tabs, BorderLayout.CENTER);

        setTitle("JetFund");
        setContentPane(root);
        pack();
        setMinimumSize(new Dimension(480, getHeight()));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        getRootPane().setDefaultButton(btnLogin);
        setVisible(true);
    }

    private JPanel wrapInCard(JPanel form) {
        JPanel card = Theme.card();
        card.add(form, BorderLayout.CENTER);
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setOpaque(false);
        wrapper.setBackground(Theme.PAGE_BG);
        wrapper.setBorder(BorderFactory.createEmptyBorder(14, 16, 16, 16));
        wrapper.add(card, BorderLayout.CENTER);
        return wrapper;
    }

    void callLoginAPI(String username, String password, String macAddress) {
        String requestBody = "{\"userName\":\"" + username + "\",\"password\":\"" + password
                + "\",\"mac_address\":\"" + macAddress + "\"}";
        System.out.println("username = " + username);
        try {
            URL url = new URL(ApiConstants.LOGIN);
            HttpsURLConnection conn = (HttpsURLConnection) url.openConnection();
            conn.setRequestMethod("POST");
            conn.setDoOutput(true);
            conn.setRequestProperty("Content-Type", "application/json");
            conn.setRequestProperty("User-Agent", "Mozilla/5.0");
            try (DataOutputStream dos = new DataOutputStream(conn.getOutputStream())) {
                dos.writeBytes(requestBody);
            }
            int responseCode = conn.getResponseCode();
            System.out.println("Response code: " + responseCode + " " + conn.getResponseMessage());
            if (responseCode == HttpsURLConnection.HTTP_OK) {
                try (BufferedReader bf = new BufferedReader(new InputStreamReader(conn.getInputStream()))) {
                    String line;
                    while ((line = bf.readLine()) != null) {
                        SwingUtilities.invokeLater(() ->
                            Theme.setStatus(lbLoginStatus, "Login successful. Enter the OTP to continue.", Theme.SUCCESS));
                        String randomId = ApiConstants.extractJsonValue(line, "random_id");
                        if (randomId.isEmpty()) { System.out.println("random_id not found: " + line); continue; }
                        System.out.println("Random ID: " + randomId);
                        SwingUtilities.invokeLater(() -> showOTPDialog(randomId));
                    }
                }
            } else {
                BufferedReader errorReader = new BufferedReader(new InputStreamReader(conn.getErrorStream()));
                StringBuilder errorResponse = new StringBuilder();
                String errorLine;
                while ((errorLine = errorReader.readLine()) != null) errorResponse.append(errorLine);
                System.out.println("=== LOGIN ERROR ===\n" + errorResponse);
                String message = ApiConstants.extractJsonValue(errorResponse.toString(), "message");
                SwingUtilities.invokeLater(() -> {
                    Theme.setStatus(lbLoginStatus, "Login failed - " + message, Theme.ERROR);
                    JOptionPane.showMessageDialog(this, "Try with valid credentials.");
                });
            }
        } catch (IOException e) { e.printStackTrace(); }
    }

    void callRegisterAPI(String username, String password, String email, String macAddress) {
        String requestBody = "{\"userName\":\"" + username + "\",\"password\":\"" + password
                + "\",\"email\":\"" + email + "\",\"mac_address\":\"" + macAddress + "\"}";
        System.out.println("=== REGISTER API CALL ===");
        System.out.println("URL: " + ApiConstants.ASSIGN_MAC);
        System.out.println("username: " + username + " | email: " + email + " | mac: " + macAddress);
        try {
            URL url = new URL(ApiConstants.ASSIGN_MAC);
            HttpsURLConnection conn = (HttpsURLConnection) url.openConnection();
            conn.setRequestMethod("POST");
            conn.setDoOutput(true);
            conn.setRequestProperty("Content-Type", "application/json");
            conn.setRequestProperty("User-Agent", "Mozilla/5.0");
            try (DataOutputStream dos = new DataOutputStream(conn.getOutputStream())) {
                dos.writeBytes(requestBody);
            }
            int responseCode = conn.getResponseCode();
            System.out.println("Response code: " + responseCode);
            if (responseCode == 200) {
                StringBuilder successResponse = new StringBuilder();
                try (BufferedReader bf = new BufferedReader(new InputStreamReader(conn.getInputStream()))) {
                    String line;
                    while ((line = bf.readLine()) != null) successResponse.append(line);
                }
                System.out.println("Success: " + successResponse);
                SwingUtilities.invokeLater(() -> {
                    Theme.setStatus(lbRegStatus, "Device registered successfully.", Theme.SUCCESS);
                    JOptionPane.showMessageDialog(this, "User Registered Successfully");
                });
            } else {
                StringBuilder errorResponse = new StringBuilder();
                try (BufferedReader errorReader = new BufferedReader(new InputStreamReader(conn.getErrorStream()))) {
                    String errorLine;
                    while ((errorLine = errorReader.readLine()) != null) errorResponse.append(errorLine);
                }
                System.out.println("=== REGISTER ERROR ===\n" + errorResponse);
                String message = ApiConstants.extractJsonValue(errorResponse.toString(), "message");
                SwingUtilities.invokeLater(() -> {
                    Theme.setStatus(lbRegStatus, "Registration failed - " + message, Theme.ERROR);
                    JOptionPane.showMessageDialog(this, "Try with valid credentials.");
                });
            }
        } catch (IOException e) { e.printStackTrace(); }
    }

    void showOTPDialog(String randomId) {
        MyForm otpForm = new MyForm(randomId);
        otpForm.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        otpForm.setLocationRelativeTo(this);
        otpForm.setVisible(true);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MainApp().initialize());
    }
}
