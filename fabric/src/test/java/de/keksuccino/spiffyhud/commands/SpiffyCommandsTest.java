package de.keksuccino.spiffyhud.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.tree.ArgumentCommandNode;
import com.mojang.brigadier.tree.CommandNode;
import net.minecraft.SharedConstants;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.ParseBox;
import net.minecraft.commands.SuggestionBox;
import net.minecraft.commands.suggestions.AskServer;
import net.minecraft.commands.suggestions.CustomSuggestion;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SpiffyCommandsTest {

    @BeforeAll
    static void bootstrapMinecraft() {
        // Converting command trees reads the built-in registries
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    @Test
    void commandTreeConvertsToTheTreesMinecraftBuildsWhenLoadingAWorld() {
        CommandDispatcher<CommandSourceStack> dispatcher = registerCommands();
        // Minecraft converts all server commands when it builds the command list, and throws for nodes it can't convert,
        // like Brigadier's own argument types or plain suggestion lambdas
        assertDoesNotThrow(() -> SuggestionBox.fromFullTree(dispatcher));
        assertDoesNotThrow(() -> ParseBox.fromFullTree(dispatcher));
    }

    @Test
    void markerGroupSuggestionsGetRequestedFromTheServer() {
        CommandDispatcher<CommandSourceStack> dispatcher = registerCommands();
        for (String operation : new String[] { "add", "edit", "remove", "clear" }) {
            CommandNode<CommandSourceStack> silence = dispatcher.getRoot().getChild("spiffymarker").getChild(operation).getChild("silence_command_chat_output");
            ArgumentCommandNode<CommandSourceStack, ?> target = (ArgumentCommandNode<CommandSourceStack, ?>) silence.getChild("target_element");
            assertNotNull(target.getCustomSuggestions(), operation);
            // Only the server knows the cached marker groups of a player
            assertSame(AskServer.INSTANCE, CustomSuggestion.unwrapOrThrow(target.getCustomSuggestions()).serializable(), operation);
        }
    }

    private static CommandDispatcher<CommandSourceStack> registerCommands() {
        CommandDispatcher<CommandSourceStack> dispatcher = new CommandDispatcher<>();
        SpiffyCommands.registerAll(dispatcher);
        assertNotNull(dispatcher.getRoot().getChild("spiffymarker"));
        return dispatcher;
    }

}
