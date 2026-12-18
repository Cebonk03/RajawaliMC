// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.commands.arguments;

import net.minecraft.commands.CommandBuildContext;
import com.google.gson.JsonObject;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.commands.synchronization.ArgumentTypeInfo;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import java.util.Arrays;
import net.minecraft.network.chat.Component;
import com.mojang.brigadier.Message;
import net.minecraft.commands.SharedSuggestionProvider;
import com.mojang.brigadier.suggestion.Suggestions;
import java.util.concurrent.CompletableFuture;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.ImmutableStringReader;
import com.mojang.brigadier.StringReader;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import com.mojang.brigadier.exceptions.Dynamic2CommandExceptionType;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import java.util.Collection;
import com.mojang.brigadier.arguments.ArgumentType;

public class TimeArgument implements ArgumentType<Integer>
{
    private static final Collection<String> EXAMPLES;
    private static final SimpleCommandExceptionType ERROR_INVALID_UNIT;
    private static final Dynamic2CommandExceptionType ERROR_TICK_COUNT_TOO_LOW;
    private static final Object2IntMap<String> UNITS;
    final int minimum;
    
    private TimeArgument(final int minimum) {
        this.minimum = minimum;
    }
    
    public static TimeArgument time() {
        return new TimeArgument(0);
    }
    
    public static TimeArgument time(final int minimum) {
        return new TimeArgument(minimum);
    }
    
    @Override
    public Integer parse(final StringReader reader) throws CommandSyntaxException {
        final float _float = reader.readFloat();
        final String unquotedString = reader.readUnquotedString();
        final int orDefault = TimeArgument.UNITS.getOrDefault(unquotedString, 0);
        if (orDefault == 0) {
            throw TimeArgument.ERROR_INVALID_UNIT.createWithContext(reader);
        }
        final int rounded = Math.round(_float * orDefault);
        if (rounded < this.minimum) {
            throw TimeArgument.ERROR_TICK_COUNT_TOO_LOW.createWithContext(reader, rounded, this.minimum);
        }
        return rounded;
    }
    
    @Override
    public <S> CompletableFuture<Suggestions> listSuggestions(final CommandContext<S> context, final SuggestionsBuilder builder) {
        final StringReader stringReader = new StringReader(builder.getRemaining());
        try {
            stringReader.readFloat();
        }
        catch (final CommandSyntaxException var5) {
            return builder.buildFuture();
        }
        return SharedSuggestionProvider.suggest(TimeArgument.UNITS.keySet(), builder.createOffset(builder.getStart() + stringReader.getCursor()));
    }
    
    @Override
    public Collection<String> getExamples() {
        return TimeArgument.EXAMPLES;
    }
    
    static {
        EXAMPLES = Arrays.asList("0d", "0s", "0t", "0");
        ERROR_INVALID_UNIT = new SimpleCommandExceptionType(Component.translatable("argument.time.invalid_unit"));
        ERROR_TICK_COUNT_TOO_LOW = new Dynamic2CommandExceptionType((tickCount, minTickCount) -> Component.translatableEscape("argument.time.tick_count_too_low", minTickCount, tickCount));
        (UNITS = new Object2IntOpenHashMap<String>()).put("d", 24000);
        TimeArgument.UNITS.put("s", 20);
        TimeArgument.UNITS.put("t", 1);
        TimeArgument.UNITS.put("", 1);
    }
    
    public static class Info implements ArgumentTypeInfo<TimeArgument, Template>
    {
        @Override
        public void serializeToNetwork(final Template template, final FriendlyByteBuf buffer) {
            buffer.writeInt(template.min);
        }
        
        @Override
        public Template deserializeFromNetwork(final FriendlyByteBuf buffer) {
            final int _int = buffer.readInt();
            return new Template(_int);
        }
        
        @Override
        public void serializeToJson(final Template template, final JsonObject json) {
            json.addProperty("min", template.min);
        }
        
        @Override
        public Template unpack(final TimeArgument argument) {
            return new Template(argument.minimum);
        }
        
        public final class Template implements ArgumentTypeInfo.Template<TimeArgument>
        {
            final int min;
            
            Template(final int min) {
                this.min = min;
            }
            
            @Override
            public TimeArgument instantiate(final CommandBuildContext context) {
                return TimeArgument.time(this.min);
            }
            
            @Override
            public ArgumentTypeInfo<TimeArgument, ?> type() {
                return Info.this;
            }
        }
    }
}
