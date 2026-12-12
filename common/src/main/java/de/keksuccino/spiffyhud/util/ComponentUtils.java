package de.keksuccino.spiffyhud.util;

import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import de.keksuccino.fancymenu.customization.placeholder.PlaceholderParser;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import java.util.Arrays;
import java.util.Objects;
import java.util.Optional;

public class ComponentUtils {

    private static final Logger LOGGER = LogManager.getLogger();

    /** The legacy colors, in the same order as their RGB values in {@link #LEGACY_COLOR_VALUES}. */
    private static final ChatFormatting[] LEGACY_COLORS = Arrays.stream(ChatFormatting.values()).filter(formatting -> TextColor.fromLegacyFormat(formatting) != null).toArray(ChatFormatting[]::new);
    private static final int[] LEGACY_COLOR_VALUES = Arrays.stream(LEGACY_COLORS).mapToInt(formatting -> Objects.requireNonNull(TextColor.fromLegacyFormat(formatting)).getValue()).toArray();

    public static @NotNull Component fromJsonOrPlainText(@NotNull String serializedComponentOrPlainText) {
        serializedComponentOrPlainText = PlaceholderParser.replacePlaceholders(serializedComponentOrPlainText);
        if (!serializedComponentOrPlainText.startsWith("{") && !serializedComponentOrPlainText.startsWith("[")) {
            return Component.literal(serializedComponentOrPlainText);
        } else {
            try {
                Component c = deserializeComponentFromJson(serializedComponentOrPlainText);
                if (c != null) {
                    return c;
                }
            } catch (Exception var2) {
            }
            return Component.literal(serializedComponentOrPlainText);
        }
    }

    private static @Nullable MutableComponent deserializeComponentFromJson(@NotNull String json) {
        try {
            JsonElement jsonElement = JsonParser.parseString(json);
            return jsonElement == null ? null : deserializeComponent(jsonElement);
        } catch (Exception ex) {
            LOGGER.error("[SPIFFY HUD] Failed to deserialize Component!", ex);
            return null;
        }
    }

    private static MutableComponent deserializeComponent(JsonElement jsonElement) {
        Object var2 = ComponentSerialization.CODEC.parse(JsonOps.INSTANCE, jsonElement).getOrThrow();
        if (var2 instanceof MutableComponent m) {
            return m;
        } else {
            throw new IllegalStateException("Deserialized component was not a MutableComponent!");
        }
    }

    @NotNull
    public static String toJson(@NotNull Component component) {
        return ComponentSerialization.CODEC.encodeStart(JsonOps.INSTANCE, component).getOrThrow(JsonParseException::new).toString();
    }

    /**
     * Returns the component as JSON if {@code asJson} is true, otherwise as text with legacy formatting codes (see {@link #toLegacyText(Component)}).<br>
     * Placeholders that return components use this, because only some text fields can read JSON components (like the one of the Single-Line Text element),
     * while others show the JSON as it is (like the Markdown text of FancyMenu's Text element).
     */
    @NotNull
    public static String toJsonOrLegacyText(@NotNull Component component, boolean asJson) {
        return asJson ? toJson(component) : toLegacyText(component);
    }

    /**
     * Converts the component to text with legacy formatting codes ({@code §}), which all text fields render, including the ones that can't read JSON components.<br>
     * Translatable parts get translated to the current language. Colors without a legacy code get the closest legacy color.
     * Formatting without a legacy code (like fonts and click or hover events) gets lost.<br>
     * Text with formatting ends with a reset code, so its formatting doesn't continue in the text that follows it.
     */
    @NotNull
    public static String toLegacyText(@NotNull Component component) {
        StringBuilder text = new StringBuilder();
        // An array, because the visitor lambda can't change local variables
        String[] lastFormatting = {""};
        component.visitUnbounded((style, content) -> {
            if (content.isEmpty()) return Optional.empty();
            String formatting = getLegacyFormatting(style);
            if (!formatting.equals(lastFormatting[0])) {
                // A part can have less formatting than the part before it (like no color), which only a reset code can remove
                if (!lastFormatting[0].isEmpty()) text.append(ChatFormatting.RESET);
                text.append(formatting);
                lastFormatting[0] = formatting;
            }
            text.append(content);
            return Optional.empty();
        }, Style.EMPTY);
        if (!lastFormatting[0].isEmpty()) text.append(ChatFormatting.RESET);
        return text.toString();
    }

    /**
     * Returns the legacy formatting codes of the style.<br>
     * The color code has to come first, because color codes remove the decorations before them (like bold).
     */
    @NotNull
    private static String getLegacyFormatting(@NotNull Style style) {
        StringBuilder formatting = new StringBuilder();
        TextColor color = style.getColor();
        if (color != null) formatting.append(getClosestLegacyColor(color.getValue()));
        if (style.isObfuscated()) formatting.append(ChatFormatting.OBFUSCATED);
        if (style.isBold()) formatting.append(ChatFormatting.BOLD);
        if (style.isStrikethrough()) formatting.append(ChatFormatting.STRIKETHROUGH);
        if (style.isUnderlined()) formatting.append(ChatFormatting.UNDERLINE);
        if (style.isItalic()) formatting.append(ChatFormatting.ITALIC);
        return formatting.toString();
    }

    @NotNull
    private static ChatFormatting getClosestLegacyColor(int rgb) {
        ChatFormatting closestColor = ChatFormatting.WHITE;
        int closestDistance = Integer.MAX_VALUE;
        for (int i = 0; i < LEGACY_COLORS.length; i++) {
            int legacyRgb = LEGACY_COLOR_VALUES[i];
            int red = ((rgb >> 16) & 0xFF) - ((legacyRgb >> 16) & 0xFF);
            int green = ((rgb >> 8) & 0xFF) - ((legacyRgb >> 8) & 0xFF);
            int blue = (rgb & 0xFF) - (legacyRgb & 0xFF);
            int distance = (red * red) + (green * green) + (blue * blue);
            if (distance == 0) return LEGACY_COLORS[i];
            if (distance < closestDistance) {
                closestColor = LEGACY_COLORS[i];
                closestDistance = distance;
            }
        }
        return closestColor;
    }

}
