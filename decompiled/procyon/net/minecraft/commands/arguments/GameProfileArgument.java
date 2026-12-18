// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.commands.arguments;

import java.util.Iterator;
import java.util.List;
import net.minecraft.server.level.ServerPlayer;
import java.util.ArrayList;
import com.mojang.brigadier.Message;
import net.minecraft.network.chat.Component;
import java.util.Arrays;
import net.minecraft.server.permissions.Permissions;
import net.minecraft.commands.SharedSuggestionProvider;
import com.mojang.brigadier.suggestion.Suggestions;
import java.util.concurrent.CompletableFuture;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.util.Optional;
import net.minecraft.commands.arguments.selector.EntitySelector;
import com.mojang.brigadier.ImmutableStringReader;
import java.util.Collections;
import java.util.function.Supplier;
import java.util.Objects;
import net.minecraft.commands.arguments.selector.EntitySelectorParser;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.server.players.NameAndId;
import net.minecraft.commands.CommandSourceStack;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import java.util.Collection;
import com.mojang.brigadier.arguments.ArgumentType;

public class GameProfileArgument implements ArgumentType<Result>
{
    private static final Collection<String> EXAMPLES;
    public static final SimpleCommandExceptionType ERROR_UNKNOWN_PLAYER;
    
    public static Collection<NameAndId> getGameProfiles(final CommandContext<CommandSourceStack> context, final String name) throws CommandSyntaxException {
        return context.getArgument(name, Result.class).getNames(context.getSource());
    }
    
    public static GameProfileArgument gameProfile() {
        return new GameProfileArgument();
    }
    
    @Override
    public <S> Result parse(final StringReader reader, final S suggestionProvider) throws CommandSyntaxException {
        return parse(reader, EntitySelectorParser.allowSelectors(suggestionProvider));
    }
    
    @Override
    public Result parse(final StringReader reader) throws CommandSyntaxException {
        return parse(reader, true);
    }
    
    private static Result parse(final StringReader reader, final boolean allowSelectors) throws CommandSyntaxException {
        if (!reader.canRead() || reader.peek() != '@') {
            final int cursor = reader.getCursor();
            while (reader.canRead() && reader.peek() != ' ') {
                reader.skip();
            }
            final String sub = reader.getString().substring(cursor, reader.getCursor());
            return source -> {
                final Optional<NameAndId> value;
                final Optional<NameAndId> optional = value = source.getServer().services().nameToIdCache().get(sub);
                final SimpleCommandExceptionType error_UNKNOWN_PLAYER = GameProfileArgument.ERROR_UNKNOWN_PLAYER;
                Objects.requireNonNull(error_UNKNOWN_PLAYER);
                return (Collection<NameAndId>)Collections.singleton((Object)value.orElseThrow((Supplier<? extends Throwable>)error_UNKNOWN_PLAYER::create));
            };
        }
        final EntitySelectorParser entitySelectorParser = new EntitySelectorParser(reader, allowSelectors);
        final EntitySelector entitySelector = entitySelectorParser.parse();
        if (entitySelector.includesEntities()) {
            throw EntityArgument.ERROR_ONLY_PLAYERS_ALLOWED.createWithContext(reader);
        }
        return new SelectorResult(entitySelector);
    }
    
    @Override
    public <S> CompletableFuture<Suggestions> listSuggestions(final CommandContext<S> context, final SuggestionsBuilder builder) {
        final S source = context.getSource();
        if (source instanceof final SharedSuggestionProvider sharedSuggestionProvider) {
            final StringReader stringReader = new StringReader(builder.getInput());
            stringReader.setCursor(builder.getStart());
            final EntitySelectorParser entitySelectorParser = new EntitySelectorParser(stringReader, sharedSuggestionProvider.permissions().hasPermission(Permissions.COMMANDS_ENTITY_SELECTORS));
            try {
                entitySelectorParser.parse();
            }
            catch (final CommandSyntaxException ex) {}
            return entitySelectorParser.fillSuggestions(builder, suggestionsBuilder -> SharedSuggestionProvider.suggest(sharedSuggestionProvider.getOnlinePlayerNames(), suggestionsBuilder));
        }
        return Suggestions.empty();
    }
    
    @Override
    public Collection<String> getExamples() {
        return GameProfileArgument.EXAMPLES;
    }
    
    static {
        EXAMPLES = Arrays.asList("Player", "0123", "dd12be42-52a9-4a91-a8a1-11c01849e498", "@e");
        ERROR_UNKNOWN_PLAYER = new SimpleCommandExceptionType(Component.translatable("argument.player.unknown"));
    }
    
    public static class SelectorResult implements Result
    {
        private final EntitySelector selector;
        
        public SelectorResult(final EntitySelector selector) {
            this.selector = selector;
        }
        
        @Override
        public Collection<NameAndId> getNames(final CommandSourceStack source) throws CommandSyntaxException {
            final List<ServerPlayer> list = this.selector.findPlayers(source);
            if (list.isEmpty()) {
                throw EntityArgument.NO_PLAYERS_FOUND.create();
            }
            final List<NameAndId> list2 = new ArrayList<NameAndId>();
            for (final ServerPlayer serverPlayer : list) {
                list2.add(serverPlayer.nameAndId());
            }
            return list2;
        }
    }
    
    @FunctionalInterface
    public interface Result
    {
        Collection<NameAndId> getNames(final CommandSourceStack p0) throws CommandSyntaxException;
    }
}
