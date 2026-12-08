public class User {
    private String userName, password, email, mac_address;

    public User(String userName, String password, String email, String mac_address) {
        this.userName = userName; this.password = password;
        this.email = email; this.mac_address = mac_address;
    }
    public String getUserName()  { return userName; }
    public void setUserName(String v) { userName = v; }
    public String getPassword()  { return password; }
    public void setPassword(String v) { password = v; }
    public String getEmail()     { return email; }
    public void setEmail(String v) { email = v; }
    public String getMac_Address() { return mac_address; }
    public void setMac_Address(String v) { mac_address = v; }
}
