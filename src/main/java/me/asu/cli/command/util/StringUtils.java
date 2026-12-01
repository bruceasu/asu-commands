package me.asu.cli.command.util;

public class StringUtils {

    public static boolean isNotEmpty(CharSequence src) {
        return !isEmpty(src);
    }

    /**
     * 如果此字符串为 null 或者为空串（""），则返回 true
     *
     * @param cs 字符串
     * @return 如果此字符串为 null 或者为空，则返回 true
     */
    public static boolean isEmpty(CharSequence cs) {
        return null == cs || cs.length() == 0;
    }

    /**
     * 如果此字符串为 null 或者全为空白字符，则返回 true
     *
     * @param cs 字符串
     * @return 如果此字符串为 null 或者全为空白字符，则返回 true
     */
    public static boolean isBlank(CharSequence cs) {
        if (null == cs) {
            return true;
        }
        int length = cs.length();
        for (int i = 0; i < length; i++) {
            if (!(Character.isWhitespace(cs.charAt(i)))) {
                return false;
            }
        }
        return true;
    }

    public static boolean isNotBlank(CharSequence cs) {
        return !isBlank(cs);
    }
    public static String selectColumn(String line, int column, String delimiter) {
        if (isBlank(line)) {
            return "";
        }
        if (isEmpty(delimiter)) {
            return line;
        }
        String text = isBlank(delimiter) ? line : line.trim();
        String[] fields = text.split(delimiter, -1);
        int index = Math.max(0, Math.min(column, fields.length - 1));
        return fields[index];
    }
}
