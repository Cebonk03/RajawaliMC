// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.commands.arguments;

import java.util.function.Predicate;
import net.minecraft.core.Holder;
import java.util.function.Function;
import com.mojang.datafixers.util.Either;
import net.minecraft.commands.CommandBuildContext;
import com.google.gson.JsonObject;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.commands.synchronization.ArgumentTypeInfo;
import java.util.Arrays;
import net.minecraft.commands.SharedSuggestionProvider;
import com.mojang.brigadier.suggestion.Suggestions;
import java.util.concurrent.CompletableFuture;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import net.minecraft.tags.TagKey;
import net.minecraft.resources.Identifier;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.Optional;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import net.minecraft.commands.CommandSourceStack;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import java.util.Collection;
import com.mojang.brigadier.arguments.ArgumentType;

public class ResourceOrTagKeyArgument<T> implements ArgumentType<Result<T>>
{
    private static final Collection<String> EXAMPLES;
    final ResourceKey<? extends Registry<T>> registryKey;
    
    public ResourceOrTagKeyArgument(final ResourceKey<? extends Registry<T>> registryKey) {
        this.registryKey = registryKey;
    }
    
    public static <T> ResourceOrTagKeyArgument<T> resourceOrTagKey(final ResourceKey<? extends Registry<T>> registryKey) {
        return new ResourceOrTagKeyArgument<T>(registryKey);
    }
    
    public static <T> Result<T> getResourceOrTagKey(final CommandContext<CommandSourceStack> context, final String argument, final ResourceKey<Registry<T>> registryKey, final DynamicCommandExceptionType dynamicCommandExceptionType) throws CommandSyntaxException {
        final Result<?> result = context.getArgument(argument, Result.class);
        final Optional<Result<T>> optional = result.cast((ResourceKey<? extends Registry<T>>)registryKey);
        return optional.orElseThrow(() -> dynamicCommandExceptionType.create(result));
    }
    
    @Override
    public Result<T> parse(final StringReader reader) throws CommandSyntaxException {
        if (reader.canRead() && reader.peek() == '#') {
            final int cursor = reader.getCursor();
            try {
                reader.skip();
                final Identifier identifier = Identifier.read(reader);
                return new TagResult<T>(TagKey.create(this.registryKey, identifier));
            }
            catch (final CommandSyntaxException var4) {
                reader.setCursor(cursor);
                throw var4;
            }
        }
        final Identifier identifier2 = Identifier.read(reader);
        return new ResourceResult<T>(ResourceKey.create(this.registryKey, identifier2));
    }
    
    @Override
    public <S> CompletableFuture<Suggestions> listSuggestions(final CommandContext<S> context, final SuggestionsBuilder builder) {
        return SharedSuggestionProvider.listSuggestions(context, builder, this.registryKey, SharedSuggestionProvider.ElementSuggestionType.ALL);
    }
    
    @Override
    public Collection<String> getExamples() {
        return ResourceOrTagKeyArgument.EXAMPLES;
    }
    
    static {
        EXAMPLES = Arrays.asList("foo", "foo:bar", "012", "#skeletons", "#minecraft:skeletons");
    }
    
    public static class Info<T> implements ArgumentTypeInfo<ResourceOrTagKeyArgument<T>, Template>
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
        public Template unpack(final ResourceOrTagKeyArgument<T> argument) {
            return new Template(argument.registryKey);
        }
        
        public final class Template implements ArgumentTypeInfo.Template<ResourceOrTagKeyArgument<T>>
        {
            final ResourceKey<? extends Registry<T>> registryKey;
            
            Template(final ResourceKey<? extends Registry<T>> registryKey) {
                this.registryKey = registryKey;
            }
            
            @Override
            public ResourceOrTagKeyArgument<T> instantiate(final CommandBuildContext context) {
                return new ResourceOrTagKeyArgument<T>(this.registryKey);
            }
            
            @Override
            public ArgumentTypeInfo<ResourceOrTagKeyArgument<T>, ?> type() {
                return Info.this;
            }
        }
    }
    
    record ResourceResult<T>(ResourceKey<T> key) implements Result<T> {
        @Override
        public Either<ResourceKey<T>, TagKey<T>> unwrap() {
            return Either.left(this.key);
        }
        
        @Override
        public <E> Optional<Result<E>> cast(final ResourceKey<? extends Registry<E>> registryKey) {
            return this.key.cast((ResourceKey<? extends Registry<Object>>)registryKey).map((Function<? super ResourceKey<Object>, ? extends Result<E>>)ResourceResult::new);
        }
        
        @Override
        public boolean test(final Holder<T> holder) {
            return holder.is(this.key);
        }
        
        @Override
        public String asPrintable() {
            return this.key.identifier().toString();
        }
    }
    
    record TagResult<T>(TagKey<T> key) implements Result<T> {
        @Override
        public Either<ResourceKey<T>, TagKey<T>> unwrap() {
            return Either.right(this.key);
        }
        
        @Override
        public <E> Optional<Result<E>> cast(final ResourceKey<? extends Registry<E>> registryKey) {
            return this.key.cast((ResourceKey<? extends Registry<Object>>)registryKey).map((Function<? super TagKey<Object>, ? extends Result<E>>)TagResult::new);
        }
        
        @Override
        public boolean test(final Holder<T> holder) {
            return holder.is(this.key);
        }
        
        @Override
        public String asPrintable() {
            return "#" + String.valueOf(this.key.location());
        }
    }
    
    public interface Result<T> extends Predicate<Holder<T>>
    {
        Either<ResourceKey<T>, TagKey<T>> unwrap();
        
         <E> Optional<Result<E>> cast(final ResourceKey<? extends Registry<E>> p0);
        
        String asPrintable();
    }
}
