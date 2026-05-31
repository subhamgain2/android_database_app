package com.modoxlab.subham.dbdemo;

import android.content.Context;
import android.text.TextUtils;
import android.util.Base64;

public class OicConfig {
    private final String eventEndpoint;
    private final String employeeApiEndpoint;
    private final String username;
    private final String password;

    public OicConfig(Context context) {
        eventEndpoint = context.getString(R.string.oic_event_endpoint);
        employeeApiEndpoint = context.getString(R.string.oic_employee_api_endpoint);
        username = context.getString(R.string.oic_username);
        password = context.getString(R.string.oic_password);
    }

    public String getEventEndpoint() {
        return eventEndpoint;
    }

    public String getEmployeeApiEndpoint() {
        return employeeApiEndpoint;
    }

    public String getAuthorizationHeader() {
        if (TextUtils.isEmpty(username) || TextUtils.isEmpty(password)) {
            return null;
        }

        String credentials = username + ":" + password;
        String encoded = Base64.encodeToString(credentials.getBytes(), Base64.NO_WRAP);
        return "Basic " + encoded;
    }

    public boolean isConfigured(String endpoint) {
        return !TextUtils.isEmpty(endpoint)
                && !endpoint.contains("<")
                && !endpoint.contains("example.integration");
    }
}
