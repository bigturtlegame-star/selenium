package com.demo.tests;

import com.aventstack.extentreports.ExtentTest;
import com.demo.core.BaseTest;
import com.demo.listeners.ExtentReportListener;
import com.demo.pages.GoogleHomePage;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

/**
 * Test that performs multiple Google searches using a TestNG DataProvider.
 */
public class GoogleSearchTest extends BaseTest {

    @DataProvider(name = "searchData")
    public Object[][] searchData() {
        return new Object[][]{
                {"Selenium WebDriver"},
                {"TestNG DataProvider"},
                {"Page Object Model Selenium"},
        };
    }

    @Test(dataProvider = "searchData",
            description = "Multiple users perform Google searches with different queries")
    public void googleSearchWithMultipleUsers(String query) {
        GoogleHomePage googleHomePage = new GoogleHomePage(driver);
        googleHomePage.open();
        googleHomePage.searchFor(query);

        String title = googleHomePage.getTitle();
        ExtentTest test = ExtentReportListener.getTest();
        if (test != null) {
            test.info("Search query: " + query);
            test.info("Result page title: " + title);
        }

        Assert.assertTrue(title.toLowerCase().contains(query.toLowerCase().split(" ")[0]),
                "Title should contain at least part of the search query");
    }
}


