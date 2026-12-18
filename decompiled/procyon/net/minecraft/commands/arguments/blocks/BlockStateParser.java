// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.commands.arguments.blocks;

import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.network.chat.Component;
import com.mojang.brigadier.Message;
import java.util.Optional;
import net.minecraft.nbt.TagParser;
import com.mojang.brigadier.ImmutableStringReader;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.tags.TagKey;
import net.minecraft.core.Holder;
import java.util.Iterator;
import java.util.Locale;
import com.mojang.datafixers.util.Either;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.google.common.collect.Maps;
import net.minecraft.core.HolderSet;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.state.properties.Property;
import java.util.Map;
import com.mojang.brigadier.StringReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.core.HolderLookup;
import com.mojang.brigadier.suggestion.Suggestions;
import java.util.concurrent.CompletableFuture;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.util.function.Function;
import com.mojang.brigadier.exceptions.Dynamic3CommandExceptionType;
import com.mojang.brigadier.exceptions.Dynamic2CommandExceptionType;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;

public class BlockStateParser
{
    public static final SimpleCommandExceptionType ERROR_NO_TAGS_ALLOWED;
    public static final DynamicCommandExceptionType ERROR_UNKNOWN_BLOCK;
    public static final Dynamic2CommandExceptionType ERROR_UNKNOWN_PROPERTY;
    public static final Dynamic2CommandExceptionType ERROR_DUPLICATE_PROPERTY;
    public static final Dynamic3CommandExceptionType ERROR_INVALID_VALUE;
    public static final Dynamic2CommandExceptionType ERROR_EXPECTED_VALUE;
    public static final SimpleCommandExceptionType ERROR_EXPECTED_END_OF_PROPERTIES;
    public static final DynamicCommandExceptionType ERROR_UNKNOWN_TAG;
    private static final char SYNTAX_START_PROPERTIES = '[';
    private static final char SYNTAX_START_NBT = '{';
    private static final char SYNTAX_END_PROPERTIES = ']';
    private static final char SYNTAX_EQUALS = '=';
    private static final char SYNTAX_PROPERTY_SEPARATOR = ',';
    private static final char SYNTAX_TAG = '#';
    private static final Function<SuggestionsBuilder, CompletableFuture<Suggestions>> SUGGEST_NOTHING;
    private final HolderLookup<Block> blocks;
    private final StringReader reader;
    private final boolean forTesting;
    private final boolean allowNbt;
    private final Map<Property<?>, Comparable<?>> properties;
    private final Map<String, String> vagueProperties;
    private Identifier id;
    private StateDefinition<Block, BlockState> definition;
    private BlockState state;
    private CompoundTag nbt;
    private HolderSet<Block> tag;
    private Function<SuggestionsBuilder, CompletableFuture<Suggestions>> suggestions;
    
    private BlockStateParser(final HolderLookup<Block> blocks, final StringReader reader, final boolean forTesting, final boolean allowNbt) {
        this.properties = (Map<Property<?>, Comparable<?>>)Maps.newLinkedHashMap();
        this.vagueProperties = (Map<String, String>)Maps.newHashMap();
        this.id = Identifier.withDefaultNamespace("");
        this.suggestions = BlockStateParser.SUGGEST_NOTHING;
        this.blocks = blocks;
        this.reader = reader;
        this.forTesting = forTesting;
        this.allowNbt = allowNbt;
    }
    
    public static BlockResult parseForBlock(final HolderLookup<Block> lookup, final String input, final boolean allowNbt) throws CommandSyntaxException {
        return parseForBlock(lookup, new StringReader(input), allowNbt);
    }
    
    public static BlockResult parseForBlock(final HolderLookup<Block> lookup, final StringReader reader, final boolean allowNbt) throws CommandSyntaxException {
        final int cursor = reader.getCursor();
        try {
            final BlockStateParser blockStateParser = new BlockStateParser(lookup, reader, false, allowNbt);
            blockStateParser.parse();
            return new BlockResult(blockStateParser.state, blockStateParser.properties, blockStateParser.nbt);
        }
        catch (final CommandSyntaxException var5) {
            reader.setCursor(cursor);
            throw var5;
        }
    }
    
    public static Either<BlockResult, TagResult> parseForTesting(final HolderLookup<Block> lookup, final String input, final boolean allowNbt) throws CommandSyntaxException {
        return parseForTesting(lookup, new StringReader(input), allowNbt);
    }
    
