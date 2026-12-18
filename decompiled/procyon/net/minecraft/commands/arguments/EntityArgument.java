// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.commands.arguments;

import net.minecraft.commands.CommandBuildContext;
import com.google.gson.JsonObject;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.commands.synchronization.ArgumentTypeInfo;
import java.util.concurrent.ConcurrentHashMap;
import com.mojang.brigadier.Message;
import net.minecraft.network.chat.Component;
import java.util.Arrays;
import com.google.common.collect.Iterables;
import net.minecraft.server.permissions.Permissions;
import net.minecraft.commands.SharedSuggestionProvider;
import com.mojang.brigadier.suggestion.Suggestions;
import java.util.concurrent.CompletableFuture;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import com.mojang.brigadier.ImmutableStringReader;
import net.minecraft.commands.arguments.selector.EntitySelectorParser;
import com.mojang.brigadier.StringReader;
import net.minecraft.server.level.ServerPlayer;
import java.util.List;
import com.mojang.brigadier.context.ParsedCommandNode;
import net.minecraft.server.MinecraftServer;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.world.entity.Entity;
import java.util.Map;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import java.util.Collection;
import net.minecraft.commands.arguments.selector.EntitySelector;
import com.mojang.brigadier.arguments.ArgumentType;

public class EntityArgument implements ArgumentType<EntitySelector>
{
    private static final Collection<String> EXAMPLES;
    public static final SimpleCommandExceptionType ERROR_NOT_SINGLE_ENTITY;
    public static final SimpleCommandExceptionType ERROR_NOT_SINGLE_PLAYER;
    public static final SimpleCommandExceptionType ERROR_ONLY_PLAYERS_ALLOWED;
    public static final SimpleCommandExceptionType NO_ENTITIES_FOUND;
    public static final SimpleCommandExceptionType NO_PLAYERS_FOUND;
    public static final SimpleCommandExceptionType ERROR_SELECTORS_NOT_ALLOWED;
    final boolean single;
    final boolean playersOnly;
    public static final Map<String, Collection<? extends Entity>> TICK_ENTITY_CACHE;
    
    protected EntityArgument(final boolean single, final boolean playersOnly) {
        this.single = single;
        this.playersOnly = playersOnly;
    }
    
    public static EntityArgument entity() {
        return new EntityArgument(true, false);
    }
    
    public static Entity getEntity(final CommandContext<CommandSourceStack> context, final String name) throws CommandSyntaxException {
        return context.getArgument(name, EntitySelector.class).findSingleEntity(context.getSource());
    }
    
    public static EntityArgument entities() {
        return new EntityArgument(false, false);
    }
    
    public static Collection<? extends Entity> getEntities(final CommandContext<CommandSourceStack> context, final String name) throws CommandSyntaxException {
        final Collection<? extends Entity> optionalEntities = getOptionalEntities(context, name);
        if (optionalEntities.isEmpty()) {
            throw EntityArgument.NO_ENTITIES_FOUND.create();
        }
        return optionalEntities;
    }
    
    public static Collection<? extends Entity> getOptionalEntitiesCachedAs(final CommandContext<CommandSourceStack> context, final String name) throws CommandSyntaxException {
        if (!(context.getSource().source instanceof MinecraftServer)) {
            return getOptionalEntities(context, name);
        }
        final EntitySelector selector = context.getArgument(name, EntitySelector.class);
        final List<ParsedCommandNode<CommandSourceStack>> nodes = context.getNodes();
        final int idxStart = nodes.get(1).getRange().getStart();
        final int idxEnd = nodes.get(2).getRange().getEnd();
        final String selectorString = context.getInput().substring(idxStart, idxEnd);
        Collection<? extends Entity> entities = EntityArgument.TICK_ENTITY_CACHE.get(selectorString);
        if (entities == null) {
            entities = selector.findEntities(context.getSource());
            EntityArgument.TICK_ENTITY_CACHE.put(selectorString, entities);
        }
        return entities;
    }
    
