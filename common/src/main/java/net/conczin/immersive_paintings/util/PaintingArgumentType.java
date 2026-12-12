package net.conczin.immersive_paintings.util;

import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import net.conczin.immersive_paintings.Painting;
import net.conczin.immersive_paintings.ServerPaintingManager;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.arguments.StringArgument;
import net.minecraft.commands.suggestions.SuggestionContext;
import net.minecraft.commands.suggestions.SuggestionProviders;
import net.minecraft.network.chat.Component;

import java.util.List;

/**
 * Quasar MC 26.4 port: 26.4 only accepts vanilla's serializable argument types, so the painting author is a plain
 * word argument with server-side suggestions (the old custom ArgumentType + ArgumentTypeInfo registration is gone).
 */
public class PaintingArgumentType {
    public static final DynamicCommandExceptionType ERROR_INVALID_PLAYER = new DynamicCommandExceptionType(p -> Component.translatable("immersive_paintings.command.error.no_player", p));

    public static final SuggestionProvider<CommandSourceStack> SUGGEST_AUTHORS = SuggestionProviders.serverOnly((server, context, builder) -> {
        List<String> authors = ServerPaintingManager.getCustomPaintings(server).values().stream()
                .filter(p -> !p.is(Painting.Type.DATAPACK))
                .map(Painting::author)
                .distinct()
                .toList();
        return SuggestionContext.suggest(authors, builder);
    });

    public static ArgumentType<String> single() {
        return StringArgument.word();
    }

    public static String getAuthor(CommandContext<CommandSourceStack> context, String name) {
        return StringArgument.getString(context, name);
    }
}
