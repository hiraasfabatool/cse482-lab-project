/// <reference types="cypress" />

// Task 1 - Form test for https://www.saucedemo.com
// Fills the checkout information form, submits it, and asserts the result.

describe("Form", () => {
  beforeEach(() => {
    cy.loginAsStandardUser();
  });

  it("Form Test 1: completing the checkout form reaches the overview page", () => {
    // Add an item and open the cart.
    cy.get('[data-test="add-to-cart-sauce-labs-backpack"]').click();
    cy.get(".shopping_cart_link").click();
    cy.url().should("include", "/cart.html");

    // Start checkout: this opens the information form.
    cy.get('[data-test="checkout"]').click();
    cy.url().should("include", "/checkout-step-one.html");

    // Fill the form and submit.
    cy.get('[data-test="firstName"]').type("Hira");
    cy.get('[data-test="lastName"]').type("Batool");
    cy.get('[data-test="postalCode"]').type("54000");
    cy.get('[data-test="continue"]').click();

    // Assert the result: we land on the overview page with the right heading.
    cy.url().should("include", "/checkout-step-two.html");
    cy.get(".title").should("have.text", "Checkout: Overview");
    cy.get(".cart_item").should("have.length", 1);
  });
});
