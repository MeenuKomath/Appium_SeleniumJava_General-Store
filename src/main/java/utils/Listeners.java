package utils;

import base.BaseTest;
import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.Status;
import io.appium.java_client.AppiumDriver;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;

import java.io.IOException;

public class Listeners extends BaseTest implements ITestListener {

    private static final ThreadLocal<ExtentTest> extentTestThread = new ThreadLocal<>();
    private static final ExtentReports extent = ExtentReporterNG.getReporterObject();

    @Override
    public void onTestStart(ITestResult result) {
        String deviceName = result.getTestContext().getCurrentXmlTest().getParameter("deviceName");
        String testTitle = (deviceName != null && !deviceName.isEmpty())
                ? result.getMethod().getMethodName() + " [" + deviceName + "]"
                : result.getMethod().getMethodName();

        ExtentTest test = extent.createTest(testTitle);
        extentTestThread.set(test);
        log.info("STARTED TEST: {}", testTitle);
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        if (extentTestThread.get() != null) {
            extentTestThread.get().log(Status.PASS, "Test Passed Successfully");
            extentTestThread.remove();
        }
        log.info("PASSED TEST: {}", result.getMethod().getMethodName());
    }

    @Override
    public void onTestFailure(ITestResult result) {
        Throwable throwable = result.getThrowable();
        String errorMsg = (throwable != null && throwable.getMessage() != null)
                ? throwable.getMessage()
                : "Test failed";

        // Sync failure status with BaseTest for BrowserStack dashboard reporting
        BaseTest.markTestFailed(result.getMethod().getMethodName() + ": " + errorMsg);

        if (extentTestThread.get() != null) {
            extentTestThread.get().fail(throwable != null ? throwable : new RuntimeException(errorMsg));
        }
        log.error("FAILED TEST: {} - Reason: {}", result.getMethod().getMethodName(), errorMsg);

        Object testInstance = result.getInstance();
        if (testInstance instanceof BaseTest baseTestInstance) {
            AppiumDriver activeDriver = baseTestInstance.getDriver();
            if (activeDriver != null && extentTestThread.get() != null) {
                try {
                    String screenshotPath = getScreenshotPath(result.getMethod().getMethodName(), activeDriver);
                    extentTestThread.get().addScreenCaptureFromPath(screenshotPath, result.getMethod().getMethodName());
                } catch (IOException e) {
                    log.error("Failed to capture screenshot on test failure", e);
                }
            }
        }

        extentTestThread.remove();
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        String skipReason = (result.getThrowable() != null) ? result.getThrowable().getMessage() : "Skipped";
        if (extentTestThread.get() != null) {
            extentTestThread.get().log(Status.SKIP, "Test Skipped: " + skipReason);
            extentTestThread.remove();
        }
        log.warn("SKIPPED TEST: {} - Reason: {}", result.getMethod().getMethodName(), skipReason);
    }

    @Override
    public void onFinish(ITestContext context) {
        synchronized (extent) {
            extent.flush();
        }
        log.info("Test Context [{}] Finished - ExtentReport flushed.", context.getName());
    }
}
