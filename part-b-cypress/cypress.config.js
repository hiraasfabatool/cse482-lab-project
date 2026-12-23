const { defineConfig } = require("cypress");

module.exports = defineConfig({
  e2e: {
    // Base URL for the system under test. cy.visit('/') goes here.
    baseUrl: "https://www.saucedemo.com",
    specPattern: "cypress/e2e/**/*.cy.js",
    supportFile: "cypress/support/e2e.js",
    defaultCommandTimeout: 8000,
    video: false,
    screenshotOnRunFailure: true,
    viewportWidth: 1280,
    viewportHeight: 800,
  },
});
