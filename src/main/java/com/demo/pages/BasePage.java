package com.demo.pages;

import com.demo.config.ConfigManager;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedCondition;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;

/**
 * Base class for all page objects.
 * Provides access to WebDriver, base URL, waits, and simple helper methods.
 */
public abstract class BasePage {

    protected final WebDriver driver;
    protected final Logger log = LoggerFactory.getLogger(getClass());

    protected BasePage(WebDriver driver) {
        this.driver = driver;
    }

    protected String getBaseUrl() {
        return ConfigManager.get("base.url", "https://www.google.com/");
    }

    /**
     * Global navigation helper: builds full URL, navigates and waits until page is fully loaded.
     */
    public void navigateTo(String relativePath) {
        String url = getBaseUrl();
        if (relativePath != null && !relativePath.isBlank()) {
            if (!url.endsWith("/") && !relativePath.startsWith("/")) {
                url = url + "/";
            }
            url = url + relativePath;
        }
        log.info("=========================================");
        log.info("PAGE NAVIGATION OPERATION");
        log.info("=========================================");
        log.info("Base URL: {}", getBaseUrl());
        log.info("Relative path: {}", relativePath != null && !relativePath.isBlank() ? relativePath : "(root)");
        log.info("Full URL: {}", url);
        log.info("Initiating navigation...");
        driver.get(url);
        log.info("Navigation command sent, waiting for page load...");
        waitForPageToLoad();
        log.info("Page navigation completed successfully");
        log.info("=========================================");
    }

    /**
     * Global page-load wait; uses document.readyState === 'complete'.
     * This is called automatically after navigateTo; page classes can reuse it after actions
     * that trigger full page reloads (e.g. form submits, searches).
     */
    protected void waitForPageToLoad() {
        log.info("Waiting for page to load completely (checking document.readyState)...");
        try {
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(20));
            ExpectedCondition<Boolean> pageLoadCondition = webDriver -> {
                String readyState = (String) ((JavascriptExecutor) webDriver)
                        .executeScript("return document.readyState");
                log.debug("Current document.readyState: {}", readyState);
                return "complete".equals(readyState);
            };
            wait.until(pageLoadCondition);
            log.info("Page load completed successfully (document.readyState = 'complete')");
        } catch (Exception e) {
            log.warn("Timed out waiting for page to load after 20 seconds: {}", e.getMessage());
            log.warn("Page may still be loading or there may be JavaScript errors");
        }
    }

    public String getTitle() {
        return driver.getTitle();
    }
}


