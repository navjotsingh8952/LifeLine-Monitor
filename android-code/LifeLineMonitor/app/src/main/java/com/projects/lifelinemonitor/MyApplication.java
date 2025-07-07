package com.projects.lifelinemonitor;

import android.app.Application;

import com.onesignal.OneSignal;

public class MyApplication extends Application {
    private static final String ONESIGNAL_APP_ID = "8ee49036-7ddd-49f5-93e7-f78a6f9c33c2";

    @Override
    public void onCreate() {
        super.onCreate();
        // OneSignal Initialization
        OneSignal.initWithContext(this, ONESIGNAL_APP_ID);
    }
}
