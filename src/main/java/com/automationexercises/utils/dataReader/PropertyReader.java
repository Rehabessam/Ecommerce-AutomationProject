
package com.automationexercises.utils.dataReader;

import com.automationexercises.utils.logs.LogsManager;
import org.apache.commons.io.FileUtils;

import java.io.File;
import java.io.FileInputStream;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;

public final class PropertyReader {

    private PropertyReader() {
    }

    public static Properties loadProperties() {

        Properties properties = new Properties();

        try {
            File resources = new File("src/main/resources");

            Collection<File> discoveredFiles =
                    FileUtils.listFiles(
                            resources,
                            new String[]{"properties"},
                            true
                    );

            List<File> propertiesFiles = new ArrayList<>(discoveredFiles);
            propertiesFiles.sort(Comparator.comparing(
                    file -> resources.toPath().relativize(file.toPath()).toString()
            ));
            Map<String, String> propertySources = new HashMap<>();

            for (File file : propertiesFiles) {

                try (FileInputStream input =
                             new FileInputStream(file)) {

                    Properties fileProperties = new Properties();
                    fileProperties.load(input);

                    for (String key : fileProperties.stringPropertyNames()) {
                        String previousSource = propertySources.put(key, file.getName());
                        if (previousSource != null) {
                            LogsManager.warn(
                                    "Duplicate property '" + key + "' in "
                                            + previousSource + " and " + file.getName()
                                            + "; the later file takes precedence"
                            );
                        }
                        properties.setProperty(key, fileProperties.getProperty(key));
                    }

                    LogsManager.info(
                            "Loaded properties file: "
                                    + file.getName()
                    );

                } catch (Exception e) {

                    LogsManager.error(
                            "Error loading properties file: "
                                    + file.getName(), e
                    );
                }
            }

            // Preserve JVM properties as higher priority.
            Properties systemProperties = System.getProperties();

            properties.forEach((key, value) -> {
                if (systemProperties.getProperty(key.toString()) == null) {
                    systemProperties.setProperty(
                            key.toString(),
                            value.toString()
                    );
                }
            });

            LogsManager.info("All properties loaded successfully");

            return properties;

        } catch (Exception e) {

            LogsManager.error(
                    "Error loading properties", e
            );

            return properties;
        }
    }

    public static String getProperty(String key) {
        return System.getProperty(key, "");
    }
}
