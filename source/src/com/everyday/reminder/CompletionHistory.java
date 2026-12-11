package com.everyday.reminder;

import android.content.Context;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.util.ArrayList;
import java.util.List;

/** Keeps one JSON line per day in the app's private file, listing the sites completed that day. */
final class CompletionHistory {
    private static final String FILE_NAME = "completion_history.jsonl";
    private static final String TEMP_SUFFIX = ".tmp";
    private static final String KEY_DATE = "date";
    private static final String KEY_ITEMS = "items";
    private static final String KEY_TITLE = "title";
    private static final String KEY_URL = "url";
    private static final String KEY_APP = "app";
    private static final String CHARSET = "UTF-8";

    private CompletionHistory() {
    }

    static void record(Context context, int site) {
        try {
            JSONObject item = itemFor(context, site);
            List<String> lines = readLines(context);
            int index = indexOfDay(lines, Core.today());
            JSONObject day = index < 0 ? newDay() : new JSONObject(lines.get(index));
            JSONArray items = day.getJSONArray(KEY_ITEMS);
            if (indexOfItem(items, item) < 0) {
                items.put(item);
            }
            replaceDay(lines, index, day.toString());
            writeLines(context, lines);
        } catch (JSONException ignored) {
        }
    }

    static void forget(Context context, int site) {
        try {
            JSONObject item = itemFor(context, site);
            List<String> lines = readLines(context);
            int index = indexOfDay(lines, Core.today());
            if (index < 0) {
                return;
            }
            JSONObject day = new JSONObject(lines.get(index));
            JSONArray items = day.getJSONArray(KEY_ITEMS);
            int position = indexOfItem(items, item);
            if (position < 0) {
                return;
            }
            items.remove(position);
            if (items.length() == 0) {
                lines.remove(index);
            } else {
                lines.set(index, day.toString());
            }
            writeLines(context, lines);
        } catch (JSONException ignored) {
        }
    }

    private static JSONObject itemFor(Context context, int site) throws JSONException {
        JSONObject item = new JSONObject();
        String stored = Core.prefs(context).getString(SiteStore.urlKey(site), "").trim();
        if (SiteStore.isApp(context, site)) {
            String appName = Core.labelFor(context, stored);
            String title = Core.prefs(context).getString(SiteStore.titleKey(site), "").trim();
            item.put(KEY_TITLE, title.isEmpty() ? appName : title);
            item.put(KEY_APP, appName);
        } else {
            item.put(KEY_TITLE, Core.siteLabel(context, site));
            item.put(KEY_URL, stored);
        }
        return item;
    }

    private static JSONObject newDay() throws JSONException {
        JSONObject day = new JSONObject();
        day.put(KEY_DATE, Core.today());
        day.put(KEY_ITEMS, new JSONArray());
        return day;
    }

    private static int indexOfDay(List<String> lines, String day) throws JSONException {
        for (int index = 0; index < lines.size(); index++) {
            if (day.equals(new JSONObject(lines.get(index)).getString(KEY_DATE))) {
                return index;
            }
        }
        return -1;
    }

    private static int indexOfItem(JSONArray items, JSONObject item) throws JSONException {
        for (int index = 0; index < items.length(); index++) {
            if (item.toString().equals(items.getJSONObject(index).toString())) {
                return index;
            }
        }
        return -1;
    }

    private static void replaceDay(List<String> lines, int index, String json) {
        if (index < 0) {
            lines.add(json);
        } else {
            lines.set(index, json);
        }
    }

    private static List<String> readLines(Context context) {
        List<String> lines = new ArrayList<String>();
        File file = new File(context.getFilesDir(), FILE_NAME);
        if (!file.exists()) {
            return lines;
        }
        try {
            BufferedReader reader = new BufferedReader(new InputStreamReader(new FileInputStream(file), CHARSET));
            try {
                String line = reader.readLine();
                while (line != null) {
                    if (!line.trim().isEmpty()) {
                        lines.add(line);
                    }
                    line = reader.readLine();
                }
            } finally {
                reader.close();
            }
        } catch (java.io.IOException ignored) {
            return lines;
        }
        return lines;
    }

    private static void writeLines(Context context, List<String> lines) {
        File file = new File(context.getFilesDir(), FILE_NAME);
        File temp = new File(context.getFilesDir(), FILE_NAME + TEMP_SUFFIX);
        try {
            Writer writer = new OutputStreamWriter(new FileOutputStream(temp), CHARSET);
            try {
                for (String line : lines) {
                    writer.write(line);
                    writer.write("\n");
                }
            } finally {
                writer.close();
            }
            if (!temp.renameTo(file)) {
                file.delete();
                temp.renameTo(file);
            }
        } catch (java.io.IOException ignored) {
            temp.delete();
        }
    }
}
