public class ApiConstants {
    public static final String BASE_URL        = "https://lmsprod-api.jetfund.in";

    public static final String LOGIN           = BASE_URL + "/login/login-with-mac";
    public static final String ASSIGN_MAC      = BASE_URL + "/login/assign-mac-address";
    public static final String VALIDATE_OTP    = BASE_URL + "/login/validate-otp";
    public static final String FORGOT_PASSWORD = BASE_URL + "/login/forgot-password";
    public static final String UPDATE_PASSWORD = BASE_URL + "/login/update-password";

    static String extractJsonValue(String json, String key) {
        String search = "\"" + key + "\":\"";
        int start = json.indexOf(search);
        if (start == -1) return "";
        start += search.length();
        int end = json.indexOf("\"", start);
        return end == -1 ? "" : json.substring(start, end);
    }
}
