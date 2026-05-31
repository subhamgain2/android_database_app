package com.modoxlab.subham.dbdemo;

import org.json.JSONException;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;
import java.util.UUID;

public class EmployeeEvent {
    public static final String CREATED = "employee.created";
    public static final String UPDATED = "employee.updated";
    public static final String DELETED = "employee.deleted";

    private static final String SOURCE = "android-database-app";

    private final String id;
    private final String type;
    private final String occurredAt;
    private final Employee employee;

    private EmployeeEvent(String id, String type, String occurredAt, Employee employee) {
        this.id = id;
        this.type = type;
        this.occurredAt = occurredAt;
        this.employee = employee;
    }

    public static EmployeeEvent create(String type, Employee employee) {
        return new EmployeeEvent(UUID.randomUUID().toString(), type, nowUtc(), employee);
    }

    private static String nowUtc() {
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US);
        dateFormat.setTimeZone(TimeZone.getTimeZone("UTC"));
        return dateFormat.format(new Date());
    }

    public String getType() {
        return type;
    }

    public JSONObject toJsonObject() throws JSONException {
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("specversion", "1.0");
        jsonObject.put("id", id);
        jsonObject.put("type", type);
        jsonObject.put("source", SOURCE);
        jsonObject.put("time", occurredAt);
        jsonObject.put("datacontenttype", "application/json");
        jsonObject.put("data", employee.toJsonObject());
        return jsonObject;
    }
}
