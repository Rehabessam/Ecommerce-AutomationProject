/*
package com.automationexercises.utils.report;

import com.automationexercises.media.ScreenRecordManager;
import com.automationexercises.utils.logs.LogsManager;
import io.qameta.allure.Allure;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.core.LoggerContext;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;

import static com.automationexercises.utils.dataReader.PropertyReader.getProperty;

public class AllureAttachmentManager {
    // attachScreenshot, attachLogs, attachRecords methods would go here
    public static void attachScreenshot(String name, String path) {
        try {
            Path screenshot = Path.of(path);
            if (Files.exists(screenshot)) {
                Allure.addAttachment(name, Files.newInputStream(screenshot));
            } else {
                LogsManager.error("Screenshot not found: " + path);
            }
        } catch (Exception e) {
            LogsManager.error("Error attaching screenshot", e.getMessage());
        }
    }

    public static void attachLogs() {
        try {
            LogManager.shutdown();
            File logFile = new File(LogsManager.LOGS_PATH +"logs.log");
            ((LoggerContext) LogManager.getContext(false)).reconfigure();
            if (logFile.exists()) {
                Allure.attachment("logs.log", Files.readString(logFile.toPath()));
            }
        } catch (Exception e) {
            LogsManager.error("Error attaching logs", e.getMessage());
        }
    }

    public static void attachRecords(String testMethodName) {
        if (getProperty("recordTests").equalsIgnoreCase("true")) {
            try {
                File record = new File(ScreenRecordManager.RECORDINGS_PATH + testMethodName);
                if (record != null && record.getName().endsWith(".mp4")) {
                    Allure.addAttachment(testMethodName, "video/mp4", Files.newInputStream(record.toPath()), ".mp4");
                }
            } catch (Exception e) {
                LogsManager.error("Error attaching records", e.getMessage());
            }
        }
    }
}
*/

package com.automationexercises.utils.report;

import com.automationexercises.media.ScreenRecordManager;
import com.automationexercises.utils.logs.LogsManager;
import io.qameta.allure.Allure;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.Optional;
import java.util.stream.Stream;

import static com.automationexercises.utils.dataReader.PropertyReader.getProperty;

public final class AllureAttachmentManager {
    private AllureAttachmentManager() { }

    public static void attachScreenshot(String name, String path) {
        Path screenshot = Path.of(path);
        if (!Files.isRegularFile(screenshot)) {
            LogsManager.warn("Screenshot not found: " + screenshot.toAbsolutePath());
            return;
        }
        try (InputStream input = Files.newInputStream(screenshot)) {
            Allure.addAttachment(name, "image/png", input, ".png");
        } catch (Exception e) {
            LogsManager.error("Error attaching screenshot", e.getMessage());
        }
    }

    public static void attachLogs() {
        Path logFile = Path.of(LogsManager.LOGS_PATH, "logs.log");
        if (!Files.isRegularFile(logFile)) {
            LogsManager.warn("Log file not found: " + logFile.toAbsolutePath());
            return;
        }
        try (InputStream input = Files.newInputStream(logFile)) {
            Allure.addAttachment("Execution logs", "text/plain", input, ".log");
        } catch (Exception e) {
            LogsManager.error("Error attaching logs", e.getMessage());
        }
    }

    public static void attachRecords(String testMethodName) {
        if (!"true".equalsIgnoreCase(getProperty("recordTests"))) return;
        Path recordings = Path.of(ScreenRecordManager.RECORDINGS_PATH);
        if (!Files.isDirectory(recordings)) return;

        try (Stream<Path> files = Files.list(recordings)) {
            Optional<Path> video = files
                    .filter(Files::isRegularFile)
                    .filter(path -> path.getFileName().toString().startsWith(testMethodName))
                    .filter(path -> path.getFileName().toString().toLowerCase().endsWith(".mp4"))
                    .max(Comparator.comparingLong(path -> path.toFile().lastModified()));
            if (video.isPresent()) {
                try (InputStream input = Files.newInputStream(video.get())) {
                    Allure.addAttachment(testMethodName + " recording", "video/mp4", input, ".mp4");
                }
            } else {
                LogsManager.warn("Recording not found for test: " + testMethodName);
            }
        } catch (Exception e) {
            LogsManager.error("Error attaching recording", e.getMessage());
        }
    }
}

