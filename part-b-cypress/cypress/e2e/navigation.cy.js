/// <reference types="cypress" />

// Task 1 - Navigation tests for https://www.saucedemo.com
// The custom login() command signs us in before each test.

describe("Navigation", () => {
  beforeEach(() => {
    cy.loginAsStandardUser();
  });

  it("Navigation Test 1: clicking a product opens its detail page", () => {
    // Click the first product's name link.
    cy.get(".inventory_item_name").first().click();

    // The correct page opens and the URL + heading match.
    cy.url().should("include", "/inventory-item.html");
    cy.get(".inventory_details_name").should("be.visible");
    cy.get('[data-test="back-to-products"]').should("be.visible");
  });

  it("Navigation Test 2: visiting two pages in sequence shows the right headings", () => {
    // Page 1: the inventory / products page.
    cy.get(".title").should("have.text", "Products");

    // Page 2: open the cart.
    cy.get(".shopping_cart_link").click();
    cy.url().should("include", "/cart.html");
    cy.get(".title").should("have.text", "Your Cart");
  });
});