    public static Either<BlockResult, TagResult> parseForTesting(final HolderLookup<Block> lookup, final StringReader reader, final boolean allowNbt) throws CommandSyntaxException {
        final int cursor = reader.getCursor();
        try {
            final BlockStateParser blockStateParser = new BlockStateParser(lookup, reader, true, allowNbt);
            blockStateParser.parse();
            return (blockStateParser.tag != null) ? Either.right(new TagResult(blockStateParser.tag, blockStateParser.vagueProperties, blockStateParser.nbt)) : Either.left(new BlockResult(blockStateParser.state, blockStateParser.properties, blockStateParser.nbt));
        }
        catch (final CommandSyntaxException var5) {
            reader.setCursor(cursor);
            throw var5;
        }
    }
    
    public static CompletableFuture<Suggestions> fillSuggestions(final HolderLookup<Block> lookup, final SuggestionsBuilder builder, final boolean forTesting, final boolean allowNbt) {
        final StringReader stringReader = new StringReader(builder.getInput());
        stringReader.setCursor(builder.getStart());
        final BlockStateParser blockStateParser = new BlockStateParser(lookup, stringReader, forTesting, allowNbt);
        try {
            blockStateParser.parse();
        }
        catch (final CommandSyntaxException ex) {}
        return blockStateParser.suggestions.apply(builder.createOffset(stringReader.getCursor()));
    }
    
    private void parse() throws CommandSyntaxException {
        if (this.forTesting) {
            this.suggestions = this::suggestBlockIdOrTag;
        }
        else {
            this.suggestions = this::suggestItem;
        }
        if (this.reader.canRead() && this.reader.peek() == '#') {
            this.readTag();
            this.suggestions = this::suggestOpenVaguePropertiesOrNbt;
            if (this.reader.canRead() && this.reader.peek() == '[') {
                this.readVagueProperties();
                this.suggestions = this::suggestOpenNbt;
            }
        }
        else {
            this.readBlock();
            this.suggestions = this::suggestOpenPropertiesOrNbt;
            if (this.reader.canRead() && this.reader.peek() == '[') {
                this.readProperties();
                this.suggestions = this::suggestOpenNbt;
            }
        }
        if (this.allowNbt && this.reader.canRead() && this.reader.peek() == '{') {
            this.suggestions = BlockStateParser.SUGGEST_NOTHING;
            this.readNbt();
        }
    }
    
    private CompletableFuture<Suggestions> suggestPropertyNameOrEnd(final SuggestionsBuilder builder) {
        if (builder.getRemaining().isEmpty()) {
            builder.suggest(String.valueOf(']'));
        }
        return this.suggestPropertyName(builder);
    }
    
    private CompletableFuture<Suggestions> suggestVaguePropertyNameOrEnd(final SuggestionsBuilder builder) {
        if (builder.getRemaining().isEmpty()) {
            builder.suggest(String.valueOf(']'));
        }
        return this.suggestVaguePropertyName(builder);
    }
    
    private CompletableFuture<Suggestions> suggestPropertyName(final SuggestionsBuilder builder) {
        final String string = builder.getRemaining().toLowerCase(Locale.ROOT);
        for (Property<?> property : this.state.getProperties()) {
            if (!this.properties.containsKey(property) && property.getName().startsWith(string)) {
                builder.suggest(property.getName());
            }
        }
        return builder.buildFuture();
    }
    
    private CompletableFuture<Suggestions> suggestVaguePropertyName(final SuggestionsBuilder builder) {
        final String string = builder.getRemaining().toLowerCase(Locale.ROOT);
        if (this.tag != null) {
            for (Holder<Block> holder : this.tag) {
                for (Property<?> property : holder.value().getStateDefinition().getProperties()) {
                    if (!this.vagueProperties.containsKey(property.getName()) && property.getName().startsWith(string)) {
                        builder.suggest(property.getName());
                    }
                }
            }
        }
        return builder.buildFuture();
    }
    
    private CompletableFuture<Suggestions> suggestOpenNbt(final SuggestionsBuilder builder) {
        if (builder.getRemaining().isEmpty() && this.hasBlockEntity()) {
            builder.suggest(String.valueOf('{'));
        }
        return builder.buildFuture();
    }
    
