package com.example.usercrud;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Hand-rolled JSON encoder/decoder for {@code List<User>}; not a
 * general-purpose JSON library.
 *
 * <p>{@link #fromJson} matches each user as a flat {@code {...}} block and
 * does not support {@code {} } characters inside string values (e.g. a name
 * containing a literal brace will break block matching).
 */
public class JsonUtil {

    private static final Pattern OBJECT_PATTERN = Pattern.compile("\\{[^{}]*\\}");

    private JsonUtil() {
    }

    public static String toJson(List<User> users) {
        StringBuilder sb = new StringBuilder();
        sb.append("[\n");
        for (int i = 0; i < users.size(); i++) {
            User u = users.get(i);
            sb.append("  {\n");
            sb.append("    \"id\": ").append(u.getId()).append(",\n");
            sb.append("    \"name\": \"").append(escape(u.getName())).append("\",\n");
            sb.append("    \"email\": \"").append(escape(u.getEmail())).append("\",\n");
            sb.append("    \"age\": ").append(u.getAge()).append("\n");
            sb.append("  }");
            if (i < users.size() - 1) {
                sb.append(",");
            }
            sb.append("\n");
        }
        sb.append("]");
        return sb.toString();
    }

    public static List<User> fromJson(String json) {
        List<User> users = new ArrayList<>();
        if (json == null || json.isBlank()) {
            return users;
        }
        Matcher matcher = OBJECT_PATTERN.matcher(json);
        while (matcher.find()) {
            String block = matcher.group();
            int id = Integer.parseInt(extract(block, "id", false));
            String name = extract(block, "name", true);
            String email = extract(block, "email", true);
            int age = Integer.parseInt(extract(block, "age", false));
            users.add(new User(id, name, email, age));
        }
        return users;
    }

    private static String escape(String value) {
        if (value == null) {
            return "";
        }
        return value.replace("\\", "\\\\").replace("\"", "\\\"");
    }

    private static String extract(String block, String key, boolean isString) {
        String pattern = isString
                ? "\"" + key + "\"\\s*:\\s*\"((?:[^\"\\\\]|\\\\.)*)\""
                : "\"" + key + "\"\\s*:\\s*(-?\\d+)";
        Matcher m = Pattern.compile(pattern).matcher(block);
        if (m.find()) {
            return isString ? unescape(m.group(1)) : m.group(1);
        }
        return isString ? "" : "0";
    }

    private static String unescape(String value) {
        StringBuilder sb = new StringBuilder();
        int i = 0;
        while (i < value.length()) {
            char c = value.charAt(i);
            boolean isEscape = c == '\\' && i + 1 < value.length();
            sb.append(isEscape ? value.charAt(i + 1) : c);
            i += isEscape ? 2 : 1;
        }
        return sb.toString();
    }
}
