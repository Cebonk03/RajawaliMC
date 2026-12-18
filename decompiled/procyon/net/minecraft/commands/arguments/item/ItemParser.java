// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.commands.arguments.item;

import java.util.Map;
import java.util.Locale;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.core.registries.BuiltInRegistries;
import java.util.Set;
import it.unimi.dsi.fastutil.objects.ReferenceArraySet;
import net.minecraft.resources.Identifier;
import net.minecraft.network.chat.Component;
import com.mojang.brigadier.Message;
import net.minecraft.util.Unit;
import com.mojang.serialization.DataResult;
import net.minecraft.core.component.DataComponentMap;
import com.mojang.brigadier.ImmutableStringReader;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.component.PatchedDataComponentMap;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.Objects;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.Holder;
import org.apache.commons.lang3.mutable.MutableObject;
import com.mojang.brigadier.StringReader;
import com.mojang.serialization.DynamicOps;
import net.minecraft.nbt.NbtOps;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.TagParser;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.RegistryOps;
import net.minecraft.world.item.Item;
import net.minecraft.core.HolderLookup;
import com.mojang.brigadier.suggestion.Suggestions;
import java.util.concurrent.CompletableFuture;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.util.function.Function;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.mojang.brigadier.exceptions.Dynamic2CommandExceptionType;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;

public class ItemParser
{
    static final DynamicCommandExceptionType ERROR_UNKNOWN_ITEM;
    static final DynamicCommandExceptionType ERROR_UNKNOWN_COMPONENT;
    static final Dynamic2CommandExceptionType ERROR_MALFORMED_COMPONENT;
    static final SimpleCommandExceptionType ERROR_EXPECTED_COMPONENT;
    static final DynamicCommandExceptionType ERROR_REPEATED_COMPONENT;
    private static final DynamicCommandExceptionType ERROR_MALFORMED_ITEM;
    public static final char SYNTAX_START_COMPONENTS = '[';
    public static final char SYNTAX_END_COMPONENTS = ']';
    public static final char SYNTAX_COMPONENT_SEPARATOR = ',';
    public static final char SYNTAX_COMPONENT_ASSIGNMENT = '=';
    public static final char SYNTAX_REMOVED_COMPONENT = '!';
    static final Function<SuggestionsBuilder, CompletableFuture<Suggestions>> SUGGEST_NOTHING;
    final HolderLookup.RegistryLookup<Item> items;
    final RegistryOps<Tag> registryOps;
    final TagParser<Tag> tagParser;
    
    public ItemParser(final HolderLookup.Provider registries) {
        this.items = registries.lookupOrThrow((ResourceKey<? extends Registry<? extends Item>>)Registries.ITEM);
        this.registryOps = registries.createSerializationContext((DynamicOps<Tag>)NbtOps.INSTANCE);
        this.tagParser = TagParser.create(this.registryOps);
    }
    
    public ItemResult parse(final StringReader reader) throws CommandSyntaxException {
        final MutableObject<Holder<Item>> mutableObject = new MutableObject<Holder<Item>>();
        final DataComponentPatch.Builder builder = DataComponentPatch.builder();
        this.parse(reader, new Visitor(this) {
            @Override
            public void visitItem(final Holder<Item> item) {
                mutableObject.setValue(item);
            }
            
            @Override
            public <T> void visitComponent(final DataComponentType<T> component, final T value) {
                builder.set(component, value);
            }
            
            @Override
            public <T> void visitRemovedComponent(final DataComponentType<T> component) {
                builder.remove(component);
            }
        });
        final Holder<Item> holder = Objects.requireNonNull(mutableObject.get(), "Parser gave no item");
        final DataComponentPatch dataComponentPatch = builder.build();
        validateComponents(reader, holder, dataComponentPatch);
        return new ItemResult(holder, dataComponentPatch);
    }
    
    private static void validateComponents(final StringReader reader, final Holder<Item> item, final DataComponentPatch components) throws CommandSyntaxException {
        final DataComponentMap dataComponentMap = PatchedDataComponentMap.fromPatch(item.value().components(), components);
        final DataResult<Unit> dataResult = ItemStack.validateComponents(dataComponentMap);
        dataResult.getOrThrow(value -> ItemParser.ERROR_MALFORMED_ITEM.createWithContext(reader, value));
    }
    
    public void parse(final StringReader reader, final Visitor visitor) throws CommandSyntaxException {
        final int cursor = reader.getCursor();
        try {
            new State(reader, visitor).parse();
        }
        catch (final CommandSyntaxException var5) {
            reader.setCursor(cursor);
            throw var5;
        }
    }
    
