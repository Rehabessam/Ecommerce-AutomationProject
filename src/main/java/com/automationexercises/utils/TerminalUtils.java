/*
package com.automationexercises.utils;

import com.automationexercises.utils.logs.LogsManager;

import java.io.IOException;

public class TerminalUtils {
    public static int executeTerminalCommand(String... commandParts) {
        try {
            Process process = Runtime.getRuntime().exec(commandParts); //allure generate -o reports --single-file --clean
            int exitCode = process.waitFor();
            if (exitCode != 0) {
                LogsManager.error("Command failed with exit code: " + exitCode);
            }
        } catch (IOException | InterruptedException e) {
            LogsManager.error("Failed to execute terminal command: " + String.join(" ", commandParts), e.getMessage());
        }
        return 0;
    }
}*/


package com.automationexercises.utils;

import com.automationexercises.utils.logs.LogsManager;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

public class TerminalUtils {

    public static int executeTerminalCommand(String... commandParts) {

        Process process = null;

        try {
            List<String> actualCommand = new ArrayList<>();

            boolean isWindows = System.getProperty("os.name", "")
                    .toLowerCase()
                    .contains("win");

            boolean isBatchFile = commandParts.length > 0
                    && (commandParts[0].toLowerCase().endsWith(".bat")
                    || commandParts[0].toLowerCase().endsWith(".cmd"));

            if (isWindows && isBatchFile) {

                StringBuilder batchCommand = new StringBuilder("call ");

                for (String part : commandParts) {
                    batchCommand.append("\"")
                            .append(part.replace("\"", "\"\""))
                            .append("\" ");
                }

                actualCommand.add("cmd.exe");
                actualCommand.add("/d");
                actualCommand.add("/c");
                actualCommand.add(batchCommand.toString().trim());

            } else {
                actualCommand.addAll(List.of(commandParts));
            }

            LogsManager.info(
                    "Executing command: " + String.join(" ", commandParts)
            );

            ProcessBuilder processBuilder = new ProcessBuilder(actualCommand);
            processBuilder.redirectErrorStream(true);

            process = processBuilder.start();

            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(process.getInputStream()))) {

                String line;

                while ((line = reader.readLine()) != null) {
                    LogsManager.info("[CMD] " + line);
                }
            }

            if (!process.waitFor(5, TimeUnit.MINUTES)) {
                process.destroyForcibly();

                LogsManager.error("Command timed out: "
                        + String.join(" ", commandParts));

                return -1;
            }

            int exitCode = process.exitValue();

            if (exitCode != 0) {
                LogsManager.error(
                        "Command failed with exit code " + exitCode
                                + ": " + String.join(" ", commandParts)
                );
            } else {
                LogsManager.info("Command executed successfully.");
            }

            return exitCode;

        } catch (IOException e) {

            LogsManager.error(
                    "Failed to execute command",
                    e.getMessage()
            );

            return -1;

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();

            LogsManager.error(
                    "Command interrupted",
                    e.getMessage()
            );

            return -1;
        }
    }
}


