package com.musthafa.voicetyper;

/** Languages offered for typing and speaking, matching the languages NVDA supports. */
public class Langs {

    public static final String[][] L = {
        {"Afrikaans", "Afrikaans", "af-ZA"},
        {"Albanian", "Shqip", "sq-AL"},
        {"Amharic", "አማርኛ", "am-ET"},
        {"Arabic", "العربية", "ar-SA"},
        {"Armenian", "Հայերեն", "hy-AM"},
        {"Assamese", "অসমীয়া", "as-IN"},
        {"Azerbaijani", "Azərbaycan", "az-AZ"},
        {"Basque", "Euskara", "eu-ES"},
        {"Belarusian", "Беларуская", "be-BY"},
        {"Bengali", "বাংলা", "bn-IN"},
        {"Bosnian", "Bosanski", "bs-BA"},
        {"Bulgarian", "Български", "bg-BG"},
        {"Burmese", "မြန်မာ", "my-MM"},
        {"Catalan", "Català", "ca-ES"},
        {"Chinese", "中文", "zh-CN"},
        {"Croatian", "Hrvatski", "hr-HR"},
        {"Czech", "Čeština", "cs-CZ"},
        {"Danish", "Dansk", "da-DK"},
        {"Dutch", "Nederlands", "nl-NL"},
        {"English", "English", "en-IN"},
        {"Esperanto", "Esperanto", "eo"},
        {"Estonian", "Eesti", "et-EE"},
        {"Faroese", "Føroyskt", "fo-FO"},
        {"Finnish", "Suomi", "fi-FI"},
        {"French", "Français", "fr-FR"},
        {"Galician", "Galego", "gl-ES"},
        {"Georgian", "ქართული", "ka-GE"},
        {"German", "Deutsch", "de-DE"},
        {"Greek", "Ελληνικά", "el-GR"},
        {"Gujarati", "ગુજરાતી", "gu-IN"},
        {"Hausa", "Hausa", "ha-NG"},
        {"Hebrew", "עברית", "he-IL"},
        {"Hindi", "हिन्दी", "hi-IN"},
        {"Hungarian", "Magyar", "hu-HU"},
        {"Icelandic", "Íslenska", "is-IS"},
        {"Indonesian", "Bahasa Indonesia", "id-ID"},
        {"Irish", "Gaeilge", "ga-IE"},
        {"Italian", "Italiano", "it-IT"},
        {"Japanese", "日本語", "ja-JP"},
        {"Kannada", "ಕನ್ನಡ", "kn-IN"},
        {"Kazakh", "Қазақ", "kk-KZ"},
        {"Khmer", "ខ្មែរ", "km-KH"},
        {"Korean", "한국어", "ko-KR"},
        {"Kurdish", "Kurdî", "ku-TR"},
        {"Kyrgyz", "Кыргызча", "ky-KG"},
        {"Lao", "ລາວ", "lo-LA"},
        {"Latin", "Latina", "la"},
        {"Latvian", "Latviešu", "lv-LV"},
        {"Lithuanian", "Lietuvių", "lt-LT"},
        {"Macedonian", "Македонски", "mk-MK"},
        {"Malay", "Bahasa Melayu", "ms-MY"},
        {"Malayalam", "മലയാളം", "ml-IN"},
        {"Marathi", "मराठी", "mr-IN"},
        {"Mongolian", "Монгол", "mn-MN"},
        {"Nepali", "नेपाली", "ne-NP"},
        {"Norwegian", "Norsk", "nb-NO"},
        {"Odia", "ଓଡ଼ିଆ", "or-IN"},
        {"Pashto", "پښتو", "ps-AF"},
        {"Persian", "فارسی", "fa-IR"},
        {"Polish", "Polski", "pl-PL"},
        {"Portuguese", "Português", "pt-BR"},
        {"Punjabi", "ਪੰਜਾਬੀ", "pa-IN"},
        {"Romanian", "Română", "ro-RO"},
        {"Russian", "Русский", "ru-RU"},
        {"Serbian", "Српски", "sr-RS"},
        {"Sinhala", "සිංහල", "si-LK"},
        {"Slovak", "Slovenčina", "sk-SK"},
        {"Slovenian", "Slovenščina", "sl-SI"},
        {"Spanish", "Español", "es-ES"},
        {"Swahili", "Kiswahili", "sw-KE"},
        {"Swedish", "Svenska", "sv-SE"},
        {"Tamil", "தமிழ்", "ta-IN"},
        {"Tatar", "Татарча", "tt-RU"},
        {"Telugu", "తెలుగు", "te-IN"},
        {"Thai", "ไทย", "th-TH"},
        {"Turkish", "Türkçe", "tr-TR"},
        {"Ukrainian", "Українська", "uk-UA"},
        {"Urdu", "اردو", "ur-PK"},
        {"Uzbek", "Oʻzbek", "uz-UZ"},
        {"Vietnamese", "Tiếng Việt", "vi-VN"},
        {"Welsh", "Cymraeg", "cy-GB"},
        {"Zulu", "isiZulu", "zu-ZA"}
    };

    public static String label(int i) {
        return L[i][0] + ", " + L[i][1];
    }

    public static int indexOfTag(String tag) {
        if (tag != null) {
            for (int i = 0; i < L.length; i++) {
                if (L[i][2].equalsIgnoreCase(tag)) return i;
            }
        }
        for (int i = 0; i < L.length; i++) {
            if (L[i][0].equalsIgnoreCase("English")) return i;
        }
        return 0;
    }

    public static String normalise(String s) {
        if (s == null) return "";
        StringBuilder b = new StringBuilder();
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (Character.isLetterOrDigit(c)) b.append(Character.toLowerCase(c));
        }
        return b.toString();
    }
}
