package com.modoxlab.subham.dbdemo;

import android.content.Context;
import android.text.TextUtils;

import org.json.JSONException;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.net.HttpURLConnection;
import java.net.URL;

public class OicIntegrationClient {
    private static final int CONNECT_TIMEOUT_MS = 15000;
    private static final int READ_TIMEOUT_MS = 15000;

    private final OicConfig config;

    public OicIntegrationClient(Context context) {
        config = new OicConfig(context);
    }

    public Response publishEvent(EmployeeEvent event) {
        try {
            return postJson(config.getEventEndpoint(), event.toJsonObject().toString());
        } catch (JSONException exception) {
            return Response.failure("Unable to build OIC event payload: " + exception.getMessage());
        }
    }

    public Response callEmployeeApi(Employee employee) {
        try {
            return postJson(config.getEmployeeApiEndpoint(), employee.toJsonObject().toString());
        } catch (JSONException exception) {
            return Response.failure("Unable to build OIC API payload: " + exception.getMessage());
        }
    }

    private Response postJson(String endpoint, String payload) {
        if (!config.isConfigured(endpoint)) {
            return Response.failure("Configure the OIC endpoint in app/src/main/res/values/strings.xml.");
        }

        HttpURLConnection connection = null;
        try {
            URL url = new URL(endpoint);
            connection = (HttpURLConnection) url.openConnection();
            connection.setConnectTimeout(CONNECT_TIMEOUT_MS);
            connection.setReadTimeout(READ_TIMEOUT_MS);
            connection.setRequestMethod("POST");
            connection.setDoOutput(true);
            connection.setRequestProperty("Content-Type", "application/json");
            connection.setRequestProperty("Accept", "application/json");

            String authorizationHeader = config.getAuthorizationHeader();
            if (!TextUtils.isEmpty(authorizationHeader)) {
                connection.setRequestProperty("Authorization", authorizationHeader);
            }

            writeRequestBody(connection, payload);

            int statusCode = connection.getResponseCode();
            String responseBody = readResponseBody(connection, statusCode);
            return new Response(statusCode, responseBody);
        } catch (IOException exception) {
            return Response.failure("OIC request failed: " + exception.getMessage());
        } finally {
            if (connection != null) {
                connection.disconnect();
            }
        }
    }

    private void writeRequestBody(HttpURLConnection connection, String payload) throws IOException {
        OutputStream outputStream = connection.getOutputStream();
        BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(outputStream, "UTF-8"));
        writer.write(payload);
        writer.flush();
        writer.close();
        outputStream.close();
    }

    private String readResponseBody(HttpURLConnection connection, int statusCode) throws IOException {
        InputStream inputStream = statusCode >= 200 && statusCode < 300
                ? connection.getInputStream()
                : connection.getErrorStream();

        if (inputStream == null) {
            return "";
        }

        BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream, "UTF-8"));
        StringBuilder response = new StringBuilder();
        String line;
        while ((line = reader.readLine()) != null) {
            response.append(line);
        }
        reader.close();
        return response.toString();
    }

    public static class Response {
        private final int statusCode;
        private final String body;

        public Response(int statusCode, String body) {
            this.statusCode = statusCode;
            this.body = body;
        }

        public static Response failure(String message) {
            return new Response(0, message);
        }

        public boolean isSuccessful() {
            return statusCode >= 200 && statusCode < 300;
        }

        public String getSummary() {
            if (statusCode == 0) {
                return body;
            }

            if (TextUtils.isEmpty(body)) {
                return "HTTP " + statusCode;
            }

            return "HTTP " + statusCode + ": " + body;
        }
    }
}
