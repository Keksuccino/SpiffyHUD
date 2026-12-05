package de.keksuccino.spiffyhud.util;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import net.minecraft.util.StringDecomposer;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.junit.jupiter.api.Test;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ComponentUtilsTest {

    @Test
    void itemNameBecomesFormattedTextInsteadOfJson() {
        // Built the same way the Slot Item Display Name placeholder builds item names
        MutableComponent name = Component.empty().append(Component.literal("Diamond Pickaxe")).withStyle(ChatFormatting.AQUA);
        assertEquals("§bDiamond Pickaxe§r", ComponentUtils.toJsonOrLegacyText(name, false));
    }

    @Test
    void translatablePartsGetTranslated() {
        MutableComponent name = Component.empty().append(Component.translatable("item.minecraft.diamond_pickaxe")).withStyle(ChatFormatting.WHITE);
        assertEquals("§fDiamond Pickaxe§r", ComponentUtils.toLegacyText(name));
    }

    @Test
    void textWithoutFormattingGetsNoCodes() {
        assertEquals("Plain message", ComponentUtils.toLegacyText(Component.literal("Plain message")));
        assertEquals("", ComponentUtils.toLegacyText(Component.empty()));
    }

    @Test
    void colorComesBeforeDecorations() {
        // Minecraft removes the decorations in front of a color code, so the color has to come first
        MutableComponent text = Component.literal("Boss").withStyle(ChatFormatting.ITALIC, ChatFormatting.RED, ChatFormatting.BOLD);
        String legacyText = ComponentUtils.toLegacyText(text);
        assertEquals("§c§l§oBoss§r", legacyText);
        assertRendersLike(text, legacyText);
    }

    @Test
    void everyPartKeepsItsOwnFormatting() {
        MutableComponent gold = Component.literal("Gold ").withStyle(ChatFormatting.GOLD).append(Component.literal("bold").withStyle(ChatFormatting.BOLD));
        MutableComponent struck = Component.literal(" struck").withStyle(ChatFormatting.STRIKETHROUGH, ChatFormatting.UNDERLINE, ChatFormatting.OBFUSCATED);
        MutableComponent message = Component.empty().append(gold).append(Component.literal(" plain")).append(struck);
        String legacyText = ComponentUtils.toLegacyText(message);
        assertEquals("§6Gold §r§6§lbold§r plain§k§m§n struck§r", legacyText);
        assertRendersLike(message, legacyText);
    }

    @Test
    void formattingDoesNotContinueInFollowingText() {
        String text = ComponentUtils.toLegacyText(Component.literal("Name").withStyle(ChatFormatting.YELLOW, ChatFormatting.BOLD)) + " after";
        List<RenderedCharacter> rendered = getRenderedCharacters(text);
        assertEquals(new RenderedCharacter('e', TextColor.fromLegacyFormat(ChatFormatting.YELLOW), true, false, false, false, false), rendered.get(3));
        assertEquals(new RenderedCharacter(' ', null, false, false, false, false, false), rendered.get(4));
    }

    @Test
    void rgbColorsGetTheClosestLegacyColor() {
        assertEquals("§6Orange§r", ComponentUtils.toLegacyText(Component.literal("Orange").withStyle(style -> style.withColor(TextColor.fromRgb(0xFFA500)))));
        assertEquals("§0Almost Black§r", ComponentUtils.toLegacyText(Component.literal("Almost Black").withStyle(style -> style.withColor(TextColor.fromRgb(0x101010)))));
        assertEquals("§aGreen§r", ComponentUtils.toLegacyText(Component.literal("Green").withStyle(style -> style.withColor(TextColor.fromRgb(0x55FF55)))));
    }

    /**
     * Checks that Minecraft renders every character of the legacy text with the same formatting as the same character of the component.
     */
    private static void assertRendersLike(@NotNull FormattedText component, @NotNull String legacyText) {
        List<RenderedCharacter> expected = new ArrayList<>();
        StringDecomposer.iterateFormatted(component, Style.EMPTY, (position, style, codepoint) -> expected.add(RenderedCharacter.of(style, codepoint)));
        assertEquals(expected, getRenderedCharacters(legacyText));
    }

    @NotNull
    private static List<RenderedCharacter> getRenderedCharacters(@NotNull String legacyText) {
        List<RenderedCharacter> rendered = new ArrayList<>();
        StringDecomposer.iterateFormatted(legacyText, Style.EMPTY, (position, style, codepoint) -> rendered.add(RenderedCharacter.of(style, codepoint)));
        return rendered;
    }

    private record RenderedCharacter(int codepoint, @Nullable TextColor color, boolean bold, boolean italic, boolean underlined, boolean strikethrough, boolean obfuscated) {

        @NotNull
        static RenderedCharacter of(@NotNull Style style, int codepoint) {
            return new RenderedCharacter(codepoint, style.getColor(), style.isBold(), style.isItalic(), style.isUnderlined(), style.isStrikethrough(), style.isObfuscated());
        }

    }

}
