/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.nbt;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.mojang.serialization.DynamicOps;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.chat.Component;
import net.minecraft.util.parsing.packrat.DelayedException;
import net.minecraft.util.parsing.packrat.ParseState;
import net.minecraft.util.parsing.packrat.SuggestionSupplier;
import org.jspecify.annotations.Nullable;

public class SnbtOperations {
    static final DelayedException<CommandSyntaxException> ERROR_EXPECTED_STRING_UUID = DelayedException.create(new SimpleCommandExceptionType(Component.translatable("snbt.parser.expected_string_uuid")));
    static final DelayedException<CommandSyntaxException> ERROR_EXPECTED_NUMBER_OR_BOOLEAN = DelayedException.create(new SimpleCommandExceptionType(Component.translatable("snbt.parser.expected_number_or_boolean")));
    public static final String BUILTIN_TRUE = "true";
    public static final String BUILTIN_FALSE = "false";
    public static final Map<BuiltinKey, BuiltinOperation> BUILTIN_OPERATIONS = Map.of(new BuiltinKey("bool", 1), new BuiltinOperation(){
        private static transient /* synthetic */ String TRWHGCLDIs = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        @Override
        public <T> T run(DynamicOps<T> ops, List<T> args, ParseState<StringReader> parseState) {
            Boolean _boolean = 1.convert(ops, args.getFirst());
            if (_boolean == null) {
                parseState.errorCollector().store(parseState.mark(), ERROR_EXPECTED_NUMBER_OR_BOOLEAN);
                return null;
            }
            return ops.createBoolean(_boolean);
        }

        private static <T> @Nullable Boolean convert(DynamicOps<T> ops, T value) {
            Optional<Boolean> optional = ops.getBooleanValue(value).result();
            if (optional.isPresent()) {
                return optional.get();
            }
            Optional<Number> optional1 = ops.getNumberValue(value).result();
            return optional1.isPresent() ? Boolean.valueOf(optional1.get().doubleValue() != 0.0) : null;
        }
    }, new BuiltinKey("uuid", 1), new BuiltinOperation(){
        private static transient /* synthetic */ String dGzNnikrie = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        @Override
        public <T> T run(DynamicOps<T> ops, List<T> args, ParseState<StringReader> parseState) {
            UUID uuid;
            Optional<String> optional = ops.getStringValue(args.getFirst()).result();
            if (optional.isEmpty()) {
                parseState.errorCollector().store(parseState.mark(), ERROR_EXPECTED_STRING_UUID);
                return null;
            }
            try {
                uuid = UUID.fromString(optional.get());
            }
            catch (IllegalArgumentException var7) {
                parseState.errorCollector().store(parseState.mark(), ERROR_EXPECTED_STRING_UUID);
                return null;
            }
            return ops.createIntList(IntStream.of(UUIDUtil.uuidToIntArray(uuid)));
        }
    });
    public static final SuggestionSupplier<StringReader> BUILTIN_IDS = new SuggestionSupplier<StringReader>(){
        private final Set<String> keys = Stream.concat(Stream.of("false", "true"), BUILTIN_OPERATIONS.keySet().stream().map(BuiltinKey::id)).collect(Collectors.toSet());
        private static transient /* synthetic */ String yddpuCUMNp = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        @Override
        public Stream<String> possibleValues(ParseState<StringReader> parseState) {
            return this.keys.stream();
        }
    };
    private static transient /* synthetic */ String ZaIGgTHeaf = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public record BuiltinKey(String id, int argCount) {
        private static transient /* synthetic */ String GOhCpwUNVz = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        @Override
        public String toString() {
            return this.id + "/" + this.argCount;
        }
    }

    public static interface BuiltinOperation {
        public <T> @Nullable T run(DynamicOps<T> var1, List<T> var2, ParseState<StringReader> var3);
    }
}

