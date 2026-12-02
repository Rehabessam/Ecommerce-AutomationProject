package com.automationexercises.media;

import com.automationexercises.utils.dataReader.PropertyReader;
import com.automationexercises.utils.logs.LogsManager;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.TimeUnit;

public final class ScreenRecordManager {

    public static final String RECORDINGS_PATH =
            "test-output/recordings/";

    private static final int STOP_TIMEOUT_SECONDS = 30;
    private static final int FORCE_STOP_TIMEOUT_SECONDS = 5;
    private static final int DEFAULT_FRAME_RATE = 24;

    private static final ThreadLocal<RecordingSession> recorder =
            new ThreadLocal<>();

    private static final DateTimeFormatter FILE_DATE_FORMAT =
            DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss_SSS");

    private ScreenRecordManager() {
    }

    // Recording session
    private static final class RecordingSession {

        private final Process process;
        private final File outputFile;

        private RecordingSession(
                Process process,
                File outputFile) {

            this.process = process;
            this.outputFile = outputFile;
        }
    }

    // Check recording configuration
    private static boolean isRecordingEnabled() {

        return "true".equalsIgnoreCase(
                PropertyReader.getProperty("recordTests"));
    }

    // Check execution type
    private static boolean isLocalExecution() {

        return "local".equalsIgnoreCase(
                PropertyReader.getProperty("executionType"));
    }

    // FFmpeg executable
    private static String getFFmpegExecutable() {

        String configuredPath =
                PropertyReader.getProperty("ffmpeg.path");

        return configuredPath == null
                || configuredPath.isBlank()
                ? "ffmpeg"
                : configuredPath.trim();
    }

    // Get frame rate
    private static int getFrameRate() {

        try {

            int frameRate = Integer.parseInt(
                    PropertyReader.getProperty("video.frame.rate"));

            return frameRate > 0
                    ? frameRate
                    : DEFAULT_FRAME_RATE;

        } catch (Exception e) {

            return DEFAULT_FRAME_RATE;
        }
    }

    // Get recording directory
    private static Path getRecordingDirectory() {

        String configuredFolder =
                PropertyReader.getProperty("video.folder");

        String folder = configuredFolder == null
                || configuredFolder.isBlank()
                ? RECORDINGS_PATH
                : configuredFolder.trim();

        return Paths.get(folder).toAbsolutePath();
    }

    // Start recording
    public static void startRecording() {

        LogsManager.info("========== VIDEO CONFIG ==========");

        LogsManager.info("recordTests: ",
                PropertyReader.getProperty("recordTests"));

        LogsManager.info("executionType: ",
                PropertyReader.getProperty("executionType"));

        LogsManager.info("video.folder: ",
                PropertyReader.getProperty("video.folder"));

        LogsManager.info(
                "video.frame.rate: ",
                String.valueOf(getFrameRate()));

        LogsManager.info("FFmpeg executable: ",
                getFFmpegExecutable());

        LogsManager.info("==================================");

        if (!isRecordingEnabled() || !isLocalExecution()) {

            LogsManager.info(
                    "Recording disabled or execution is not local");

            return;
        }

        if (recorder.get() != null) {

            LogsManager.warn(
                    "Recorder is already active for this thread");

            return;
        }

        try {

            Path recordingDirectory =
                    getRecordingDirectory();

            Files.createDirectories(recordingDirectory);

            String timestamp = LocalDateTime.now()
                    .format(FILE_DATE_FORMAT);

            String fileName =
                    "temporary_recording_"
                            + timestamp
                            + ".mp4";

            File outputFile = recordingDirectory
                    .resolve(fileName)
                    .toFile();

            ProcessBuilder processBuilder =
                    new ProcessBuilder(

                            getFFmpegExecutable(),

                            "-y",

                            "-hide_banner",

                            "-loglevel", "warning",

                            "-f", "gdigrab",

                            "-framerate",
                            String.valueOf(getFrameRate()),

                            "-i", "desktop",

                            "-an",

                            "-c:v", "libx264",

                            "-preset", "ultrafast",

                            "-pix_fmt", "yuv420p",

                            "-movflags", "+faststart",

                            outputFile.getAbsolutePath()
                    );

            // Prevent FFmpeg output pipes from blocking.
            processBuilder.redirectOutput(
                    ProcessBuilder.Redirect.DISCARD);

            processBuilder.redirectError(
                    ProcessBuilder.Redirect.DISCARD);

            Process ffmpegProcess =
                    processBuilder.start();

            recorder.set(
                    new RecordingSession(
                            ffmpegProcess,
                            outputFile));

            LogsManager.info(
                    "Screen recording started successfully");

            LogsManager.info(
                    "FFmpeg PID: ",
                    String.valueOf(ffmpegProcess.pid()));

            LogsManager.info(
                    "Recording output: ",
                    outputFile.getAbsolutePath());

        } catch (Exception e) {

            recorder.remove();

            LogsManager.error(
                    "Failed to start screen recording", e);
        }
    }

