# Insurance & Risk Test Automation Framework

[![Automation Tests](https://github.com/Aurgho297/insurance-test-automation-framework/actions/workflows/tests.yml/badge.svg)](https://github.com/Aurgho297/insurance-test-automation-framework/actions/workflows/tests.yml)
[![Live Test Report](https://img.shields.io/badge/Live_Report-GitHub_Pages-blue)](https://aurgho297.github.io/insurance-test-automation-framework/)
![Java](https://img.shields.io/badge/Java-17-orange)
![Selenium](https://img.shields.io/badge/Selenium-4.55-43B02A)
![TestNG](https://img.shields.io/badge/TestNG-7.10-red)
![RestAssured](https://img.shields.io/badge/RestAssured-5.5-green)

A hybrid **UI + API** test automation framework for the **insurance and risk-management** domain, built with **Selenium, Java, TestNG, Maven and RestAssured**.

It tests three insurance systems:

| System under test | What it does | Tested with |
|---|---|---|
| **COI Compliance API** (built in this repo) | Checks a contractor's Certificate of Insurance against coverage requirements: limits, expiry, additional insured | RestAssured, JSON Schema |
| [Tricentis Vehicle Insurance](https://sampleapp.tricentis.com/101/) | 5-step quote wizard for automobile, truck, motorcycle and camper insurance, with risk-based pricing | Selenium |
| [Guru99 Insurance Broker System](https://demo.guru99.com/insurance/v1/) | Broker portal: customer registration, motor quotations, premium calculation, save and retrieve | Selenium |

**87 automated test runs** run on every push in GitHub Actions (headless Chrome, 4 in parallel), plus **3 real defects found** in the broker portal and documented in [DEFECTS.md](DEFECTS.md).

👉 **[View the latest test report](https://aurgho297.github.io/insurance-test-automation-framework/)**

---

## Highlights

- **Insurance business rules as tests**: coverage limits, policy expiry, "expiring soon" warnings, additional-insured checks, premium tiers, claims-history (merit rating) pricing, coverage-based pricing.
- **Decision-table testing**: 16 compliance scenarios in Excel, including boundaries (limit $1 under minimum, expiry in exactly 30 vs 31 days, expires today).
- **Boundary value analysis** on quote fields (engine power, list price, mileage, licence plate).
- **API contract testing**: JSON Schema validation, status codes 200/201/204/400/401/404/405, field-level validation errors, response time.
- **Page Object Model** for both UI apps, with a shared base for the multi-step quote wizard.
- **Test data builder** (`CertificateBuilder`) so API tests read like the business rule they check.
- **Defect tracking in code**: known defects have failing tests in a separate group, so the main suite stays green and fixes are easy to confirm.
- **Parallel execution**, thread-safe driver and report (`ThreadLocal`), automatic retry, screenshot on failure, ExtentReports HTML report.

## Architecture

```mermaid
flowchart LR
    subgraph Tests["Test layer (src/test)"]
        API["API tests<br/>Auth, Vendors, Certificates,<br/>Compliance rules"]
        VEH["Vehicle quote UI tests<br/>E2E, validation, pricing rules"]
        BRK["Broker UI tests<br/>Accounts, quotations, known defects"]
        DATA["testdata.xlsx<br/>+ DataProviders"]
    end

    subgraph Framework["Framework layer (src/main)"]
        CLIENT["CoiApiClient +<br/>CertificateBuilder"]
        PAGES["Page Objects<br/>vehicle/ and broker/"]
        CORE["DriverFactory, BasePage,<br/>Config, Excel, Listeners"]
    end

    subgraph SUT["Systems under test"]
        COI[("COI Compliance API<br/>(src/main/java/.../coi)")]
        TRI[("Tricentis Vehicle Insurance")]
        GURU[("Guru99 Insurance Broker")]
    end

    DATA --> API & VEH & BRK
    API --> CLIENT --> COI
    VEH --> PAGES --> TRI
    BRK --> PAGES --> GURU
    PAGES --> CORE
```

## The COI Compliance API

A small REST API in [`src/main/java/com/aurgho/coi`](src/main/java/com/aurgho/coi), modelled on how insurance-verification products decide whether a contractor may work on site. It uses only the JDK (no frameworks), and the test suite starts it automatically on a free port.

| Method | Endpoint | Purpose |
|---|---|---|
| GET | `/api/health` | Health check (no key needed) |
| GET | `/api/requirements`, `/api/requirements/{name}` | Requirement profiles: `STANDARD`, `HIGH_RISK` |
| POST / GET | `/api/vendors` | Create / list vendors |
| GET / DELETE | `/api/vendors/{id}` | Read / delete a vendor |
| POST / GET | `/api/vendors/{id}/certificates` | Upload (validated) / list certificates |
| GET | `/api/vendors/{id}/compliance` | Evaluate the latest certificate |

All endpoints except health need the header `X-API-Key`.

**Rules (STANDARD profile):** General Liability ≥ $1M per occurrence / $2M aggregate · Auto Liability ≥ $1M · Workers' Compensation ≥ $500K · certificate holder named as additional insured · no coverage expired or not yet effective · a warning when any coverage expires within 30 days. **HIGH_RISK** raises the limits and adds a $5M Umbrella.

Run it on its own: `mvn compile exec:java`, then try `GET http://localhost:8080/api/health`.

## Tech stack

| Area | Tool |
|---|---|
| Language | Java 17 |
| Browser automation | Selenium WebDriver 4.55 (Selenium Manager, no manual driver setup) |
| API testing | RestAssured 5.5 + JSON Schema Validator |
| Test runner | TestNG (suites, groups, data providers, listeners, retry, parallel) |
| Build | Maven |
| Test data | Excel (.xlsx) via Apache POI |
| Reporting | ExtentReports (HTML, screenshots embedded) |
| CI/CD | GitHub Actions + GitHub Pages |

## Project structure

```
src/
├── main/java/com/aurgho/
│   ├── coi/                       COI Compliance API (system under test)
│   │                              CoiApiServer, ComplianceEngine, RequirementProfile, Certificate, ...
│   └── framework/
│       ├── api/                   CoiApiClient, CertificateBuilder
│       ├── base/                  DriverFactory (ThreadLocal), BasePage (explicit waits)
│       ├── pages/vehicle/         Tricentis wizard: VehicleData, InsurantData, ProductData,
│       │                          PriceOption, SendQuote (+ shared QuoteFormPage)
│       ├── pages/broker/          Guru99: Registration, Login, Home, RequestQuotation, RetrieveQuotation
│       ├── listeners/             TestListener (report + screenshots), RetryAnalyzer, RetryTransformer
│       └── utils/                 ConfigReader, ExcelReader, ScreenshotUtil, ExtentManager
└── test/
    ├── java/com/aurgho/tests/
    │   ├── api/                   AuthAndRequirements, Vendor, Certificate, Compliance
    │   ├── ui/vehicle/            VehicleQuoteE2E, VehicleFormValidation, PremiumRules
    │   ├── ui/broker/             BrokerAccount, BrokerQuotation, BrokerKnownDefects
    │   └── data/                  TestDataProviders (reads Excel)
    └── resources/
        ├── config.properties
        ├── schemas/               JSON schemas for API contract tests
        └── testdata/testdata.xlsx ComplianceRules, InvalidCertificates, VehicleQuotes,
                                   VehicleFieldBoundaries, BrokerPremiums
testng.xml                  full suite, sequential
testng-parallel.xml         full suite, 4 threads
testng-api.xml              API only (fast, no browser)
testng-known-defects.xml    defect tests only (expected to fail)
```

## How to run

**Prerequisites:** Java 17+, Maven, Chrome. Browser drivers are downloaded automatically.

```bash
mvn test                                         # full suite, Chrome
mvn test -DsuiteXmlFile=testng-parallel.xml      # full suite, 4 in parallel
mvn test -DsuiteXmlFile=testng-api.xml           # API only, no browser
mvn test -DsuiteXmlFile=testng-known-defects.xml # known defects (fail until fixed)
mvn test -Dheadless=true -Dbrowser=edge          # options
```

**From Eclipse:** right-click the project → Run As → Maven test.
**Report:** open `reports/ExtentReport.html` after a run.

## Test cases

### API: COI compliance (51 runs)

| ID | Test |
|---|---|
| API01–03 | Health check is public · missing / wrong API key → 401 |
| API04–07 | Requirement profiles: list, STANDARD limits + JSON schema, HIGH_RISK umbrella, unknown → 404 |
| API08–16 | Vendors: create (201 + Location), default profile, read/list, missing name / bad profile / bad JSON → 400, unknown → 404, PUT → 405, delete → 204 then 404 |
| API17–18 | Valid certificate → 201 · unknown vendor → 404 |
| API19 | **13 invalid certificates** from Excel → 400 with the right field and message |
| API20 | **16-row compliance decision table** from Excel |
| API21–24 | No certificate · latest certificate wins (renewal) · response schema + time · unknown vendor |

### UI: vehicle insurance quoting (26 runs)

| ID | Test |
|---|---|
| VQ01 | All four products offered |
| VQ02 | **End-to-end quote** for automobile, truck, motorcycle and camper (Excel) |
| VQ03 | Product-specific fields (payload, cylinder capacity, right-hand drive) |
| VV01 | Required-field counter (7 → 0) |
| VV02 | **12 boundary values** for engine power, list price, mileage, licence plate (Excel) |
| VV03–05 | Start date > 1 month ahead · zip code digits only · truck needs payload and weight |
| PR01 | Plans priced Silver < Gold < Platinum < Ultimate |
| PR02 | Worse claims history (Malus 17) costs more than Super Bonus, for every plan |
| PR03 | Full damage coverage costs more than none |
| PR04 | Plan features: claims discount, worldwide cover, online claims |

### UI: insurance broker portal (10 runs + 3 known defects)

| ID | Test |
|---|---|
| BR01–04 | Login page · register and log in · log out · wrong password rejected |
| BR05 | **Premium calculation rule**, 5 cases from Excel (value × cover %, windscreen +£30, 30% no-claims discount) |
| BR06 | Save a quotation, then retrieve it by id with the same details |
| DEF-01–03 | Known defects, see [DEFECTS.md](DEFECTS.md) |

## CI/CD pipeline

Defined in [`.github/workflows/tests.yml`](.github/workflows/tests.yml):

1. **Triggers:** every push and pull request to `main`, a weekly Monday regression run, and a manual "Run workflow" button.
2. **Test job:** Java 17 with a Maven cache, then `testng-parallel.xml` headless in Chrome. The COI API starts inside the job, so there are no external dependencies to set up.
3. **Artifacts:** the HTML report, failure screenshots and raw TestNG results are kept for 14 days.
4. **Publish job:** deploys the Extent report to GitHub Pages, even when tests fail.

## Design decisions

- **Why build an API instead of mocking one?** There is no public insurance API. A real service with real rules means the tests check behaviour, not canned responses, and it mirrors how COI-verification products work.
- **Why compare premiums instead of hard-coding them?** Rates can change; the business rule ("worse risk costs more") does not. Tests stay meaningful and stable.
- **Why a decision table in Excel?** Business analysts can read and extend it without touching code, and every boundary is visible in one place.
- **Why keep known-defect tests?** A defect report is more convincing with a test that reproduces it, and the same test confirms the fix.
- **Why `ThreadLocal<WebDriver>`?** Each test thread gets its own browser, so parallel runs never share or close each other's driver.

## Author

**Aurgho Chakraborty**, Quality Engineer (insurance technology) · [GitHub](https://github.com/Aurgho297)
