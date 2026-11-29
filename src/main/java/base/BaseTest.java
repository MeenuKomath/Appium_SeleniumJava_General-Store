package base;

import com.google.common.collect.ImmutableMap;
import io.appium.java_client.AppiumDriver;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;
import io.appium.java_client.ios.IOSDriver;
import io.appium.java_client.service.local.AppiumDriverLocalService;
import io.appium.java_client.service.local.AppiumServiceBuilder;
import org.apache.commons.io.FileUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.MutableCapabilities;
import org.openqa.selenium.OutputType;
import org.testng.ITestResult;
import org.testng.annotations.*;
import pages.FormPage;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.net.URI;
import java.time.Duration;
import java.util.HashMap;
import java.util.Properties;

public class BaseTest {

    private static final ThreadLocal<AppiumDriver> driverThread = new ThreadLocal<>();
    private static final ThreadLocal<FormPage> formPageThread = new ThreadLocal<>();
    private static final ThreadLocal<Boolean> sessionFailed = ThreadLocal.withInitial(() -> false);
    private static final ThreadLocal<String> sessionFailureReason = ThreadLocal.withInitial(() -> "All tests passed");

    public AppiumDriverLocalService service;
    public Properties prop;
    public static final Logger log = LogManager.getLogger(BaseTest.class);

    public AppiumDriver getDriver() {
        return driverThread.get();
    }

    public FormPage getFormPage() {
        return formPageThread.get();
    }

    public static void markTestFailed(String reason) {
        sessionFailed.set(true);
        if (reason != null && !reason.isEmpty()) {
            String cleanReason = reason.replace("\"", "'").replaceAll("[\\r\\n]+", " ");
            if (cleanReason.length() > 200) {
                cleanReason = cleanReason.substring(0, 200) + "...";
            }
            sessionFailureReason.set(cleanReason);
        }
    }

    @Parameters({"platformName", "deviceName", "platformVersion"})
    @BeforeClass(alwaysRun = true)
    public void configureAppium(@Optional("Android") String platformName,
                                @Optional("Medium_Phone") String deviceName,
                                @Optional("15.0") String platformVersion) throws Exception {
        prop = new Properties();
        try (FileInputStream fis = new FileInputStream(
                System.getProperty("user.dir") + "/src/test/resources/config.properties"
        )) {
            prop.load(fis);
        }

        String runMode = System.getProperty("runMode", prop.getProperty("runMode"));
        log.info("Initializing Appium session in [{}] mode | Platform: {} | Device: {} | OS: {}",
                runMode, platformName, deviceName, platformVersion);

        if (runMode.equalsIgnoreCase("browserstack")) {
            String bsUser = System.getenv("BROWSERSTACK_USERNAME");
            String bsKey = System.getenv("BROWSERSTACK_ACCESS_KEY");

            // Select Android (.apk) or iOS (.ipa) App ID dynamically
            String bsAppId = platformName.equalsIgnoreCase("iOS")
                    ? System.getenv("BROWSERSTACK_IOS_APP_ID")
                    : System.getenv("BROWSERSTACK_ANDROID_APP_ID");

            String automationName = platformName.equalsIgnoreCase("iOS") ? "XCUITest" : "UiAutomator2";

            // Append GitHub Actions run number to build name when running in CI
            String buildName = prop.getProperty("bs.buildName");
            String ghRunNumber = System.getenv("GITHUB_RUN_NUMBER");
            if (ghRunNumber != null && !ghRunNumber.isEmpty()) {
                buildName = buildName + " #" + ghRunNumber;
            }

            MutableCapabilities caps = new MutableCapabilities();
            caps.setCapability("platformName", platformName);
            caps.setCapability("appium:deviceName", deviceName);
            caps.setCapability("appium:platformVersion", platformVersion);
            caps.setCapability("appium:app", bsAppId);
            caps.setCapability("appium:automationName", automationName);

            if (platformName.equalsIgnoreCase("Android")) {
                caps.setCapability("appium:chromedriverAutodownload", true);
            }

            HashMap<String, Object> bstackOptions = new HashMap<>();
            bstackOptions.put("userName", bsUser);
            bstackOptions.put("accessKey", bsKey);
            bstackOptions.put("projectName", prop.getProperty("bs.projectName"));
            bstackOptions.put("buildName", buildName);
            bstackOptions.put("sessionName", platformName + " - " + deviceName);
            bstackOptions.put("debug", true);
            bstackOptions.put("networkLogs", true);
            caps.setCapability("bstack:options", bstackOptions);

            // Construct Hub URL safely using subdomain property (defaults to hub-cloud)
            String hubSubdomain = prop.getProperty("bs.hubSubdomain", "hub-cloud");
            String hubUrl = "https://" + hubSubdomain + ".browserstack.com" + "/wd/hub";
            URI hubUri = new URI(hubUrl);

            AppiumDriver remoteDriver = platformName.equalsIgnoreCase("iOS")
                    ? new IOSDriver(hubUri.toURL(), caps)
                    : new AndroidDriver(hubUri.toURL(), caps);

            remoteDriver.manage().timeouts().implicitlyWait(Duration.ofSeconds(15));
            driverThread.set(remoteDriver);

            if (platformName.equalsIgnoreCase("Android")) {
                formPageThread.set(new FormPage((AndroidDriver) getDriver()));
            }
            log.info("BrowserStack [{}] session started on {}", platformName, deviceName);

        } else {
            // Local Android Emulator execution
            String ipAddress = prop.getProperty("local.ipAddress");
            int port = Integer.parseInt(prop.getProperty("local.port"));
            String appiumJSPath = System.getenv("APPDATA") + "\\npm\\node_modules\\appium\\build\\lib\\main.js";

            service = new AppiumServiceBuilder()
                    .withAppiumJS(new File(appiumJSPath))
                    .withIPAddress(ipAddress)
                    .usingPort(port)
                    .withArgument(() -> "--allow-insecure", "*:chromedriver_autodownload")
                    .withTimeout(Duration.ofSeconds(60))
                    .build();
            service.start();

            UiAutomator2Options options = new UiAutomator2Options();
            options.setDeviceName(prop.getProperty("local.deviceName"));
            options.setAvd(prop.getProperty("local.deviceName"));
            options.setAvdLaunchTimeout(Duration.ofSeconds(120));
            options.setApp(System.getProperty("user.dir") + prop.getProperty("local.appPath"));
            options.setUiautomator2ServerLaunchTimeout(Duration.ofSeconds(60));
            options.setUiautomator2ServerInstallTimeout(Duration.ofSeconds(60));

            AndroidDriver localDriver = new AndroidDriver(service.getUrl(), options);
            localDriver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
            driverThread.set(localDriver);
            formPageThread.set(new FormPage((AndroidDriver) getDriver()));
        }
    }

