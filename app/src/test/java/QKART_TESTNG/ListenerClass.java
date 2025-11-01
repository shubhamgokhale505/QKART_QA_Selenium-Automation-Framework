package QKART_TESTNG;

import java.io.File;
import org.apache.commons.io.FileUtils;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;

public class ListenerClass implements ITestListener {

    /**
     * This method is invoked before any test method starts
     */
    @Override
    public void onTestStart(ITestResult result) {
        // Get the test method name
        String testName = result.getName();
        
        // Take screenshot at test start
        takeScreenshot(result, "TestStart", testName);
        
        System.out.println("Test Started: " + testName);
    }

    /**
     * This method is invoked when a test method succeeds
     */
    @Override
    public void onTestSuccess(ITestResult result) {
        // Get the test method name
        String testName = result.getName();
        
        // Take screenshot on test success
        takeScreenshot(result, "TestSuccess", testName);
        
        System.out.println("Test Passed: " + testName);
    }

    /**
     * This method is invoked when a test method fails
     */
    @Override
    public void onTestFailure(ITestResult result) {
        // Get the test method name
        String testName = result.getName();
        
        // Take screenshot on test failure
        takeScreenshot(result, "TestFailure", testName);
        
        System.out.println("Test Failed: " + testName);
        System.out.println("Failure Reason: " + result.getThrowable().getMessage());
    }

    /**
     * This method is invoked when a test method is skipped
     */
    @Override
    public void onTestSkipped(ITestResult result) {
        String testName = result.getName();
        System.out.println("Test Skipped: " + testName);
    }

    /**
     * This method is invoked before the test suite starts
     */
    @Override
    public void onStart(ITestContext context) {
        System.out.println("Test Suite Started: " + context.getName());
    }

    /**
     * This method is invoked after all tests in the suite have finished
     */
    @Override
    public void onFinish(ITestContext context) {
        System.out.println("Test Suite Finished: " + context.getName());
    }

    /**
     * Helper method to take screenshot
     */
    private void takeScreenshot(ITestResult result, String screenshotType, String testName) {
        try {
            WebDriver driver = QKART_Tests.driver;
            
            if (driver != null) {
                // Create screenshots directory if it doesn't exist
                File screenshotDir = new File("screenshots");
                if (!screenshotDir.exists()) {
                    screenshotDir.mkdirs();
                }
                
                // Generate timestamp for unique filename
                String timestamp = String.valueOf(java.time.LocalDateTime.now())
                        .replace(":", "")
                        .replace(".", "")
                        .replace("-", "");
                
                // Create filename: screenshot_timestamp_screenshotType_testName.png
                String fileName = String.format("screenshot_%s_%s_%s.png", 
                        timestamp, screenshotType, testName);
                
                // Take screenshot
                TakesScreenshot screenshot = ((TakesScreenshot) driver);
                File srcFile = screenshot.getScreenshotAs(OutputType.FILE);
                File destFile = new File("screenshots/" + fileName);
                
                // Copy screenshot to destination
                FileUtils.copyFile(srcFile, destFile);
                
                System.out.println("Screenshot captured: " + fileName);
                
            } else {
                System.out.println("Driver is null, cannot take screenshot");
            }
            
        } catch (Exception e) {
            System.out.println("Exception while taking screenshot: " + e.getMessage());
            e.printStackTrace();
        }
    }
}