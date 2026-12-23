package shop;

import io.cucumber.java.After;
import io.cucumber.java.AfterStep;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.cucumber.datatable.DataTable;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Step definitions for the Shopping Cart feature.
 *
 * All business logic lives in {@link Cart}; these steps only translate Gherkin
 * into cart calls and assertions. State is held in the shared {@link World},
 * which cucumber-picocontainer injects (task 2G), so the cart and the last caught
 * error are visible to every step in the scenario.
 */
public class CartSteps {

    private static final double DELTA = 0.0001;

    private final World world;

    public CartSteps(World world) {
        this.world = world;
    }

    // ---------- Hooks (task 2D) ----------

    @Before
    public void freshCart() {
        world.cart = new Cart();
        world.lastError = null;
    }

    @After
    public void cleanUp() {
        // Release references so nothing leaks between scenarios.
        world.cart = null;
        world.lastError = null;
    }

    @AfterStep
    public void reportOnFailure(Scenario scenario) {
        if (scenario.isFailed()) {
            scenario.log("Scenario '" + scenario.getName()
                    + "' failed. Last cart error was: "
                    + (world.lastError == null ? "none" : world.lastError.getMessage()));
        }
    }

    // ---------- Given ----------

    @Given("an empty cart")
    public void anEmptyCart() {
        world.cart = new Cart();
        world.lastError = null;
    }

    // ---------- When ----------

    @When("I add {int} {string}")
    public void iAddQuantityOfItem(int quantity, String item) {
        tryCart(() -> world.cart.add(item, quantity));
    }

    @When("I add a {string}")
    public void iAddOneItem(String item) {
        tryCart(() -> world.cart.add(item, 1));
    }

    @When("the customer adds these items:")
    public void theCustomerAddsTheseItems(DataTable table) {
        // Task 2B: read a DataTable of item/quantity columns with asMaps().
        List<Map<String, String>> rows = table.asMaps(String.class, String.class);
        for (Map<String, String> row : rows) {
            String item = row.get("item");
            int quantity = Integer.parseInt(row.get("quantity"));
            tryCart(() -> world.cart.add(item, quantity));
        }
    }

    @When("I remove the {string}")
    public void iRemoveTheItem(String item) {
        tryCart(() -> world.cart.remove(item));
    }

    @When("I apply the code {string}")
    public void iApplyTheCode(String code) {
        tryCart(() -> world.cart.applyCode(code));
    }

    // ---------- Then ----------

    @Then("the subtotal should be {money}")
    public void theSubtotalShouldBe(Double expected) {
        assertEquals(expected, world.cart.subtotal(), DELTA);
    }

    @Then("the discounted subtotal should be {money}")
    public void theDiscountedSubtotalShouldBe(Double expected) {
        assertEquals(expected, world.cart.discountedSubtotal(), DELTA);
    }

    @Then("the shipping should be {money}")
    public void theShippingShouldBe(Double expected) {
        assertEquals(expected, world.cart.shipping(), DELTA);
    }

    @Then("the total should be {money}")
    public void theTotalShouldBe(Double expected) {
        assertEquals(expected, world.cart.total(), DELTA);
    }

    @Then("the total in dollars should be {double}")
    public void theTotalInDollarsShouldBe(double expected) {
        // Demonstrates the built-in {double} Cucumber Expression.
        assertEquals(expected, world.cart.total(), DELTA);
    }

    @Then("the cart should contain {int} {string}")
    public void theCartShouldContain(int quantity, String item) {
        assertEquals(quantity, world.cart.quantityOf(item));
    }

    @Then("the cart should have {int} item line(s)")
    public void theCartShouldHaveItemLines(int count) {
        assertEquals(count, world.cart.lineCount());
    }

    @Then("the cart should be empty")
    public void theCartShouldBeEmpty() {
        assertTrue(world.cart.isEmpty(), "expected the cart to be empty");
    }

    @Then("the cart should not contain a {string}")
    public void theCartShouldNotContain(String item) {
        assertFalse(world.cart.contains(item), "did not expect a " + item + " in the cart");
    }

    @Then("it should be rejected with {string}")
    public void itShouldBeRejectedWith(String expectedMessage) {
        assertNotNull(world.lastError, "expected an error but none was thrown");
        assertEquals(expectedMessage, world.lastError.getMessage());
    }

    @Then("no error should occur")
    public void noErrorShouldOccur() {
        assertNull(world.lastError,
                () -> "unexpected error: " + (world.lastError == null ? "" : world.lastError.getMessage()));
    }

    @And("the cart is unchanged with {int} {string}")
    public void theCartIsUnchangedWith(int quantity, String item) {
        assertEquals(quantity, world.cart.quantityOf(item));
    }

    // ---------- helper ----------

    /** Run a cart action, remembering any CartException so a Then step can check it. */
    private void tryCart(Runnable action) {
        try {
            action.run();
        } catch (CartException e) {
            world.lastError = e;
        }
    }
}
