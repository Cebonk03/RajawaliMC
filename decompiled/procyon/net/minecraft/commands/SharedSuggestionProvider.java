// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.commands;

import java.util.List;
import com.google.common.collect.Lists;
import java.util.function.Predicate;
import com.mojang.brigadier.Message;
import java.util.Objects;
import java.util.Locale;
import com.google.common.base.Strings;
import java.util.Iterator;
import java.util.function.Consumer;
import net.minecraft.core.Registry;
import java.util.function.Function;
import net.minecraft.tags.TagKey;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.core.RegistryAccess;
import net.minecraft.world.level.Level;
import net.minecraft.resources.ResourceKey;
import java.util.Set;
import com.mojang.brigadier.suggestion.Suggestions;
import java.util.concurrent.CompletableFuture;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.resources.Identifier;
import java.util.stream.Stream;
import java.util.Collections;
import java.util.Collection;
import com.google.common.base.CharMatcher;
import net.minecraft.server.permissions.PermissionSetSupplier;

public interface SharedSuggestionProvider extends PermissionSetSupplier
{
    public static final CharMatcher MATCH_SPLITTER = CharMatcher.anyOf("._/");
    
    Collection<String> getOnlinePlayerNames();
    
    default Collection<String> getCustomTabSugggestions() {
        return this.getOnlinePlayerNames();
    }
    
    default Collection<String> getSelectedEntities() {
        return (Collection<String>)Collections.emptyList();
    }
    
    Collection<String> getAllTeams();
    
    Stream<Identifier> getAvailableSounds();
    
    CompletableFuture<Suggestions> customSuggestion(final CommandContext<?> p0);
    
    default Collection<TextCoordinates> getRelevantCoordinates() {
        return Collections.singleton(TextCoordinates.DEFAULT_GLOBAL);
    }
    
    default Collection<TextCoordinates> getAbsoluteCoordinates() {
        return Collections.singleton(TextCoordinates.DEFAULT_GLOBAL);
    }
    
    Set<ResourceKey<Level>> levels();
    
    RegistryAccess registryAccess();
    
    FeatureFlagSet enabledFeatures();
    
    default void suggestRegistryElements(final HolderLookup<?> lookup, final ElementSuggestionType type, final SuggestionsBuilder builder) {
        if (type.shouldSuggestTags()) {
            suggestResource(lookup.listTagIds().map((Function<? super TagKey<?>, ? extends Identifier>)TagKey::location), builder, "#");
        }
        if (type.shouldSuggestElements()) {
            suggestResource(lookup.listElementIds().map((Function<? super ResourceKey<?>, ? extends Identifier>)ResourceKey::identifier), builder);
        }
    }
    
    default <S> CompletableFuture<Suggestions> listSuggestions(final CommandContext<S> context, final SuggestionsBuilder builder, final ResourceKey<? extends Registry<?>> registryKey, final ElementSuggestionType type) {
        final S source = context.getSource();
        CompletableFuture<Suggestions> completableFuture;
        if (source instanceof final SharedSuggestionProvider sharedSuggestionProvider) {
            completableFuture = sharedSuggestionProvider.suggestRegistryElements(registryKey, type, builder, context);
        }
        else {
            completableFuture = builder.buildFuture();
        }
        return completableFuture;
    }
    
    CompletableFuture<Suggestions> suggestRegistryElements(final ResourceKey<? extends Registry<?>> p0, final ElementSuggestionType p1, final SuggestionsBuilder p2, final CommandContext<?> p3);
    
    default <T> void filterResources(final Iterable<T> resources, final String input, final Function<T, Identifier> locationFunction, final Consumer<T> resourceConsumer) {
        final boolean flag = input.indexOf(58) > -1;
        for (final T object : resources) {
            final Identifier identifier = locationFunction.apply(object);
            if (flag) {
                final String string = identifier.toString();
                if (!matchesSubStr(input, string)) {
                    continue;
                }
                resourceConsumer.accept(object);
            }
            else {
                if (!matchesSubStr(input, identifier.getNamespace()) && !matchesSubStr(input, identifier.getPath())) {
                    continue;
                }
                resourceConsumer.accept(object);
            }
        }
    }
    
