package com.modoxlab.subham.dbdemo;

import android.content.Context;
import android.os.AsyncTask;

public class OicSyncTask extends AsyncTask<Void, Void, OicIntegrationClient.Response> {
    public interface Callback {
        void onOicSyncFinished(String action, OicIntegrationClient.Response response);
    }

    private final Context context;
    private final String action;
    private final EmployeeEvent event;
    private final Employee employee;
    private final Callback callback;

    private OicSyncTask(Context context, String action, EmployeeEvent event, Employee employee, Callback callback) {
        this.context = context.getApplicationContext();
        this.action = action;
        this.event = event;
        this.employee = employee;
        this.callback = callback;
    }

    public static void publishEvent(Context context, EmployeeEvent event, Callback callback) {
        new OicSyncTask(context, "OIC event " + event.getType(), event, null, callback).execute();
    }

    public static void callEmployeeApi(Context context, Employee employee, Callback callback) {
        new OicSyncTask(context, "OIC employee API id " + employee.getId(), null, employee, callback).execute();
    }

    @Override
    protected OicIntegrationClient.Response doInBackground(Void... params) {
        OicIntegrationClient client = new OicIntegrationClient(context);
        if (event != null) {
            return client.publishEvent(event);
        }

        return client.callEmployeeApi(employee);
    }

    @Override
    protected void onPostExecute(OicIntegrationClient.Response response) {
        if (callback != null) {
            callback.onOicSyncFinished(action, response);
        }
    }
}
