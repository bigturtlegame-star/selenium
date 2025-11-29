## Selenium + TestNG + ExtentReports (POM) Demo

This is a minimal, but properly structured Maven framework that:

- **Uses**: Selenium 4, TestNG, WebDriverManager, ExtentReports 5
- **Pattern**: Page Object Model (POM)
- **Demo**: One test that opens the Google homepage and verifies the title

### Project structure

- **`pom.xml`**: Maven configuration and dependencies
- **`src/main/java/com/demo/core/BaseTest.java`**: WebDriver + ExtentReports setup/teardown
- **`src/main/java/com/demo/pages/GoogleHomePage.java`**: Page Object for Google
- **`src/test/java/com/demo/tests/GoogleHomePageTest.java`**: TestNG test class
- **`testng.xml`**: TestNG suite configuration

### How to run

1. Ensure **JDK 17+** and **Maven** are installed and on your PATH.
2. From the project root (where `pom.xml` is):

```bash
mvn clean test
```

3. After execution, open the Extent report:
   - **`target/extent-report/ExtentReport.html`**


