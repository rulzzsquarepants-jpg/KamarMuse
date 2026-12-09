package id.fnatyx.musemulti;

import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/* JADX INFO: loaded from: classes.dex */
final class UsageParser {
    private static final String EXTRA_ANCHOR = "Additional tokens";
    private static final String NEVER_EXPIRES = "Never expires";
    private static final String RESET_ANCHOR = "Weekly limit resets on";
    private static final Pattern USAGE_HEADING = Pattern.compile("(?m)^[ \\t]*Usage[ \\t]*$");
    private static final Pattern PLAN_LINE = Pattern.compile("(?m)^[ \\t]*([A-Z][A-Za-z]*(?: [A-Z][A-Za-z]*){0,2}) plan(?![A-Za-z])");
    private static final Pattern PLAN_ANY = Pattern.compile("([A-Z][A-Za-z]*(?: [A-Z][A-Za-z]*){0,2}) plan(?![A-Za-z])");
    private static final Pattern PERCENT_USED = Pattern.compile("(\\d{1,3})\\s*%\\s*used");
    private static final Pattern TOKENS_LEFT = Pattern.compile("\\(\\s*([^)]+?)\\s+tokens left\\s*\\)");

    static final class Result {
        String expiry;
        String extra;
        String plan;
        String reset;
        String weekly;

        Result() {
        }

        boolean any() {
            return (this.plan == null && this.weekly == null && this.reset == null && this.extra == null && this.expiry == null) ? false : true;
        }

        boolean core() {
            return (this.plan == null && this.weekly == null) ? false : true;
        }
    }

    private UsageParser() {
    }

    static boolean hasUsageSignal(String str) {
        if (str == null) {
            return false;
        }
        String lowerCase = str.toLowerCase(Locale.US);
        if (lowerCase.contains("usage")) {
            return lowerCase.contains(" plan") || lowerCase.contains("weekly limit resets on") || lowerCase.contains("additional tokens") || lowerCase.contains("% used");
        }
        return false;
    }

    static Result parse(String str) {
        int iIndexOf;
        Result result = new Result();
        if (str == null || str.isEmpty()) {
            return result;
        }
        Matcher matcher = USAGE_HEADING.matcher(str);
        if (matcher.find()) {
            iIndexOf = matcher.start();
        } else {
            iIndexOf = str.indexOf("Usage");
            if (iIndexOf < 0) {
                iIndexOf = 0;
            }
        }
        String strSubstring = str.substring(iIndexOf);
        int iIndexOf2 = strSubstring.indexOf(EXTRA_ANCHOR);
        parseWeekly(strSubstring, parsePlan(strSubstring, iIndexOf2, result), iIndexOf2, result);
        parseReset(strSubstring, result);
        parseExtra(strSubstring, iIndexOf2, result);
        return result;
    }

    private static int parsePlan(String str, int i, Result result) {
        if (i < 0) {
            i = str.length();
        }
        Matcher matcher = PLAN_LINE.matcher(str);
        if (matcher.find() && matcher.start() < i) {
            result.plan = matcher.group(1).trim();
            return matcher.end();
        }
        Matcher matcher2 = PLAN_ANY.matcher(str);
        if (matcher2.find() && matcher2.start() < i) {
            result.plan = matcher2.group(1).trim();
            return matcher2.end();
        }
        return 0;
    }

    private static void parseWeekly(String str, int i, int i2, Result result) {
        if (i2 < 0) {
            i2 = str.length();
        }
        if (i > i2) {
            i = 0;
        }
        Matcher matcher = PERCENT_USED.matcher(str.substring(i, i2));
        if (matcher.find()) {
            result.weekly = matcher.group(1) + "%";
        }
    }

    private static void parseReset(String str, Result result) {
        int iIndexOf = str.indexOf(RESET_ANCHOR);
        if (iIndexOf < 0) {
            return;
        }
        int length = iIndexOf + RESET_ANCHOR.length();
        int iIndexOf2 = str.indexOf(10, length);
        if (iIndexOf2 < 0) {
            iIndexOf2 = str.length();
        }
        String strTrim = str.substring(length, iIndexOf2).trim();
        if (!strTrim.isEmpty()) {
            result.reset = strTrim;
        }
    }

    private static void parseExtra(String str, int i, Result result) {
        if (i < 0) {
            return;
        }
        String strSubstring = str.substring(i, Math.min(str.length(), i + 300));
        Matcher matcher = TOKENS_LEFT.matcher(strSubstring);
        if (matcher.find()) {
            String strTrim = matcher.group(1).trim();
            if (!strTrim.isEmpty()) {
                result.extra = strTrim;
            }
        }
        if (strSubstring.contains(NEVER_EXPIRES)) {
            result.expiry = NEVER_EXPIRES;
        }
    }
}
