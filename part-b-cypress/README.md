# Part B — Cypress End-to-End Testing

CSE482 Automated Software Testing — Lab Project, Part B.
Cypress E2E tests for **https://www.saucedemo.com** (a stable public practice store).

## Setup

```bash
# from the part-b-cypress folder
npm install          # installs Cypress (listed in package.json)
```

## Running the tests

```bash
npm run cypress:open     # interactive runner (pick a spec, watch it run in a browser)
npm run cypress:run      # headless run of every spec in the terminal

# run a single spec
npm run test:login
npm run test:navigation
npm run test:form
npm run test:task2
```

Take the required screenshot from either the terminal output of `npm run cypress:run`
or the green checklist in the interactive runner.

## Folder structure

```
part-b-cypress/
├── package.json
├── cypress.config.js          # baseUrl = https://www.saucedemo.com
├── README.md
└── cypress/
    ├── support/
    │   ├── e2e.js             # loads commands before every spec
    │   └── commands.js        # Task 2 custom commands (login)
    └── e2e/
        ├── login.cy.js        # Task 1 — 3 login tests
        ├── navigation.cy.js   # Task 1 — 2 navigation tests
        ├── form.cy.js         # Task 1 — 1 form test
        └── assertions.cy.js   # Task 2 — assertions, negative, alias, custom command, beforeEach
```

## Task 1 — UI Test Suite (6 tests)

Every test uses `cy.visit()`, `cy.get()` and `cy.should()`.

| Test | File | What it checks |
|------|------|----------------|
| Login Test 1 | `login.cy.js` | Valid `standard_user` / `secret_sauce` lands on `/inventory.html`, heading "Products". |
| Login Test 2 | `login.cy.js` | Wrong password shows the "Username and password do not match" error. |
| Login Test 3 | `login.cy.js` | Empty fields show the "Username is required" validation message. |
| Navigation Test 1 | `navigation.cy.js` | Clicking a product opens its detail page (`/inventory-item.html`). |
| Navigation Test 2 | `navigation.cy.js` | Inventory ("Products") then cart ("Your Cart") — headings and URLs match. |
| Form Test 1 | `form.cy.js` | Checkout information form submits and reaches "Checkout: Overview". |

## Task 2 — Assertions, Aliases & Custom Commands

All in `assertions.cy.js` plus `support/commands.js`:

- **Assertion Practice** — `should('be.visible')`, `should('have.text', ...)`, `should('have.attr', ...)` on three different elements.
- **Negative Assertion** — `should('not.exist')` and `should('not.be.visible')` to prove the login error is gone after a good login.
- **Alias Practice** — `.as('productList')` then `cy.get('@productList')` reused in the same test.
- **Custom Command** — `cy.login()` in `commands.js` fills username/password and submits; used via `beforeEach`.
- **beforeEach Hook** — logs in before every test in the spec so the steps are not repeated.

## Login credentials (saucedemo)

- Username: `standard_user`
- Password: `secret_sauce`

## One thing I found difficult and how I solved it

The hardest part was getting reliable element selectors. My first login tests used
CSS classes and an `#id`, but some of those broke whenever the page re-rendered,
so the assertions sometimes passed and sometimes timed out. I fixed it by switching
every selector to Sauce Demo's stable `data-test` attributes (for example
`[data-test="username"]` and `[data-test="login-button"]`), which are meant for
testing and do not change with styling. I also kept running into tests that raced
ahead of the page, so I leaned on Cypress's built-in retry-and-wait inside
`cy.should()` instead of adding manual waits. Finally, moving the repeated sign-in
into a custom `login()` command and a `beforeEach` hook made the navigation and form
tests much shorter and stopped me copy-pasting the same three lines everywhere.
