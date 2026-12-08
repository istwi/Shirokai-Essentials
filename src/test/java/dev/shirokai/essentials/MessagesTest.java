package dev.shirokai.essentials;

import dev.shirokai.essentials.config.Settings;
import net.minecraft.text.TextColor;
import net.minecraft.util.Formatting;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MessagesTest {
    @Test
    void rendersLegacyPrefixInWhiteWithoutStylingTheBody() {
        Settings settings = new Settings();
        settings.messages = new Settings.Messages();
        settings.messages.prefix = "✦ SHIROKAI ";
        var message = new Messages(() -> settings).text("ok");

        assertEquals("✦ ZORYKAI Concluído.", message.getString());
        var parts = message.getSiblings();
        assertEquals(TextColor.fromFormatting(Formatting.WHITE), parts.get(0).getStyle().getColor());
        assertFalse(parts.get(0).getStyle().isBold());
        assertEquals(TextColor.fromFormatting(Formatting.WHITE), parts.get(1).getStyle().getColor());
        assertTrue(parts.get(1).getStyle().isBold());
        assertEquals(TextColor.fromFormatting(Formatting.GRAY), parts.get(2).getStyle().getColor());
        assertFalse(parts.get(2).getStyle().isBold());
    }

    @Test
    void respectsCustomAndEmptyPrefixes() {
        Settings settings = new Settings();
        settings.messages = new Settings.Messages();
        Messages messages = new Messages(() -> settings);
        settings.messages.prefix = "Equipe ";
        assertEquals("Equipe Concluído.", messages.text("ok").getString());
        settings.messages.prefix = "";
        assertEquals("Concluído.", messages.text("ok").getString());
    }
}