    public CompletableFuture<Suggestions> fillSuggestions(final SuggestionsBuilder builder) {
        final StringReader stringReader = new StringReader(builder.getInput());
        stringReader.setCursor(builder.getStart());
        final SuggestionsVisitor suggestionsVisitor = new SuggestionsVisitor();
        final State state = new State(stringReader, suggestionsVisitor);
        try {
            state.parse();
        }
        catch (final CommandSyntaxException ex) {}
        return suggestionsVisitor.resolveSuggestions(builder, stringReader);
    }
    
    static {
        ERROR_UNKNOWN_ITEM = new DynamicCommandExceptionType(itemId -> Component.translatableEscape("argument.item.id.invalid", itemId));
        ERROR_UNKNOWN_COMPONENT = new DynamicCommandExceptionType(itemTag -> Component.translatableEscape("arguments.item.component.unknown", itemTag));
        ERROR_MALFORMED_COMPONENT = new Dynamic2CommandExceptionType((component, value) -> Component.translatableEscape("arguments.item.component.malformed", component, value));
        ERROR_EXPECTED_COMPONENT = new SimpleCommandExceptionType(Component.translatable("arguments.item.component.expected"));
        ERROR_REPEATED_COMPONENT = new DynamicCommandExceptionType(component -> Component.translatableEscape("arguments.item.component.repeated", component));
        ERROR_MALFORMED_ITEM = new DynamicCommandExceptionType(item -> Component.translatableEscape("arguments.item.malformed", item));
        SUGGEST_NOTHING = SuggestionsBuilder::buildFuture;
    }
    
    record ItemResult(Holder<Item> item, DataComponentPatch components) {}
    
    class State
    {
        private final StringReader reader;
        private final Visitor visitor;
        
        State(final StringReader reader, final Visitor visitor) {
            this.reader = reader;
            this.visitor = visitor;
        }
        
        public void parse() throws CommandSyntaxException {
            this.visitor.visitSuggestions(this::suggestItem);
            this.readItem();
            this.visitor.visitSuggestions(this::suggestStartComponents);
            if (this.reader.canRead() && this.reader.peek() == '[') {
                this.visitor.visitSuggestions(ItemParser.SUGGEST_NOTHING);
                this.readComponents();
            }
        }
        
        private void readItem() throws CommandSyntaxException {
            final int cursor = this.reader.getCursor();
            final Identifier identifier = Identifier.read(this.reader);
            this.visitor.visitItem(ItemParser.this.items.get(ResourceKey.create((ResourceKey<? extends Registry<Item>>)Registries.ITEM, identifier)).orElseThrow(() -> {
                this.reader.setCursor(cursor);
                return ItemParser.ERROR_UNKNOWN_ITEM.createWithContext(this.reader, identifier);
            }));
        }
        
        private void readComponents() throws CommandSyntaxException {
            this.reader.expect('[');
            this.visitor.visitSuggestions(this::suggestComponentAssignmentOrRemoval);
            final Set<DataComponentType<?>> set = (Set<DataComponentType<?>>)new ReferenceArraySet();
            while (this.reader.canRead() && this.reader.peek() != ']') {
                this.reader.skipWhitespace();
                if (this.reader.canRead() && this.reader.peek() == '!') {
                    this.reader.skip();
                    this.visitor.visitSuggestions(this::suggestComponent);
                    final DataComponentType<?> componentType = readComponentType(this.reader);
                    if (!set.add(componentType)) {
                        throw ItemParser.ERROR_REPEATED_COMPONENT.create(componentType);
                    }
                    this.visitor.visitRemovedComponent(componentType);
                    this.visitor.visitSuggestions(ItemParser.SUGGEST_NOTHING);
                    this.reader.skipWhitespace();
                }
                else {
                    final DataComponentType<?> componentType = readComponentType(this.reader);
                    if (!set.add(componentType)) {
                        throw ItemParser.ERROR_REPEATED_COMPONENT.create(componentType);
                    }
                    this.visitor.visitSuggestions(this::suggestAssignment);
                    this.reader.skipWhitespace();
                    this.reader.expect('=');
                    this.visitor.visitSuggestions(ItemParser.SUGGEST_NOTHING);
                    this.reader.skipWhitespace();
                    this.readComponent(ItemParser.this.tagParser, ItemParser.this.registryOps, componentType);
                    this.reader.skipWhitespace();
                }
                this.visitor.visitSuggestions(this::suggestNextOrEndComponents);
                if (!this.reader.canRead()) {
                    break;
                }
                if (this.reader.peek() != ',') {
                    break;
                }
                this.reader.skip();
                this.reader.skipWhitespace();
                this.visitor.visitSuggestions(this::suggestComponentAssignmentOrRemoval);
                if (!this.reader.canRead()) {
                    throw ItemParser.ERROR_EXPECTED_COMPONENT.createWithContext(this.reader);
                }
            }
            this.reader.expect(']');
            this.visitor.visitSuggestions(ItemParser.SUGGEST_NOTHING);
        }
        
