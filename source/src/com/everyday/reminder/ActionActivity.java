package com.everyday.reminder;

import android.app.Activity;
import android.os.Bundle;

/* loaded from: classes.dex */
public class ActionActivity extends Activity {
    @Override // android.app.Activity
    protected void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        SiteCompletion.completeAndOpen(this, getIntent().getIntExtra("site", 0));
        finish();
        overridePendingTransition(0, 0);
    }
}
