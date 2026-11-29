# 📱 General Store — Cross-Platform Hybrid Mobile Automation Framework

A scalable, thread-safe, data-driven mobile test automation framework built with **Appium**, **Selenium WebDriver**, **Java**, **TestNG**, and **Maven**. Designed using the **Page Object Model (POM)** pattern, it supports seamless local execution on Android Emulators and parallel cloud execution across **Android & iOS** device combinations on **BrowserStack** via **GitHub Actions CI/CD**.

---

## 🚀 Key Framework Capabilities

* **Modular Page Object Model (POM):** Clean separation between UI locators, page actions (`FormPage`, `ProductCataloguePage`, `CartPage`), and test logic using `@AndroidFindBy` and `AppiumFieldDecorator`.
* **Native & Hybrid WebView Automation:** Automates native Android gestures (`UiScrollable` dynamic lookups, W3C `mobile: longClickGesture`), native Android `Toast` validations, and context switching (`NATIVE_APP` ↔ `WEBVIEW`).
* **100% Externalized JSON Data-Driven Testing:** Eliminates hardcoded test data by parsing external JSON test datasets (`generalStoreData.json`) via **Jackson** and feeding them into TestNG `@DataProvider` methods.
* **Thread-Safe Parallel Cloud Execution:** Uses `ThreadLocal<AppiumDriver>` and `ThreadLocal<ExtentTest>` to execute parallel test suites across multiple Android and iOS devices on **BrowserStack App Automate** without session collisions.
* **Local-First Gated CI/CD Pipeline:** Configured with separate local (`testng-local.xml`) and cloud (`testng-browserstack.xml`) suites, integrated with **GitHub Actions** to automatically upload builds and trigger parallel cloud runs.
* **Structured Logging & Rich HTML Reporting:** Powered by **Log4j2** (console + rolling file logs) and **ExtentReports** with custom TestNG `ITestListener` hooks that capture automatic screenshots on failure.

---

## 🛠️ Tech Stack

| Category | Technology |
| :--- | :--- |
| **Language** | Java (JDK 17 / 21) |
| **Mobile Automation** | Appium (UiAutomator2 & XCUITest) |
| **Web / Hybrid Engine** | Selenium WebDriver |
| **Test Framework** | TestNG (Parallel & DataProvider) |
| **Build & Dependency Tool** | Apache Maven |
| **Data Management** | Jackson Databind (JSON) & Properties |
| **Logging** | Apache Log4j2 |
| **Reporting** | ExtentReports (Spark HTML) & Commons IO |
| **Cloud & CI/CD** | BrowserStack App Automate & GitHub Actions |

---

## 📂 Project Structure

```text
GeneralStore_Appium/
├── .github/workflows/
│   └── appium-browserstack.yml          # GitHub Actions CI/CD workflow for BrowserStack
├── pom.xml                              # Maven dependencies & dynamic suite configuration
├── testng-local.xml                     # Single-device suite for local emulator verification
├── testng-browserstack.xml              # Multi-device parallel suite (Android & iOS)
├── logs/
│   └── automation.log                   # Log4j2 execution logs
├── reports/
│   └── index.html                       # ExtentReports Spark HTML dashboard & screenshots
└── src/
    ├── main/java/
    │   ├── base/
    │   │   └── BaseTest.java            # ThreadLocal driver, Appium service & cloud setup
    │   ├── pages/
    │   │   ├── FormPage.java            # Landing form actions & Toast error capture
    │   │   ├── ProductCataloguePage.java# Product catalog scrolling & cart selection
    │   │   └── CartPage.java            # Price validation, long-press terms & WebView switch
    │   └── utils/
    │       ├── AndroidActions.java      # Reusable W3C touch gestures & UiScrollable helpers
    │       ├── ExtentReporterNG.java    # ExtentSparkReporter configuration
    │       ├── JsonDataReader.java      # External JSON test data parser
    │       └── Listeners.java           # Thread-safe TestNG listener for logs & screenshots
    └── test/
        ├── java/tests/
        │   └── FormSmokeTest.java       # Parameterized End-to-End, Negative & Hybrid tests
        └── resources/
            ├── apps/
            │   └── General-Store.apk    # Android Application Under Test (AUT)
            ├── testdata/
            │   └── generalStoreData.json# Externalized test datasets
            ├── config.properties        # Local & BrowserStack environment properties
            └── log4j2.xml               # Log4j2 appender & formatting rules
```

---

## 🧪 Automated Test Coverage

1. **Negative Form Validation (`verifyBlankNameToastError`):**
    * Parameterized across multiple countries and genders with empty name fields.
    * Captures and validates the native Android `Toast` message (`"Please enter your name"`).
2. **End-to-End Cart Price Validation (`verifyEndToEndPurchaseFlow`):**
    * Dynamically scrolls through the catalog, adds multiple items defined in `generalStoreData.json`, and verifies that the sum of individual product prices matches the displayed total amount.
3. **W3C Gestures & Hybrid WebView Checkout (`verifyTermsGestureAndHybridCheckout`):**
    * Performs a W3C `longClickGesture` on the Terms & Conditions link to validate the popup modal.
    * Proceeds to checkout, switches context from `NATIVE_APP` to `WEBVIEW`, executes a web search, and returns cleanly to `NATIVE_APP`.

---

## ⚙️ Getting Started

### 1. Prerequisites
* **Java JDK 17+** & **Apache Maven**
* **Node.js** & **Appium** (`npm install -g appium`)
* **Appium Drivers:** `appium driver install uiautomator2` (and `xcuitest` for iOS)
* **Android Studio / SDK** with a configured AVD (e.g., `Medium_Phone`)

### 2. Local Execution (Verify Locally First)
Ensure `runMode=local` is set in `src/test/resources/config.properties`, then run:
```bash
mvn clean test
```
*Appium will automatically start the local server, boot the emulator if closed, reset the app state before each test, and generate reports.*

### 3. Parallel Cloud Execution on BrowserStack
Set your BrowserStack credentials as environment variables (or **GitHub Repository Secrets**: `BROWSERSTACK_USERNAME` and `BROWSERSTACK_ACCESS_KEY`) and run:
```bash
mvn clean test -DrunMode=browserstack -DsuiteXmlFile=testng-browserstack.xml
```

### 4. View Reports & Logs
* **HTML Report:** Open `reports/index.html` in any browser to inspect test results, device tags, execution timelines, and failure screenshots.
* **Execution Logs:** View `logs/automation.log` for step-by-step Log4j2 diagnostic traces.