        public static DataComponentType<?> readComponentType(final StringReader reader) throws CommandSyntaxException {
            if (!reader.canRead()) {
                throw ItemParser.ERROR_EXPECTED_COMPONENT.createWithContext(reader);
            }
            final int cursor = reader.getCursor();
            final Identifier identifier = Identifier.read(reader);
            final DataComponentType<?> dataComponentType = BuiltInRegistries.DATA_COMPONENT_TYPE.getValue(identifier);
            if (dataComponentType != null && !dataComponentType.isTransient()) {
                return dataComponentType;
            }
            reader.setCursor(cursor);
            throw ItemParser.ERROR_UNKNOWN_COMPONENT.createWithContext(reader, identifier);
        }
        
        private <T, O> void readComponent(final TagParser<O> tagParser, final RegistryOps<O> ops, final DataComponentType<T> component) throws CommandSyntaxException {
            final int cursor = this.reader.getCursor();
            final O object = tagParser.parseAsArgument(this.reader);
            final DataResult<T> dataResult = component.codecOrThrow().parse(ops, object);
            this.visitor.visitComponent(component, dataResult.getOrThrow(string -> {
                this.reader.setCursor(cursor);
                return ItemParser.ERROR_MALFORMED_COMPONENT.createWithContext(this.reader, component.toString(), string);
            }));
        }
        
        private CompletableFuture<Suggestions> suggestStartComponents(final SuggestionsBuilder builder) {
            if (builder.getRemaining().isEmpty()) {
                builder.suggest(String.valueOf('['));
            }
            return builder.buildFuture();
        }
        
        private CompletableFuture<Suggestions> suggestNextOrEndComponents(final SuggestionsBuilder builder) {
            if (builder.getRemaining().isEmpty()) {
                builder.suggest(String.valueOf(','));
                builder.suggest(String.valueOf(']'));
            }
            return builder.buildFuture();
        }
        
        private CompletableFuture<Suggestions> suggestAssignment(final SuggestionsBuilder builder) {
            if (builder.getRemaining().isEmpty()) {
                builder.suggest(String.valueOf('='));
            }
            return builder.buildFuture();
        }
        
        private CompletableFuture<Suggestions> suggestItem(final SuggestionsBuilder builder) {
            return SharedSuggestionProvider.suggestResource(ItemParser.this.items.listElementIds().map((Function<? super ResourceKey<Object>, ? extends Identifier>)ResourceKey::identifier), builder);
        }
        
        private CompletableFuture<Suggestions> suggestComponentAssignmentOrRemoval(final SuggestionsBuilder builder) {
            builder.suggest(String.valueOf('!'));
            return this.suggestComponent(builder, String.valueOf('='));
        }
        
        private CompletableFuture<Suggestions> suggestComponent(final SuggestionsBuilder builder) {
            return this.suggestComponent(builder, "");
        }
        
        private CompletableFuture<Suggestions> suggestComponent(final SuggestionsBuilder builder, final String suffix) {
            final String string = builder.getRemaining().toLowerCase(Locale.ROOT);
            SharedSuggestionProvider.filterResources((Iterable<Map.Entry<ResourceKey<DataComponentType<?>>, DataComponentType<?>>>)BuiltInRegistries.DATA_COMPONENT_TYPE.entrySet(), string, entry -> entry.getKey().identifier(), entry -> {
                final DataComponentType<?> dataComponentType = entry.getValue();
                if (dataComponentType.codec() != null) {
                    final Identifier identifier = entry.getKey().identifier();
                    builder.suggest(String.valueOf(identifier) + suffix);
                }
                return;
            });
            return builder.buildFuture();
        }
    }
    
    static class SuggestionsVisitor implements Visitor
    {
        private Function<SuggestionsBuilder, CompletableFuture<Suggestions>> suggestions;
        
        SuggestionsVisitor() {
            this.suggestions = ItemParser.SUGGEST_NOTHING;
        }
        
        @Override
        public void visitSuggestions(final Function<SuggestionsBuilder, CompletableFuture<Suggestions>> suggestions) {
            this.suggestions = suggestions;
        }
        
        public CompletableFuture<Suggestions> resolveSuggestions(final SuggestionsBuilder builder, final StringReader reader) {
            return this.suggestions.apply(builder.createOffset(reader.getCursor()));
        }
    }
    
    public interface Visitor
    {
        default void visitItem(final Holder<Item> item) {
        }
        
        default <T> void visitComponent(final DataComponentType<T> component, final T value) {
        }
        
        default <T> void visitRemovedComponent(final DataComponentType<T> component) {
        }
        
        default void visitSuggestions(final Function<SuggestionsBuilder, CompletableFuture<Suggestions>> suggestions) {
        }
    }
}
