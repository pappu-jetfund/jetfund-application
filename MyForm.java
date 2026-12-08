// OTP window. On valid 4-digit OTP -> validate-otp; opens "login_link" from the response in the default browser.
import javax.swing.*;
import java.awt.Desktop;
import java.io.*;
import java.net.*;
import javax.net.ssl.HttpsURLConnection;


public class MyForm extends JFrame {
    JLabel nameLabel; JTextField nameField; JButton submitButton;

    public MyForm(String randomId) {
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        nameLabel    = Theme.fieldLabel("One-time password");
        nameField    = Theme.textField();
        nameField.setFont(Theme.font(java.awt.Font.BOLD, 22));
        nameField.setHorizontalAlignment(JTextField.CENTER);
        nameField.setColumns(8);
        submitButton = Theme.primaryButton("Verify");

        JPanel form = new Theme.Form()
                .field(nameLabel, nameField)
                .buttons(submitButton)
                .build();
        Theme.apply(this, "OTP", "Verify OTP", "Enter the 4-digit code sent to you", form);
        getRootPane().setDefaultButton(submitButton);

        submitButton.addActionListener(ev -> {
            String otp = nameField.getText();
            if (otp.length() == 4) {
                submitButton.setEnabled(false);
                new Thread(() -> {
                    callOTPAPI(otp, randomId);
                    SwingUtilities.invokeLater(() -> submitButton.setEnabled(true));
                }).start();
            } else {
                JOptionPane.showMessageDialog(this, "Please enter valid 4 digit otp");
            }
        });
    }

    void callOTPAPI(String otp, String randomId) {
        String requestBody = "{\"otp\":\"" + otp + "\",\"random_id\":\"" + randomId + "\"}";
        System.out.println("otp = " + otp);
        try {
            URL url = new URL(ApiConstants.VALIDATE_OTP);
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
            if (responseCode == HttpsURLConnection.HTTP_OK) {
                try (BufferedReader bf = new BufferedReader(new InputStreamReader(conn.getInputStream()))) {
                    String line;
                    while ((line = bf.readLine()) != null) {
                        System.out.println("=== OTP SUCCESS RESPONSE ===");
                        System.out.println(line);
                        SwingUtilities.invokeLater(() ->
                            JOptionPane.showMessageDialog(this, "Otp Submitted Successfully"));
                        String loginLink = ApiConstants.extractJsonValue(line, "link")
                                                       .replace("\\/", "/");
                        System.out.println("login_link = " + loginLink);
                        if (!loginLink.isEmpty()) {
                            System.out.println("Opening browser: " + loginLink);
                            try { Desktop.getDesktop().browse(new URL(loginLink).toURI()); }
                            catch (URISyntaxException e) { e.printStackTrace(); }
                        } else {
                            System.out.println("login_link not found — browser nahi khulega.");
                        }
                    }
                }
            } else if (responseCode == 401) {
                BufferedReader errorReader = new BufferedReader(new InputStreamReader(conn.getErrorStream()));
                StringBuilder errorResponse = new StringBuilder();
                String errorLine;
                while ((errorLine = errorReader.readLine()) != null) errorResponse.append(errorLine);
                System.out.println("HTTP 401 Unauthorized - " + errorResponse);
                SwingUtilities.invokeLater(() ->
                    JOptionPane.showMessageDialog(this, "Something went wrong"));
            } else {
                System.out.println("Request not worked, Response Code: " + responseCode);
            }
        } catch (IOException e) { e.printStackTrace(); }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MyForm("").setVisible(true));
    }
}
