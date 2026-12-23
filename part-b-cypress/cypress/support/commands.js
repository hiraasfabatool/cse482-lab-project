// Custom Cypress commands (Task 2 - Custom Command).
//
// login() fills the username and password and clicks submit, so tests do not
// repeat those three steps. Defaults are the standard saucedemo credentials.

Cypress.Commands.add("login", (username = "standard_user", password = "secret_sauce") => {
  cy.visit("/");
  cy.get('[data-test="username"]').clear().type(username);
  cy.get('[data-test="password"]').clear().type(password);
  cy.get('[data-test="login-button"]').click();
});

// Convenience command: log in and confirm we landed on the inventory page.
Cypress.Commands.add("loginAsStandardUser", () => {
  cy.login();
  cy.url().should("include", "/inventory.html");
});
