package com.modoxlab.subham.dbdemo;

import android.database.Cursor;

import org.json.JSONException;
import org.json.JSONObject;

public class Employee {
    private final int id;
    private final String firstName;
    private final String lastName;
    private final String address;
    private final double salary;

    public Employee(int id, String firstName, String lastName, String address, double salary) {
        this.id = id;
        this.firstName = firstName;
        this.lastName = lastName;
        this.address = address;
        this.salary = salary;
    }

    public static Employee fromCursor(Cursor cursor, DataBase dataBase) {
        return new Employee(
                cursor.getInt(cursor.getColumnIndex(dataBase.getId())),
                cursor.getString(cursor.getColumnIndex(dataBase.getFirstName())),
                cursor.getString(cursor.getColumnIndex(dataBase.getLastName())),
                cursor.getString(cursor.getColumnIndex(dataBase.getAddress())),
                cursor.getDouble(cursor.getColumnIndex(dataBase.getSalary()))
        );
    }

    public int getId() {
        return id;
    }

    public JSONObject toJsonObject() throws JSONException {
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("id", id);
        jsonObject.put("firstName", firstName);
        jsonObject.put("lastName", lastName);
        jsonObject.put("address", address);
        jsonObject.put("salary", salary);
        return jsonObject;
    }
}
