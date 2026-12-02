# SauceDemo Order Validation

Automated end-to-end purchase validation for https://www.saucedemo.com/ (Dyad Technologies QA Automation
Practical Assessment, Scenario 1). The test logs in, finds the highest and lowest priced products
dynamically, buys both, validates the cart and checkout totals, confirms the order, then generates a PDF
proof of purchase and validates its content.

## Tech stack

| Area | Choice |
| --- | --- |
| Language and build | Java 17+, Maven |
| Browser automation | Selenium WebDriver 4.27 (driver binaries are resolved automatically by Selenium Manager) |
| Test runner | TestNG 7.10 |
| Reporting | Extent Reports 5 (HTML report with embedded failure screenshots) |
| Logging | Log4j2 (console and file) |
| PDF | Apache PDFBox 3 (generate the invoice and read it back) |
| Design pattern | Page Object Model |

## Prerequisites

- JDK 17 or newer, with `JAVA_HOME` set
- Apache Maven 3.9 or newer
- Google Chrome (default), or Firefox or Edge
- Internet access to the demo site

## How to run

Run the whole suite from the project root:

```
mvn clean test
```

Common options (any value in `config.properties` can be overridden with `-D`):

```
mvn clean test -Dheadless=true
mvn clean test -Dbrowser=firefox
mvn clean test -Dbrowser=edge -Dheadless=true
```

## Configuration

All settings are in [src/test/resources/config.properties](src/test/resources/config.properties).

| Key | Purpose | Default |
| --- | --- | --- |
| `base.url` | Application URL | https://www.saucedemo.com/ |
| `browser` | chrome, firefox or edge | chrome |
| `headless` | Run without a visible browser | false |
| `explicit.wait.seconds` | Timeout of every explicit wait | 10 |
| `page.load.timeout.seconds` | Page load timeout | 30 |
| `app.username`, `app.password` | Demo login published by SauceDemo | standard_user, secret_sauce |
| `checkout.first.name`, `checkout.last.name`, `checkout.postal.code` | Dummy customer details | Test, Customer, 380001 |
| `invoice.output.dir` | Where invoice PDFs are saved | downloads |

Only the public demo credentials and dummy data from the site are used. Nothing sensitive is committed.

## Output

| Output | Location |
| --- | --- |
| Extent HTML report | `reports/ExtentReport.html` |
| Execution log | `logs/execution.log` |
| Generated invoice PDFs | `downloads/invoice-<timestamp>.pdf` |
| TestNG and Surefire results | `target/surefire-reports/` |

The report lists every test with its steps. A failed test includes the error, the stack trace and a screenshot
taken at the moment of failure.

## Project structure

```
src/main/java/com/dyad/saucedemo
  config/      ConfigReader: properties with command-line overrides
  driver/      DriverFactory: thread-safe WebDriver creation and cleanup
  pages/       Page objects: BasePage, Login, Inventory, Cart, CheckoutInformation,
               CheckoutOverview, CheckoutComplete
  models/      Product and OrderSummary value types
  utils/       PriceParser, InvoicePdfGenerator, InvoicePdfReader, ScreenshotUtil
  reporting/   ExtentManager and ExtentTestManager
src/test/java/com/dyad/saucedemo
  base/        BaseTest: browser start-up and tear-down
  listeners/   TestListener: reports and screenshots on failure
  tests/       SmokeTest, LoginTest, OrderValidationTest
src/test/resources
  config.properties, testng.xml, log4j2.xml
```

Page objects hold all locators and page interactions. Tests contain only the flow and the assertions.

## Scenario coverage

| Step | Where it happens |
| --- | --- |
| 1. Log in | `LoginPage.login` |
| 2. Fetch all prices | `InventoryPage.getAllProducts` |
| 3. Add highest and lowest priced products | `InventoryPage.getHighestPricedProduct`, `getLowestPricedProduct`, `addToCart` |
| 4. Verify cart total | `CartPage.getCartTotal` |
| 5. Complete checkout | `CartPage.proceedToCheckout`, `CheckoutInformationPage`, `CheckoutOverviewPage.finishOrder` |
| 6. Validate order completion | `CheckoutCompletePage.getConfirmationHeader` |
| 7. PDF proof of purchase | `InvoicePdfGenerator`, `InvoicePdfReader` |

| Validation criterion | Assertion in `OrderValidationTest` |
| --- | --- |
| 1. Cart total equals highest plus lowest price | Cart total and checkout item total are both compared with the sum computed from the discovered prices |
| 2. Order completion is confirmed | The "Thank you for your order!" header is asserted |
| 3. PDF has correct product names and bill amount | The PDF is read back from disk. Every product name must appear and the parsed bill amount must equal the checkout total |

## Design notes

- **Dynamic data:** Product names and prices are read from the page at run time. The highest and lowest priced
  products are chosen by comparison. No product name or price is hardcoded in the tests.
- **Waits:** Every interaction uses explicit waits from `BasePage`. There are no fixed sleeps.
- **Money:** Prices are parsed into `BigDecimal`, never floating point.
- **Isolation:** Each test gets its own browser through a thread-local driver, so tests do not share state.

## Assumptions

1. **The PDF is generated by the framework.** SauceDemo has no invoice download. The framework builds the PDF
   from the order summary shown on the checkout overview page, saves it, reads it back with PDFBox and asserts
   on the file content.
2. **Cart total.** The cart page shows no total, so the cart total is the sum of the line item prices listed in
   the cart. It is compared with the sum of the highest and lowest priced products.
3. **Bill amount.** The bill amount is the final total on the checkout overview, which is the item total plus
   tax. The assessment's cart total criterion uses the item total without tax.
4. **Rounding.** SauceDemo can display an item total with floating point noise, for example
   `$57.980000000000004` for 57.98. Parsed amounts are rounded to cents, which is how money is billed.
5. **Ties.** If several products share the highest or lowest price, the first one on the page is used.
6. **User.** The `standard_user` account is used. Other SauceDemo users, such as `problem_user`, deliberately
   behave incorrectly and are out of scope.
