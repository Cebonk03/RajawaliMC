// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.commands.arguments;

import net.minecraft.network.chat.Component;
import com.mojang.brigadier.Message;
import java.util.Collection;
import net.minecraft.commands.SharedSuggestionProvider;
import java.util.List;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import java.util.function.Function;
import java.util.Arrays;
import com.mojang.brigadier.suggestion.Suggestions;
import java.util.concurrent.CompletableFuture;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.ImmutableStringReader;
import com.mojang.serialization.DynamicOps;
import com.google.gson.JsonPrimitive;
import com.mojang.serialization.JsonOps;
import com.mojang.brigadier.StringReader;
import java.util.function.Supplier;
import com.mojang.serialization.Codec;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.arguments.ArgumentType;
import net.minecraft.util.StringRepresentable;

public class StringRepresentableArgument<T extends Enum<T> & StringRepresentable> implements ArgumentType<T>
{
    private static final DynamicCommandExceptionType ERROR_INVALID_VALUE;
    private final Codec<T> codec;
    private final Supplier<T[]> values;
    
    protected StringRepresentableArgument(final Codec<T> codec, final Supplier<T[]> values) {
        this.codec = codec;
        this.values = values;
    }
    
    @Override
    public T parse(final StringReader stringReader) throws CommandSyntaxException {
        final String unquotedString = stringReader.readUnquotedString();
        return this.codec.parse((DynamicOps<JsonPrimitive>)JsonOps.INSTANCE, new JsonPrimitive(unquotedString)).result().orElseThrow(() -> StringRepresentableArgument.ERROR_INVALID_VALUE.createWithContext(stringReader, unquotedString));
    }
    
    @Override
    public <S> CompletableFuture<Suggestions> listSuggestions(final CommandContext<S> context, final SuggestionsBuilder builder) {
        return SharedSuggestionProvider.suggest((Iterable<String>)Arrays.stream((Enum[])this.values.get()).map(enumValue -> ((StringRepresentable)enumValue).getSerializedName()).map((Function<? super Object, ?>)this::convertId).collect((Collector<? super Object, ?, List<? super Object>>)Collectors.toList()), builder);
    }
    
    @Override
    public Collection<String> getExamples() {
        return Arrays.stream((Enum[])this.values.get()).map(enumValue -> ((StringRepresentable)enumValue).getSerializedName()).map((Function<? super Object, ?>)this::convertId).limit(2L).collect((Collector<? super Object, ?, Collection<String>>)Collectors.toList());
    }
    
    protected String convertId(final String id) {
        return id;
    }
    
    static {
        ERROR_INVALID_VALUE = new DynamicCommandExceptionType(invalidValue -> Component.translatableEscape("argument.enum.invalid", invalidValue));
    }
}
