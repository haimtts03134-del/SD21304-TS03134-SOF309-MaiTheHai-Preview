package com.demo.selenium.tests;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.MediaEntityBuilder;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.TestInfo;
import org.junit.jupiter.api.extension.AfterTestExecutionCallback;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Comparator;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

/**
 * Base test for Selenium WebDriver E2E tests:
 * - Launches headed Chrome by default (-Dheadless=true enables --headless=new)
 * - Captures screenshots BEFORE driver.quit() on both PASS and FAIL
 * - Reports all tests into a single shared target/reports/selenium-extent-report.html
 */
public abstract class BaseSeleniumTest {

    private static final Path REPORT_DIR = Paths.get("target", "reports");
    private static final Path SCREENSHOT_DIR = REPORT_DIR.resolve("screenshots");
    private static final Path REPORT_FILE = REPORT_DIR.resolve("selenium-extent-report.html");
    private static final Pattern TC_ID_PATTERN = Pattern.compile("(TC_SE_\\d+)");

    private static final Object EXTENT_LOCK = new Object();
    private static ExtentReports extent;
    private static boolean shutdownHookRegistered = false;

    protected WebDriver driver;
    protected ExtentTest extentTest;

    @RegisterExtension
    final AfterTestExecutionCallback screenshotAndReportExtension = context -> {
        String displayName = context.getDisplayName();
        String methodName = context.getRequiredTestMethod().getName();
        String tcId = extractTcId(displayName, methodName);
        Optional<Throwable> executionException = context.getExecutionException();
        boolean passed = executionException.isEmpty();
        String status = passed ? "PASS" : "FAIL";
        String fileName = tcId + "_" + status + ".png";
        String relativePath = "screenshots/" + fileName;
        Path screenshotPath = SCREENSHOT_DIR.resolve(fileName);

        String attachedPath = captureScreenshot(screenshotPath, relativePath);

        if (extentTest != null) {
            if (passed) {
                if (attachedPath != null) {
                    extentTest.pass("PASSED: " + displayName,
                            MediaEntityBuilder.createScreenCaptureFromPath(attachedPath).build());
                } else {
                    extentTest.pass("PASSED: " + displayName);
                }
            } else {
                Throwable failure = executionException.get();
                if (attachedPath != null) {
                    extentTest.fail(failure,
                            MediaEntityBuilder.createScreenCaptureFromPath(attachedPath).build());
                } else {
                    extentTest.fail(failure);
                }
            }
        }
    };

    private static ExtentReports getExtent() {
        synchronized (EXTENT_LOCK) {
            if (extent == null) {
                try {
                    Files.createDirectories(SCREENSHOT_DIR);
                } catch (IOException e) {
                    throw new IllegalStateException("Failed to create report directories: " + SCREENSHOT_DIR, e);
                }

                ExtentSparkReporter spark = new ExtentSparkReporter(REPORT_FILE.toString());
                spark.config().setDocumentTitle("Mini Shop - Selenium E2E Test Report");
                spark.config().setReportName("Selenium WebDriver E2E Results (TC_SE_01 - TC_SE_10)");

                extent = new ExtentReports();
                extent.attachReporter(spark);
                extent.setSystemInfo("Application", "Mini Shop (Servlet/JSP)");
                extent.setSystemInfo("Base URL", System.getProperty("baseUrl", "http://localhost:8080"));
                extent.setSystemInfo("Headless", System.getProperty("headless", "false"));

                if (!shutdownHookRegistered) {
                    Runtime.getRuntime().addShutdownHook(new Thread(() -> {
                        synchronized (EXTENT_LOCK) {
                            if (extent != null) {
                                extent.flush();
                            }
                        }
                    }));
                    shutdownHookRegistered = true;
                }
            }
            return extent;
        }
    }

    @BeforeEach
    void setUp(TestInfo testInfo) {
        String displayName = testInfo.getDisplayName();
        synchronized (EXTENT_LOCK) {
            extentTest = getExtent().createTest(displayName);
            testInfo.getTags().forEach(extentTest::assignCategory);
        }

        resolveCachedChromeDriverIfNeeded();

        boolean headless = Boolean.parseBoolean(System.getProperty("headless", "false"));
        ChromeOptions options = new ChromeOptions();
        if (headless) {
            options.addArguments("--headless=new", "--window-size=1920,1080");
        } else {
            options.addArguments("--start-maximized");
        }
        driver = new ChromeDriver(options);
    }

    private static void resolveCachedChromeDriverIfNeeded() {
        String configured = System.getProperty("webdriver.chrome.driver");
        if (configured != null && !configured.trim().isEmpty()) {
            return;
        }
        Path cacheDir = Paths.get(System.getProperty("user.home"), ".cache", "selenium", "chromedriver", "win64");
        if (!Files.isDirectory(cacheDir)) {
            return;
        }
        try (Stream<Path> dirs = Files.list(cacheDir)) {
            Optional<Path> driverPath = dirs
                    .filter(Files::isDirectory)
                    .sorted(Comparator.comparing((Path p) -> p.getFileName().toString()).reversed())
                    .map(dir -> dir.resolve("chromedriver.exe"))
                    .filter(Files::isRegularFile)
                    .findFirst();
            driverPath.ifPresent(path -> System.setProperty("webdriver.chrome.driver", path.toAbsolutePath().toString()));
        } catch (IOException ignored) {
            // Fall back to Selenium Manager if cache scan fails
        }
    }

    @AfterEach
    void tearDown() {
        if (driver != null) {
            driver.quit();
            driver = null;
        }
    }

    @AfterAll
    static void flushExtentReport() {
        synchronized (EXTENT_LOCK) {
            if (extent != null) {
                extent.flush();
            }
        }
    }

    private String captureScreenshot(Path destination, String relativePath) {
        if (driver == null) {
            return null;
        }
        try {
            Files.createDirectories(destination.getParent());
            byte[] pngBytes = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
            Files.write(destination, pngBytes);
            return relativePath;
        } catch (Exception e) {
            if (extentTest != null) {
                extentTest.warning("Could not capture screenshot: " + e.getMessage());
            }
            return null;
        }
    }

    private static String extractTcId(String displayName, String fallbackMethodName) {
        if (displayName != null) {
            Matcher matcher = TC_ID_PATTERN.matcher(displayName);
            if (matcher.find()) {
                return matcher.group(1);
            }
        }
        if (fallbackMethodName != null) {
            Matcher matcher = TC_ID_PATTERN.matcher(fallbackMethodName);
            if (matcher.find()) {
                return matcher.group(1);
            }
        }
        return fallbackMethodName != null ? fallbackMethodName : "UNKNOWN_TC";
    }
}
