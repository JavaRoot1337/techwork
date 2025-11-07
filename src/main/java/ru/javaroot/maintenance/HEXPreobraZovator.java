package ru.javaroot.maintenance;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;

/**
 * Класс для обработки стандартных цветов Minecraft и HEX-цветов
 * Поддерживает как стандартные цвета Minecraft (например, &a, &c и т.д.), так и HEX-цвета в форматах &#RRGGBB и #RRGGBB
 */
public class HEXPreobraZovator {
    
    // Компилируем паттерн для поиска HEX-цветов в строках
    private static final Pattern HEX_PATTERN = Pattern.compile("(&#|&#x|#)([0-9a-fA-F]{6})");

    /**
     * Обрабатывает строку с цветовыми кодами Minecraft и возвращает Adventure Component
     * Поддерживает форматы: &a, &c, &#RRGGBB, #RRGGBB
     * 
     * @param input Входная строка с цветовыми кодами
     * @return Adventure Component с корректно обработанными цветами
     */
    public static Component parse(String input) {
        if (input == null || input.isEmpty()) {
            return Component.empty();
        }
        
        // Используем LegacyComponentSerializer для обработки амперсандов и секций
        return LegacyComponentSerializer.legacyAmpersand().deserialize(input);
    }
    
    /**
     * Преобразует строку с цветовыми кодами в Adventure Component
     * Поддерживает форматы: &a, &c, &#RRGGBB, #RRGGBB
     *
     * @param input Входная строка
     * @return Компонент с обработанными цветами
     */
    public static Component process(String input) {
        return parse(input);
    }
    
    /**
     * Конвертирует строку с HEX-цветами в Adventure Component
     * Поддерживает форматы: &#RRGGBB, #RRGGBB
     *
     * @param input Входная строка с HEX-цветами
     * @return Adventure Component с обработанными HEX-цветами
     */
    public static Component processHex(String input) {
        if (input == null || input.isEmpty()) {
            return Component.empty();
        }
        
        // Преобразуем &#RRGGBB и #RRGGBB в <#RRGGBB> формат, который понимает MiniMessage
        String convertedInput = convertHexToMiniMessage(input);
        return MiniMessage.miniMessage().deserialize(convertedInput);
    }
    
    /**
     * Конвертирует строку с цветовыми кодами в формат Legacy (с амперсандами)
     *
     * @param component Входной Adventure Component
     * @return Строка с цветовыми кодами в формате Legacy
     */
    public static String convertToLegacy(Component component) {
        if (component == null) {
            return "";
        }
        return LegacyComponentSerializer.legacyAmpersand().serialize(component);
    }
    
    /**
     * Конвертирует строку с цветовыми кодами в формат Legacy (с секцией)
     *
     * @param component Входной Adventure Component
     * @return Строка с цветовыми кодами в формате Legacy со знаком секции
     */
    public static String convertToLegacySection(Component component) {
        if (component == null) {
            return "";
        }
        return LegacyComponentSerializer.legacySection().serialize(component);
    }
    
    /**
     * Конвертирует строку с цветовыми кодами в формат MiniMessage
     *
     * @param component Входной Adventure Component
     * @return Строка с цветовыми кодами в формате MiniMessage
     */
    public static String convertToMiniMessage(Component component) {
        if (component == null) {
            return "";
        }
        return MiniMessage.miniMessage().serialize(component);
    }
    
    /**
     * Конвертирует HEX-цвета в формате &#RRGGBB или #RRGGBB в MiniMessage формат <#RRGGBB>
     *
     * @param input Входная строка с HEX-цветами
     * @return Строка с HEX-цветами в формате MiniMessage
     */
    private static String convertHexToMiniMessage(String input) {
        if (input == null) {
            return null;
        }
        
        Matcher matcher = HEX_PATTERN.matcher(input);
        StringBuffer result = new StringBuffer();
        
        while (matcher.find()) {
            String prefix = matcher.group(1); // &#, &#x или #
            String hexColor = matcher.group(2); // RRGGBB
            String replacement = "<#" + hexColor + ">";
            matcher.appendReplacement(result, replacement);
        }
        matcher.appendTail(result);
        
        return result.toString();
    }
    
    /**
     * Компилирует паттерн для поиска HEX-цветов в строках
     *
     * @return Скомпилированный паттерн для поиска HEX-цветов
     */
    public static Pattern getHexPattern() {
        return HEX_PATTERN;
    }
}