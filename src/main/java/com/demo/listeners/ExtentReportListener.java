package com.demo.listeners;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.MediaEntityBuilder;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;
import com.demo.config.ConfigManager;
import com.demo.utils.ScreenshotUtil;
import org.openqa.selenium.WebDriver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;

import java.io.File;

/**
 * Central ExtentReports + screenshot-on-failure listener.
 * Uses ThreadLocal to provide ExtentTest per test method.
 */
public class ExtentReportListener implements ITestListener {

    private static final Logger log = LoggerFactory.getLogger(ExtentReportListener.class);
    private static ExtentReports extent;
    private static final ThreadLocal<ExtentTest> testThread = new ThreadLocal<>();

    public static ExtentTest getTest() {
        return testThread.get();
    }

    @Override
    public void onStart(ITestContext context) {
        log.info("=========================================");
        log.info("EXTENT REPORTS LISTENER INITIALIZATION");
        log.info("=========================================");
        
        if (extent == null) {
            String reportPath = ConfigManager.get("report.path", "target/extent-report/ExtentReport.html");
            log.info("Initializing ExtentReports with report path: {}", reportPath);
            
            // Ensure directory exists
            File reportFile = new File(reportPath);
            File reportDir = reportFile.getParentFile();
            if (reportDir != null && !reportDir.exists()) {
                log.info("Creating report directory: {}", reportDir.getAbsolutePath());
                reportDir.mkdirs();
            }
            
            log.info("Creating ExtentSparkReporter...");
            ExtentSparkReporter spark = new ExtentSparkReporter(reportPath);
            spark.config().setTheme(Theme.STANDARD);
            spark.config().setDocumentTitle("Automation Test Report");
            spark.config().setReportName("Selenium TestNG POM Demo");
            log.info("ExtentSparkReporter configured with theme: STANDARD");

            log.info("Creating ExtentReports instance and attaching reporter...");
            extent = new ExtentReports();
            extent.attachReporter(spark);
            extent.setSystemInfo("Framework", "Selenium + TestNG + POM");
            log.info("ExtentReports initialized successfully. Report will be saved to: {}", reportFile.getAbsolutePath());
        } else {
            log.info("ExtentReports already initialized, reusing existing instance");
        }
        
        log.info("Test suite name: {}", context.getSuite().getName());
        log.info("Total tests in suite: {}", context.getAllTestMethods().length);
        log.info("=========================================");
    }

    @Override
    public void onTestStart(ITestResult result) {
        String name = result.getTestClass().getRealClass().getSimpleName() + " :: " + result.getMethod().getMethodName();
        log.info(">>> TEST STARTING: {}", name);
        ExtentTest test = extent.createTest(name);
        testThread.set(test);
        log.info("ExtentTest instance created for: {}", name);
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        String testName = result.getMethod().getMethodName();
        log.info(">>> TEST PASSED: {}", testName);
        ExtentTest test = getTest();
        if (test != null) {
            test.pass("Test passed");
            log.info("Test result logged to ExtentReports: PASSED");
        }
    }

    @Override
    public void onTestFailure(ITestResult result) {
        String testName = result.getMethod().getMethodName();
        log.error(">>> TEST FAILED: {}", testName);
        log.error("Failure reason: {}", result.getThrowable().getMessage());
        
        ExtentTest test = getTest();
        if (test != null) {
            test.fail(result.getThrowable());
            log.info("Test failure logged to ExtentReports");

            Object driverObj = result.getTestContext().getAttribute("driver");
            if (driverObj instanceof WebDriver driver) {
                log.info("Attempting to capture screenshot on test failure...");
                String path = ScreenshotUtil.takeScreenshot(driver, result.getMethod().getMethodName());
                if (path != null) {
                    log.info("Screenshot captured and saved to: {}", path);
                    test.fail("Screenshot on failure",
                            MediaEntityBuilder.createScreenCaptureFromPath(path).build());
                    log.info("Screenshot attached to ExtentReports");
                } else {
                    log.warn("Screenshot capture returned null, skipping attachment");
                }
            } else {
                log.warn("WebDriver not available in test context, cannot capture screenshot");
            }
        }
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        String testName = result.getMethod().getMethodName();
        log.warn(">>> TEST SKIPPED: {}", testName);
        if (result.getThrowable() != null) {
            log.warn("Skip reason: {}", result.getThrowable().getMessage());
        }
        ExtentTest test = getTest();
        if (test != null) {
            test.skip("Test skipped: " + result.getThrowable());
            log.info("Test skip logged to ExtentReports");
        }
    }

    @Override
    public void onFinish(ITestContext context) {
        log.info("=========================================");
        log.info("EXTENT REPORTS LISTENER FINISHING");
        log.info("=========================================");
        log.info("Test suite execution completed");
        log.info("Total tests passed: {}", context.getPassedTests().size());
        log.info("Total tests failed: {}", context.getFailedTests().size());
        log.info("Total tests skipped: {}", context.getSkippedTests().size());
        
        if (extent != null) {
            log.info("Flushing ExtentReports to disk...");
            extent.flush();
            String reportPath = ConfigManager.get("report.path", "target/extent-report/ExtentReport.html");
            log.info("ExtentReports flushed successfully. Report available at: {}", reportPath);
        }
        log.info("=========================================");
    }
}


