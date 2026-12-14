# D'Rabithah Parfume — Automated Web Testing Suite

Automated end-to-end (E2E) UI testing framework for the **D'Rabithah Parfume** e-commerce web application (built with Laravel & MySQL). This project validates authentication flows, scent-based product filtering, stock boundary limits, and route access control using **Java**, **Selenium WebDriver**, **TestNG**, and **Maven**.

---

## Tech Stack & Design Pattern

* **Language:** Java 17+
* **Automation Tool:** Selenium WebDriver 4.27
* **Test Framework:** TestNG
* **Build & Dependency Management:** Apache Maven
* **Architecture:** Page Object Model (POM) with explicit waits (`WebDriverWait` & `ExpectedConditions`)

---

## Project Structure

```text
drabithah-qa-automation/
├── docs/
│   └── testng-report.png           # TestNG execution report screenshot
├── src/
│   ├── main/java/
│   │   ├── base/
│   │   │   └── BasePage.java       # Reusable Selenium actions & explicit wait wrappers
│   │   └── pages/
│   │       ├── LoginPage.java      # Locators & actions for /login
│   │       ├── RegisterPage.java   # Locators & actions for /register
│   │       └── CatalogPage.java    # Locators & actions for /produk & /keranjang
│   └── test/java/
│       ├── base/
│       │   └── BaseTest.java       # WebDriver lifecycle (@BeforeMethod / @AfterMethod) & config
│       └── tests/
│           ├── AuthTest.java           # Authentication & validation test suite (TC_01 - TC_04)
│           └── CatalogCartTest.java    # Catalog, cart boundary & security test suite (TC_05 - TC_07)
├── pom.xml                         # Maven dependencies & Surefire plugin configuration
├── testng.xml                      # TestNG suite execution configuration
└── README.md
```

---

## Test Scenarios Covered (7/7 Passing)

| Test ID | Module | Test Type | Scenario Description | Expected Result |
| :--- | :--- | :--- | :--- | :--- |
| **TC_01** | Authentication | Positive | Login with valid customer credentials | User is authenticated and redirected away from `/login` |
| **TC_02** | Authentication | Negative | Login with valid email and incorrect password | Login is rejected and validation error alert is displayed |
| **TC_03** | Registration | Negative | Register using an already registered email address | Registration is blocked and duplicate email error appears |
| **TC_04** | Registration | Negative | Register with a weak password (violating complexity rules) | Password complexity checkmark stays hidden and validation fails |
| **TC_05** | Product Catalog | Functional | Filter products by scent segment (`Aroma Manis` vs. `Aroma Segar`) | Active filter state updates and displays matching scent products |
| **TC_06** | Shopping Cart | Boundary (BVA) | Increment item quantity up to and beyond available stock (`40` units) | Cart quantity is capped and cannot exceed available stock |
| **TC_07** | Security | Access Control | Access protected `/checkout` route without an active session | Unauthenticated user is automatically redirected to `/login` |

---

## Prerequisites & Setup

1. **System Requirements:**
   * Java Development Kit (JDK) 17 or higher
   * Apache Maven 3.9+
   * Google Chrome browser
2. **Target Application:**
   * Ensure the local D'Rabithah Parfume Laravel server is running at `http://127.0.0.1:8000`.
3. **Test Credentials:**
   * Update `VALID_EMAIL` and `VALID_PASSWORD` in `src/test/java/base/BaseTest.java` with a registered customer account in your local database.

---

## How to Run Tests

Clone the repository and execute the full TestNG suite via Maven:

```bash
git clone [https://github.com/dhafinkhairan7/drabithah-qa-automation.git](https://github.com/dhafinkhairan7/drabithah-qa-automation.git)
cd drabithah-qa-automation
mvn clean test
```

After execution completes, open the generated HTML report in your browser:

```text
target/surefire-reports/index.html
```

---

## Test Execution Report

![TestNG Execution Report](docs/testng-report.png)