    private boolean hasBlockEntity() {
        if (this.state != null) {
            return this.state.hasBlockEntity();
        }
        if (this.tag != null) {
            for (final Holder<Block> holder : this.tag) {
                if (holder.value().defaultBlockState().hasBlockEntity()) {
                    return true;
                }
            }
        }
        return false;
    }
    
    private CompletableFuture<Suggestions> suggestEquals(final SuggestionsBuilder builder) {
        if (builder.getRemaining().isEmpty()) {
            builder.suggest(String.valueOf('='));
        }
        return builder.buildFuture();
    }
    
    private CompletableFuture<Suggestions> suggestNextPropertyOrEnd(final SuggestionsBuilder builder) {
        if (builder.getRemaining().isEmpty()) {
            builder.suggest(String.valueOf(']'));
        }
        if (builder.getRemaining().isEmpty() && this.properties.size() < this.state.getProperties().size()) {
            builder.suggest(String.valueOf(','));
        }
        return builder.buildFuture();
    }
    
    private static <T extends Comparable<T>> SuggestionsBuilder addSuggestions(final SuggestionsBuilder builder, final Property<T> property) {
        for (final T comparable : property.getPossibleValues()) {
            if (comparable instanceof final Integer integer) {
                builder.suggest(integer);
            }
            else {
                builder.suggest(property.getName(comparable));
            }
        }
        return builder;
    }
    
    private CompletableFuture<Suggestions> suggestVaguePropertyValue(final SuggestionsBuilder builder, final String propertyName) {
        boolean flag = false;
        if (this.tag != null) {
            for (final Holder<Block> holder : this.tag) {
                final Block block = holder.value();
                final Property<?> property = block.getStateDefinition().getProperty(propertyName);
                if (property != null) {
                    addSuggestions(builder, property);
                }
                if (!flag) {
                    for (final Property<?> property2 : block.getStateDefinition().getProperties()) {
                        if (!this.vagueProperties.containsKey(property2.getName())) {
                            flag = true;
                            break;
                        }
                    }
                }
            }
        }
        if (flag) {
            builder.suggest(String.valueOf(','));
        }
        builder.suggest(String.valueOf(']'));
        return builder.buildFuture();
    }
    
    private CompletableFuture<Suggestions> suggestOpenVaguePropertiesOrNbt(final SuggestionsBuilder builder) {
        if (builder.getRemaining().isEmpty() && this.tag != null) {
            boolean flag = false;
            boolean flag2 = false;
            for (final Holder<Block> holder : this.tag) {
                final Block block = holder.value();
                flag |= !block.getStateDefinition().getProperties().isEmpty();
                flag2 |= block.defaultBlockState().hasBlockEntity();
                if (flag && flag2) {
                    break;
                }
            }
            if (flag) {
                builder.suggest(String.valueOf('['));
            }
            if (flag2) {
                builder.suggest(String.valueOf('{'));
            }
        }
        return builder.buildFuture();
    }
    
    private CompletableFuture<Suggestions> suggestOpenPropertiesOrNbt(final SuggestionsBuilder builder) {
        if (builder.getRemaining().isEmpty()) {
            if (!this.definition.getProperties().isEmpty()) {
                builder.suggest(String.valueOf('['));
            }
            if (this.state.hasBlockEntity()) {
                builder.suggest(String.valueOf('{'));
            }
        }
        return builder.buildFuture();
    }
    
    private CompletableFuture<Suggestions> suggestTag(final SuggestionsBuilder builder) {
        return SharedSuggestionProvider.suggestResource(this.blocks.listTagIds().map((Function<? super TagKey<Block>, ? extends Identifier>)TagKey::location), builder, String.valueOf('#'));
    }
    
    private CompletableFuture<Suggestions> suggestItem(final SuggestionsBuilder builder) {
        return SharedSuggestionProvider.suggestResource(this.blocks.listElementIds().map((Function<? super ResourceKey<Block>, ? extends Identifier>)ResourceKey::identifier), builder);
    }
    
    private CompletableFuture<Suggestions> suggestBlockIdOrTag(final SuggestionsBuilder builder) {
        this.suggestTag(builder);
        this.suggestItem(builder);
        return builder.buildFuture();
    }
    
