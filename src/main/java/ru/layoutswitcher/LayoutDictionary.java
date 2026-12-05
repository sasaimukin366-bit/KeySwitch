package ru.layoutswitcher;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class LayoutDictionary {
    private static final String KEYS = "qwertyuiop[]asdfghjkl;'zxcvbnm,./";
    private static final Map<String, Layout> LAYOUTS = new LinkedHashMap<>();
    public record Layout(String id, String name, String values) {
        public char translate(int glfwKey) {
            char key = glfwToUsChar(glfwKey);
            if (key == 0) return 0;
            int index = KEYS.indexOf(key);
            return index < 0 ? 0 : values.charAt(index);
        }
    }
    static {
        add("us", "English", "qwertyuiop[]asdfghjkl;'zxcvbnm,./");
        add("al", "Albanian", "qwertzuiop\u00e7@asdfghjkl\u00eb[yxcvbnm,./");
        add("et", "Amharic", "\u1240\u12c8e\u1228\u1270\u12e8uio\u1350\u1340\u1328a\u1230\u12f0\u1348\u1308\u1200\u1300\u12a8\u1208\u1362\u1366\u12d8\u12a0\u1278\u1238\u1260\u1290\u1218\u1363\u1364\u1367");
        add("am", "Armenian", "\u0573\u0583\u0562\u057d\u0574\u0578\u0582\u056f\u0568\u0569\u056e\u0581\u057b\u057e\u0563\u0565\u0561\u0576\u056b\u057f\u0570\u057a\u0580\u056a\u0564\u0579\u0575\u0566\u056c\u0584\u056d\u0577\u057c");
        add("ara", "Arabic", "\u0636\u0635\u062b\u0642\u0641\u063a\u0639\u0647\u062e\u062d\u062c\u062f\u0634\u0633\u064a\u0628\u0644\u0627\u062a\u0646\u0645\u0643\u0637\u0626\u0621\u0624\u0631\ufefb\u0649\u0629\u0648\u0632\u0638");
        add("az", "Azerbaijani", "q\u00fcertyuiop\u00f6\u011fasdfghjkl\u0131\u0259zxcvbnm\u00e7\u015f.");
        add("bd", "Bangla", "\u0999\u09af\u09a1\u09aa\u099f\u099a\u099c\u09b9\u0997\u09dc[]\u09c3\u09c1\u09bf\u09ac\u09cd\u09be\u0995\u09a4\u09a6;'\u0981\u09cb\u09c7\u09b0\u09a8\u09b8\u09ae,./");
        add("by", "Belarusian", "\u0439\u0446\u0443\u043a\u0435\u043d\u0433\u0448\u045e\u0437\u0445'\u0444\u044b\u0432\u0430\u043f\u0440\u043e\u043b\u0434\u0436\u044d\u044f\u0447\u0441\u043c\u0456\u0442\u044c\u0431\u044e.");
        add("ba", "Bosnian", "qwertzuiop\u0161\u0111asdfghjkl\u010d\u0107yxcvbnm,.-");
        add("bg", "Bulgarian", ",\u0443\u0435\u0438\u0448\u0449\u043a\u0441\u0434\u0437\u0446;\u044c\u044f\u0430\u043e\u0436\u0433\u0442\u043d\u0432\u043c\u0447\u044e\u0439\u044a\u044d\u0444\u0445\u043f\u0440\u043b\u0431");
        add("mm", "Burmese", "\u1006\u1010\u1014\u1019\u1021\u1015\u1000\u1004\u101e\u1005\u101f\u1029\u1031\u103b\u102d\u103a\u102b\u1037\u103c\u102f\u1030\u1038'\u1016\u1011\u1001\u101c\u1018\u100a\u102c,./");
        add("hr", "Croatian", "qwertzuiop\u0161\u0111asdfghjkl\u010d\u0107yxcvbnm,.-");
        add("cz", "Czech", "qwertzuiop\u00fa)asdfghjkl\u016f\u00a7yxcvbnm,.-");
        add("dk", "Danish", "qwertyuiop\u00e5]asdfghjkl\u00e6\u00f8zxcvbnm,.-");
        add("af", "Dari", "\u0636\u0635\u062b\u0642\u0641\u063a\u0639\u0647\u062e\u062d\u062c\u0686\u0634\u0633\u06cc\u0628\u0644\u0627\u062a\u0646\u0645\u06a9\u06af\u0638\u0637\u0632\u0631\u0630\u062f\u067e\u0648./");
        add("mv", "Dhivehi", "\u07b0\u0787\u07ac\u0783\u078c\u0794\u07aa\u07a8\u07ae\u0795[]\u07a6\u0790\u078b\u078a\u078e\u0780\u0796\u0786\u078d;'\u0792\u00d7\u0797\u0788\u0784\u0782\u0789\u060c./");
        add("nl", "Dutch", "qwertyuiop[*asdfghjkl+'zxcvbnm,.-");
        add("bt", "Dzongkha", "\u0f40\u0f41\u0f42\u0f44\u0f72\u0f74\u0f7a\u0f7c\u0f45\u0f46\u0f47\u0f49\u0f4f\u0f50\u0f51\u0f53\u0f54\u0f55\u0f56\u0f58\u0f59\u0f5a\u0f5b\u0f5e\u0f5f\u0f60\u0f61\u0f62\u0f63\u0f64\u0f66\u0f67\u0f68");
        add("epo", "Esperanto", "\u015d\u011dert\u016duiop\u0135\u0125asdfghjkl;'z\u0109cvbnm,./");
        add("ee", "Estonian", "qwertyuiop\u00fc\u00f5asdfghjkl\u00f6\u00e4zxcvbnm,.-");
        add("fo", "Faroese", "qwertyuiop\u00e5\u00f0asdfghjkl\u00e6\u00f8zxcvbnm,.-");
        add("ph", "Filipino", "qwertyuiop[]asdfghjkl;'zxcvbnm,./");
        add("fi", "Finnish", "qwertyuiop\u00e5]asdfghjkl\u00f6\u00e4zxcvbnm,.-");
        add("fr", "French", "azertyuiop[$qsdfghjklm\u00f9wxcvbn,;:!");
        add("ge", "Georgian", "\u10e5\u10ec\u10d4\u10e0\u10e2\u10e7\u10e3\u10d8\u10dd\u10de[]\u10d0\u10e1\u10d3\u10e4\u10d2\u10f0\u10ef\u10d9\u10da;'\u10d6\u10ee\u10ea\u10d5\u10d1\u10dc\u10db,./");
        add("de", "German", "qwertzuiop\u00fc+asdfghjkl\u00f6\u00e4yxcvbnm,.-");
        add("gr", "Greek", ";\u03c2\u03b5\u03c1\u03c4\u03c5\u03b8\u03b9\u03bf\u03c0[]\u03b1\u03c3\u03b4\u03c6\u03b3\u03b7\u03be\u03ba\u03bb;'\u03b6\u03c7\u03c8\u03c9\u03b2\u03bd\u03bc,./");
        add("il", "Hebrew", "/'\u05e7\u05e8\u05d0\u05d8\u05d5\u05df\u05dd\u05e4][\u05e9\u05d3\u05d2\u05db\u05e2\u05d9\u05d7\u05dc\u05da\u05e3,\u05d6\u05e1\u05d1\u05d4\u05e0\u05de\u05e6\u05ea\u05e5.");
        add("hu", "Hungarian", "qwertzuiop\u0151\u00faasdfghjkl\u00e9\u00e1yxcvbnm,.-");
        add("is", "Icelandic", "qwertyuiop\u00f0'asdfghjkl\u00e6'zxcvbnm,.\u00fe");
        add("id", "Indonesian", "qwertyuiop[]asdfghjkl;'zxcvbnm,./");
        add("ie", "Irish", "qwertyuiop[]asdfghjkl;'zxcvbnm,./");
        add("it", "Italian", "qwertyuiop\u00e8+asdfghjkl\u00f2\u00e0zxcvbnm,.-");
        add("kz", "Kazakh", "\u0439\u0446\u0443\u043a\u0435\u043d\u0433\u0448\u0449\u0437\u0445\u044a\u0444\u044b\u0432\u0430\u043f\u0440\u043e\u043b\u0434\u0436\u044d\u044f\u0447\u0441\u043c\u0438\u0442\u044c\u0431\u044e\u2116");
        add("kr", "Korean", "qwertyuiop[]asdfghjkl;'zxcvbnm,./");
        add("kg", "Kyrgyz", "\u0439\u0446\u0443\u043a\u0435\u043d\u0433\u0448\u0449\u0437\u0445\u044a\u0444\u044b\u0432\u0430\u043f\u0440\u043e\u043b\u0434\u0436\u044d\u044f\u0447\u0441\u043c\u0438\u0442\u044c\u0431\u044e.");
        add("lv", "Latvian", "qwertyuiop[]asdfghjkl;'zxcvbnm,./");
        add("lt", "Lithuanian", "qwertyuiop[]asdfghjkl;'zxcvbnm,./");
        add("mk", "Macedonian", "\u0459\u045a\u0435\u0440\u0442\u0455\u0443\u0438\u043e\u043f\u0448\u0453\u0430\u0441\u0434\u0444\u0433\u0445\u0458\u043a\u043b\u0447\u045c\u0437\u045f\u0446\u0432\u0431\u043d\u043c,./");
        add("mt", "Maltese", "qwertyuiop\u0121\u0127asdfghjkl;'zxcvbnm,./");
        add("mn", "Mongolian", "\u0444\u0446\u0443\u0436\u044d\u043d\u0433\u0448\u04af\u0437\u043a\u044a\u0439\u044b\u0431\u04e9\u0430\u0445\u0440\u043e\u043b\u0434\u043f\u044f\u0447\u0451\u0441\u043c\u0438\u0442\u044c\u0432\u044e");
        add("me", "Montenegrin", "qwertzuiop\u0161\u0111asdfghjkl\u010d\u0107yxcvbnm,.-");
        add("np", "Nepali", "\u091f\u094c\u0947\u0930\u0924\u092f\u0941\u093f\u094b\u092a\u0907\u090f\u093e\u0938\u0926\u0909\u0917\u0939\u091c\u0915\u0932;'\u0937\u0921\u091a\u0935\u092c\u0928\u092e,\u0964\u094d");
        add("no", "Norwegian", "qwertyuiop\u00e5]asdfghjkl\u00f8\u00e6zxcvbnm,.-");
        add("ir", "Persian", "\u0636\u0635\u062b\u0642\u0641\u063a\u0639\u0647\u062e\u062d\u062c\u0686\u0634\u0633\u06cc\u0628\u0644\u0627\u062a\u0646\u0645\u06a9\u06af\u0638\u0637\u0632\u0631\u0630\u062f\u067e\u0648./");
        add("pl", "Polish", "qwertyuiop[]asdfghjkl;'zxcvbnm,./");
        add("pt", "Portuguese", "qwertyuiop+]asdfghjkl\u00e7\u00bazxcvbnm,.-");
        add("br", "Portuguese (Brazil)", "qwertyuiop[[asdfghjkl\u00e7'zxcvbnm,.;");
        add("ro", "Romanian", "qwertyuiop[]asdfghjkl;'zxcvbnm,./");
        add("ru", "Russian", "\u0439\u0446\u0443\u043a\u0435\u043d\u0433\u0448\u0449\u0437\u0445\u044a\u0444\u044b\u0432\u0430\u043f\u0440\u043e\u043b\u0434\u0436\u044d\u044f\u0447\u0441\u043c\u0438\u0442\u044c\u0431\u044e.");
        add("rs", "Serbian", "\u0459\u045a\u0435\u0440\u0442\u0437\u0443\u0438\u043e\u043f\u0448\u0452\u0430\u0441\u0434\u0444\u0433\u0445\u0458\u043a\u043b\u0447\u045b\u0436\u045f\u0446\u0432\u0431\u043d\u043c,.-");
        add("sk", "Slovak", "qwertzuiop\u00fa\u00e4asdfghjkl\u00f4\u00a7yxcvbnm,.-");
        add("si", "Slovenian", "qwertzuiop\u0161\u0111asdfghjkl\u010d\u0107yxcvbnm,.-");
        add("es", "Spanish", "qwertyuiop[+asdfghjkl\u00f1'zxcvbnm,.-");
        add("latam", "Spanish (Latin America)", "qwertyuiop[+asdfghjkl\u00f1{zxcvbnm,.-");
        add("se", "Swedish", "qwertyuiop\u00e5]asdfghjkl\u00f6\u00e4zxcvbnm,.-");
        add("tj", "Tajik", "\u0439\u049b\u0443\u043a\u0435\u043d\u0433\u0448\u04b3\u0437\u0445\u044a\u0444\u04b7\u0432\u0430\u043f\u0440\u043e\u043b\u0434\u0436\u044d\u044f\u0447\u0441\u043c\u0438\u0442\u04e3\u0431\u044e.");
        add("th", "Thai", "\u0e46\u0e44\u0e33\u0e1e\u0e30\u0e31\u0e35\u0e23\u0e19\u0e22\u0e1a\u0e25\u0e1f\u0e2b\u0e01\u0e14\u0e40\u0e49\u0e48\u0e32\u0e2a\u0e27\u0e07\u0e1c\u0e1b\u0e41\u0e2d\u0e34\u0e37\u0e17\u0e21\u0e43\u0e1d");
        add("bw", "Tswana", "qwertyuiop[]asdfghjkl;'zxcvbnm,./");
        add("tm", "Turkmen", "\u00e4wertyuiop\u0148\u00f6asdfghjkl;'z\u00fc\u00e7\u00fdbnm,./");
        add("tr", "Turkish", "qwertyu\u0131op\u011f\u00fcasdfghjkl\u015fizxcvbnm\u00f6\u00e7.");
        add("ua", "Ukrainian", "\u0439\u0446\u0443\u043a\u0435\u043d\u0433\u0448\u0449\u0437\u0445\u0457\u0444\u0456\u0432\u0430\u043f\u0440\u043e\u043b\u0434\u0436\u0454\u044f\u0447\u0441\u043c\u0438\u0442\u044c\u0431\u044e.");
        add("uz", "Uzbek", "\u0439\u0446\u0443\u043a\u0435\u043d\u0433\u0448\u045e\u0437\u0445\u044a\u0444\u049b\u0432\u0430\u043f\u0440\u043e\u043b\u0434\u0436\u044d\u044f\u0447\u0441\u043c\u0438\u0442\u044c\u0431\u044e.");
        add("vn", "Vietnamese", "qwertyuiop\u01b0\u01a1asdfghjkl;'zxcvbnm,./");
        add("sn", "Wolof", "azertyuiop\u014b$qsdfghjklm\u00f1wxcvbn,;:!");
        add("in_bolnagri", "Hindi", "\u200c\u0935\u0947\u0930\u0924\u092f\u0941\u093f\u094b\u092a[]\u093e\u0938\u0926\u091f\u0917\u0939\u091c\u0915\u0932;'\u0936\u094d\u091a\u0921\u092c\u0928\u092e,./");
        add("in_guj", "Gujarati", "\u0acc\u0ac8\u0abe\u0ac0\u0ac2\u0aac\u0ab9\u0a97\u0aa6\u0a9c\u0aa1\u0abc\u0acb\u0ac7\u0acd\u0abf\u0ac1\u0aaa\u0ab0\u0a95\u0aa4\u0a9a\u0a9fz\u0a82\u0aae\u0aa8\u0ab5\u0ab2\u0ab8,.\u0aaf");
        add("in_kan", "Kannada", "\u0ccc\u0cc8\u0cbe\u0cc0\u0cc2\u0cac\u0cb9\u0c97\u0ca6\u0c9c\u0ca1\u0cbc\u0ccb\u0cc7\u0ccd\u0cbf\u0cc1\u0caa\u0cb0\u0c95\u0ca4\u0c9a\u0c9f\u0cc6\u0c82\u0cae\u0ca8\u0cb5\u0cb2\u0cb8,.\u0caf");
        add("in_mal", "Malayalam", "\u0d4c\u0d48\u0d3e\u0d40\u0d42\u0d2c\u0d39\u0d17\u0d26\u0d1c\u0d21\u200d\u0d4b\u0d47\u0d4d\u0d3f\u0d41\u0d2a\u0d30\u0d15\u0d24\u0d1a\u0d1f\u0d46\u0d02\u0d2e\u0d28\u0d35\u0d32\u0d38,.\u0d2f");
        add("in_tam", "Tamil", "\u0bcc\u0bc8\u0bbe\u0bc0\u0bc2y\u0bb9io\u0b9c[\u0b9e\u0bcb\u0bc7\u0bcd\u0bbf\u0bc1\u0baa\u0bb0\u0b95\u0ba4\u0b9a\u0b9f\u0bc6\u0b82\u0bae\u0ba8\u0bb5\u0bb2\u0bb8,.\u0baf");
        add("in_tel", "Telugu", "\u0c4c\u0c48\u0c3e\u0c40\u0c42\u0c2c\u0c39\u0c17\u0c26\u0c1c\u0c21\u0c1e\u0c4b\u0c47\u0c4d\u0c3f\u0c41\u0c2a\u0c30\u0c15\u0c24\u0c1a\u0c1f\u0c46\u0c02\u0c2e\u0c28\u0c35\u0c32\u0c38,.\u0c2f");
    }
    private LayoutDictionary() {}
    private static void add(String id,String name,String values) {
        if(values.length()!=KEYS.length()) throw new IllegalArgumentException("Invalid layout table: "+id+" ("+values.length()+")");
        LAYOUTS.put(id,new Layout(id,name,values));
    }
    public static Layout get(String id){return LAYOUTS.get(id);}
    public static List<Layout> all(){return LAYOUTS.values().stream().sorted(java.util.Comparator.comparing(Layout::name,String.CASE_INSENSITIVE_ORDER)).toList();}
    public static char translate(String layoutId,int glfwKey,char original) {
        Layout layout=get(layoutId); if(layout==null)return original;
        char mapped=layout.translate(glfwKey); if(mapped==0)return original;
        return Character.isUpperCase(original)?Character.toUpperCase(mapped):mapped;
    }
    private static char glfwToUsChar(int key) {
        if(key>=65&&key<=90)return (char)(key+32);
        return switch(key) {
            case 91 -> '['; case 93 -> ']'; case 59 -> ';'; case 39 -> '\'';
            case 44 -> ','; case 46 -> '.'; case 47 -> '/'; case 45 -> '-';
            case 61 -> '='; case 96 -> '`'; case 92 -> '\\';
            default -> 0;
        };
    }
}
