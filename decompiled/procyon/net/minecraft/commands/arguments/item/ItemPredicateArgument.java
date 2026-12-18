// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.commands.arguments.item;

import java.util.Optional;
import net.minecraft.resources.RegistryOps;
import net.minecraft.tags.TagKey;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.component.predicates.DataComponentPredicate;
import net.minecraft.world.item.Item;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.Dynamic;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.serialization.Codec;
import com.mojang.brigadier.ImmutableStringReader;
import com.mojang.serialization.Decoder;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import java.util.Arrays;
import net.minecraft.network.chat.Component;
import com.mojang.brigadier.Message;
import net.minecraft.advancements.criterion.MinMaxBounds;
import net.minecraft.commands.CommandSourceStack;
import com.mojang.brigadier.context.CommandContext;
import java.util.Objects;
import java.util.List;
import net.minecraft.util.Util;
import net.minecraft.core.HolderLookup;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.world.item.ItemStack;
import java.util.function.Predicate;
import net.minecraft.util.Unit;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.Holder;
import java.util.Map;
import net.minecraft.resources.Identifier;
import com.mojang.brigadier.exceptions.Dynamic2CommandExceptionType;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import java.util.Collection;
import net.minecraft.util.parsing.packrat.commands.ParserBasedArgument;

public class ItemPredicateArgument extends ParserBasedArgument<Result>
{
    private static final Collection<String> EXAMPLES;
    static final DynamicCommandExceptionType ERROR_UNKNOWN_ITEM;
    static final DynamicCommandExceptionType ERROR_UNKNOWN_TAG;
    static final DynamicCommandExceptionType ERROR_UNKNOWN_COMPONENT;
    static final Dynamic2CommandExceptionType ERROR_MALFORMED_COMPONENT;
    static final DynamicCommandExceptionType ERROR_UNKNOWN_PREDICATE;
    static final Dynamic2CommandExceptionType ERROR_MALFORMED_PREDICATE;
    private static final Identifier COUNT_ID;
    static final Map<Identifier, ComponentWrapper> PSEUDO_COMPONENTS;
    static final Map<Identifier, PredicateWrapper> PSEUDO_PREDICATES;
    
    private static PredicateWrapper createComponentExistencePredicate(final Holder.Reference<DataComponentType<?>> reference) {
        final Predicate<ItemStack> predicate = itemStack -> itemStack.has(reference.value());
        return new PredicateWrapper(reference.key().identifier(), Unit.CODEC.map(unit -> predicate));
    }
    
    public ItemPredicateArgument(final CommandBuildContext context) {
        super(ComponentPredicateParser.createGrammar((ComponentPredicateParser.Context<Object, Object, Object>)new Context(context)).mapResult(list -> {
            Util.allOf(list);
            final Object obj;
            Objects.requireNonNull(obj);
            return obj::test;
        }));
    }
    
    public static ItemPredicateArgument itemPredicate(final CommandBuildContext context) {
        return new ItemPredicateArgument(context);
    }
    
    public static Result getItemPredicate(final CommandContext<CommandSourceStack> context, final String name) {
        return context.getArgument(name, Result.class);
    }
    
    @Override
    public Collection<String> getExamples() {
        return ItemPredicateArgument.EXAMPLES;
    }
    
    static {
        EXAMPLES = Arrays.asList("stick", "minecraft:stick", "#stick", "#stick{foo:'bar'}");
        ERROR_UNKNOWN_ITEM = new DynamicCommandExceptionType(item -> Component.translatableEscape("argument.item.id.invalid", item));
        ERROR_UNKNOWN_TAG = new DynamicCommandExceptionType(tag -> Component.translatableEscape("arguments.item.tag.unknown", tag));
        ERROR_UNKNOWN_COMPONENT = new DynamicCommandExceptionType(component -> Component.translatableEscape("arguments.item.component.unknown", component));
        ERROR_MALFORMED_COMPONENT = new Dynamic2CommandExceptionType((component, value) -> Component.translatableEscape("arguments.item.component.malformed", component, value));
        ERROR_UNKNOWN_PREDICATE = new DynamicCommandExceptionType(predicate -> Component.translatableEscape("arguments.item.predicate.unknown", predicate));
        ERROR_MALFORMED_PREDICATE = new Dynamic2CommandExceptionType((predicate, value) -> Component.translatableEscape("arguments.item.predicate.malformed", predicate, value));
        COUNT_ID = Identifier.withDefaultNamespace("count");
        PSEUDO_COMPONENTS = Stream.of(new ComponentWrapper(ItemPredicateArgument.COUNT_ID, itemStack -> true, MinMaxBounds.Ints.CODEC.map(ints -> itemStack -> ints.matches(itemStack.getCount())))).collect(Collectors.toUnmodifiableMap((Function<? super ComponentWrapper, ? extends Identifier>)ComponentWrapper::id, componentWrapper -> componentWrapper));
        PSEUDO_PREDICATES = Stream.of(new PredicateWrapper(ItemPredicateArgument.COUNT_ID, MinMaxBounds.Ints.CODEC.map(ints -> itemStack -> ints.matches(itemStack.getCount())))).collect(Collectors.toUnmodifiableMap((Function<? super PredicateWrapper, ? extends Identifier>)PredicateWrapper::id, predicateWrapper -> predicateWrapper));
    }
    