    // Stop recording
    public static void stopRecording(String testMethodName) {

        RecordingSession session = recorder.get();

        if (session == null) {

            LogsManager.warn(
                    "No active recorder found for test: "
                            + testMethodName);

            return;
        }

        Process ffmpegProcess = session.process;

        File outputFile = session.outputFile;

        try {

            LogsManager.info(
                    "Stopping recording for: ",
                    testMethodName);

            LogsManager.info(
                    "FFmpeg PID: ",
                    String.valueOf(ffmpegProcess.pid()));

            if (!ffmpegProcess.isAlive()) {

                throw new IllegalStateException(
                        "FFmpeg terminated before recording was stopped");
            }

            // Gracefully stop FFmpeg using its interactive quit command.
            try {

                ffmpegProcess.getOutputStream().write(
                        "q\n".getBytes(StandardCharsets.UTF_8));

                ffmpegProcess.getOutputStream().flush();

                ffmpegProcess.getOutputStream().close();

            } catch (IOException e) {

                LogsManager.error(
                        "Failed to send quit command to FFmpeg", e);

                throw e;
            }

            boolean finished = ffmpegProcess.waitFor(
                    STOP_TIMEOUT_SECONDS,
                    TimeUnit.SECONDS);

            // Graceful termination fallback.
            if (!finished) {

                LogsManager.warn(
                        "FFmpeg did not stop gracefully. "
                                + "Attempting normal termination");

                ffmpegProcess.destroy();

                finished = ffmpegProcess.waitFor(
                        FORCE_STOP_TIMEOUT_SECONDS,
                        TimeUnit.SECONDS);
            }

            // Last-resort cleanup.
            if (!finished) {

                ffmpegProcess.destroyForcibly();

                ffmpegProcess.waitFor(
                        FORCE_STOP_TIMEOUT_SECONDS,
                        TimeUnit.SECONDS);

                throw new IllegalStateException(
                        "FFmpeg required forced termination. "
                                + "Recording may be corrupted");
            }

            int exitCode = ffmpegProcess.exitValue();

            LogsManager.info(
                    "FFmpeg exit code: ",
                    String.valueOf(exitCode));

            if (exitCode != 0) {

                throw new IllegalStateException(
                        "FFmpeg exited with code: " + exitCode);
            }

            // Validate output file.
            if (!outputFile.isFile()
                    || outputFile.length() == 0) {

                throw new IllegalStateException(
                        "Recording file is missing or empty");
            }

            // Include TestNG method name in the final filename.
            String safeTestName = testMethodName.replaceAll(
                    "[^a-zA-Z0-9_-]", "_");

            Path finalPath = outputFile.toPath()
                    .resolveSibling(
                            safeTestName + "_"
                                    + outputFile.getName());

            Files.move(
                    outputFile.toPath(),
                    finalPath,
                    StandardCopyOption.REPLACE_EXISTING);

            outputFile = finalPath.toFile();

            LogsManager.info(
                    "Recording completed successfully: ",
                    outputFile.getAbsolutePath());

            LogsManager.info(
                    "Recording size: ",
                    String.valueOf(Files.size(outputFile.toPath())),
                    " bytes");

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();

            ffmpegProcess.destroyForcibly();

            LogsManager.error(
                    "Interrupted while stopping FFmpeg", e);

        } catch (Exception e) {

            LogsManager.error(
                    "Failed to stop recording for: "
                            + testMethodName, e);

        } finally {

            recorder.remove();

            LogsManager.info(
                    "Recorder reference released for: ",
                    testMethodName);
        }
    }
}
