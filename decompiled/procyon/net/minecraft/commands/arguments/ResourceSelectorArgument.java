// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.commands.arguments;

import com.google.gson.JsonObject;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.commands.synchronization.ArgumentTypeInfo;
import net.minecraft.network.chat.Component;
import com.mojang.brigadier.Message;
import net.minecraft.commands.SharedSuggestionProvider;
import com.mojang.brigadier.suggestion.Suggestions;
import java.util.concurrent.CompletableFuture;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import net.minecraft.commands.CommandSourceStack;
import com.mojang.brigadier.context.CommandContext;
import org.apache.commons.io.FilenameUtils;
import net.minecraft.resources.Identifier;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.List;
import com.mojang.brigadier.ImmutableStringReader;
import com.mojang.brigadier.StringReader;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import com.mojang.brigadier.exceptions.Dynamic2CommandExceptionType;
import net.minecraft.core.Holder;
import java.util.Collection;
import com.mojang.brigadier.arguments.ArgumentType;

public class ResourceSelectorArgument<T> implements ArgumentType<Collection<Holder.Reference<T>>>
{
    private static final Collection<String> EXAMPLES;
    public static final Dynamic2CommandExceptionType ERROR_NO_MATCHES;
    final ResourceKey<? extends Registry<T>> registryKey;
    private final HolderLookup<T> registryLookup;
    
    ResourceSelectorArgument(final CommandBuildContext buildContext, final ResourceKey<? extends Registry<T>> registryKey) {
        this.registryKey = registryKey;
        this.registryLookup = (HolderLookup<T>)buildContext.lookupOrThrow((ResourceKey<? extends Registry<?>>)registryKey);
    }
    
    @Override
    public Collection<Holder.Reference<T>> parse(final StringReader reader) throws CommandSyntaxException {
        final String string = ensureNamespaced(readPattern(reader));
        final List<Holder.Reference<T>> list = this.registryLookup.listElements().filter(reference -> matches(string, reference.key().identifier())).toList();
        if (list.isEmpty()) {
            throw ResourceSelectorArgument.ERROR_NO_MATCHES.createWithContext(reader, string, this.registryKey.identifier());
        }
        return list;
    }
    
    public static <T> Collection<Holder.Reference<T>> parse(final StringReader reader, final HolderLookup<T> lookup) {
        final String string = ensureNamespaced(readPattern(reader));
        return lookup.listElements().filter(reference -> matches(string, reference.key().identifier())).toList();
    }
    
    private static String readPattern(final StringReader reader) {
        final int cursor = reader.getCursor();
        while (reader.canRead() && isAllowedPatternCharacter(reader.peek())) {
            reader.skip();
        }
        return reader.getString().substring(cursor, reader.getCursor());
    }
    
    private static boolean isAllowedPatternCharacter(final char character) {
        return Identifier.isAllowedInIdentifier(character) || character == '*' || character == '?';
    }
    
    private static String ensureNamespaced(final String name) {
        return name.contains(":") ? name : ("minecraft:" + name);
    }
    
    private static boolean matches(final String string, final Identifier location) {
        return FilenameUtils.wildcardMatch(location.toString(), string);
    }
    
    public static <T> ResourceSelectorArgument<T> resourceSelector(final CommandBuildContext buildContext, final ResourceKey<? extends Registry<T>> registryKey) {
        return new ResourceSelectorArgument<T>(buildContext, registryKey);
    }
    
    public static <T> Collection<Holder.Reference<T>> getSelectedResources(final CommandContext<CommandSourceStack> context, final String name) {
        return context.getArgument(name, Collection.class);
    }
    
    @Override
    public <S> CompletableFuture<Suggestions> listSuggestions(final CommandContext<S> context, final SuggestionsBuilder builder) {
        return SharedSuggestionProvider.listSuggestions(context, builder, this.registryKey, SharedSuggestionProvider.ElementSuggestionType.ELEMENTS);
    }
    
    @Override
    public Collection<String> getExamples() {
        return ResourceSelectorArgument.EXAMPLES;
    }
    
    static {
        EXAMPLES = List.of("minecraft:*", "*:asset", "*");
        ERROR_NO_MATCHES = new Dynamic2CommandExceptionType((object, object1) -> Component.translatableEscape("argument.resource_selector.not_found", object, object1));
    }
    
    public static class Info<T> implements ArgumentTypeInfo<ResourceSelectorArgument<T>, Template>
    {
        @Override
        public void serializeToNetwork(final Template template, final FriendlyByteBuf buffer) {
            buffer.writeResourceKey(template.registryKey);
        }
        
        @Override
        public Template deserializeFromNetwork(final FriendlyByteBuf buffer) {
            return new Template((ResourceKey<? extends Registry<T>>)buffer.readRegistryKey());
        }
        
        @Override
        public void serializeToJson(final Template template, final JsonObject json) {
            json.addProperty("registry", template.registryKey.identifier().toString());
        }
        
        @Override
        public Template unpack(final ResourceSelectorArgument<T> argument) {
            return new Template(argument.registryKey);
        }
        
        public final class Template implements ArgumentTypeInfo.Template<ResourceSelectorArgument<T>>
        {
            final ResourceKey<? extends Registry<T>> registryKey;
            
            Template(final ResourceKey<? extends Registry<T>> registryKey) {
                this.registryKey = registryKey;
            }
            
            @Override
            public ResourceSelectorArgument<T> instantiate(final CommandBuildContext context) {
                return new ResourceSelectorArgument<T>(context, this.registryKey);
            }
            
            @Override
            public ArgumentTypeInfo<ResourceSelectorArgument<T>, ?> type() {
                return Info.this;
            }
        }
    }
}
