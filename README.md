# TestMu SDET-2 — QA Automation Framework

> **Author:** [Your Name]  
> **Stack:** Java 11 · Selenium 4 · TestNG · REST Assured · Allure · Maven  
> **Target:** reqres.in (public test API + login UI demo)

---

## Architecture Overview

```
testmu-sdet2/
├── src/test/java/com/testmu/
│   ├── config/               # Config interface (OWNER) + ConfigManager
│   ├── pages/                # Page Object Model (BasePage + page classes)
│   ├── tests/
│   │   ├── BaseTest.java     # Lifecycle: setup, teardown, screenshot
│   │   ├── ui/               # UI tests (Login, Dashboard, Form)
│   │   ├── api/              # API tests (CRUD, Auth, Schema, Performance)
│   │   └── integration/      # E2E hybrid tests (API + UI combined)
│   ├── utils/                # DriverManager, WaitUtils, ApiClient, DataLoader, Assertions
│   └── listeners/            # AllureTestListener, RetryAnalyzer
├── src/test/resources/
│   ├── config/               # environment .properties + testng XML suites
│   ├── testdata/             # CSV, JSON, YAML test data + JSON schemas
│   └── log4j2.xml
└── .github/workflows/        # CI/CD pipeline (GitHub Actions)
```

### Design Decisions

| Decision | Choice | Why |
|---|---|---|
| Test framework | TestNG | Parallel support, DataProvider, groups, listeners |
| Browser automation | Selenium 4 | Mature, multi-browser, enterprise standard |
| API testing | REST Assured | Fluent DSL, schema validation, Allure integration |
| Config management | OWNER library | Typesafe, multi-env, no boilerplate |
| WebDriver lifecycle | ThreadLocal | Thread-safe parallel execution |
| Selector strategy | data-testid + semantic | Stable; resilient to CSS/layout changes |
| Reporting | Allure | Rich history, screenshots, steps, CI integration |
| Data strategy | External CSV/JSON | Parameterised tests, no test data in code |

---

## Prerequisites

- Java 11+
- Maven 3.8+
- Chrome / Firefox / Edge (auto-managed by WebDriverManager)

---

## Setup

```bash
git clone https://github.com/YOUR_USERNAME/testmu-sdet2-yourname.git
cd testmu-sdet2-yourname
mvn clean install -DskipTests
```

---

## Running Tests

### UI tests only
```bash
mvn clean test "-Dtestng.suite=src/test/resources/config/testng-ui.xml"
```

### API tests only
```bash
mvn clean test "-Dtestng.suite=src/test/resources/config/testng-api.xml"
```

### Single UI test
```bash
mvn clean test "-Dtestng.suite=src/test/resources/config/testng-ui.xml" -Dtest=LoginTest#testLoginPageTitle -Dheadless=false -Dbrowser=chrome
```

### Single API test
```bash
mvn clean test "-Dtestng.suite=src/test/resources/config/testng-api.xml" -Dtest=UserApiTest#testGetSingleUser
```

### Smoke suite (CI-safe, fast)
```bash
mvn clean test "-Dtestng.suite=src/test/resources/config/testng-smoke.xml"
```

### Full regression
```bash
mvn clean test "-Dtestng.suite=src/test/resources/config/testng-full.xml"
```

### Cross-browser
Run the dedicated cross-browser suite defined in `src/test/resources/config/testng-crossbrowser.xml`.

```bash
mvn test "-Dtestng.suite=src/test/resources/config/testng-crossbrowser.xml"
```

To run cross-browser tests in a visible browser window, override the default headless setting:

```bash
mvn test "-Dtestng.suite=src/test/resources/config/testng-crossbrowser.xml" -Dheadless=false
```

### Local non-headless debugging
Use these commands when you want to watch the browser launch locally.

```bash
mvn test "-Dtestng.suite=src/test/resources/config/testng-ui.xml" -Dheadless=false
mvn test "-Dtestng.suite=src/test/resources/config/testng-crossbrowser.xml" -Dheadless=false
```

### Specific environment
```bash
mvn clean test -Denv=staging "-Dtestng.suite=src/test/resources/config/testng-smoke.xml"
```

### Specific browser override
```bash
mvn clean test -Dbrowser=firefox -Dheadless=false
```

---

## Allure Report

```bash
# Generate and open locally
mvn allure:serve

# Generate to target/site/allure-maven-plugin
mvn allure:report
```

Reports auto-publish to GitHub Pages on every push to `main`.

---

## Environment Configuration

Edit `src/test/resources/config/default.properties` for local runs.  
For staging, use `-Denv=staging` (reads `staging.properties`).

### Change the UI base URL
Update the `base.url` value in the property file:
```properties
base.url=https://your-ui-app.test
```

Override it at runtime if you want a one-off change:
```bash
mvn clean test -Dtestng.suite=src/test/resources/config/testng-ui.xml -Dbase.url=https://your-ui-app.test
```

### Change the API base URL / endpoint
Update the `api.base.url` value in the property file:
```properties
api.base.url=https://your-api.test
```

Override it at runtime:
```bash
mvn clean test -Dtestng.suite=src/test/resources/config/testng-api.xml -Dapi.base.url=https://your-api.test
```

### API key / headers
If your API needs a header, set `api.key` in the property file, pass it at runtime, or export one of the supported environment variables:
```bash
mvn clean test -Dtestng.suite=src/test/resources/config/testng-api.xml -Dapi.key=YOUR_KEY
export STAGING_API_KEY=YOUR_KEY
mvn clean test -Dtestng.suite=src/test/resources/config/testng-api.xml
```

### Browser mode
Use `headless=false` for visible browser execution and `headless=true` for CI:
```bash
mvn clean test -Dtestng.suite=src/test/resources/config/testng-ui.xml -Dheadless=false -Dbrowser=chrome
```

---

## Adding a New Page

1. Create `src/test/java/com/testmu/pages/MyPage.java` extending `BasePage`
2. Use `@FindBy` with `data-testid` or semantic locators only
3. Expose business actions, not raw selenium calls
4. No assertions inside page objects — return state, assert in tests

## Adding a New Test

1. Extend `BaseTest` (UI) or use standalone class (API)
2. Annotate with `@Epic`, `@Feature`, `@Story`, `@Severity`
3. Use `@DataProvider` + CSV/JSON for parameterised tests
4. Place test data in `src/test/resources/testdata/`

---

## What I'd Build Next (with more time)

- **BDD layer**: Cucumber + Gherkin for business-readable specs
- **Parallel grid**: Selenium Grid / LambdaTest/BrowserStack integration
- **Test analytics**: Dashboard (Option B) tracking flakiness rate per test over 30 days
- **API contract testing**: Pact.io consumer-driven contracts
- **DB validation**: JDBC layer to assert DB state in integration tests
- **Visual regression**: Percy / Applitools for screenshot comparison
- **Load testing**: Gatling integration for performance baselines
