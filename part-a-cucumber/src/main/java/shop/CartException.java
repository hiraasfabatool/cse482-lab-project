package shop;

/**
 * Thrown when the cart is asked to do something the business rules forbid:
 * a quantity below 1, more than 10 of a single item, or an unknown discount code.
 * Step definitions catch this in the When step and assert on {@link #getMessage()}
 * in the Then step.
 */
public class CartException extends RuntimeException {
    public CartException(String message) {
        super(message);
    }
}
