// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.command.brigadier.argument;

import com.mojang.brigadier.suggestion.Suggestions;
import java.util.concurrent.CompletableFuture;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import com.mojang.brigadier.context.CommandContext;
import org.jetbrains.annotations.ApiStatus;
import java.util.Collection;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;

public interface CustomArgumentType<T, N> extends ArgumentType<T>
{
    T parse(final StringReader p0) throws CommandSyntaxException;
    
    default <S> T parse(final StringReader reader, final S source) throws CommandSyntaxException {
        return super.parse(reader, source);
    }
    
    ArgumentType<N> getNativeType();
    
    @ApiStatus.NonExtendable
    default Collection<String> getExamples() {
        return this.getNativeType().getExamples();
    }
    
    default <S> CompletableFuture<Suggestions> listSuggestions(final CommandContext<S> context, final SuggestionsBuilder builder) {
        return super.listSuggestions(context, builder);
    }
    
    public interface Converted<T, N> extends CustomArgumentType<T, N>
    {
        @ApiStatus.NonExtendable
        default T parse(final StringReader reader) throws CommandSyntaxException {
            return this.convert(this.getNativeType().parse(reader));
        }
        
        @ApiStatus.NonExtendable
        default <S> T parse(final StringReader reader, final S source) throws CommandSyntaxException {
            return this.convert(this.getNativeType().parse(reader, source), source);
        }
        
        T convert(final N p0) throws CommandSyntaxException;
        
        default <S> T convert(final N nativeType, final S source) throws CommandSyntaxException {
            return this.convert(nativeType);
        }
    }
}
