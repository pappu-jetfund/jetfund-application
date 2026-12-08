// Enter username -> forgot-password API (sends OTP/verification code) -> opens ChangePassword(userID)
import javax.swing.*;
import java.io.*;
import java.net.*;
import javax.net.ssl.HttpsURLConnection;


public class ForgotPassword extends JFrame {
    JTextField tfUsername;
    JLabel lbWelcome;

    public ForgotPassword() {
        tfUsername = Theme.textField();
        lbWelcome  = Theme.statusLabel();

        JButton btnOK    = Theme.primaryButton("Send Code");
        JButton btnClear = Theme.secondaryButton("Clear");

        JPanel form = new Theme.Form()
                .field("Username", tfUsername)
                .status(lbWelcome)
                .buttons(btnOK, btnClear)
                .build();

        btnOK.addActionListener(e -> {
            String username = tfUsername.getText();
            if (username.length() > 0) {
                btnOK.setEnabled(false);
                new Thread(() -> {
                    callForgotPasswordAPI(username);
                    SwingUtilities.invokeLater(() -> btnOK.setEnabled(true));
                }).start();
            } else {
                JOptionPane.showMessageDialog(form, "Enter Username");
            }
        });
        btnClear.addActionListener(e -> {
            tfUsername.setText("");
            Theme.setStatus(lbWelcome, "", Theme.MUTED);
        });

        Theme.apply(this, "Forgot Password", "Forgot password?", "We'll send you a verification code to reset it", form);
        getRootPane().setDefaultButton(btnOK);
        setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        setVisible(true);
    }

    void callForgotPasswordAPI(String username) {
        String requestBody = "{\"userName\":\"" + username + "\"}";
        System.out.println("username = " + username);
        try {
            URL url = new URL(ApiConstants.FORGOT_PASSWORD);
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
                        String userID = ApiConstants.extractJsonValue(line, "userID");
                        if (!userID.isEmpty()) {
                            System.out.println("User ID: " + userID);
                            SwingUtilities.invokeLater(() -> new ChangePassword(userID).setVisible(true));
                        }
                    }
                }
            } else {
                BufferedReader errorReader = new BufferedReader(new InputStreamReader(conn.getErrorStream()));
                StringBuilder errorResponse = new StringBuilder();
                String errorLine;
                while ((errorLine = errorReader.readLine()) != null) errorResponse.append(errorLine);
                String message = ApiConstants.extractJsonValue(errorResponse.toString(), "message");
                SwingUtilities.invokeLater(() -> {
                    Theme.setStatus(lbWelcome, "Request failed - " + message, Theme.ERROR);
                    JOptionPane.showMessageDialog(this, "Enter valid username.");
                });
            }
        } catch (IOException e) { e.printStackTrace(); }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ForgotPassword());
    }
}
