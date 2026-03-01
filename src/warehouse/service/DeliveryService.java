package warehouse.service;

import warehouse.model.Location;
import warehouse.model.Order;
import warehouse.model.Warehouse;

import java.util.List;

/**
 * DeliveryService — handles delivery fee calculation and printing.
 *
 * ⚠️ CASE A — DELIVERY_FEE hardcoded AGAIN (3rd place — same value as OrderService
 *    and RouteOptimizerService). Should be in a central config file.
 *
 * ⚠️ CODE DUPLICATION — calculateFee() logic is copy-pasted from
 *    RouteOptimizerService.printRoute(). Violates DRY principle.
 *
 * Fan-out (Ce) = 3  → uses Order, Location, Warehouse
 * Fan-in (Ca)  = 1  → used by Main
 * Instability  = 3/(1+3) = 0.75
 */
public class DeliveryService {

    // ⚠️ CASE A — Third copy of hardcoded delivery fee across the project
    private static final double DELIVERY_FEE  = 50.0;
    private static final double EXPRESS_FEE   = 80.0;
    private static final double BULK_FEE      = 30.0;

    // ⚠️ SECURITY HOTSPOT — hardcoded internal service URL (SonarCloud flags this)
    private static final String PAYMENT_API_URL = "http://internal-payment-service/api/charge";

    /**
     * Print delivery information for an order.
     */
    public void printDeliveryInfo(Order order) {
        System.out.println("\n  [DELIVERY] Order #" + order.getOrderId());
        System.out.println("  Customer : " + order.getCustomerName());
        double fee = calculateFee(order.getItemLocations().size(), "STANDARD");
        System.out.printf("  Fee      : Rs. %.2f%n", fee);
        System.out.println("  Pay URL  : " + PAYMENT_API_URL);
    }

    /**
     * ⚠️ CODE DUPLICATION — same logic as in RouteOptimizerService.printRoute()
     * Both classes have identical if/else chains to compute the fee.
     * This is a direct violation of the DRY (Don't Repeat Yourself) principle.
     */
    public double calculateFee(int itemCount, String type) {
        double fee;

        // ⚠️ DUPLICATED block — exact copy from RouteOptimizerService
        if (itemCount <= 0) {
            fee = 0.0;
        } else if (itemCount == 1) {
            fee = DELIVERY_FEE * 0.5;
        } else if (itemCount == 2) {
            fee = DELIVERY_FEE * 0.75;
        } else if (itemCount == 3) {
            fee = DELIVERY_FEE;
        } else if (itemCount <= 5) {
            fee = DELIVERY_FEE * 1.2;
        } else if (itemCount <= 8) {
            fee = DELIVERY_FEE * 1.5;
        } else {
            fee = DELIVERY_FEE * 2.0;
        }

        // Apply type surcharge
        if (type == null) {
            type = "STANDARD";
        }
        if (type.equals("EXPRESS")) {
            fee = fee + (EXPRESS_FEE - DELIVERY_FEE);
        } else if (type.equals("BULK")) {
            fee = BULK_FEE;
        }

        return fee;
    }

    /**
     * Summarize all delivery fees for a batch of orders.
     */
    public void printBatchSummary(List<Order> orders, Warehouse warehouse) {
        System.out.println("\n========================================");
        System.out.println("  DELIVERY BATCH SUMMARY");
        System.out.println("========================================");

        double total = 0;
        for (Order order : orders) {
            if (order == null) continue;
            int count = order.getItemLocations().size();
            double fee = calculateFee(count, "STANDARD");
            total += fee;
            System.out.printf("  Order #%d | Items: %d | Fee: Rs.%.2f%n",
                    order.getOrderId(), count, fee);
        }

        System.out.printf("%n  TOTAL DELIVERIES : %d%n", orders.size());
        System.out.printf("  TOTAL FEES       : Rs. %.2f%n", total);
        System.out.println("========================================\n");

        // ⚠️ CASE A — fee used directly again instead of from config
        System.out.println("  Base rate (hardcoded): Rs." + DELIVERY_FEE);
    }
}
