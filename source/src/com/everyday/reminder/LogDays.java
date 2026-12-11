package com.everyday.reminder;

import android.content.Context;
import android.graphics.Typeface;
import android.text.SpannableStringBuilder;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

final class LogDays {
    private static final String DATE_KEY_FORMAT = "yyyy-MM-dd";
    private static final String DAY_LABEL_FORMAT = "MM/dd EEE";
    private static final String DAY_LABEL_YEAR_FORMAT = "yyyy/MM/dd EEE";
    private static final int DATE_PREFIX_LENGTH = 10;
    private static final int TIME_START = 11;
    private static final int TIME_END = 16;
    private static final int DAY_TITLE_SIZE_SP = 14;
    private static final int BODY_SIZE_SP = 10;
    private static final int DIVIDER_MARGIN_DP = 10;
    private static final int TITLE_PADDING_TOP_DP = 10;
    private static final int TITLE_PADDING_BOTTOM_DP = 4;
    private static final int BODY_PADDING_LEFT_DP = 4;
    private static final int BODY_PADDING_BOTTOM_DP = 8;
    private static final int OPAQUE_MASK = 0xFF000000;

    private LogDays() {
    }

    static void build(Context context, LinearLayout container, List<String> lines, int textColor,
                      int backgroundColor, float density, ScrollView scroll) {
        LinkedHashMap<String, List<String>> groups = groupByDay(lines);
        SimpleDateFormat keyFormat = new SimpleDateFormat(DATE_KEY_FORMAT, Locale.US);
        String labelPattern = LogFilter.spansYears(lines) ? DAY_LABEL_YEAR_FORMAT : DAY_LABEL_FORMAT;
        SimpleDateFormat labelFormat = new SimpleDateFormat(labelPattern,
                AppLanguage.wrap(context.getApplicationContext()).getResources().getConfiguration().getLocales().get(0));
        List<DayView> days = new ArrayList<>();
        for (Map.Entry<String, List<String>> entry : groups.entrySet()) {
            String title = dayTitle(entry.getKey(), keyFormat, labelFormat);
            LinearLayout header = buildHeader(context, title, textColor, backgroundColor, density);
            final TextView body = new TextView(context);
            body.setTypeface(Typeface.MONOSPACE);
            body.setTextSize(BODY_SIZE_SP * LogTextScale.factor(context));
            body.setTextColor(textColor);
            body.setPadding(Px.of(BODY_PADDING_LEFT_DP, density), 0, 0, Px.of(BODY_PADDING_BOTTOM_DP, density));
            body.setTextIsSelectable(true);
            body.setText(buildBody(context, entry.getValue()));
            container.addView(header);
            container.addView(body);
            days.add(new DayView(title, header, body));
        }
        installSticky(context, (FrameLayout) scroll.getParent(), scroll, container, days, textColor, backgroundColor, density);
    }

    private static final class DayView {
        final String title;
        final LinearLayout header;
        final TextView body;

        DayView(String title, LinearLayout header, TextView body) {
            this.title = title;
            this.header = header;
            this.body = body;
        }
    }

    private static final class StickyState {
        List<DayView> days;
        List<LinearLayout> pinned;
        View.OnLayoutChangeListener layoutListener;
    }

