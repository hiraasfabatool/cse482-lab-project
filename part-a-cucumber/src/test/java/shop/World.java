package shop;

/**
 * Shared state injected into every step class by cucumber-picocontainer.
 * A single instance is created per scenario, so step classes that declare a
 * {@code World} constructor parameter all receive the same object and therefore
 * share the same cart and the same "last caught exception".
 */
public class World {
    /** The cart under test for the current scenario. */
    public Cart cart;

    /** The most recent exception thrown by a cart action (null if none). */
    public CartException lastError;
}
