// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.commands.arguments;

import net.minecraft.commands.CommandBuildContext;
import com.google.gson.JsonObject;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.commands.synchronization.ArgumentTypeInfo;
import com.mojang.brigadier.Message;
import net.minecraft.network.chat.Component;
import java.util.Arrays;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.server.permissions.Permissions;
import java.util.concurrent.CompletableFuture;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.MinecraftServer;
import net.minecraft.commands.arguments.selector.EntitySelector;
import java.util.ArrayList;
import java.util.UUID;
import com.mojang.brigadier.ImmutableStringReader;
import net.minecraft.commands.arguments.selector.EntitySelectorParser;
import com.mojang.brigadier.StringReader;
import net.minecraft.server.ServerScoreboard;
import java.util.function.Supplier;
import java.util.Objects;
import java.util.Collections;
import java.util.List;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.world.scores.ScoreHolder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import java.util.Collection;
import net.minecraft.commands.CommandSourceStack;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.mojang.brigadier.arguments.ArgumentType;

public class ScoreHolderArgument implements ArgumentType<Result>
{
    public static final SuggestionProvider<CommandSourceStack> SUGGEST_SCORE_HOLDERS;
    private static final Collection<String> EXAMPLES;
    private static final SimpleCommandExceptionType ERROR_NO_RESULTS;
    final boolean multiple;
    
    public ScoreHolderArgument(final boolean multiple) {
        this.multiple = multiple;
    }
    
    public static ScoreHolder getName(final CommandContext<CommandSourceStack> context, final String name) throws CommandSyntaxException {
        return getNames(context, name).get(0);
    }
    
    public static List<ScoreHolder> getNames(final CommandContext<CommandSourceStack> context, final String name) throws CommandSyntaxException {
        return getNames(context, name, Collections::emptyList);
    }
    
    public static List<ScoreHolder> getNamesWithDefaultWildcard(final CommandContext<CommandSourceStack> context, final String name) throws CommandSyntaxException {
        final ServerScoreboard scoreboard = context.getSource().getServer().getScoreboard();
        Objects.requireNonNull(scoreboard);
        return getNames(context, name, (Supplier<List<ScoreHolder>>)scoreboard::getTrackedPlayers);
    }
    
    public static List<ScoreHolder> getNames(final CommandContext<CommandSourceStack> context, final String name, final Supplier<List<ScoreHolder>> objectives) throws CommandSyntaxException {
        final List<ScoreHolder> names = context.getArgument(name, Result.class).getNames(context.getSource(), objectives);
        if (names.isEmpty()) {
            throw EntityArgument.NO_ENTITIES_FOUND.create();
        }
        return names;
    }
    
    public static ScoreHolderArgument scoreHolder() {
        return new ScoreHolderArgument(false);
    }
    
    public static ScoreHolderArgument scoreHolders() {
        return new ScoreHolderArgument(true);
    }
    
    @Override
    public Result parse(final StringReader reader) throws CommandSyntaxException {
        return this.parse(reader, true);
    }
    
    @Override
    public <S> Result parse(final StringReader reader, final S suggestionProvider) throws CommandSyntaxException {
        return this.parse(reader, EntitySelectorParser.allowSelectors(suggestionProvider));
    }
    
    private Result parse(final StringReader reader, final boolean allowSelectors) throws CommandSyntaxException {
        if (reader.canRead() && reader.peek() == '@') {
            final EntitySelectorParser entitySelectorParser = new EntitySelectorParser(reader, allowSelectors);
            final EntitySelector entitySelector = entitySelectorParser.parse();
            if (!this.multiple && entitySelector.getMaxResults() > 1) {
                throw EntityArgument.ERROR_NOT_SINGLE_ENTITY.createWithContext(reader);
            }
            return new SelectorResult(entitySelector);
        }
        else {
            final int cursor = reader.getCursor();
            while (reader.canRead() && reader.peek() != ' ') {
                reader.skip();
            }
            final String sub = reader.getString().substring(cursor, reader.getCursor());
            if (sub.equals("*")) {
                return (source, objectives) -> {
                    final List<ScoreHolder> collection = objectives.get();
                    if (collection.isEmpty()) {
                        throw ScoreHolderArgument.ERROR_NO_RESULTS.create();
                    }
                    else {
                        return collection;
                    }
                };
            }
            final List<ScoreHolder> list = List.of(ScoreHolder.forNameOnly(sub));
            if (sub.startsWith("#")) {
                return (source, objectives) -> list;
            }
            try {
                final UUID uuid = UUID.fromString(sub);
                return (source, objectives) -> {
                    final MinecraftServer server = source.getServer();
                    ScoreHolder scoreHolder = null;
                    List<ScoreHolder> list2 = null;
                    final ServerLevel[] levelsArray = server.levelsArray;
                    int i = 0;
                    for (int length = levelsArray.length; i < length; ++i) {
                        final ServerLevel serverLevel = levelsArray[i];
                        final Entity entity = serverLevel.getEntity(uuid);
                        if (entity != null) {
                            if (scoreHolder == null) {
                                scoreHolder = entity;
                            }
                            else {
                                if (list2 == null) {
                                    list2 = new ArrayList<ScoreHolder>();
                                    list2.add(scoreHolder);
                                }
                                list2.add(entity);
                            }
                        }
                    }
                    if (list2 != null) {
                        return list2;
                    }
                    else {
                        return (scoreHolder != null) ? List.of(scoreHolder) : list;
                    }
                };
            }
            catch (final IllegalArgumentException var7) {
                return (source, objectives) -> {
                    final MinecraftServer server2 = source.getServer();
                    final ServerPlayer playerByName = server2.getPlayerList().getPlayerByName(sub);
                    return (List<ScoreHolder>)((playerByName != null) ? List.of(playerByName) : list);
                };
            }
        }
    }
    