    default <T> void filterResources(final Iterable<T> resources, final String remaining, final String prefix, final Function<T, Identifier> locationFunction, final Consumer<T> resourceConsumer) {
        if (remaining.isEmpty()) {
            resources.forEach(resourceConsumer);
        }
        else {
            final String string = Strings.commonPrefix(remaining, prefix);
            if (!string.isEmpty()) {
                final String sub = remaining.substring(string.length());
                filterResources(resources, sub, locationFunction, resourceConsumer);
            }
        }
    }
    
    default CompletableFuture<Suggestions> suggestResource(final Iterable<Identifier> resources, final SuggestionsBuilder builder, final String prefix) {
        final String string = builder.getRemaining().toLowerCase(Locale.ROOT);
        filterResources(resources, string, prefix, identifier -> identifier, identifier -> builder.suggest(prefix + String.valueOf(identifier)));
        return builder.buildFuture();
    }
    
    default CompletableFuture<Suggestions> suggestResource(final Stream<Identifier> resources, final SuggestionsBuilder builder, final String prefix) {
        Objects.requireNonNull(resources);
        return suggestResource(resources::iterator, builder, prefix);
    }
    
    default CompletableFuture<Suggestions> suggestResource(final Iterable<Identifier> resources, final SuggestionsBuilder builder) {
        final String string = builder.getRemaining().toLowerCase(Locale.ROOT);
        filterResources(resources, string, identifier -> identifier, identifier -> builder.suggest(identifier.toString()));
        return builder.buildFuture();
    }
    
    default <T> CompletableFuture<Suggestions> suggestResource(final Iterable<T> resources, final SuggestionsBuilder builder, final Function<T, Identifier> locationFunction, final Function<T, Message> suggestionFunction) {
        final String string = builder.getRemaining().toLowerCase(Locale.ROOT);
        filterResources(resources, string, locationFunction, object -> builder.suggest(locationFunction.apply(object).toString(), suggestionFunction.apply(object)));
        return builder.buildFuture();
    }
    
    default CompletableFuture<Suggestions> suggestResource(final Stream<Identifier> resourceLocations, final SuggestionsBuilder builder) {
        Objects.requireNonNull(resourceLocations);
        return suggestResource(resourceLocations::iterator, builder);
    }
    
    default <T> CompletableFuture<Suggestions> suggestResource(final Stream<T> resources, final SuggestionsBuilder builder, final Function<T, Identifier> locationFunction, final Function<T, Message> suggestionFunction) {
        Objects.requireNonNull(resources);
        return suggestResource(resources::iterator, builder, locationFunction, suggestionFunction);
    }
    
    default CompletableFuture<Suggestions> suggestCoordinates(final String remaining, final Collection<TextCoordinates> coordinates, final SuggestionsBuilder builder, final Predicate<String> validator) {
        final List<String> list = (List<String>)Lists.newArrayList();
        if (Strings.isNullOrEmpty(remaining)) {
            for (TextCoordinates textCoordinates : coordinates) {
                final String string = textCoordinates.x + " " + textCoordinates.y + " " + textCoordinates.z;
                if (validator.test(string)) {
                    list.add(textCoordinates.x);
                    list.add(textCoordinates.x + " " + textCoordinates.y);
                    list.add(string);
                }
            }
        }
        else {
            final String[] parts = remaining.split(" ");
            if (parts.length == 1) {
                for (TextCoordinates textCoordinates2 : coordinates) {
                    final String string2 = parts[0] + " " + textCoordinates2.y + " " + textCoordinates2.z;
                    if (validator.test(string2)) {
                        list.add(parts[0] + " " + textCoordinates2.y);
                        list.add(string2);
                    }
                }
            }
            else if (parts.length == 2) {
                for (TextCoordinates textCoordinates1x : coordinates) {
                    final String string2 = parts[0] + " " + parts[1] + " " + textCoordinates1x.z;
                    if (validator.test(string2)) {
                        list.add(string2);
                    }
                }
            }
        }
        return suggest(list, builder);
    }
    
