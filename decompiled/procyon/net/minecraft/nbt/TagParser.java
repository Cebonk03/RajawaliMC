// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.nbt;

import java.util.function.Function;
import com.mojang.brigadier.Message;
import net.minecraft.network.chat.Component;
import java.util.Objects;
import com.mojang.serialization.Lifecycle;
import com.mojang.serialization.DataResult;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.ImmutableStringReader;
import com.mojang.brigadier.StringReader;
import net.minecraft.util.parsing.packrat.commands.Grammar;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.Codec;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;

public class TagParser<T>
{
    public static final SimpleCommandExceptionType ERROR_TRAILING_DATA;
    public static final SimpleCommandExceptionType ERROR_EXPECTED_COMPOUND;
    public static final char ELEMENT_SEPARATOR = ',';
    public static final char NAME_VALUE_SEPARATOR = ':';
    private static final TagParser<Tag> NBT_OPS_PARSER;
    public static final Codec<CompoundTag> FLATTENED_CODEC;
    public static final Codec<CompoundTag> LENIENT_CODEC;
    private final DynamicOps<T> ops;
    private final Grammar<T> grammar;
    
    private TagParser(final DynamicOps<T> ops, final Grammar<T> grammar) {
        this.ops = ops;
        this.grammar = grammar;
    }
    
    public DynamicOps<T> getOps() {
        return this.ops;
    }
    
    public static <T> TagParser<T> create(final DynamicOps<T> ops) {
        return new TagParser<T>(ops, SnbtGrammar.createParser(ops));
    }
    
    private static CompoundTag castToCompoundOrThrow(final StringReader reader, final Tag tag) throws CommandSyntaxException {
        if (tag instanceof final CompoundTag compoundTag) {
            return compoundTag;
        }
        throw TagParser.ERROR_EXPECTED_COMPOUND.createWithContext(reader);
    }
    
    public static CompoundTag parseCompoundFully(final String data) throws CommandSyntaxException {
        final StringReader stringReader = new StringReader(data);
        return castToCompoundOrThrow(stringReader, TagParser.NBT_OPS_PARSER.parseFully(stringReader));
    }
    
    public T parseFully(final String text) throws CommandSyntaxException {
        return this.parseFully(new StringReader(text));
    }
    
    public T parseFully(final StringReader reader) throws CommandSyntaxException {
        final T object = this.grammar.parseForCommands(reader);
        reader.skipWhitespace();
        if (reader.canRead()) {
            throw TagParser.ERROR_TRAILING_DATA.createWithContext(reader);
        }
        return object;
    }
    
    public T parseAsArgument(final StringReader reader) throws CommandSyntaxException {
        return this.grammar.parseForCommands(reader);
    }
    
    public static CompoundTag parseCompoundAsArgument(final StringReader reader) throws CommandSyntaxException {
        final Tag tag = TagParser.NBT_OPS_PARSER.parseAsArgument(reader);
        return castToCompoundOrThrow(reader, tag);
    }
    
    static {
        ERROR_TRAILING_DATA = new SimpleCommandExceptionType(Component.translatable("argument.nbt.trailing"));
        ERROR_EXPECTED_COMPOUND = new SimpleCommandExceptionType(Component.translatable("argument.nbt.expected.compound"));
        NBT_OPS_PARSER = create((DynamicOps<Tag>)NbtOps.INSTANCE);
        FLATTENED_CODEC = Codec.STRING.comapFlatMap(string -> {
            try {
                final Tag tag = TagParser.NBT_OPS_PARSER.parseFully(string);
                Object o;
                if (tag instanceof final CompoundTag compoundTag) {
                    o = DataResult.success(compoundTag, Lifecycle.stable());
                }
                else {
                    o = DataResult.error(() -> "Expected compound tag, got " + String.valueOf(tag));
                }
                return (DataResult<? extends CompoundTag>)(DataResult<? extends CompoundTag>)o;
            }
            catch (final CommandSyntaxException var3) {
                final CommandSyntaxException obj;
                Objects.requireNonNull(obj);
                return (DataResult<? extends CompoundTag>)(DataResult<? extends CompoundTag>)DataResult.error(obj::getMessage);
            }
        }, (Function<? super CompoundTag, ?>)CompoundTag::toString);
        LENIENT_CODEC = Codec.withAlternative(TagParser.FLATTENED_CODEC, CompoundTag.CODEC);
    }
}