    @Override
    public Collection<String> getExamples() {
        return ScoreHolderArgument.EXAMPLES;
    }
    
    static {
        SUGGEST_SCORE_HOLDERS = ((context, builder) -> {
            final StringReader stringReader = new StringReader(builder.getInput());
            stringReader.setCursor(builder.getStart());
            final EntitySelectorParser entitySelectorParser = new EntitySelectorParser(stringReader, context.getSource().permissions().hasPermission(Permissions.COMMANDS_ENTITY_SELECTORS));
            try {
                entitySelectorParser.parse();
            }
            catch (final CommandSyntaxException ex) {}
            return entitySelectorParser.fillSuggestions(builder, offsetBuilder -> SharedSuggestionProvider.suggest(context.getSource().getOnlinePlayerNames(), offsetBuilder));
        });
        EXAMPLES = Arrays.asList("Player", "0123", "*", "@e");
        ERROR_NO_RESULTS = new SimpleCommandExceptionType(Component.translatable("argument.scoreHolder.empty"));
    }
    
    public static class Info implements ArgumentTypeInfo<ScoreHolderArgument, Template>
    {
        private static final byte FLAG_MULTIPLE = 1;
        
        @Override
        public void serializeToNetwork(final Template template, final FriendlyByteBuf buffer) {
            int i = 0;
            if (template.multiple) {
                i |= 0x1;
            }
            buffer.writeByte(i);
        }
        
        @Override
        public Template deserializeFromNetwork(final FriendlyByteBuf buffer) {
            final byte _byte = buffer.readByte();
            final boolean flag = (_byte & 0x1) != 0x0;
            return new Template(flag);
        }
        
        @Override
        public void serializeToJson(final Template template, final JsonObject json) {
            json.addProperty("amount", template.multiple ? "multiple" : "single");
        }
        
        @Override
        public Template unpack(final ScoreHolderArgument argument) {
            return new Template(argument.multiple);
        }
        
        public final class Template implements ArgumentTypeInfo.Template<ScoreHolderArgument>
        {
            final boolean multiple;
            
            Template(final boolean multiple) {
                this.multiple = multiple;
            }
            
            @Override
            public ScoreHolderArgument instantiate(final CommandBuildContext context) {
                return new ScoreHolderArgument(this.multiple);
            }
            
            @Override
            public ArgumentTypeInfo<ScoreHolderArgument, ?> type() {
                return Info.this;
            }
        }
    }
    
    public static class SelectorResult implements Result
    {
        private final EntitySelector selector;
        
        public SelectorResult(final EntitySelector selector) {
            this.selector = selector;
        }
        
        @Override
        public List<ScoreHolder> getNames(final CommandSourceStack source, final Supplier<List<ScoreHolder>> objectives) throws CommandSyntaxException {
            final List<? extends Entity> list = this.selector.findEntities(source);
            if (list.isEmpty()) {
                throw EntityArgument.NO_ENTITIES_FOUND.create();
            }
            return List.copyOf((Collection<? extends ScoreHolder>)list);
        }
    }
    
    @FunctionalInterface
    public interface Result
    {
        List<ScoreHolder> getNames(final CommandSourceStack p0, final Supplier<List<ScoreHolder>> p1) throws CommandSyntaxException;
    }
}
