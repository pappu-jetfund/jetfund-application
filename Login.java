// Login screen: username + password + MAC -> login-with-mac; on success asks for OTP -> validate-otp
import javax.swing.*;
import java.awt.event.*;
import java.io.*;
import java.net.*;
import javax.net.ssl.HttpsURLConnection;


public class Login extends JFrame {
    JTextField tfUsername;
    JPasswordField tfPassword;
    JLabel lbWelcome;

    public void initialize() {
        tfUsername = Theme.textField();
        tfPassword = Theme.passwordField();
        lbWelcome  = Theme.statusLabel();

        JLabel lbForgotPass = Theme.linkLabel("Forgot password?");
        lbForgotPass.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                new ForgotPassword().setVisible(true);
            }
        });

        JButton btnOK    = Theme.primaryButton("Sign In");
        JButton btnClear = Theme.secondaryButton("Clear");

        btnOK.addActionListener(e -> {
            String username   = tfUsername.getText();
            String password   = new String(tfPassword.getPassword());
            String macAddress = getMacAddress();
            if (username.length() > 0 && password.length() > 0) {
                btnOK.setEnabled(false);
                new Thread(() -> {
                    callAPI(username, password, macAddress);
                    SwingUtilities.invokeLater(() -> btnOK.setEnabled(true));
                }).start();
            } else {
                JOptionPane.showMessageDialog(btnOK, "Enter Username and Password");
            }
        });

        btnClear.addActionListener(e -> {
            tfUsername.setText("");
            tfPassword.setText("");
            Theme.setStatus(lbWelcome, "", Theme.MUTED);
        });

        JPanel form = new Theme.Form()
                .field("Username", tfUsername)
                .field("Password", tfPassword)
                .link(lbForgotPass)
                .status(lbWelcome)
                .buttons(btnOK, btnClear)
                .build();

        Theme.apply(this, "Login", "Welcome back", "Sign in to continue", form);
        getRootPane().setDefaultButton(btnOK);
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setVisible(true);
    }

    void callAPI(String username, String password, String macAddress) {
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
            System.out.println("Response code: " + responseCode + conn.getResponseMessage());
            if (responseCode == HttpsURLConnection.HTTP_OK) {
                try (BufferedReader bf = new BufferedReader(new InputStreamReader(conn.getInputStream()))) {
                    String line;
                    while ((line = bf.readLine()) != null) {
                        SwingUtilities.invokeLater(() ->
                            Theme.setStatus(lbWelcome, "Login successful. Enter the OTP to continue.", Theme.SUCCESS));
                        String randomId = ApiConstants.extractJsonValue(line, "random_id");
                        if (randomId.isEmpty()) {
                            System.out.println("random_id not found in response: " + line);
                            continue;
                        }
                        System.out.println("Random ID: " + randomId);
                        SwingUtilities.invokeLater(() -> otpmethod(randomId));
                    }
                }
            } else {
                BufferedReader errorReader = new BufferedReader(new InputStreamReader(conn.getErrorStream()));
                StringBuilder errorResponse = new StringBuilder();
                String errorLine;
                while ((errorLine = errorReader.readLine()) != null) errorResponse.append(errorLine);
                System.out.println("=== LOGIN ERROR RESPONSE ===");
                System.out.println(errorResponse.toString());
                String message = ApiConstants.extractJsonValue(errorResponse.toString(), "message");
                SwingUtilities.invokeLater(() -> {
                    Theme.setStatus(lbWelcome, "Login failed - " + message, Theme.ERROR);
                    JOptionPane.showMessageDialog(this, "Try with valid credentials.");
                });
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    void otpmethod(String randomId) {
        MyForm otpForm = new MyForm(randomId);
        otpForm.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        otpForm.setLocationRelativeTo(this);
        otpForm.setVisible(true);
    }

    static String getMacAddress() { return MainFrame.getMacAddress(); }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Login().initialize());
    }
}
