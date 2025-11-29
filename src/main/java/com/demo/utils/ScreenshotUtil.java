package com.demo.utils;

import org.apache.commons.io.FileUtils;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * Utility for taking screenshots and returning the saved path.
 */
public final class ScreenshotUtil {

    private static final Logger log = LoggerFactory.getLogger(ScreenshotUtil.class);
    private static final String SCREENSHOT_DIR = "target/screenshots/";

    private ScreenshotUtil() {
    }

    public static String takeScreenshot(WebDriver driver, String namePrefix) {
        log.info("=========================================");
        log.info("SCREENSHOT CAPTURE OPERATION");
        log.info("=========================================");
        
        if (driver == null) {
            log.error("WebDriver is null, cannot capture screenshot");
            return null;
        }
        
        log.info("Preparing screenshot capture for: {}", namePrefix);
        String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss_SSS").format(new Date());
        String fileName = namePrefix + "_" + timestamp + ".png";
        File destFile = new File(SCREENSHOT_DIR + fileName);
        
        // Ensure screenshot directory exists
        File screenshotDir = new File(SCREENSHOT_DIR);
        if (!screenshotDir.exists()) {
            log.info("Creating screenshot directory: {}", screenshotDir.getAbsolutePath());
            screenshotDir.mkdirs();
        }
        
        log.info("Capturing screenshot from WebDriver...");
        File srcFile = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
        log.info("Screenshot captured in memory, size: {} bytes", srcFile.length());
        
        try {
            log.info("Saving screenshot to disk: {}", destFile.getAbsolutePath());
            FileUtils.copyFile(srcFile, destFile);
            log.info("Screenshot saved successfully to: {}", destFile.getAbsolutePath());
            log.info("File size: {} bytes", destFile.length());
        } catch (IOException e) {
            log.error("Failed to save screenshot to disk: {}", e.getMessage(), e);
            return null;
        }
        
        log.info("=========================================");
        return destFile.getPath();
    }
}