    record ComponentWrapper(Identifier id, Predicate<ItemStack> presenceChecker, Decoder<? extends Predicate<ItemStack>> valueChecker) {
        public static <T> ComponentWrapper create(final ImmutableStringReader reader, final Identifier id, final DataComponentType<T> component) throws CommandSyntaxException {
            final Codec<T> codec = component.codec();
            if (codec == null) {
                throw ItemPredicateArgument.ERROR_UNKNOWN_COMPONENT.createWithContext(reader, id);
            }
            return new ComponentWrapper(id, itemStack -> itemStack.has(component), codec.map(object -> itemStack -> {
                final Object object2 = itemStack.get((DataComponentType<?>)component);
                return Objects.equals(object, object2);
            }));
        }
        
        public Predicate<ItemStack> decode(final ImmutableStringReader reader, final Dynamic<?> data) throws CommandSyntaxException {
            final DataResult<? extends Predicate<ItemStack>> dataResult = this.valueChecker.parse(data);
            return (Predicate)dataResult.getOrThrow(string -> ItemPredicateArgument.ERROR_MALFORMED_COMPONENT.createWithContext(reader, this.id.toString(), string));
        }
    }
    
    static class Context implements ComponentPredicateParser.Context<Predicate<ItemStack>, ComponentWrapper, PredicateWrapper>
    {
        private final HolderLookup.Provider registries;
        private final HolderLookup.RegistryLookup<Item> items;
        private final HolderLookup.RegistryLookup<DataComponentType<?>> components;
        private final HolderLookup.RegistryLookup<DataComponentPredicate.Type<?>> predicates;
        
        Context(final HolderLookup.Provider registries) {
            this.registries = registries;
            this.items = registries.lookupOrThrow((ResourceKey<? extends Registry<? extends Item>>)Registries.ITEM);
            this.components = registries.lookupOrThrow((ResourceKey<? extends Registry<? extends DataComponentType<?>>>)Registries.DATA_COMPONENT_TYPE);
            this.predicates = registries.lookupOrThrow((ResourceKey<? extends Registry<? extends DataComponentPredicate.Type<?>>>)Registries.DATA_COMPONENT_PREDICATE_TYPE);
        }
        
        @Override
        public Predicate<ItemStack> forElementType(final ImmutableStringReader reader, final Identifier elementType) throws CommandSyntaxException {
            final Holder.Reference<Item> reference = this.items.get(ResourceKey.create((ResourceKey<? extends Registry<Item>>)Registries.ITEM, elementType)).orElseThrow(() -> ItemPredicateArgument.ERROR_UNKNOWN_ITEM.createWithContext(reader, elementType));
            return itemStack -> itemStack.is(reference);
        }
        
        @Override
        public Predicate<ItemStack> forTagType(final ImmutableStringReader reader, final Identifier tagType) throws CommandSyntaxException {
            final HolderSet<Item> holderSet = this.items.get(TagKey.create((ResourceKey<? extends Registry<Item>>)Registries.ITEM, tagType)).orElseThrow(() -> ItemPredicateArgument.ERROR_UNKNOWN_TAG.createWithContext(reader, tagType));
            return itemStack -> itemStack.is(holderSet);
        }
        
        @Override
        public ComponentWrapper lookupComponentType(final ImmutableStringReader reader, final Identifier componentType) throws CommandSyntaxException {
            final ComponentWrapper componentWrapper = ItemPredicateArgument.PSEUDO_COMPONENTS.get(componentType);
            if (componentWrapper != null) {
                return componentWrapper;
            }
            final DataComponentType<?> dataComponentType = this.components.get(ResourceKey.create((ResourceKey<? extends Registry<DataComponentType<?>>>)Registries.DATA_COMPONENT_TYPE, componentType)).map((Function<? super Holder.Reference<DataComponentType<?>>, ? extends DataComponentType<?>>)Holder::value).orElseThrow(() -> ItemPredicateArgument.ERROR_UNKNOWN_COMPONENT.createWithContext(reader, componentType));
            return ComponentWrapper.create(reader, componentType, dataComponentType);
        }
        
