package listeners;

import com.automationexercises.FileUtils;
import com.automationexercises.drivers.UITest;
import com.automationexercises.drivers.WebDriverProvider;
import com.automationexercises.media.ScreenRecordManager;
import com.automationexercises.media.ScreenshotsManager;
import com.automationexercises.utils.dataReader.PropertyReader;
import com.automationexercises.utils.logs.LogsManager;
import com.automationexercises.utils.report.AllureAttachmentManager;
import com.automationexercises.utils.report.AllureConstants;
import com.automationexercises.utils.report.AllureEnvironmentManager;
import com.automationexercises.utils.report.AllureReportGenerator;
import com.automationexercises.validations.Validation;
import org.openqa.selenium.WebDriver;
import org.testng.*;
import org.testng.internal.ConstructorOrMethod;

import java.io.File;
import java.lang.reflect.Method;

public class TestNGListeners implements ISuiteListener, IExecutionListener, IInvokedMethodListener, ITestListener {
    public void onStart(ISuite suite) {
        suite.getXmlSuite().setName("Automation Exercises");
    }

    @Override
    public void onExecutionStart() {
        // Clean first. The first log call initializes Log4j and starts a fresh log file.
        cleanTestOutputDirectories();
        createTestOutputDirectories();
        PropertyReader.loadProperties();
        LogsManager.info("Test execution started");
        LogsManager.info("Output directories prepared");
        AllureEnvironmentManager.setEnvironmentVariables();
    }

    @Override
    public void onExecutionFinish() {
        LogsManager.info("Test execution finished");
        AllureReportGenerator.copyHistory();
        AllureReportGenerator.generateReports(false);
        AllureReportGenerator.generateReports(true);
        if (Boolean.parseBoolean(PropertyReader.getProperty("OpenAllureReportAfterExecution"))) {
            AllureReportGenerator.openReport(AllureReportGenerator.renameReport());
        }
    }

    @Override
    public void beforeInvocation(IInvokedMethod method, ITestResult testResult) {
        if (!method.isTestMethod()) return;
        LogsManager.info("Test Case", testResult.getName(), "started");
        if (isUiTest(testResult)) {
            if (isParallelUiExecution(testResult)) {
                LogsManager.info("Desktop recording is disabled for this parallel run");
            } else {
                ScreenRecordManager.startRecording();
            }
        }
        LogsManager.info("Test Case: " + testResult.getName() + " Started");
    }

    @Override
    public void afterInvocation(IInvokedMethod method, ITestResult testResult) {
        if (!method.isTestMethod()) return;

        // Evaluate soft assertions before deciding which screenshot to capture.
        Validation.assertAll(testResult);

        if (isUiTest(testResult)) {
            boolean parallelExecution = isParallelUiExecution(testResult);
            if (!parallelExecution) {
                ScreenRecordManager.stopRecording(testResult.getName());
            }

            WebDriver driver = null;
            if (testResult.getInstance() instanceof WebDriverProvider provider) {
                driver = provider.getWebDriver();
            }

            if (driver != null) {
                String status = switch (testResult.getStatus()) {
                    case ITestResult.SUCCESS -> "passed";
                    case ITestResult.FAILURE -> "failed";
                    case ITestResult.SKIP -> "skipped";
                    default -> "unknown";
                };
                String screenshotName = status + "-" + testResult.getTestClass().getRealClass().getSimpleName()
                        + "-" + testResult.getName() + "-thread-" + Thread.currentThread().getId();
                ScreenshotsManager.takeFullPageScreenshot(driver, screenshotName);
            } else {
                LogsManager.warn("No WebDriver available for UI test: " + testResult.getName());
            }
            if (!parallelExecution) {
                AllureAttachmentManager.attachRecords(testResult.getName());
            }
        }

        // Attach a snapshot of the current log file; do not shut Log4j down/reconfigure it.
        AllureAttachmentManager.attachLogs();
    }

    private boolean isUiTest(ITestResult result) {
        Method javaMethod = null;
        ConstructorOrMethod constructorOrMethod = result.getMethod().getConstructorOrMethod();
        if (constructorOrMethod != null) javaMethod = constructorOrMethod.getMethod();

        boolean methodAnnotated = javaMethod != null && javaMethod.isAnnotationPresent(UITest.class);
        boolean classAnnotated = result.getTestClass() != null
                && result.getTestClass().getRealClass().isAnnotationPresent(UITest.class);
        return methodAnnotated || classAnnotated;
    }

    private boolean isParallelUiExecution(ITestResult result) {
        String parallelExecution = result.getTestContext().getSuite().getXmlSuite()
                .getParameter("parallelUiExecution");
        return Boolean.parseBoolean(parallelExecution);
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        LogsManager.info("Test Case", result.getName(), "passed");
    }

    @Override
    public void onTestFailure(ITestResult result) {
        LogsManager.error("Test Case", result.getName(), "failed");
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        LogsManager.warn("Test Case", result.getName(), "skipped");
    }

    private void cleanTestOutputDirectories() {
        // Implement logic to clean test output directories
        FileUtils.cleanDirectory(AllureConstants.RESULTS_FOLDER.toFile());
        FileUtils.cleanDirectory(new File(ScreenshotsManager.SCREENSHOTS_PATH));
        FileUtils.cleanDirectory(new File(ScreenRecordManager.RECORDINGS_PATH));
        FileUtils.cleanDirectory(new File("src/test/resources/downloads/"));
        //FileUtils.forceDelete(new File(LogsManager.LOGS_PATH +"logs.log"));
    }

    private void createTestOutputDirectories() {
        FileUtils.createDirectory(AllureConstants.RESULTS_FOLDER.toString());
        FileUtils.createDirectory(com.automationexercises.utils.logs.LogsManager.LOGS_PATH);
        FileUtils.createDirectory(ScreenshotsManager.SCREENSHOTS_PATH);
        FileUtils.createDirectory(ScreenRecordManager.RECORDINGS_PATH);
        FileUtils.createDirectory("src/test/resources/downloads/");
    }
}