    public static Collection<? extends Entity> getOptionalEntitiesCachedPositionedAs(final CommandContext<CommandSourceStack> context, final String name) throws CommandSyntaxException {
        if (!(context.getSource().source instanceof MinecraftServer)) {
            return getOptionalEntities(context, name);
        }
        final EntitySelector selector = context.getArgument(name, EntitySelector.class);
        final List<ParsedCommandNode<CommandSourceStack>> nodes = context.getNodes();
        final int idxStart = nodes.get(1).getRange().getStart();
        final int idxEnd = nodes.get(3).getRange().getEnd();
        final String selectorString = context.getInput().substring(idxStart, idxEnd);
        Collection<? extends Entity> entities = EntityArgument.TICK_ENTITY_CACHE.get(selectorString);
        if (entities == null) {
            entities = selector.findEntities(context.getSource());
            EntityArgument.TICK_ENTITY_CACHE.put(selectorString, entities);
        }
        return entities;
    }
    
    public static Collection<? extends Entity> getOptionalEntities(final CommandContext<CommandSourceStack> context, final String name) throws CommandSyntaxException {
        return context.getArgument(name, EntitySelector.class).findEntities(context.getSource());
    }
    
    public static Collection<ServerPlayer> getOptionalPlayers(final CommandContext<CommandSourceStack> context, final String name) throws CommandSyntaxException {
        return context.getArgument(name, EntitySelector.class).findPlayers(context.getSource());
    }
    
    public static EntityArgument player() {
        return new EntityArgument(true, true);
    }
    
    public static ServerPlayer getPlayer(final CommandContext<CommandSourceStack> context, final String name) throws CommandSyntaxException {
        return context.getArgument(name, EntitySelector.class).findSinglePlayer(context.getSource());
    }
    
    public static EntityArgument players() {
        return new EntityArgument(false, true);
    }
    
    public static Collection<ServerPlayer> getPlayers(final CommandContext<CommandSourceStack> context, final String name) throws CommandSyntaxException {
        final List<ServerPlayer> list = context.getArgument(name, EntitySelector.class).findPlayers(context.getSource());
        if (list.isEmpty()) {
            throw EntityArgument.NO_PLAYERS_FOUND.create();
        }
        return list;
    }
    
    @Override
    public EntitySelector parse(final StringReader reader) throws CommandSyntaxException {
        return this.parse(reader, true);
    }
    
    @Override
    public <S> EntitySelector parse(final StringReader reader, final S suggestionProvider) throws CommandSyntaxException {
        return this.parse(reader, EntitySelectorParser.allowSelectors(suggestionProvider));
    }
    
    private EntitySelector parse(final StringReader reader, final boolean allowSelectors) throws CommandSyntaxException {
        return this.parse(reader, allowSelectors, false);
    }
    
    public EntitySelector parse(final StringReader reader, final boolean allowSelectors, final boolean overridePermissions) throws CommandSyntaxException {
        final int i = 0;
        final EntitySelectorParser entitySelectorParser = new EntitySelectorParser(reader, allowSelectors);
        final EntitySelector entitySelector = entitySelectorParser.parse(overridePermissions);
        if (entitySelector.getMaxResults() > 1 && this.single) {
            if (this.playersOnly) {
                reader.setCursor(0);
                throw EntityArgument.ERROR_NOT_SINGLE_PLAYER.createWithContext(reader);
            }
            reader.setCursor(0);
            throw EntityArgument.ERROR_NOT_SINGLE_ENTITY.createWithContext(reader);
        }
        else {
            if (entitySelector.includesEntities() && this.playersOnly && !entitySelector.isSelfSelector()) {
                reader.setCursor(0);
                throw EntityArgument.ERROR_ONLY_PLAYERS_ALLOWED.createWithContext(reader);
            }
            return entitySelector;
        }
    }
    