        @Override
        public Predicate<ItemStack> createComponentTest(final ImmutableStringReader reader, final ComponentWrapper context, final Dynamic<?> data) throws CommandSyntaxException {
            return context.decode(reader, RegistryOps.injectRegistryContext(data, this.registries));
        }
        
        @Override
        public Predicate<ItemStack> createComponentTest(final ImmutableStringReader reader, final ComponentWrapper context) {
            return context.presenceChecker;
        }
        
        @Override
        public PredicateWrapper lookupPredicateType(final ImmutableStringReader reader, final Identifier predicateType) throws CommandSyntaxException {
            final PredicateWrapper predicateWrapper = ItemPredicateArgument.PSEUDO_PREDICATES.get(predicateType);
            return (predicateWrapper != null) ? predicateWrapper : this.predicates.get(ResourceKey.create((ResourceKey<? extends Registry<DataComponentPredicate.Type<?>>>)Registries.DATA_COMPONENT_PREDICATE_TYPE, predicateType)).map((Function<? super Holder.Reference<DataComponentPredicate.Type<?>>, ? extends PredicateWrapper>)PredicateWrapper::new).or(() -> this.components.get(ResourceKey.create((ResourceKey<? extends Registry<DataComponentType<?>>>)Registries.DATA_COMPONENT_TYPE, predicateType)).map((Function<? super Holder.Reference<DataComponentType<?>>, ?>)ItemPredicateArgument::createComponentExistencePredicate)).orElseThrow(() -> ItemPredicateArgument.ERROR_UNKNOWN_PREDICATE.createWithContext(reader, predicateType));
        }
        
        @Override
        public Predicate<ItemStack> createPredicateTest(final ImmutableStringReader reader, final PredicateWrapper predicateType, final Dynamic<?> data) throws CommandSyntaxException {
            return predicateType.decode(reader, RegistryOps.injectRegistryContext(data, this.registries));
        }
        
        @Override
        public Stream<Identifier> listElementTypes() {
            return this.items.listElementIds().map((Function<? super ResourceKey<Object>, ? extends Identifier>)ResourceKey::identifier);
        }
        
        @Override
        public Stream<Identifier> listTagTypes() {
            return this.items.listTagIds().map((Function<? super TagKey<Object>, ? extends Identifier>)TagKey::location);
        }
        
        @Override
        public Stream<Identifier> listComponentTypes() {
            return Stream.concat(ItemPredicateArgument.PSEUDO_COMPONENTS.keySet().stream(), this.components.listElements().filter(reference -> !reference.value().isTransient()).map(reference -> reference.key().identifier()));
        }
        
        @Override
        public Stream<Identifier> listPredicateTypes() {
            return Stream.concat(ItemPredicateArgument.PSEUDO_PREDICATES.keySet().stream(), this.predicates.listElementIds().map((Function<? super ResourceKey<Object>, ? extends Identifier>)ResourceKey::identifier));
        }
        
        @Override
        public Predicate<ItemStack> negate(final Predicate<ItemStack> value) {
            return value.negate();
        }
        
        @Override
        public Predicate<ItemStack> anyOf(final List<Predicate<ItemStack>> values) {
            return Util.anyOf((List<? extends Predicate<? super ItemStack>>)values);
        }
    }
    
    record PredicateWrapper(Identifier id, Decoder<? extends Predicate<ItemStack>> type) {
        public PredicateWrapper(final Holder.Reference<DataComponentPredicate.Type<?>> predicate) {
            this(predicate.key().identifier(), predicate.value().codec().map(dataComponentPredicate -> {
                Objects.requireNonNull(dataComponentPredicate);
                return dataComponentPredicate::matches;
            }));
        }
        
        public Predicate<ItemStack> decode(final ImmutableStringReader reader, final Dynamic<?> data) throws CommandSyntaxException {
            final DataResult<? extends Predicate<ItemStack>> dataResult = this.type.parse(data);
            return (Predicate)dataResult.getOrThrow(string -> ItemPredicateArgument.ERROR_MALFORMED_PREDICATE.createWithContext(reader, this.id.toString(), string));
        }
    }
    
    public interface Result extends Predicate<ItemStack>
    {
    }
}
