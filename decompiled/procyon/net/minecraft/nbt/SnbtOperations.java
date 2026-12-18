// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.nbt;

import java.util.stream.Collector;
import java.util.stream.Collectors;
import java.util.function.Function;
import java.util.stream.Stream;
import java.util.Set;
import java.util.stream.IntStream;
import net.minecraft.core.UUIDUtil;
import java.util.UUID;
import java.util.Optional;
import net.minecraft.util.parsing.packrat.ParseState;
import java.util.List;
import com.mojang.serialization.DynamicOps;
import com.mojang.brigadier.Message;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import net.minecraft.network.chat.Component;
import com.mojang.brigadier.StringReader;
import net.minecraft.util.parsing.packrat.SuggestionSupplier;
import java.util.Map;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.util.parsing.packrat.DelayedException;

public class SnbtOperations
{
    static final DelayedException<CommandSyntaxException> ERROR_EXPECTED_STRING_UUID;
    static final DelayedException<CommandSyntaxException> ERROR_EXPECTED_NUMBER_OR_BOOLEAN;
    public static final String BUILTIN_TRUE = "true";
    public static final String BUILTIN_FALSE = "false";
    public static final Map<BuiltinKey, BuiltinOperation> BUILTIN_OPERATIONS;
    public static final SuggestionSupplier<StringReader> BUILTIN_IDS;
    
    static {
        ERROR_EXPECTED_STRING_UUID = DelayedException.create(new SimpleCommandExceptionType(Component.translatable("snbt.parser.expected_string_uuid")));
        ERROR_EXPECTED_NUMBER_OR_BOOLEAN = DelayedException.create(new SimpleCommandExceptionType(Component.translatable("snbt.parser.expected_number_or_boolean")));
        BUILTIN_OPERATIONS = Map.of(new BuiltinKey("bool", 1), new BuiltinOperation() {
            @Override
            public <T> T run(final DynamicOps<T> ops, final List<T> args, final ParseState<StringReader> parseState) {
                final Boolean _boolean = convert(ops, args.getFirst());
                if (_boolean == null) {
                    parseState.errorCollector().store(parseState.mark(), SnbtOperations.ERROR_EXPECTED_NUMBER_OR_BOOLEAN);
                    return null;
                }
                return ops.createBoolean(_boolean);
            }
            
            private static <T> Boolean convert(final DynamicOps<T> ops, final T value) {
                final Optional<Boolean> optional = ops.getBooleanValue(value).result();
                if (optional.isPresent()) {
                    return optional.get();
                }
                final Optional<Number> optional2 = ops.getNumberValue(value).result();
                return optional2.isPresent() ? Boolean.valueOf(optional2.get().doubleValue() != 0.0) : null;
            }
        }, new BuiltinKey("uuid", 1), new BuiltinOperation() {
            @Override
            public <T> T run(final DynamicOps<T> ops, final List<T> args, final ParseState<StringReader> parseState) {
                final Optional<String> optional = ops.getStringValue(args.getFirst()).result();
                if (optional.isEmpty()) {
                    parseState.errorCollector().store(parseState.mark(), SnbtOperations.ERROR_EXPECTED_STRING_UUID);
                    return null;
                }
                UUID uuid;
                try {
                    uuid = UUID.fromString(optional.get());
                }
                catch (final IllegalArgumentException var7) {
                    parseState.errorCollector().store(parseState.mark(), SnbtOperations.ERROR_EXPECTED_STRING_UUID);
                    return null;
                }
                return ops.createIntList(IntStream.of(UUIDUtil.uuidToIntArray(uuid)));
            }
        });
        BUILTIN_IDS = new SuggestionSupplier<StringReader>() {
            private final Set<String> keys = Stream.concat((Stream<?>)Stream.of((T[])new String[] { "false", "true" }), SnbtOperations.BUILTIN_OPERATIONS.keySet().stream().map((Function<? super Object, ?>)BuiltinKey::id)).collect((Collector<? super Object, ?, Set<String>>)Collectors.toSet());
            
            @Override
            public Stream<String> possibleValues(final ParseState<StringReader> parseState) {
                return this.keys.stream();
            }
        };
    }
    
    record BuiltinKey(String id, int argCount) {
        @Override
        public String toString() {
            return this.id + "/" + this.argCount;
        }
    }
    
    public interface BuiltinOperation
    {
         <T> T run(final DynamicOps<T> p0, final List<T> p1, final ParseState<StringReader> p2);
    }
}