    default CompletableFuture<Suggestions> suggest2DCoordinates(final String remaining, final Collection<TextCoordinates> coordinates, final SuggestionsBuilder builder, final Predicate<String> validator) {
        final List<String> list = (List<String>)Lists.newArrayList();
        if (Strings.isNullOrEmpty(remaining)) {
            for (TextCoordinates textCoordinates : coordinates) {
                final String string = textCoordinates.x + " " + textCoordinates.z;
                if (validator.test(string)) {
                    list.add(textCoordinates.x);
                    list.add(string);
                }
            }
        }
        else {
            final String[] parts = remaining.split(" ");
            if (parts.length == 1) {
                for (TextCoordinates textCoordinates2 : coordinates) {
                    final String string2 = parts[0] + " " + textCoordinates2.z;
                    if (validator.test(string2)) {
                        list.add(string2);
                    }
                }
            }
        }
        return suggest(list, builder);
    }
    
    default CompletableFuture<Suggestions> suggest(final Iterable<String> strings, final SuggestionsBuilder builder) {
        final String string = builder.getRemaining().toLowerCase(Locale.ROOT);
        for (final String string2 : strings) {
            if (matchesSubStr(string, string2.toLowerCase(Locale.ROOT))) {
                builder.suggest(string2);
            }
        }
        return builder.buildFuture();
    }
    
    default CompletableFuture<Suggestions> suggest(final Stream<String> strings, final SuggestionsBuilder builder) {
        final String string = builder.getRemaining().toLowerCase(Locale.ROOT);
        final Stream<String> filter = strings.filter(string1 -> matchesSubStr(string, string1.toLowerCase(Locale.ROOT)));
        Objects.requireNonNull(builder);
        filter.forEach(builder::suggest);
        return builder.buildFuture();
    }
    
    default CompletableFuture<Suggestions> suggest(final String[] strings, final SuggestionsBuilder builder) {
        final String string = builder.getRemaining().toLowerCase(Locale.ROOT);
        for (final String string2 : strings) {
            if (matchesSubStr(string, string2.toLowerCase(Locale.ROOT))) {
                builder.suggest(string2);
            }
        }
        return builder.buildFuture();
    }
    
    default <T> CompletableFuture<Suggestions> suggest(final Iterable<T> resources, final SuggestionsBuilder builder, final Function<T, String> stringFunction, final Function<T, Message> suggestionFunction) {
        final String string = builder.getRemaining().toLowerCase(Locale.ROOT);
        for (final T object : resources) {
            final String string2 = stringFunction.apply(object);
            if (matchesSubStr(string, string2.toLowerCase(Locale.ROOT))) {
                builder.suggest(string2, suggestionFunction.apply(object));
            }
        }
        return builder.buildFuture();
    }
    
    default boolean matchesSubStr(final String input, final String substring) {
        int i2;
        for (int i = 0; !substring.startsWith(input, i); i = i2 + 1) {
            i2 = SharedSuggestionProvider.MATCH_SPLITTER.indexIn(substring, i);
            if (i2 < 0) {
                return false;
            }
        }
        return true;
    }
    
    public enum ElementSuggestionType
    {
        TAGS, 
        ELEMENTS, 
        ALL;
        
        public boolean shouldSuggestTags() {
            return this == ElementSuggestionType.TAGS || this == ElementSuggestionType.ALL;
        }
        
        public boolean shouldSuggestElements() {
            return this == ElementSuggestionType.ELEMENTS || this == ElementSuggestionType.ALL;
        }
    }
    
    public static class TextCoordinates
    {
        public static final TextCoordinates DEFAULT_LOCAL;
        public static final TextCoordinates DEFAULT_GLOBAL;
        public final String x;
        public final String y;
        public final String z;
        
        public TextCoordinates(final String x, final String y, final String z) {
            this.x = x;
            this.y = y;
            this.z = z;
        }
        
        static {
            DEFAULT_LOCAL = new TextCoordinates("^", "^", "^");
            DEFAULT_GLOBAL = new TextCoordinates("~", "~", "~");
        }
    }
}