    private void readBlock() throws CommandSyntaxException {
        final int cursor = this.reader.getCursor();
        this.id = Identifier.read(this.reader);
        final Block block = this.blocks.get(ResourceKey.create((ResourceKey<? extends Registry<Block>>)Registries.BLOCK, this.id)).orElseThrow(() -> {
            this.reader.setCursor(cursor);
            return BlockStateParser.ERROR_UNKNOWN_BLOCK.createWithContext(this.reader, this.id.toString());
        }).value();
        this.definition = block.getStateDefinition();
        this.state = block.defaultBlockState();
    }
    
    private void readTag() throws CommandSyntaxException {
        if (!this.forTesting) {
            throw BlockStateParser.ERROR_NO_TAGS_ALLOWED.createWithContext(this.reader);
        }
        final int cursor = this.reader.getCursor();
        this.reader.expect('#');
        this.suggestions = this::suggestTag;
        final Identifier identifier = Identifier.read(this.reader);
        this.tag = this.blocks.get(TagKey.create((ResourceKey<? extends Registry<Block>>)Registries.BLOCK, identifier)).orElseThrow(() -> {
            this.reader.setCursor(cursor);
            return BlockStateParser.ERROR_UNKNOWN_TAG.createWithContext(this.reader, identifier.toString());
        });
    }
    
    private void readProperties() throws CommandSyntaxException {
        this.reader.skip();
        this.suggestions = this::suggestPropertyNameOrEnd;
        this.reader.skipWhitespace();
        while (this.reader.canRead() && this.reader.peek() != ']') {
            this.reader.skipWhitespace();
            final int cursor = this.reader.getCursor();
            final String string = this.reader.readString();
            final Property<?> property = this.definition.getProperty(string);
            if (property == null) {
                this.reader.setCursor(cursor);
                throw BlockStateParser.ERROR_UNKNOWN_PROPERTY.createWithContext(this.reader, this.id.toString(), string);
            }
            if (this.properties.containsKey(property)) {
                this.reader.setCursor(cursor);
                throw BlockStateParser.ERROR_DUPLICATE_PROPERTY.createWithContext(this.reader, this.id.toString(), string);
            }
            this.reader.skipWhitespace();
            this.suggestions = this::suggestEquals;
            if (!this.reader.canRead() || this.reader.peek() != '=') {
                throw BlockStateParser.ERROR_EXPECTED_VALUE.createWithContext(this.reader, this.id.toString(), string);
            }
            this.reader.skip();
            this.reader.skipWhitespace();
            this.suggestions = (Function<SuggestionsBuilder, CompletableFuture<Suggestions>>)(builder -> addSuggestions(builder, (Property<Comparable>)property).buildFuture());
            final int cursor2 = this.reader.getCursor();
            this.setValue(property, this.reader.readString(), cursor2);
            this.suggestions = this::suggestNextPropertyOrEnd;
            this.reader.skipWhitespace();
            if (!this.reader.canRead()) {
                continue;
            }
            if (this.reader.peek() != ',') {
                if (this.reader.peek() != ']') {
                    throw BlockStateParser.ERROR_EXPECTED_END_OF_PROPERTIES.createWithContext(this.reader);
                }
                break;
            }
            else {
                this.reader.skip();
                this.suggestions = this::suggestPropertyName;
            }
        }
        if (this.reader.canRead()) {
            this.reader.skip();
            return;
        }
        throw BlockStateParser.ERROR_EXPECTED_END_OF_PROPERTIES.createWithContext(this.reader);
    }
    
