@regression
Feature: Shopping cart
  As an online shopper
  I want a cart that prices items, applies discount codes and charges shipping
  So that I always see the correct amount to pay

  # A fresh, empty cart is created before every scenario (Background + @Before hook).
  Background:
    Given an empty cart

  # ---------------------------------------------------------------------------
  # Task 1B - six core scenarios, one behaviour each
  # ---------------------------------------------------------------------------

  @smoke
  Scenario: Add a single item
    When I add a "Pen"
    Then the cart should contain 1 "Pen"
    And the cart should have 1 item line
    And the subtotal should be $2.00

  Scenario: Adding the same item twice increases its quantity
    When I add a "Pen"
    And I add a "Pen"
    Then the cart should contain 2 "Pen"
    And the cart should have 1 item line
    And the subtotal should be $4.00

  Scenario: Remove an item from the cart
    Given an empty cart
    When I add a "Pen"
    And I add a "Notebook"
    And I remove the "Pen"
    Then the cart should not contain a "Pen"
    But the cart should contain 1 "Notebook"
    And the subtotal should be $5.00

  @smoke
  Scenario: An empty cart totals nothing
    Then the cart should be empty
    And the subtotal should be $0.00
    And the shipping should be $0.00
    And the total should be $0.00

  Scenario: Subtotal of mixed items
    When I add 2 "Pen"
    And I add 1 "Notebook"
    And I add 1 "Backpack"
    Then the subtotal should be $49.00

  Scenario: Shipping is charged when the subtotal is below fifty dollars
    When I add 2 "Pen"
    And I add 1 "Notebook"
    And I add 1 "Backpack"
    Then the discounted subtotal should be $49.00
    And the shipping should be $5.00
    And the total should be $54.00

  Scenario: Shipping is free when the subtotal reaches fifty dollars
    When I add 1 "Headphones"
    Then the shipping should be $0.00
    And the total in dollars should be 60.0

  # ---------------------------------------------------------------------------
  # Task 1E - three negative scenarios (something refused or absent)
  # ---------------------------------------------------------------------------

  @negative
  Scenario: A quantity of zero is refused
    When I add 0 "Pen"
    Then it should be rejected with "Quantity must be at least 1"
    And the cart should be empty

  @negative
  Scenario: An eleventh unit of the same item is refused
    When I add 10 "Pen"
    And I add 1 "Pen"
    Then it should be rejected with "Cannot have more than 10 of an item"
    And the cart is unchanged with 10 "Pen"

  @negative
  Scenario: A removed item no longer appears in the cart
    When I add 1 "Backpack"
    And I remove the "Backpack"
    Then the cart should not contain a "Backpack"
    And the cart should be empty

  # ---------------------------------------------------------------------------
  # Task 2A - Background (above) + Scenario Outline with an Examples table
  #           covering SAVE10, SAVE20 on both sides of $100, an invalid code,
  #           and the $50 shipping boundary.
  # ---------------------------------------------------------------------------

  @regression
  Scenario Outline: Discount codes and shipping
    When I add <qty> "<item>"
    And I apply the code "<code>"
    Then the discounted subtotal should be <discounted>
    And the shipping should be <shipping>

    Examples:
      | item       | qty | code      | discounted | shipping |
      | Pen        | 5   | SAVE10    | $9.00      | $5.00    |
      | Headphones | 2   | SAVE10    | $108.00    | $0.00    |
      | Headphones | 1   | SAVE20    | $60.00     | $0.00    |
      | Headphones | 2   | SAVE20    | $96.00     | $0.00    |
      | Backpack   | 1   | SAVE10    | $36.00     | $5.00    |
      | Notebook   | 10  | SAVE10    | $45.00     | $5.00    |
      | Backpack   | 1   | NOPE      | $40.00     | $5.00    |

  # ---------------------------------------------------------------------------
  # Task 2B - DataTable read with asMaps()
  # ---------------------------------------------------------------------------

  Scenario: Add several items from a table
    When the customer adds these items:
      | item     | quantity |
      | Pen      | 3        |
      | Notebook | 2        |
      | Backpack | 1        |
    Then the cart should have 3 item lines
    And the subtotal should be $56.00

  # ---------------------------------------------------------------------------
  # Task 2G - expected errors checked through the shared World (all three rules)
  # ---------------------------------------------------------------------------

  @negative
  Scenario: An unknown discount code is rejected with the exact message
    When I add 1 "Backpack"
    And I apply the code "FREESTUFF"
    Then it should be rejected with "Invalid code"
    And the discounted subtotal should be $40.00
