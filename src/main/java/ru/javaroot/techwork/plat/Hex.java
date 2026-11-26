package ru.javaroot.techwork.plat;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class Hex {
    private static final Pattern BARE_HEX = Pattern.compile("(?<!&)&([0-9a-fA-F]{6})");
    private static final LegacyComponentSerializer SERIALIZER = LegacyComponentSerializer.builder()
            .character('&')
            .hexColors()
            .useUnusualXRepeatedCharacterHexFormat()
            .build();

    private Hex() {
    }

    public static Component parse(String raw) {
        if (raw == null || raw.isEmpty()) return Component.empty();
        return SERIALIZER.deserialize(normalizeBareHex(raw));
    }

    public static Component parse(String raw, String key, String val) {
        if (raw == null || raw.isEmpty()) return Component.empty();
        return parse(raw.replace(key, val));
    }

    private static String normalizeBareHex(String raw) {
        Matcher m = BARE_HEX.matcher(raw);
        if (!m.find()) return raw;
        StringBuilder sb = new StringBuilder(raw.length() + 8);
        do {
            m.appendReplacement(sb, "&#" + m.group(1));
        } while (m.find());
        m.appendTail(sb);
        return sb.toString();
    }
}
