/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.command.brigadier.argument;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.util.Collection;
import java.util.concurrent.CompletableFuture;
import org.jetbrains.annotations.ApiStatus;

public interface CustomArgumentType<T, N>
extends ArgumentType<T> {
    @Override
    public T parse(StringReader var1) throws CommandSyntaxException;

    @Override
    default public <S> T parse(StringReader reader, S source) throws CommandSyntaxException {
        return ArgumentType.super.parse(reader, source);
    }

    public ArgumentType<N> getNativeType();

    @Override
    @ApiStatus.NonExtendable
    default public Collection<String> getExamples() {
        return this.getNativeType().getExamples();
    }

    @Override
    default public <S> CompletableFuture<Suggestions> listSuggestions(CommandContext<S> context, SuggestionsBuilder builder) {
        return ArgumentType.super.listSuggestions(context, builder);
    }

    public static interface Converted<T, N>
    extends CustomArgumentType<T, N> {
        @Override
        @ApiStatus.NonExtendable
        default public T parse(StringReader reader) throws CommandSyntaxException {
            return this.convert(this.getNativeType().parse(reader));
        }

        @Override
        @ApiStatus.NonExtendable
        default public <S> T parse(StringReader reader, S source) throws CommandSyntaxException {
            return this.convert(this.getNativeType().parse(reader, source), source);
        }

        public T convert(N var1) throws CommandSyntaxException;

        default public <S> T convert(N nativeType, S source) throws CommandSyntaxException {
            return this.convert(nativeType);
        }
    }
}