    private static void installSticky(Context context, FrameLayout holder, final ScrollView scroll,
                                      LinearLayout content, List<DayView> days, int textColor, int backgroundColor,
                                      float density) {
        StickyState previous = (StickyState) holder.getTag();
        if (previous != null) {
            for (int index = 0; index < previous.pinned.size(); index++) {
                holder.removeView(previous.pinned.get(index));
            }
            content.removeOnLayoutChangeListener(previous.layoutListener);
        }
        final StickyState state = new StickyState();
        state.days = days;
        state.pinned = new ArrayList<>();
        for (int index = 0; index < days.size(); index++) {
            final DayView day = days.get(index);
            LinearLayout pinned = buildHeader(context, day.title, textColor, backgroundColor, density);
            pinned.setVisibility(View.GONE);
            FrameLayout.LayoutParams pinnedLayout = new FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.WRAP_CONTENT, Gravity.TOP);
            pinnedLayout.leftMargin = content.getPaddingLeft();
            pinnedLayout.rightMargin = content.getPaddingRight();
            holder.addView(pinned, pinnedLayout);
            state.pinned.add(pinned);
        }
        state.layoutListener = new View.OnLayoutChangeListener() {
            @Override
            public void onLayoutChange(View view, int left, int top, int right, int bottom,
                                       int oldLeft, int oldTop, int oldRight, int oldBottom) {
                refreshSticky(state, scroll);
            }
        };
        content.addOnLayoutChangeListener(state.layoutListener);
        scroll.setOnScrollChangeListener(new View.OnScrollChangeListener() {
            @Override
            public void onScrollChange(View view, int x, int y, int oldX, int oldY) {
                refreshSticky(state, scroll);
            }
        });
        holder.setTag(state);
        refreshSticky(state, scroll);
    }

    private static void refreshSticky(StickyState state, ScrollView scroll) {
        int scrollY = scroll.getScrollY();
        int candidate = -1;
        for (int index = 0; index < state.days.size(); index++) {
            DayView day = state.days.get(index);
            if (day.header.getTop() < scrollY && day.body.getBottom() > scrollY) {
                candidate = index;
            }
        }
        for (int index = 0; index < state.days.size(); index++) {
            LinearLayout pinned = state.pinned.get(index);
            if (index != candidate) {
                pinned.setVisibility(View.GONE);
                state.days.get(index).header.setVisibility(View.VISIBLE);
                continue;
            }
            DayView day = state.days.get(index);
            pinned.setVisibility(View.VISIBLE);
            day.header.setVisibility(View.INVISIBLE);
            float shift = Math.min(0, day.body.getBottom() - scrollY - day.header.getHeight());
            pinned.setTranslationY(shift);
        }
    }

    private static LinkedHashMap<String, List<String>> groupByDay(List<String> lines) {
        LinkedHashMap<String, List<String>> groups = new LinkedHashMap<>();
        for (String line : lines) {
            String day = line.length() >= DATE_PREFIX_LENGTH ? line.substring(0, DATE_PREFIX_LENGTH) : "";
            List<String> bucket = groups.get(day);
            if (bucket == null) {
                bucket = new ArrayList<>();
                groups.put(day, bucket);
            }
            bucket.add(line);
        }
        return groups;
    }

    private static String dayTitle(String key, SimpleDateFormat keyFormat, SimpleDateFormat labelFormat) {
        try {
            return labelFormat.format(keyFormat.parse(key));
        } catch (Exception e) {
            return key;
        }
    }

    private static LinearLayout buildHeader(Context context, String title, int textColor, int backgroundColor,
                                            float density) {
        LinearLayout header = new LinearLayout(context);
        header.setBackgroundColor(backgroundColor | OPAQUE_MASK);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(0, Px.of(TITLE_PADDING_TOP_DP, density), 0, Px.of(TITLE_PADDING_BOTTOM_DP, density));
        TextView label = new TextView(context);
        label.setText(title);
        label.setTextSize(DAY_TITLE_SIZE_SP * LogTextScale.factor(context));
        label.setTextColor(textColor);
        label.setTypeface(null, Typeface.BOLD);
        View divider = new View(context);
        divider.setBackgroundColor(Palette.GREY);
        LinearLayout.LayoutParams dividerParams = new LinearLayout.LayoutParams(0, Math.max(1, Math.round(density)), 1.0f);
        dividerParams.leftMargin = Px.of(DIVIDER_MARGIN_DP, density);
        dividerParams.rightMargin = Px.of(DIVIDER_MARGIN_DP, density);
        header.addView(label);
        header.addView(divider, dividerParams);
        return header;
    }

    private static final int DATE_LENGTH = 10;

    static CharSequence buildBody(Context context, List<String> lines) {
        SpannableStringBuilder builder = new SpannableStringBuilder();
        for (String line : lines) {
            {
                String time = line.length() >= TIME_END ? line.substring(TIME_START, TIME_END) : "";
                builder.append((CharSequence) time).append((CharSequence) "  ");
            }
            builder.append((CharSequence) LogLine.message(line)).append('\n');
        }
        return builder;
    }

    static String buildCopyText(List<String> lines) {
        StringBuilder text = new StringBuilder();
        String currentDay = "";
        for (String line : lines) {
            if (isDated(line)) {
                String day = "<" + line.substring(0, DATE_LENGTH).replace('-', '/') + ">";
                if (!day.equals(currentDay)) {
                    if (text.length() > 0) {
                        text.append('\n');
                    }
                    currentDay = day;
                    text.append(day).append('\n');
                }
                text.append(LogLine.copyText(line)).append('\n');
            } else {
                text.append(line).append('\n');
            }
        }
        return text.toString();
    }

    private static boolean isDated(String line) {
        return line.length() > DATE_LENGTH && line.charAt(4) == '-' && line.charAt(7) == '-'
                && line.charAt(DATE_LENGTH) == ' ';
    }
}
