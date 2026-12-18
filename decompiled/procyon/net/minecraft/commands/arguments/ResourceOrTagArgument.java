// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.commands.arguments;

import java.util.function.Predicate;
import com.mojang.datafixers.util.Either;
import com.google.gson.JsonObject;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.commands.synchronization.ArgumentTypeInfo;
import java.util.Arrays;
import net.minecraft.network.chat.Component;
import com.mojang.brigadier.Message;
import net.minecraft.commands.SharedSuggestionProvider;
import com.mojang.brigadier.suggestion.Suggestions;
import java.util.concurrent.CompletableFuture;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import net.minecraft.core.Holder;
import com.mojang.brigadier.ImmutableStringReader;
import net.minecraft.core.HolderSet;
import net.minecraft.resources.Identifier;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.tags.TagKey;
import java.util.Optional;
import net.minecraft.commands.CommandSourceStack;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.HolderLookup;
import com.mojang.brigadier.exceptions.Dynamic3CommandExceptionType;
import com.mojang.brigadier.exceptions.Dynamic2CommandExceptionType;
import java.util.Collection;
import com.mojang.brigadier.arguments.ArgumentType;

public class ResourceOrTagArgument<T> implements ArgumentType<Result<T>>
{
    private static final Collection<String> EXAMPLES;
    private static final Dynamic2CommandExceptionType ERROR_UNKNOWN_TAG;
    private static final Dynamic3CommandExceptionType ERROR_INVALID_TAG_TYPE;
    private final HolderLookup<T> registryLookup;
    final ResourceKey<? extends Registry<T>> registryKey;
    
    public ResourceOrTagArgument(final CommandBuildContext context, final ResourceKey<? extends Registry<T>> registryKey) {
        this.registryKey = registryKey;
        this.registryLookup = (HolderLookup<T>)context.lookupOrThrow((ResourceKey<? extends Registry<?>>)registryKey);
    }
    
    public static <T> ResourceOrTagArgument<T> resourceOrTag(final CommandBuildContext context, final ResourceKey<? extends Registry<T>> registryKey) {
        return new ResourceOrTagArgument<T>(context, registryKey);
    }
    
    public static <T> Result<T> getResourceOrTag(final CommandContext<CommandSourceStack> context, final String argument, final ResourceKey<Registry<T>> registryKey) throws CommandSyntaxException {
        final Result<?> result = context.getArgument(argument, Result.class);
        final Optional<Result<T>> optional = result.cast((ResourceKey<? extends Registry<T>>)registryKey);
        return optional.orElseThrow(() -> result.unwrap().map(holder -> {
            final ResourceKey<?> resourceKey = holder.key();
            return ResourceArgument.ERROR_INVALID_RESOURCE_TYPE.create(resourceKey.identifier(), resourceKey.registry(), registryKey.identifier());
        }, holderSet -> {
            final TagKey<?> tagKey = holderSet.key();
            return ResourceOrTagArgument.ERROR_INVALID_TAG_TYPE.create(tagKey.location(), tagKey.registry(), registryKey.identifier());
        }));
    }
    
    @Override
    public Result<T> parse(final StringReader reader) throws CommandSyntaxException {
        if (reader.canRead() && reader.peek() == '#') {
            final int cursor = reader.getCursor();
            try {
                reader.skip();
                final Identifier identifier = Identifier.read(reader);
                final TagKey<T> tagKey = TagKey.create(this.registryKey, identifier);
                final HolderSet.Named<T> named = this.registryLookup.get(tagKey).orElseThrow(() -> ResourceOrTagArgument.ERROR_UNKNOWN_TAG.createWithContext(reader, identifier, this.registryKey.identifier()));
                return new TagResult<T>(named);
            }
            catch (final CommandSyntaxException var6) {
                reader.setCursor(cursor);
                throw var6;
            }
        }
        final Identifier identifier2 = Identifier.read(reader);
        final ResourceKey<T> resourceKey = ResourceKey.create(this.registryKey, identifier2);
        final Holder.Reference<T> reference = this.registryLookup.get(resourceKey).orElseThrow(() -> ResourceArgument.ERROR_UNKNOWN_RESOURCE.createWithContext(reader, identifier1, this.registryKey.identifier()));
        return new ResourceResult<T>(reference);
    }
    
