package com.demo.core;

import com.demo.config.ConfigManager;
import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Optional;
import org.testng.annotations.Parameters;

import java.time.Duration;

/**
 * BaseTest sets up and tears down WebDriver.
 * All TestNG test classes should extend this.
 */
public abstract class BaseTest {

    private static final Logger log = LoggerFactory.getLogger(BaseTest.class);
    protected WebDriver driver;

    @Parameters({"browser"})
    @BeforeClass(alwaysRun = true)
    public void setupClass(@Optional String browser) {
        log.info("=========================================");
        log.info("TEST CLASS SETUP STARTING");
        log.info("Test Class: {}", this.getClass().getSimpleName());
        log.info("=========================================");
        
        // Read from TestNG parameter first, then config
        String browserToUse = browser != null ? browser : ConfigManager.get("browser", "chrome");
        log.info("Browser selection: {} (from {})", browserToUse, browser != null ? "TestNG parameter" : "config.properties");

        if ("chrome".equalsIgnoreCase(browserToUse)) {
            log.info("Initializing ChromeDriver via WebDriverManager...");
            log.info("WebDriverManager will download/verify ChromeDriver binary if needed");
            WebDriverManager.chromedriver().setup();
            log.info("ChromeDriver binary setup completed");
            
            log.info("Configuring Chrome options...");
            ChromeOptions options = new ChromeOptions();
            options.addArguments("--remote-allow-origins=*");
            log.info("Creating ChromeDriver instance...");
            driver = new ChromeDriver(options);
            log.info("ChromeDriver instance created successfully");
        } else {
            log.error("Unsupported browser requested: {}", browserToUse);
            throw new IllegalArgumentException("Unsupported browser: " + browserToUse);
        }

        log.info("Maximizing browser window...");
        driver.manage().window().maximize();
        
        long implicitWaitSeconds = Long.parseLong(ConfigManager.get("implicit.wait.seconds", "10"));
        log.info("Setting implicit wait to {} seconds", implicitWaitSeconds);
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(implicitWaitSeconds));

        // Expose driver to listeners (for screenshots etc.)
        log.info("Exposing WebDriver instance to TestNG context for listener access");
        org.testng.Reporter.getCurrentTestResult()
                .getTestContext()
                .setAttribute("driver", driver);
        
        log.info("Test class setup completed successfully");
        log.info("=========================================");
    }

    @AfterClass(alwaysRun = true)
    public void tearDownClass() {
        log.info("=========================================");
        log.info("TEST CLASS TEARDOWN STARTING");
        log.info("Test Class: {}", this.getClass().getSimpleName());
        log.info("=========================================");
        
        if (driver != null) {
            log.info("Closing browser and quitting WebDriver...");
            driver.quit();
            log.info("WebDriver quit successfully");
        } else {
            log.warn("WebDriver instance was null, nothing to quit");
        }
        
        log.info("Test class teardown completed");
        log.info("=========================================");
    }
}

