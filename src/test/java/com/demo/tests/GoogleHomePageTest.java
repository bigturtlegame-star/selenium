package com.demo.tests;

import com.aventstack.extentreports.ExtentTest;
import com.demo.core.BaseTest;
import com.demo.listeners.ExtentReportListener;
import com.demo.pages.GoogleHomePage;
import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * Simple TestNG test that opens Google using the Page Object.
 */
public class GoogleHomePageTest extends BaseTest {

    @Test(description = "Open Google home page and verify title contains 'Google'")
    public void openGoogleHomePage() {
        GoogleHomePage googleHomePage = new GoogleHomePage(driver);
        googleHomePage.open();

        String title = googleHomePage.getTitle();
        ExtentTest test = ExtentReportListener.getTest();
        if (test != null) {
            test.info("Page title is: " + title);
        }
        Assert.assertTrue(title.contains("Google"), "Title should contain 'Google'");
    }
}


