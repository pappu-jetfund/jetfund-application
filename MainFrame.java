// Entry point (Main-Class). "Register" screen: username, password, email -> assign-mac-address API
import javax.swing.*;
import java.io.*;
import java.net.*;
import javax.net.ssl.HttpsURLConnection;
import java.util.Enumeration;

public class MainFrame extends JFrame {
    JTextField tfUsername, tfEmail;
    JPasswordField tfPassword;
    JLabel lbWelcome;

    public void initialize() {
        tfUsername = Theme.textField();
        tfPassword = Theme.passwordField();
        tfEmail    = Theme.textField();
        lbWelcome  = Theme.statusLabel();

        JButton btnOK    = Theme.primaryButton("Register");
        JButton btnClear = Theme.secondaryButton("Clear");

        btnOK.addActionListener(e -> {
            String username   = tfUsername.getText();
            String password   = new String(tfPassword.getPassword());
            String email      = tfEmail.getText();
            String macAddress = getMacAddress();
            if (username.length() > 0 && password.length() > 0 && email.length() > 0) {
                btnOK.setEnabled(false);
                new Thread(() -> {
                    callRegisterAPI(username, password, email, macAddress);
                    SwingUtilities.invokeLater(() -> btnOK.setEnabled(true));
                }).start();
            } else {
                JOptionPane.showMessageDialog(btnOK, "Enter valid Username, password and Email");
            }
        });

        btnClear.addActionListener(e -> {
            tfUsername.setText(""); tfPassword.setText(""); tfEmail.setText("");
            Theme.setStatus(lbWelcome, "", Theme.MUTED);
        });

        JPanel form = new Theme.Form()
                .field("Username", tfUsername)
                .field("Password", tfPassword)
                .field("Email", tfEmail)
                .status(lbWelcome)
                .buttons(btnOK, btnClear)
                .build();

        Theme.apply(this, "Register", "Register this device", "Link this computer to your account", form);
        getRootPane().setDefaultButton(btnOK);
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setVisible(true);
    }

    void callRegisterAPI(String username, String password, String email, String macAddress) {
        String requestBody = "{\"userName\":\"" + username + "\",\"password\":\"" + password
                + "\",\"email\":\"" + email + "\",\"mac_address\":\"" + macAddress + "\"}";
        System.out.println("=== REGISTER API CALL ===");
        System.out.println("URL         : " + ApiConstants.ASSIGN_MAC);
        System.out.println("username    : " + username);
        System.out.println("email       : " + email);
        System.out.println("macAddress  : " + macAddress);
        System.out.println("requestBody : " + requestBody);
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
            System.out.println("Response code   : " + responseCode + " " + conn.getResponseMessage());
            if (responseCode == 200) {
                StringBuilder successResponse = new StringBuilder();
                try (BufferedReader bf = new BufferedReader(new InputStreamReader(conn.getInputStream()))) {
                    String line;
                    while ((line = bf.readLine()) != null) successResponse.append(line);
                }
                System.out.println("Success response: " + successResponse);
                SwingUtilities.invokeLater(() -> {
                    Theme.setStatus(lbWelcome, "Device registered successfully.", Theme.SUCCESS);
                    JOptionPane.showMessageDialog(this, "User Registered Successfully");
                });
            } else {
                StringBuilder errorResponse = new StringBuilder();
                try (BufferedReader errorReader = new BufferedReader(new InputStreamReader(conn.getErrorStream()))) {
                    String errorLine;
                    while ((errorLine = errorReader.readLine()) != null) errorResponse.append(errorLine);
                }
                System.out.println("Error response  : " + errorResponse);
                SwingUtilities.invokeLater(() -> {
                    Theme.setStatus(lbWelcome, "Registration failed (HTTP " + responseCode + ").", Theme.ERROR);
                    JOptionPane.showMessageDialog(this, "Try with valid credentials.");
                });
            }
        } catch (IOException e) {
            System.out.println("IOException: " + e.getMessage());
            e.printStackTrace();
        }
    }

    static String getMacAddress() {
        File macFile = new File(System.getProperty("user.home"), ".speedofund_mac");
        // agar pehle se save hai to wahi return karo
        if (macFile.exists()) {
            try (BufferedReader br = new BufferedReader(new FileReader(macFile))) {
                String saved = br.readLine();
                if (saved != null && !saved.isEmpty()) {
                    System.out.println("Saved MAC: " + saved);
                    return saved;
                }
            } catch (IOException e) { e.printStackTrace(); }
        }
        // pehli baar: detect karo aur save karo
        try {
            Enumeration<NetworkInterface> nis = NetworkInterface.getNetworkInterfaces();
            while (nis.hasMoreElements()) {
                NetworkInterface ni = nis.nextElement();
                if (ni.isLoopback() || ni.isVirtual() || !ni.isUp()) continue;
                byte[] mac = ni.getHardwareAddress();
                if (mac == null) continue;
                StringBuilder sb = new StringBuilder();
                for (int i = 0; i < mac.length; i++)
                    sb.append(String.format("%02X%s", mac[i], (i < mac.length - 1) ? "-" : ""));
                String macAddress = sb.toString();
                // file mein save karo
                try (FileWriter fw = new FileWriter(macFile)) { fw.write(macAddress); }
                System.out.println("Detected & saved MAC: " + macAddress);
                return macAddress;
            }
        } catch (IOException e) { e.printStackTrace(); }
        return null;
    }

    public static void main(String[] args) {
        MainFrame mainFrame = new MainFrame();
        mainFrame.initialize();
    }
}
