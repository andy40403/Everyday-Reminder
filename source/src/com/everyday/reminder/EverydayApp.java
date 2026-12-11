package com.everyday.reminder;

import android.app.Application;
import android.content.Context;

/* loaded from: classes.dex */
public class EverydayApp extends Application {
    private static Context app;

    @Override // android.app.Application
    public void onCreate() {
        super.onCreate();
        app = getApplicationContext();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static String s(int i) {
        return AppLanguage.wrap(app).getString(i);
    }

    public static String s(int i, Object... args) {
        return AppLanguage.wrap(app).getString(i, args);
    }
}
