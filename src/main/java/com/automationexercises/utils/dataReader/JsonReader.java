package com.automationexercises.utils.dataReader;

import com.automationexercises.utils.logs.LogsManager;
import com.jayway.jsonpath.JsonPath;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;

import java.io.FileReader;

public final class JsonReader {
    private static final String TEST_DATA_PATH = "src/test/resources/test-data/";
    private final String jsonReader;
    private final String jsonFileName;

    public JsonReader(String jsonFileName) {
        this.jsonFileName = jsonFileName;
        String filePath = TEST_DATA_PATH + jsonFileName + ".json";
        try (FileReader fileReader = new FileReader(filePath)) {
            JSONObject data = (JSONObject) new JSONParser().parse(fileReader);
            jsonReader = data.toJSONString();
        } catch (Exception e) {
            LogsManager.error("Error reading json file:", jsonFileName, e.getMessage());
            throw new IllegalStateException(
                    "Unable to load test data file '" + filePath + "'", e);
        }
    }

    public String getJsonData(String jsonPath) {
        if (jsonPath == null || jsonPath.isBlank()) {
            throw new IllegalArgumentException("JSONPath must not be null or blank for file '"
                    + jsonFileName + ".json'");
        }

        try {
            Object value = JsonPath.read(jsonReader, jsonPath);
            if (value == null) {
                throw new IllegalArgumentException("JSONPath '" + jsonPath
                        + "' resolved to null in test data file '" + jsonFileName + ".json'");
            }
            return String.valueOf(value);
        } catch (Exception e) {
            LogsManager.error("Error reading json file for path:", jsonPath, e.getMessage());
            throw new IllegalArgumentException("Unable to read JSONPath '" + jsonPath
                    + "' from test data file '" + jsonFileName + ".json'", e);
        }
    }
}