    @Override
    public <S> CompletableFuture<Suggestions> listSuggestions(final CommandContext<S> context, final SuggestionsBuilder builder) {
        final S source = context.getSource();
        if (source instanceof final SharedSuggestionProvider sharedSuggestionProvider) {
            final StringReader stringReader = new StringReader(builder.getInput());
            stringReader.setCursor(builder.getStart());
            boolean hasPermission;
            if (sharedSuggestionProvider instanceof final CommandSourceStack stack) {
                hasPermission = (stack.bypassSelectorPermissions || stack.hasPermission(Permissions.COMMANDS_ENTITY_SELECTORS, "minecraft.command.selector"));
            }
            else {
                hasPermission = sharedSuggestionProvider.permissions().hasPermission(Permissions.COMMANDS_ENTITY_SELECTORS);
            }
            final boolean permission = hasPermission;
            final EntitySelectorParser entitySelectorParser = new EntitySelectorParser(stringReader, permission);
            try {
                entitySelectorParser.parse();
            }
            catch (final CommandSyntaxException ex) {}
            return entitySelectorParser.fillSuggestions(builder, offsetBuilder -> {
                final Collection<String> onlinePlayerNames = sharedSuggestionProvider.getOnlinePlayerNames();
                final Iterable<String> iterable = this.playersOnly ? onlinePlayerNames : Iterables.concat((Iterable<? extends String>)onlinePlayerNames, (Iterable<? extends String>)sharedSuggestionProvider.getSelectedEntities());
                SharedSuggestionProvider.suggest(iterable, offsetBuilder);
                return;
            });
        }
        return Suggestions.empty();
    }
    
    @Override
    public Collection<String> getExamples() {
        return EntityArgument.EXAMPLES;
    }
    
    static {
        EXAMPLES = Arrays.asList("Player", "0123", "@e", "@e[type=foo]", "dd12be42-52a9-4a91-a8a1-11c01849e498");
        ERROR_NOT_SINGLE_ENTITY = new SimpleCommandExceptionType(Component.translatable("argument.entity.toomany"));
        ERROR_NOT_SINGLE_PLAYER = new SimpleCommandExceptionType(Component.translatable("argument.player.toomany"));
        ERROR_ONLY_PLAYERS_ALLOWED = new SimpleCommandExceptionType(Component.translatable("argument.player.entities"));
        NO_ENTITIES_FOUND = new SimpleCommandExceptionType(Component.translatable("argument.entity.notfound.entity"));
        NO_PLAYERS_FOUND = new SimpleCommandExceptionType(Component.translatable("argument.entity.notfound.player"));
        ERROR_SELECTORS_NOT_ALLOWED = new SimpleCommandExceptionType(Component.translatable("argument.entity.selector.not_allowed"));
        TICK_ENTITY_CACHE = new ConcurrentHashMap<String, Collection<? extends Entity>>();
    }
    
    public static class Info implements ArgumentTypeInfo<EntityArgument, Template>
    {
        private static final byte FLAG_SINGLE = 1;
        private static final byte FLAG_PLAYERS_ONLY = 2;
        
        @Override
        public void serializeToNetwork(final Template template, final FriendlyByteBuf buffer) {
            int i = 0;
            if (template.single) {
                i |= 0x1;
            }
            if (template.playersOnly) {
                i |= 0x2;
            }
            buffer.writeByte(i);
        }
        
        @Override
        public Template deserializeFromNetwork(final FriendlyByteBuf buffer) {
            final byte _byte = buffer.readByte();
            return new Template((_byte & 0x1) != 0x0, (_byte & 0x2) != 0x0);
        }
        
        @Override
        public void serializeToJson(final Template template, final JsonObject json) {
            json.addProperty("amount", template.single ? "single" : "multiple");
            json.addProperty("type", template.playersOnly ? "players" : "entities");
        }
        
        @Override
        public Template unpack(final EntityArgument argument) {
            return new Template(argument.single, argument.playersOnly);
        }
        
        public final class Template implements ArgumentTypeInfo.Template<EntityArgument>
        {
            final boolean single;
            final boolean playersOnly;
            
            Template(final boolean single, final boolean playersOnly) {
                this.single = single;
                this.playersOnly = playersOnly;
            }
            
            @Override
            public EntityArgument instantiate(final CommandBuildContext context) {
                return new EntityArgument(this.single, this.playersOnly);
            }
            
            @Override
            public ArgumentTypeInfo<EntityArgument, ?> type() {
                return Info.this;
            }
        }
    }
}
