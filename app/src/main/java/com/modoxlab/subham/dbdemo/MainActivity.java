package com.modoxlab.subham.dbdemo;

import android.database.Cursor;
import android.support.v7.app.AppCompatActivity;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends AppCompatActivity implements OicSyncTask.Callback {
    private EditText etID, etFirstName, etLastName, etAddress, etSalary;
    private RadioButton rbAdd, rbUpdate, rbRemove;
    private TextView tvOutput;
    private DataBase dataBase;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        init();
    }

    @Override
    protected void onStart() {
        super.onStart();
        dataBase.openDB();
    }

    @Override
    protected void onStop() {
        super.onStop();
        dataBase.closeDB();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return super.onCreateOptionsMenu(menu);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        switch (id) {
            case R.id.asListAll:
                StringBuilder stringBuilder = new StringBuilder();
                Cursor cursor = dataBase.getAll();
                try {
                    if (cursor.getCount() == 0) {
                        Toast.makeText(getApplicationContext(), "No records found!", Toast.LENGTH_SHORT).show();
                    } else {
                        for (cursor.moveToFirst(); !cursor.isAfterLast(); cursor.moveToNext()) {
                            appendEmployee(stringBuilder, cursor);
                        }
                        tvOutput.setText(stringBuilder.toString());
                    }
                } finally {
                    cursor.close();
                }
                break;
            case R.id.asSyncOic:
                syncAllEmployeesToOic();
                break;
        }

        return super.onOptionsItemSelected(item);
    }

    private void init() {

        etID = (EditText) findViewById(R.id.etID);
        etFirstName = (EditText) findViewById(R.id.etFirstName);
        etLastName = (EditText) findViewById(R.id.etLastName);
        etAddress = (EditText) findViewById(R.id.etAddress);
        etSalary = (EditText) findViewById(R.id.etSalary);
        rbAdd = (RadioButton) findViewById(R.id.rbAdd);
        rbUpdate = (RadioButton) findViewById(R.id.rbUpdate);
        rbRemove = (RadioButton) findViewById(R.id.rbRemove);
        tvOutput = (TextView) findViewById(R.id.tvOutput);
        dataBase = new DataBase(getApplicationContext());
    }

    public void cleanETs() {
        etID.setText("");
        etFirstName.setText("");
        etLastName.setText("");
        etAddress.setText("");
        etSalary.setText("");
        tvOutput.setText("");
    }

    public void radioButtonHandler(View view) {
        cleanETs();
        switch (view.getId()) {
            case R.id.rbAdd:
                etID.setVisibility(View.GONE);
                etFirstName.setVisibility(View.VISIBLE);
                etLastName.setVisibility(View.VISIBLE);
                etAddress.setVisibility(View.VISIBLE);
                etSalary.setVisibility(View.VISIBLE);
                break;

            case R.id.rbRemove:
                etID.setVisibility(View.VISIBLE);
                etFirstName.setVisibility(View.GONE);
                etLastName.setVisibility(View.GONE);
                etAddress.setVisibility(View.GONE);
                etSalary.setVisibility(View.GONE);
                break;

            case R.id.rbSearch:
                etID.setVisibility(View.VISIBLE);
                etFirstName.setVisibility(View.GONE);
                etLastName.setVisibility(View.GONE);
                etAddress.setVisibility(View.GONE);
                etSalary.setVisibility(View.GONE);
                break;

            case R.id.rbUpdate:
                etID.setVisibility(View.VISIBLE);
                etFirstName.setVisibility(View.VISIBLE);
                etLastName.setVisibility(View.VISIBLE);
                etAddress.setVisibility(View.VISIBLE);
                etSalary.setVisibility(View.VISIBLE);
        }
    }

    public void submitHandler(View view) {
        String etid = etID.getText().toString().trim();
        String etfn = etFirstName.getText().toString().trim();
        String etln = etLastName.getText().toString().trim();
        String etaddr = etAddress.getText().toString().trim();
        String etsal = etSalary.getText().toString().trim();
        Boolean id = etid.matches("");
        Boolean fn = etfn.matches("");
        Boolean ln = etln.matches("");
        Boolean addr = etaddr.matches("");
        Boolean sal = etsal.matches("");
        if (rbAdd.isChecked()) {
            if (fn || ln || addr || sal) {
                Toast.makeText(getApplicationContext(), "Enter all fields!", Toast.LENGTH_SHORT).show();
            } else {
                long result = dataBase.insert(etfn, etln, etaddr, Double.parseDouble(etsal));
                if (result == -1) {
                    Toast.makeText(getApplicationContext(), "Could not add record!", Toast.LENGTH_SHORT).show();
                } else {
                    Employee employee = new Employee((int) result, etfn, etln, etaddr, Double.parseDouble(etsal));
                    publishEmployeeEvent(EmployeeEvent.CREATED, employee);
                    callEmployeeApi(employee);
                    cleanETs();
                    Toast.makeText(getApplicationContext(), "Record added successfully! ID = " + result, Toast.LENGTH_SHORT).show();
                }
            }
        } else if (rbUpdate.isChecked()) {
            if (id || fn || ln || addr || sal) {
                Toast.makeText(getApplicationContext(), "Enter all fields!", Toast.LENGTH_SHORT).show();
            } else {
                int result = dataBase.update(Integer.parseInt(etid), etfn, etln, etaddr, Double.parseDouble(etsal));
                if (result == 0) {
                    Toast.makeText(getApplicationContext(), "No record found with matching id!", Toast.LENGTH_SHORT).show();
                } else {
                    Employee employee = new Employee(Integer.parseInt(etid), etfn, etln, etaddr, Double.parseDouble(etsal));
                    publishEmployeeEvent(EmployeeEvent.UPDATED, employee);
                    callEmployeeApi(employee);
                    cleanETs();
                    Toast.makeText(getApplicationContext(), "Record updated!", Toast.LENGTH_SHORT).show();
                }
            }
        } else if (rbRemove.isChecked()) {
            if (id) {
                Toast.makeText(getApplicationContext(), "Enter id!", Toast.LENGTH_SHORT).show();
            } else {
                Employee employee = getEmployeeById(Integer.parseInt(etid));
                int result = dataBase.delete(Integer.parseInt(etid));
                if (result == 0) {
                    Toast.makeText(getApplicationContext(), "No record found with matching id!", Toast.LENGTH_SHORT).show();
                } else {
                    if (employee != null) {
                        publishEmployeeEvent(EmployeeEvent.DELETED, employee);
                    }
                    cleanETs();
                    Toast.makeText(getApplicationContext(), "Record deleted!", Toast.LENGTH_SHORT).show();
                }
            }
        } else {
            if (id) {
                Toast.makeText(getApplicationContext(), "Enter id!", Toast.LENGTH_SHORT).show();
            } else {
                Cursor result = dataBase.search(Integer.parseInt(etid));
                try {
                    if (result.getCount() == 0) {
                        Toast.makeText(getApplicationContext(), "No record found with matching id!", Toast.LENGTH_SHORT).show();
                    } else {
                        cleanETs();
                        StringBuilder stringBuilder = new StringBuilder();
                        for (result.moveToFirst(); !result.isAfterLast(); result.moveToNext()) {
                            appendEmployee(stringBuilder, result);
                        }
                        tvOutput.setText(stringBuilder.toString());
                    }
                } finally {
                    result.close();
                }
            }
        }
    }

    private void appendEmployee(StringBuilder stringBuilder, Cursor cursor) {
        stringBuilder.append(cursor.getInt(cursor.getColumnIndex(dataBase.getId())));
        stringBuilder.append(" - ");
        stringBuilder.append(cursor.getString(cursor.getColumnIndex(dataBase.getFirstName())));
        stringBuilder.append(" - ");
        stringBuilder.append(cursor.getString(cursor.getColumnIndex(dataBase.getLastName())));
        stringBuilder.append(" - ");
        stringBuilder.append(cursor.getString(cursor.getColumnIndex(dataBase.getAddress())));
        stringBuilder.append(" - ");
        stringBuilder.append(cursor.getDouble(cursor.getColumnIndex(dataBase.getSalary())));
        stringBuilder.append(" - ");
        stringBuilder.append("\n");
    }

    private Employee getEmployeeById(int id) {
        Cursor cursor = dataBase.search(id);
        try {
            if (cursor.getCount() == 0) {
                return null;
            }

            cursor.moveToFirst();
            return Employee.fromCursor(cursor, dataBase);
        } finally {
            cursor.close();
        }
    }

    private void syncAllEmployeesToOic() {
        Cursor cursor = dataBase.getAll();
        try {
            if (cursor.getCount() == 0) {
                Toast.makeText(getApplicationContext(), "No records found for OIC sync!", Toast.LENGTH_SHORT).show();
                return;
            }

            for (cursor.moveToFirst(); !cursor.isAfterLast(); cursor.moveToNext()) {
                callEmployeeApi(Employee.fromCursor(cursor, dataBase));
            }

            Toast.makeText(getApplicationContext(), "Started OIC API sync for " + cursor.getCount() + " employees.", Toast.LENGTH_SHORT).show();
        } finally {
            cursor.close();
        }
    }

    private void publishEmployeeEvent(String eventType, Employee employee) {
        OicSyncTask.publishEvent(this, EmployeeEvent.create(eventType, employee), this);
    }

    private void callEmployeeApi(Employee employee) {
        OicSyncTask.callEmployeeApi(this, employee, this);
    }

    @Override
    public void onOicSyncFinished(String action, OicIntegrationClient.Response response) {
        String status = response.isSuccessful() ? " succeeded: " : " failed: ";
        Toast.makeText(getApplicationContext(), action + status + response.getSummary(), Toast.LENGTH_LONG).show();
    }
}
