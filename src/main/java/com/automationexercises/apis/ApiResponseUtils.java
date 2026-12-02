package com.automationexercises.apis;

import io.restassured.response.Response;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.jsoup.Jsoup;

public final class ApiResponseUtils {
    private ApiResponseUtils() {
    }

    public static int getResponseCode(Response response) {
        Object value = parseResponse(response).get("responseCode");
        if (value == null) {
            throw new IllegalStateException("API response does not contain responseCode");
        }
        return Integer.parseInt(value.toString());
    }

    public static String getMessage(Response response) {
        Object value = parseResponse(response).get("message");
        return value == null ? null : value.toString();
    }

    private static JSONObject parseResponse(Response response) {
        try {
            String responseBody = Jsoup.parse(response.asString()).body().text();
            Object parsed = new JSONParser().parse(responseBody);
            if (parsed instanceof JSONObject jsonObject) {
                return jsonObject;
            }
            throw new IllegalStateException("API response body is not a JSON object");
        } catch (Exception e) {
            throw new IllegalStateException("Unable to parse API response body", e);
        }
    }
}
