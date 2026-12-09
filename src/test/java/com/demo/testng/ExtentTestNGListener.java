package com.demo.testng;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.Status;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;

import java.io.File;
import java.util.Arrays;

public class ExtentTestNGListener implements ITestListener {

    private static final String REPORT_PATH = "target/reports/testng-extent-report.html";
    private ExtentReports extent;
    private final ThreadLocal<ExtentTest> currentTest = new ThreadLocal<>();

    @Override
    public void onStart(ITestContext context) {
        File reportFile = new File(REPORT_PATH);
        if (reportFile.getParentFile() != null) {
            reportFile.getParentFile().mkdirs();
        }
        ExtentSparkReporter spark = new ExtentSparkReporter(reportFile);
        spark.config().setTheme(Theme.STANDARD);
        spark.config().setDocumentTitle("Mini Shop TestNG Report");
        spark.config().setReportName("Servlet Integration & Group Test Report");

        extent = new ExtentReports();
        extent.attachReporter(spark);
        extent.setSystemInfo("Suite", context.getSuite().getName());
        extent.setSystemInfo("Test", context.getName());
    }

    @Override
    public void onTestStart(ITestResult result) {
        String testName = result.getMethod().getMethodName();
        String description = result.getMethod().getDescription();
        ExtentTest test = (description != null && !description.isEmpty())
                ? extent.createTest(testName, description)
                : extent.createTest(testName);

        String[] groups = result.getMethod().getGroups();
        if (groups != null && groups.length > 0) {
            test.assignCategory(groups);
            test.info("Groups: " + Arrays.toString(groups));
        }
        currentTest.set(test);
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        ExtentTest test = currentTest.get();
        if (test != null) {
            test.log(Status.PASS, "PASS: " + result.getMethod().getMethodName());
        }
        currentTest.remove();
    }

    @Override
    public void onTestFailure(ITestResult result) {
        ExtentTest test = currentTest.get();
        if (test != null) {
            test.log(Status.FAIL, "FAIL: " + result.getMethod().getMethodName());
            if (result.getThrowable() != null) {
                test.fail(result.getThrowable());
            }
        }
        currentTest.remove();
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        ExtentTest test = currentTest.get();
        if (test != null) {
            test.log(Status.SKIP, "SKIP: " + result.getMethod().getMethodName());
            if (result.getThrowable() != null) {
                test.skip(result.getThrowable());
            }
        }
        currentTest.remove();
    }

    @Override
    public void onFinish(ITestContext context) {
        if (extent != null) {
            extent.flush();
        }
    }
}
