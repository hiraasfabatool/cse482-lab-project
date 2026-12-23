package shop;

import io.cucumber.java.ParameterType;

/**
 * Custom Cucumber parameter type (task 2C).
 *
 * {money} matches currency written the way a customer would ("$2", "$12.50", "$0")
 * and converts it straight into a double, so feature files can read naturally:
 *     Then the subtotal should be $12.50
 * It is used in several Then steps (subtotal, discounted subtotal, shipping, total).
 */
public class CartParameterTypes {

    @ParameterType("\\$\\d+(?:\\.\\d{1,2})?")
    public Double money(String amount) {
        return Double.parseDouble(amount.replace("$", ""));
    }
}
