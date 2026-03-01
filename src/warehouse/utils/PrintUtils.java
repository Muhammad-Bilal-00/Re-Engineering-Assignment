package warehouse.utils;

/**
 * PrintUtils — console print helpers.
 *
 * Fan-out (Ce) = 0 → no dependencies
 * Fan-in (Ca)  = 1 → used by Main
 * Instability  = 0/(1+0) = 0.00
 */
public class PrintUtils {

    private PrintUtils() {}

    public static void printHeader(String title) {
        System.out.println("\n==========================================");
        System.out.println("  " + title);
        System.out.println("==========================================");
    }

    public static void printSectionTitle(String title) {
        System.out.println("\n>>> " + title);
        System.out.println("------------------------------------------");
    }

    public static void printDivider() {
        System.out.println("------------------------------------------");
    }
}
