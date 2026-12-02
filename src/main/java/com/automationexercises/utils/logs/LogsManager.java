
package com.automationexercises.utils.logs;

import com.automationexercises.utils.report.AllureConstants;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public final class LogsManager {

    public static final String LOGS_PATH =
            AllureConstants.USER_DIR + "/test-output/Logs/";

    private LogsManager() {
    }

    private static Logger logger() {
        String className = StackWalker.getInstance()
                .walk(frames -> frames
                        .filter(frame ->
                                !frame.getClassName().equals(
                                        LogsManager.class.getName()))
                        .findFirst()
                        .map(StackWalker.StackFrame::getClassName)
                        .orElse(LogsManager.class.getName()));

        return LogManager.getLogger(className);
    }

    public static void info(String... message) {
        logger().info(String.join(" ", message));
    }

    public static void error(String... message) {
        logger().error(String.join(" ", message));
    }

    public static void error(String message, Throwable throwable) {
        logger().error(message, throwable);
    }

    public static void warn(String... message) {
        logger().warn(String.join(" ", message));
    }

    public static void fatal(String... message) {
        logger().fatal(String.join(" ", message));
    }

    public static void debug(String... message) {
        logger().debug(String.join(" ", message));
    }
}
