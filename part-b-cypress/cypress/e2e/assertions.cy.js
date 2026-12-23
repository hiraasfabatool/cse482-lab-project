/// <reference types="cypress" />

// Task 2 - Assertions, Aliases & Custom Commands
// Covers: 3 assertion types, a negative assertion, an alias, a custom command,
// and a beforeEach hook.

describe("Task 2: assertions, aliases and custom commands", () => {
  // beforeEach Hook (Task 2) — and it uses the custom login() command (Task 2),
  // so the three login steps are not repeated in every test.
  beforeEach(() => {
    cy.loginAsStandardUser();
  });

  it("Assertion Practice: three different assertion types on three elements", () => {
    // 1) be.visible — the product list is shown.
    cy.get(".inventory_list").should("be.visible");

    // 2) have.text — the page heading reads exactly "Products".
    cy.get(".title").should("have.text", "Products");

    // 3) have.attr — the first product image carries a src attribute.
    cy.get(".inventory_item_img img").first().should("have.attr", "src");
  });

  it("Negative Assertion: no login error is present after a successful login", () => {
    // After a successful login we are on the inventory page, so neither the
    // error banner nor the login button exists in the DOM any more.
    cy.get('[data-test="error"]').should("not.exist");
    cy.get('[data-test="login-button"]').should("not.exist");
  });

  it("Alias Practice: save the product list as an alias and reuse it", () => {
    // Save the element with .as(), then reuse it with @.
    cy.get(".inventory_list").as("productList");

    cy.get("@productList").should("be.visible");
    cy.get("@productList").find(".inventory_item").should("have.length", 6);
  });

  it("Custom Command: login() handled the sign-in for this test too", () => {
    // The beforeEach above called cy.loginAsStandardUser() (which wraps cy.login()),
    // so this test starts already authenticated — no repeated steps.
    cy.url().should("include", "/inventory.html");
    cy.get(".title").should("have.text", "Products");
  });
});