    @BeforeMethod(alwaysRun = true)
    public void resetAppState() {
        if (getDriver() instanceof AndroidDriver androidDriver) {
            androidDriver.executeScript("mobile: clearApp", ImmutableMap.of("appId", "com.androidsample.generalstore"));
            androidDriver.activateApp("com.androidsample.generalstore");
            formPageThread.set(new FormPage(androidDriver));
        }
    }

    @AfterMethod(alwaysRun = true)
    public void recordTestResult(ITestResult result) {
        if (result.getStatus() == ITestResult.FAILURE) {
            String msg = result.getThrowable() != null ? result.getThrowable().getMessage() : "Test failed";
            markTestFailed(result.getMethod().getMethodName() + ": " + msg);
        }
    }

    public String getScreenshotPath(String testCaseName, AppiumDriver driver) throws IOException {
        File source = driver.getScreenshotAs(OutputType.FILE);
        String destinationPath = System.getProperty("user.dir") + "/reports/" + testCaseName + "_" + Thread.currentThread().getId() + ".png";
        FileUtils.copyFile(source, new File(destinationPath));
        return destinationPath;
    }

    @AfterClass(alwaysRun = true)
    public void tearDown() {
        if (getDriver() != null) {
            String runMode = System.getProperty("runMode", prop != null ? prop.getProperty("runMode", "local") : "local");
            if (runMode.equalsIgnoreCase("browserstack")) {
                try {
                    String status = sessionFailed.get() ? "failed" : "passed";
                    String reason = sessionFailureReason.get();
                    String script = String.format(
                            "browserstack_executor: {\"action\": \"setSessionStatus\", \"arguments\": {\"status\": \"%s\", \"reason\": \"%s\"}}",
                            status, reason
                    );
                    ((JavascriptExecutor) getDriver()).executeScript(script);
                    log.info("Reported BrowserStack session status: {} ({})", status, reason);
                } catch (Exception e) {
                    log.warn("Failed to report session status to BrowserStack: {}", e.getMessage());
                }
            }
            getDriver().quit();
            driverThread.remove();
            formPageThread.remove();
            sessionFailed.remove();
            sessionFailureReason.remove();
        }
        if (service != null && service.isRunning()) {
            service.stop();
        }
    }
}
