// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.commands.synchronization;

import com.mojang.brigadier.suggestion.Suggestions;
import java.util.HashMap;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.Message;
import java.util.function.Function;
import net.minecraft.world.entity.EntityType;
import net.minecraft.core.registries.BuiltInRegistries;
import java.util.concurrent.CompletableFuture;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.commands.SharedSuggestionProvider;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import net.minecraft.resources.Identifier;
import java.util.Map;

public class SuggestionProviders
{
    private static final Map<Identifier, SuggestionProvider<SharedSuggestionProvider>> PROVIDERS_BY_NAME;
    private static final Identifier ID_ASK_SERVER;
    public static final SuggestionProvider<SharedSuggestionProvider> ASK_SERVER;
    public static final SuggestionProvider<SharedSuggestionProvider> AVAILABLE_SOUNDS;
    public static final SuggestionProvider<SharedSuggestionProvider> SUMMONABLE_ENTITIES;
    
    public static <S extends SharedSuggestionProvider> SuggestionProvider<S> register(final Identifier name, final SuggestionProvider<SharedSuggestionProvider> provider) {
        final SuggestionProvider<SharedSuggestionProvider> suggestionProvider = SuggestionProviders.PROVIDERS_BY_NAME.putIfAbsent(name, provider);
        if (suggestionProvider != null) {
            throw new IllegalArgumentException("A command suggestion provider is already registered with the name '" + String.valueOf(name));
        }
        return (SuggestionProvider<S>)new RegisteredSuggestion(name, provider);
    }
    
    public static <S extends SharedSuggestionProvider> SuggestionProvider<S> cast(final SuggestionProvider<SharedSuggestionProvider> provider) {
        return (SuggestionProvider<S>)provider;
    }
    
    public static <S extends SharedSuggestionProvider> SuggestionProvider<S> getProvider(final Identifier name) {
        return cast(SuggestionProviders.PROVIDERS_BY_NAME.getOrDefault(name, SuggestionProviders.ASK_SERVER));
    }
    
    public static Identifier getName(final SuggestionProvider<?> provider) {
        Identifier identifier;
        if (provider instanceof final RegisteredSuggestion registeredSuggestion) {
            identifier = registeredSuggestion.name;
        }
        else {
            identifier = SuggestionProviders.ID_ASK_SERVER;
        }
        return identifier;
    }
    
    static {
        PROVIDERS_BY_NAME = new HashMap<Identifier, SuggestionProvider<SharedSuggestionProvider>>();
        ID_ASK_SERVER = Identifier.withDefaultNamespace("ask_server");
        ASK_SERVER = register(SuggestionProviders.ID_ASK_SERVER, (context, builder) -> context.getSource().customSuggestion(context));
        AVAILABLE_SOUNDS = register(Identifier.withDefaultNamespace("available_sounds"), (context, builder) -> SharedSuggestionProvider.suggestResource(context.getSource().getAvailableSounds(), builder));
        SUMMONABLE_ENTITIES = register(Identifier.withDefaultNamespace("summonable_entities"), (commandContext, suggestionsBuilder) -> SharedSuggestionProvider.suggestResource(BuiltInRegistries.ENTITY_TYPE.stream().filter(entityType -> entityType.isEnabled(commandContext.getSource().enabledFeatures()) && entityType.canSummon()), suggestionsBuilder, EntityType::getKey, (Function<EntityType<?>, Message>)EntityType::getDescription));
    }
    
    record RegisteredSuggestion(Identifier name, SuggestionProvider<SharedSuggestionProvider> delegate) implements SuggestionProvider<SharedSuggestionProvider> {
        @Override
        public CompletableFuture<Suggestions> getSuggestions(final CommandContext<SharedSuggestionProvider> context, final SuggestionsBuilder builder) throws CommandSyntaxException {
            return this.delegate.getSuggestions(context, builder);
        }
    }
}
