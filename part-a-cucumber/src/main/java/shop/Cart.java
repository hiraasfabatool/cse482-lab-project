package shop;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * A small shopping cart.
 *
 * Business rules (from the CSE482 Lab Project brief):
 *   Catalogue   : Pen $2, Notebook $5, Backpack $40, Headphones $60. Max 10 of any one item.
 *   Adding      : quantity must be >= 1; adding an item already present increases its quantity;
 *                 more than 10 of one item is refused.
 *   Discounts   : SAVE10 => 10% off any subtotal.
 *                 SAVE20 => 20% off, but only when the subtotal is $100 or more
 *                           (below $100 the code is accepted but has no effect).
 *                 any other code => error "Invalid code".
 *   Shipping    : $5, free when the discounted subtotal is $50 or more; $0 on an empty cart.
 *
 * All monetary values are handled in whole cents internally to avoid floating-point drift,
 * and exposed as dollars (double) through the public API.
 */
public class Cart {

    public static final String ERR_QTY_MIN   = "Quantity must be at least 1";
    public static final String ERR_MAX_TEN   = "Cannot have more than 10 of an item";
    public static final String ERR_BAD_CODE  = "Invalid code";
    public static final String ERR_UNKNOWN   = "Unknown item";

    private static final int MAX_PER_ITEM = 10;

    /** Catalogue prices in cents. */
    private static final Map<String, Integer> CATALOGUE = new LinkedHashMap<>();
    static {
        CATALOGUE.put("Pen", 200);
        CATALOGUE.put("Notebook", 500);
        CATALOGUE.put("Backpack", 4000);
        CATALOGUE.put("Headphones", 6000);
    }

    /** Insertion-ordered so output is predictable. */
    private final Map<String, Integer> lines = new LinkedHashMap<>();
    private String appliedCode = null;

    /** @return the catalogue price of an item in dollars. */
    public static double priceOf(String item) {
        Integer cents = CATALOGUE.get(item);
        if (cents == null) {
            throw new CartException(ERR_UNKNOWN + ": " + item);
        }
        return cents / 100.0;
    }

    /**
     * Add {@code quantity} of {@code item} to the cart.
     * If the item is already present, the quantity is added to the existing one.
     */
    public void add(String item, int quantity) {
        if (!CATALOGUE.containsKey(item)) {
            throw new CartException(ERR_UNKNOWN + ": " + item);
        }
        if (quantity < 1) {
            throw new CartException(ERR_QTY_MIN);
        }
        int current = lines.getOrDefault(item, 0);
        int updated = current + quantity;
        if (updated > MAX_PER_ITEM) {
            throw new CartException(ERR_MAX_TEN);
        }
        lines.put(item, updated);
    }

    /** Remove an item from the cart entirely (no error if it was not there). */
    public void remove(String item) {
        lines.remove(item);
    }

    /** @return the quantity of a single item currently in the cart. */
    public int quantityOf(String item) {
        return lines.getOrDefault(item, 0);
    }

    /** @return true if the item is in the cart. */
    public boolean contains(String item) {
        return lines.containsKey(item);
    }

    /** @return number of distinct item lines in the cart. */
    public int lineCount() {
        return lines.size();
    }

    public boolean isEmpty() {
        return lines.isEmpty();
    }

    /** Apply a discount code. Validates the code and stores it for later calculation. */
    public void applyCode(String code) {
        if (code == null || !(code.equals("SAVE10") || code.equals("SAVE20"))) {
            throw new CartException(ERR_BAD_CODE);
        }
        this.appliedCode = code;
    }

    /** @return the subtotal (sum of price * quantity) in dollars, before any discount. */
    public double subtotal() {
        int cents = 0;
        for (Map.Entry<String, Integer> e : lines.entrySet()) {
            cents += CATALOGUE.get(e.getKey()) * e.getValue();
        }
        return cents / 100.0;
    }

    /** @return the subtotal after applying any discount code, in dollars. */
    public double discountedSubtotal() {
        int cents = subtotalCents();
        if ("SAVE10".equals(appliedCode)) {
            cents = cents - (cents * 10) / 100;
        } else if ("SAVE20".equals(appliedCode) && cents >= 10000) {
            cents = cents - (cents * 20) / 100;
        }
        return cents / 100.0;
    }

    /** @return shipping cost in dollars: $0 on an empty cart, free at $50+ discounted, else $5. */
    public double shipping() {
        if (lines.isEmpty()) {
            return 0.0;
        }
        return discountedSubtotal() >= 50.0 ? 0.0 : 5.0;
    }

    /** @return the final total in dollars: discounted subtotal + shipping. */
    public double total() {
        return discountedSubtotal() + shipping();
    }

    private int subtotalCents() {
        int cents = 0;
        for (Map.Entry<String, Integer> e : lines.entrySet()) {
            cents += CATALOGUE.get(e.getKey()) * e.getValue();
        }
        return cents;
    }
}
