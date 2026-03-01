package warehouse.utils;

/**
 * LogUtils — logging utility.
 *
 * ⚠️ SECURITY HOTSPOT — uses Runtime.exec() to write system log
 * ⚠️ CASE C — Uses deprecated Date API for timestamps
 *
 * Fan-out (Ce) = 0 → no warehouse model dependencies
 * Fan-in (Ca)  = 1 → used by Main
 * Instability  = 0/(1+0) = 0.00
 */
public class LogUtils {

    private LogUtils() {}

    /**
     * ⚠️ SECURITY HOTSPOT — Runtime.exec() flagged by SonarCloud (command injection risk)
     * ⚠️ CASE C — Date.getHours()/getMinutes()/getSeconds() are deprecated since Java 1.1
     */
    @SuppressWarnings("deprecation")
    public static void log(String message) {
        // ⚠️ CASE C: Deprecated Date API
        java.util.Date now = new java.util.Date();
        int h = now.getHours();   // DEPRECATED
        int m = now.getMinutes(); // DEPRECATED
        int s = now.getSeconds(); // DEPRECATED

        String timestamp = h + ":" + m + ":" + s;
        String logEntry  = "[LOG " + timestamp + "] " + message;
        System.out.println("  " + logEntry);

        // ⚠️ SECURITY HOTSPOT: Runtime.exec with dynamic string — SonarCloud flags this
        try {
            String osName = System.getProperty("os.name");
            if (osName != null && osName.toLowerCase().contains("win")) {
                Runtime.getRuntime().exec("cmd /c echo " + logEntry);
            } else {
                Runtime.getRuntime().exec(new String[]{"sh", "-c", "echo " + logEntry});
            }
        } catch (Exception e) {
            System.out.println("  [WARN] Could not write to system log: " + e.getMessage());
        }
    }

    /**
     * ⚠️ SECURITY HOTSPOT — hardcoded password stored in source code
     *    SonarCloud will flag this as a Critical Security Hotspot.
     */
    public static boolean authenticate(String inputKey) {
        // ⚠️ Hardcoded secret — never do this in real code
        String secretKey = "warehouse_secret_2024";
        return secretKey.equals(inputKey);
    }
}
