package com.demo.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

/**
 * Simple Page Object for Google's home page.
 */
public class GoogleHomePage extends BasePage {

    private final By searchBox = By.name("q");

    public GoogleHomePage(WebDriver driver) {
        super(driver);
    }

    public void open() {
        // Uses base URL from config-{env}.properties
        navigateTo("");
    }

    public void searchFor(String query) {
        log.info("=========================================");
        log.info("GOOGLE SEARCH OPERATION");
        log.info("=========================================");
        log.info("Search query: {}", query);
        log.info("Locating search box element...");
        WebElement box = driver.findElement(searchBox);
        log.info("Search box found, clearing existing text...");
        box.clear();
        log.info("Entering search query: {}", query);
        box.sendKeys(query);
        log.info("Submitting search (pressing ENTER)...");
        box.sendKeys(Keys.ENTER);
        log.info("Search submitted, waiting for results page to load...");
        // New results page – wait globally for load to complete
        waitForPageToLoad();
        log.info("Google search operation completed successfully");
        log.info("=========================================");
    }
}