    private void readVagueProperties() throws CommandSyntaxException {
        this.reader.skip();
        this.suggestions = this::suggestVaguePropertyNameOrEnd;
        int i = -1;
        this.reader.skipWhitespace();
        while (this.reader.canRead() && this.reader.peek() != ']') {
            this.reader.skipWhitespace();
            final int cursor = this.reader.getCursor();
            final String string = this.reader.readString();
            if (this.vagueProperties.containsKey(string)) {
                this.reader.setCursor(cursor);
                throw BlockStateParser.ERROR_DUPLICATE_PROPERTY.createWithContext(this.reader, this.id.toString(), string);
            }
            this.reader.skipWhitespace();
            if (!this.reader.canRead() || this.reader.peek() != '=') {
                this.reader.setCursor(cursor);
                throw BlockStateParser.ERROR_EXPECTED_VALUE.createWithContext(this.reader, this.id.toString(), string);
            }
            this.reader.skip();
            this.reader.skipWhitespace();
            this.suggestions = (Function<SuggestionsBuilder, CompletableFuture<Suggestions>>)(builder -> this.suggestVaguePropertyValue(builder, string));
            i = this.reader.getCursor();
            final String string2 = this.reader.readString();
            this.vagueProperties.put(string, string2);
            this.reader.skipWhitespace();
            if (!this.reader.canRead()) {
                continue;
            }
            i = -1;
            if (this.reader.peek() != ',') {
                if (this.reader.peek() != ']') {
                    throw BlockStateParser.ERROR_EXPECTED_END_OF_PROPERTIES.createWithContext(this.reader);
                }
                break;
            }
            else {
                this.reader.skip();
                this.suggestions = this::suggestVaguePropertyName;
            }
        }
        if (this.reader.canRead()) {
            this.reader.skip();
            return;
        }
        if (i >= 0) {
            this.reader.setCursor(i);
        }
        throw BlockStateParser.ERROR_EXPECTED_END_OF_PROPERTIES.createWithContext(this.reader);
    }
    
    private void readNbt() throws CommandSyntaxException {
        this.nbt = TagParser.parseCompoundAsArgument(this.reader);
    }
    
    private <T extends Comparable<T>> void setValue(final Property<T> property, final String value, final int valuePosition) throws CommandSyntaxException {
        final Optional<T> value2 = property.getValue(value);
        if (value2.isPresent()) {
            this.state = ((StateHolder<O, BlockState>)this.state).setValue(property, value2.get());
            this.properties.put((Property<?>)property, (Object)value2.get());
            return;
        }
        this.reader.setCursor(valuePosition);
        throw BlockStateParser.ERROR_INVALID_VALUE.createWithContext(this.reader, this.id.toString(), property.getName(), value);
    }
    
    public static String serialize(final BlockState state) {
        final StringBuilder stringBuilder = new StringBuilder(state.getBlockHolder().unwrapKey().map(blockKey -> blockKey.identifier().toString()).orElse("air"));
        if (!state.getProperties().isEmpty()) {
            stringBuilder.append('[');
            boolean flag = false;
            for (final Map.Entry<Property<?>, Comparable<?>> entry : state.getValues().entrySet()) {
                if (flag) {
                    stringBuilder.append(',');
                }
                appendProperty(stringBuilder, entry.getKey(), entry.getValue());
                flag = true;
            }
            stringBuilder.append(']');
        }
        return stringBuilder.toString();
    }
    
    private static <T extends Comparable<T>> void appendProperty(final StringBuilder builder, final Property<T> property, final Comparable<?> value) {
        builder.append(property.getName());
        builder.append('=');
        builder.append(property.getName((T)value));
    }
    
    static {
        ERROR_NO_TAGS_ALLOWED = new SimpleCommandExceptionType(Component.translatable("argument.block.tag.disallowed"));
        ERROR_UNKNOWN_BLOCK = new DynamicCommandExceptionType(block -> Component.translatableEscape("argument.block.id.invalid", block));
        ERROR_UNKNOWN_PROPERTY = new Dynamic2CommandExceptionType((block, property) -> Component.translatableEscape("argument.block.property.unknown", block, property));
        ERROR_DUPLICATE_PROPERTY = new Dynamic2CommandExceptionType((property, block) -> Component.translatableEscape("argument.block.property.duplicate", block, property));
        ERROR_INVALID_VALUE = new Dynamic3CommandExceptionType((block, value, property) -> Component.translatableEscape("argument.block.property.invalid", block, property, value));
        ERROR_EXPECTED_VALUE = new Dynamic2CommandExceptionType((property, block) -> Component.translatableEscape("argument.block.property.novalue", block, property));
        ERROR_EXPECTED_END_OF_PROPERTIES = new SimpleCommandExceptionType(Component.translatable("argument.block.property.unclosed"));
        ERROR_UNKNOWN_TAG = new DynamicCommandExceptionType(blockTag -> Component.translatableEscape("arguments.block.tag.unknown", blockTag));
        SUGGEST_NOTHING = SuggestionsBuilder::buildFuture;
    }
    
    record BlockResult(BlockState blockState, Map<Property<?>, Comparable<?>> properties, CompoundTag nbt) {}
    
    record TagResult(HolderSet<Block> tag, Map<String, String> vagueProperties, CompoundTag nbt) {}
}
