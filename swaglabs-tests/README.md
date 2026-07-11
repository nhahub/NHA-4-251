# SwagLabs Automation Testing

Selenium + TestNG suite for [saucedemo.com](https://www.saucedemo.com/). Covers login, cart, checkout, sidebar, logout, and a handful of performance checks that track known bugs in the app (mostly around the `performance_glitch_user` account).

## Requirements

JDK 11+, Maven, and Chrome installed. ChromeDriver is downloaded and matched automatically by WebDriverManager, so there's nothing to install manually there.

## Getting started

cd into `swaglabs-tests`, then copy the env template:

```
cp .env.example .env
```

The defaults point at the public SauceDemo site with its published demo accounts, so you can usually leave it as-is. Edit `.env` if you want to point at a different environment, run headless, etc:

- `BASE_URL` - app under test
- `BROWSER` - chrome (only option right now)
- `HEADLESS` - true/false
- `STANDARD_USER`, `LOCKED_OUT_USER`, `PERFORMANCE_GLITCH_USER`, `USER_PASSWORD` - the SauceDemo test accounts

Real environment variables (e.g. set by CI) take priority over `.env`, so you can override things without touching any files.

## Running tests

```
mvn test
```

runs everything listed in `testng.xml`. To run just one class:

```
mvn test -Dtest=LoginTest
```

For a headless run, set `HEADLESS=true` before calling `mvn test`.

## Allure report

Results land in `target/allure-results` after a run. To view them:

```
mvn allure:serve
```

It prints a local URL - open that in a browser. Failed tests get a screenshot attached automatically.

## A few tests are supposed to fail

Some tests exist to document bugs, not to pass:

- `PerformanceTest` has a few threshold assertions that fail because `performance_glitch_user` is deliberately slow.
- `CheckoutValidationTest.emptyCartCannotProceedToCheckout` and `invalidZipFormatIsRejected` fail because the app doesn't actually block those cases.
- `SidebarTest.clickingOutsideClosesDashboard` fails because clicking outside the sidebar currently doesn't close it.

Seeing these fail is expected - it's not a broken suite.

## Layout

- `base/` - WebDriver setup/teardown
- `config/` - reads `.env` and environment variables
- `constants/` - shared timeouts, URLs, error strings, product list
- `listeners/` - attaches screenshots to Allure on failure
- `pages/` - page objects
- `tests/` - the TestNG test classes
- `utils/` - stopwatch helper used by the performance tests
