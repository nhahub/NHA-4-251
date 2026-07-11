# SwagLabs Automation Testing

Selenium + TestNG UI automation suite for [saucedemo.com](https://www.saucedemo.com/), covering login, cart, checkout, sidebar navigation, logout, and performance-threshold checks. Built with the Page Object pattern and reports via Allure.

## Prerequisites

- JDK 11+
- Maven 3.6+
- Google Chrome installed (ChromeDriver is downloaded/matched automatically by WebDriverManager)

## Setup

1. Clone the repo and go into the project folder:
   ```
   cd swaglabs-tests
   ```
2. Copy the env template and adjust if needed (the defaults already point at the public SauceDemo instance and its published test accounts):
   ```
   cp .env.example .env
   ```

### Configuration (`.env`)

| Variable | Default | Purpose |
|---|---|---|
| `BASE_URL` | `https://www.saucedemo.com/` | App under test |
| `BROWSER` | `chrome` | Browser to run (Chrome only, currently) |
| `HEADLESS` | `false` | Run Chrome headless |
| `STANDARD_USER` | `standard_user` | Main test account |
| `LOCKED_OUT_USER` | `locked_out_user` | Account used for lockout tests |
| `PERFORMANCE_GLITCH_USER` | `performance_glitch_user` | Account used for the performance suite |
| `USER_PASSWORD` | `secret_sauce` | Shared password for all test accounts |

Real environment variables (e.g. set by CI) override `.env`, which overrides the built-in defaults — no code changes needed to point the suite at a different environment.

## Running the tests

Run the full suite (defined in `testng.xml`):
```
mvn test
```

Run a single test class:
```
mvn test -Dtest=LoginTest
```

Run headless (e.g. for CI):
```
set HEADLESS=true && mvn test        # Windows cmd
$env:HEADLESS="true"; mvn test       # PowerShell
```

## Viewing the Allure report

Each run writes results to `target/allure-results`. Generate and open the HTML report with:
```
mvn allure:serve
```
This prints a local URL (e.g. `http://127.0.0.1:PORT`) — open it in a browser. Failed tests include an attached screenshot automatically.

## Known/expected failures

A few tests intentionally document existing bugs in the app rather than passing:
- `PerformanceTest` — several thresholds (login render, products refresh, back-navigation) fail because the `performance_glitch_user` account is deliberately slow.
- `CheckoutValidationTest.emptyCartCannotProceedToCheckout` / `invalidZipFormatIsRejected` — the app doesn't currently block these cases.
- `SidebarTest.clickingOutsideClosesDashboard` — clicking outside the sidebar overlay doesn't close it in the current build.

These are expected failures, not regressions from this test suite.

## Project structure

```
src/test/java
├── base/         BaseTest — WebDriver lifecycle (setup/teardown)
├── config/       EnvConfig — reads .env / environment variables
├── constants/    AppConstants — shared timeouts, URLs, error strings, product list
├── listeners/    TestListener — attaches a screenshot to Allure on test failure
├── pages/        Page objects (one per screen)
├── tests/        TestNG test classes
└── utils/        PerformanceUtils — stopwatch helper for timing assertions
```
