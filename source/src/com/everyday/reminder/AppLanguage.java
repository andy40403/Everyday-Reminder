package com.everyday.reminder;

import android.content.Context;
import android.content.res.Configuration;
import java.util.Locale;

enum AppLanguage {
    FOLLOW_SYSTEM(R.string.str_lang_follow, "system"),
    TRADITIONAL_CHINESE(R.string.str_LANG_ZH_TW, "zh-TW"),
    SIMPLIFIED_CHINESE(R.string.str_LANG_ZH_CN, "zh-CN"),
    JAPANESE(R.string.str_LANG_JA, "ja"),
    KOREAN(R.string.str_LANG_KO, "ko"),
    INDONESIAN(R.string.str_LANG_ID, "in"),
    ENGLISH(R.string.str_LANG_EN, "en"),
    SPANISH(R.string.str_LANG_ES, "es"),
    PORTUGUESE(R.string.str_LANG_PT, "pt"),
    VIETNAMESE(R.string.str_LANG_VI, "vi"),
    RUSSIAN(R.string.str_LANG_RU, "ru");

    static final AppLanguage DEFAULT = FOLLOW_SYSTEM;

    private final int labelRes;
    private final String localeTag;

    AppLanguage(int labelRes, String localeTag) {
        this.labelRes = labelRes;
        this.localeTag = localeTag;
    }

    int labelRes() {
        return labelRes;
    }

    String localeTag() {
        return localeTag;
    }

    static AppLanguage saved(Context context) {
        String tag = Prefs.of(context).getString(Prefs.LANGUAGE, "");
        AppLanguage[] languages = values();
        for (int index = 0; index < languages.length; index++) {
            if (languages[index].localeTag.equals(tag)) {
                return languages[index];
            }
        }
        return DEFAULT;
    }

    static Context wrap(Context base) {
        String tag = saved(base).localeTag();
        if (FOLLOW_SYSTEM.localeTag().equals(tag) || TRADITIONAL_CHINESE.localeTag().equals(tag)) {
            return base;
        }
        Configuration config = new Configuration(base.getResources().getConfiguration());
        config.setLocale(Locale.forLanguageTag(tag));
        return base.createConfigurationContext(config);
    }
}
