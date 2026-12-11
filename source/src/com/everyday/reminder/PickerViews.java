package com.everyday.reminder;

import android.app.Dialog;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.ProgressBar;

/** Groups the views of the app picker dialog that the loading logic needs to reach, plus its search field and state. */
final class PickerViews {
    final Dialog dialog;
    final ListView listView;
    final ProgressBar centerSpinner;
    final ProgressBar loadingBar;
    final ImageView refreshIcon;
    final ImageView trashIcon;
    final EditText searchField;
    final PickerSearch search;

    PickerViews(Dialog dialog, ListView listView, ProgressBar centerSpinner,
                ProgressBar loadingBar, ImageView refreshIcon, ImageView trashIcon, EditText searchField, PickerSearch search) {
        this.dialog = dialog;
        this.listView = listView;
        this.centerSpinner = centerSpinner;
        this.loadingBar = loadingBar;
        this.refreshIcon = refreshIcon;
        this.trashIcon = trashIcon;
        this.searchField = searchField;
        this.search = search;
    }
}