    @Override
    public <S> CompletableFuture<Suggestions> listSuggestions(final CommandContext<S> context, final SuggestionsBuilder builder) {
        return SharedSuggestionProvider.listSuggestions(context, builder, this.registryKey, SharedSuggestionProvider.ElementSuggestionType.ALL);
    }
    
    @Override
    public Collection<String> getExamples() {
        return ResourceOrTagArgument.EXAMPLES;
    }
    
    static {
        EXAMPLES = Arrays.asList("foo", "foo:bar", "012", "#skeletons", "#minecraft:skeletons");
        ERROR_UNKNOWN_TAG = new Dynamic2CommandExceptionType((tagName, tagType) -> Component.translatableEscape("argument.resource_tag.not_found", tagName, tagType));
        ERROR_INVALID_TAG_TYPE = new Dynamic3CommandExceptionType((tagName, actualTagType, expectedTagType) -> Component.translatableEscape("argument.resource_tag.invalid_type", tagName, actualTagType, expectedTagType));
    }
    
    public static class Info<T> implements ArgumentTypeInfo<ResourceOrTagArgument<T>, Template>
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
        public Template unpack(final ResourceOrTagArgument<T> argument) {
            return new Template(argument.registryKey);
        }
        
        public final class Template implements ArgumentTypeInfo.Template<ResourceOrTagArgument<T>>
        {
            final ResourceKey<? extends Registry<T>> registryKey;
            
            Template(final ResourceKey<? extends Registry<T>> registryKey) {
                this.registryKey = registryKey;
            }
            
            @Override
            public ResourceOrTagArgument<T> instantiate(final CommandBuildContext context) {
                return new ResourceOrTagArgument<T>(context, this.registryKey);
            }
            
            @Override
            public ArgumentTypeInfo<ResourceOrTagArgument<T>, ?> type() {
                return Info.this;
            }
        }
    }
    
    record ResourceResult<T>(Holder.Reference<T> value) implements Result<T> {
        @Override
        public Either<Holder.Reference<T>, HolderSet.Named<T>> unwrap() {
            return Either.left(this.value);
        }
        
        @Override
        public <E> Optional<Result<E>> cast(final ResourceKey<? extends Registry<E>> registryKey) {
            return (Optional<Result<E>>)(this.value.key().isFor(registryKey) ? Optional.of(this) : Optional.empty());
        }
        
        @Override
        public boolean test(final Holder<T> holder) {
            return holder.equals(this.value);
        }
        
        @Override
        public String asPrintable() {
            return this.value.key().identifier().toString();
        }
    }
    
    record TagResult<T>(HolderSet.Named<T> tag) implements Result<T> {
        @Override
        public Either<Holder.Reference<T>, HolderSet.Named<T>> unwrap() {
            return Either.right(this.tag);
        }
        
        @Override
        public <E> Optional<Result<E>> cast(final ResourceKey<? extends Registry<E>> registryKey) {
            return (Optional<Result<E>>)(this.tag.key().isFor(registryKey) ? Optional.of(this) : Optional.empty());
        }
        
        @Override
        public boolean test(final Holder<T> holder) {
            return this.tag.contains(holder);
        }
        
        @Override
        public String asPrintable() {
            return "#" + String.valueOf(this.tag.key().location());
        }
    }
    
    public interface Result<T> extends Predicate<Holder<T>>
    {
        Either<Holder.Reference<T>, HolderSet.Named<T>> unwrap();
        
         <E> Optional<Result<E>> cast(final ResourceKey<? extends Registry<E>> p0);
        
        String asPrintable();
    }
}
