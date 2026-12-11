package com.everyday.reminder;

import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;

final class SiteRow {
    final EditText title;
    final ImageView favicon;
    final EditText url;
    final ImageView addin;
    final View block;
    String statusLabel;
    boolean deleteFinished;
    boolean statusDisabled;

    SiteRow(View block) {
        this.block = block;
        this.title = (EditText) block.findViewById(R.id.site_title);
        this.favicon = (ImageView) block.findViewById(R.id.site_favicon);
        this.url = (EditText) block.findViewById(R.id.site_url);
        this.addin = (ImageView) block.findViewById(R.id.site_addin);
        this.title.setHint(EverydayApp.s(R.string.hint_title));
        this.url.setHint(EverydayApp.s(R.string.hint_url));
    }
}
