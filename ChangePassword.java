// Verification code + new password + confirm -> update-password API; on success returns to Login
import javax.swing.*;
import java.io.*;
import java.net.*;
import javax.net.ssl.HttpsURLConnection;


public class ChangePassword extends JFrame {
    JTextField tfVerificationCode;
    JPasswordField tfNewPassword, tfConfirmPassword;
    JLabel lbWelcome;

    public ChangePassword(String userId) {
        tfVerificationCode = Theme.textField();
        tfNewPassword      = Theme.passwordField();
        tfConfirmPassword  = Theme.passwordField();
        lbWelcome          = Theme.statusLabel();

        JButton btnOK    = Theme.primaryButton("Update Password");
        JButton btnClear = Theme.secondaryButton("Clear");

        JPanel formPanel = new Theme.Form()
                .field("Verification code", tfVerificationCode)
                .field("New password", tfNewPassword)
                .field("Confirm password", tfConfirmPassword)
                .status(lbWelcome)
                .buttons(btnOK, btnClear)
                .build();

        btnOK.addActionListener(e -> {
            String verificationCode = tfVerificationCode.getText();
            String newPassword      = new String(tfNewPassword.getPassword());
            String confirmPassword  = new String(tfConfirmPassword.getPassword());
            if (verificationCode.length() == 0)
                JOptionPane.showMessageDialog(formPanel, "Enter verification Code");
            else if (newPassword.length() <= 4)
                JOptionPane.showMessageDialog(formPanel, "Enter New Password more than 4 char");
            else if (confirmPassword.length() <= 4)
                JOptionPane.showMessageDialog(formPanel, "Enter Confirm Password more than 4 char");
            else if (!newPassword.equals(confirmPassword))
                JOptionPane.showMessageDialog(formPanel, "New Password and Confirm Password should match");
            else {
                btnOK.setEnabled(false);
                new Thread(() -> {
                    callChangePasswordAPI(verificationCode, newPassword, userId);
                    SwingUtilities.invokeLater(() -> btnOK.setEnabled(true));
                }).start();
            }
        });
        btnClear.addActionListener(e -> {
            tfVerificationCode.setText(""); tfNewPassword.setText(""); tfConfirmPassword.setText("");
            Theme.setStatus(lbWelcome, "", Theme.MUTED);
        });

        Theme.apply(this, "Change Password", "Set a new password", "Enter the code you received and choose a new password", formPanel);
        getRootPane().setDefaultButton(btnOK);
        setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        setVisible(true);
    }

    void callChangePasswordAPI(String verificationCode, String newPassword, String userId) {
        String requestBody = "{\"verifyCode\":\"" + verificationCode + "\",\"userID\":\"" + userId
                + "\",\"password\":\"" + newPassword + "\"}";
        System.out.println("verificationCode = " + verificationCode);
        try {
            URL url = new URL(ApiConstants.UPDATE_PASSWORD);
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
                        String msg = ApiConstants.extractJsonValue(line, "message");
                        SwingUtilities.invokeLater(() -> {
                            Theme.setStatus(lbWelcome, msg, Theme.SUCCESS);
                            new Login().initialize();
                        });
                    }
                }
            } else {
                BufferedReader errorReader = new BufferedReader(new InputStreamReader(conn.getErrorStream()));
                StringBuilder errorResponse = new StringBuilder();
                String errorLine;
                while ((errorLine = errorReader.readLine()) != null) errorResponse.append(errorLine);
                String message = ApiConstants.extractJsonValue(errorResponse.toString(), "message");
                SwingUtilities.invokeLater(() -> {
                    Theme.setStatus(lbWelcome, "Change password failed - " + message, Theme.ERROR);
                    JOptionPane.showMessageDialog(this, "Enter valid Details.");
                });
            }
        } catch (IOException e) { e.printStackTrace(); }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ChangePassword("0"));
    }
}
