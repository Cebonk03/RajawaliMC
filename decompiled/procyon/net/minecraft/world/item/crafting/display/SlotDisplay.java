// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item.crafting.display;

import java.util.function.BiFunction;
import net.minecraft.core.HolderSet;
import net.minecraft.tags.TagKey;
import com.mojang.datafixers.util.Function3;
import net.minecraft.world.item.crafting.SmithingTrimRecipe;
import net.minecraft.util.Util;
import net.minecraft.util.RandomSource;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.equipment.trim.TrimPattern;
import net.minecraft.world.item.Item;
import net.minecraft.core.Holder;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Objects;
import net.minecraft.world.level.block.entity.FuelValues;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.core.registries.Registries;
import com.mojang.serialization.MapCodec;
import java.util.function.Function;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemStack;
import java.util.List;
import net.minecraft.world.flag.FeatureFlagSet;
import java.util.stream.Stream;
import net.minecraft.util.context.ContextMap;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import com.mojang.serialization.Codec;

public interface SlotDisplay
{
    public static final Codec<SlotDisplay> CODEC = BuiltInRegistries.SLOT_DISPLAY.byNameCodec().dispatch((Function<? super SlotDisplay, ? extends Type<?>>)SlotDisplay::type, (Function<? super Type<?>, ? extends MapCodec<? extends SlotDisplay>>)Type::codec);
    public static final StreamCodec<RegistryFriendlyByteBuf, SlotDisplay> STREAM_CODEC = ByteBufCodecs.registry((ResourceKey<? extends Registry<Object>>)Registries.SLOT_DISPLAY).dispatch((Function<? super SlotDisplay, ?>)SlotDisplay::type, (Function<? super Object, ? extends StreamCodec<? super RegistryFriendlyByteBuf, ? extends SlotDisplay>>)Type::streamCodec);
    
     <T> Stream<T> resolve(final ContextMap p0, final DisplayContentsFactory<T> p1);
    
    Type<? extends SlotDisplay> type();
    
    default boolean isEnabled(final FeatureFlagSet enabledFeatures) {
        return true;
    }
    
    default List<ItemStack> resolveForStacks(final ContextMap context) {
        return this.resolve(context, (DisplayContentsFactory<ItemStack>)ItemStackContentsFactory.INSTANCE).toList();
    }
    
    default ItemStack resolveForFirstStack(final ContextMap context) {
        return this.resolve(context, (DisplayContentsFactory<ItemStack>)ItemStackContentsFactory.INSTANCE).findFirst().orElse(ItemStack.EMPTY);
    }
    
    public static class AnyFuel implements SlotDisplay
    {
        public static final AnyFuel INSTANCE;
        public static final MapCodec<AnyFuel> MAP_CODEC;
        public static final StreamCodec<RegistryFriendlyByteBuf, AnyFuel> STREAM_CODEC;
        public static final Type<AnyFuel> TYPE;
        
        private AnyFuel() {
        }
        
        @Override
        public Type<AnyFuel> type() {
            return AnyFuel.TYPE;
        }
        
        @Override
        public String toString() {
            return "<any fuel>";
        }
        
        @Override
        public <T> Stream<T> resolve(final ContextMap context, final DisplayContentsFactory<T> output) {
            if (output instanceof final DisplayContentsFactory.ForStacks forStacks2) {
                final DisplayContentsFactory.ForStacks<T> forStacks = forStacks2;
                final FuelValues fuelValues = context.getOptional(SlotDisplayContext.FUEL_VALUES);
                if (fuelValues != null) {
                    final Stream<Object> stream = fuelValues.fuelItems().stream();
                    final DisplayContentsFactory.ForStacks<T> obj = forStacks;
                    Objects.requireNonNull(obj);
                    return (Stream<T>)stream.map((Function<? super Object, ?>)obj::forStack);
                }
            }
            return Stream.empty();
        }
        
        static {
            INSTANCE = new AnyFuel();
            MAP_CODEC = MapCodec.unit(AnyFuel.INSTANCE);
            STREAM_CODEC = StreamCodec.unit(AnyFuel.INSTANCE);
            TYPE = new Type<AnyFuel>(AnyFuel.MAP_CODEC, AnyFuel.STREAM_CODEC);
        }
    }
    
    record Composite(List<SlotDisplay> contents) implements SlotDisplay {
        public static final MapCodec<Composite> MAP_CODEC;
        public static final StreamCodec<RegistryFriendlyByteBuf, Composite> STREAM_CODEC;
        public static final Type<Composite> TYPE;
        
        @Override
        public Type<Composite> type() {
            return Composite.TYPE;
        }
        
        @Override
        public <T> Stream<T> resolve(final ContextMap context, final DisplayContentsFactory<T> output) {
            return this.contents.stream().flatMap(slotDisplay -> slotDisplay.resolve(context, (DisplayContentsFactory<Object>)output));
        }
        
        @Override
        public boolean isEnabled(final FeatureFlagSet enabledFeatures) {
            return this.contents.stream().allMatch(display -> display.isEnabled(enabledFeatures));
        }
        
        static {
            MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(SlotDisplay.CODEC.listOf().fieldOf("contents").forGetter(Composite::contents)).apply(instance, Composite::new));
            STREAM_CODEC = StreamCodec.composite((StreamCodec<? super RegistryFriendlyByteBuf, List>)SlotDisplay.STREAM_CODEC.apply((StreamCodec.CodecOperation<RegistryFriendlyByteBuf, SlotDisplay, T1>)ByteBufCodecs.list()), Composite::contents, Composite::new);
            TYPE = new Type<Composite>(Composite.MAP_CODEC, Composite.STREAM_CODEC);
        }
    }
    
    public static class Empty implements SlotDisplay
    {
        public static final Empty INSTANCE;
        public static final MapCodec<Empty> MAP_CODEC;
        public static final StreamCodec<RegistryFriendlyByteBuf, Empty> STREAM_CODEC;
        public static final Type<Empty> TYPE;
        
        private Empty() {
        }
        
        @Override
        public Type<Empty> type() {
            return Empty.TYPE;
        }
        
        @Override
        public String toString() {
            return "<empty>";
        }
        
        @Override
        public <T> Stream<T> resolve(final ContextMap context, final DisplayContentsFactory<T> output) {
            return Stream.empty();
        }
        
        static {
            INSTANCE = new Empty();
            MAP_CODEC = MapCodec.unit(Empty.INSTANCE);
            STREAM_CODEC = StreamCodec.unit(Empty.INSTANCE);
            TYPE = new Type<Empty>(Empty.MAP_CODEC, Empty.STREAM_CODEC);
        }
    }
    
    record ItemSlotDisplay(Holder<Item> item) implements SlotDisplay {
        public static final MapCodec<ItemSlotDisplay> MAP_CODEC;
        public static final StreamCodec<RegistryFriendlyByteBuf, ItemSlotDisplay> STREAM_CODEC;
        public static final Type<ItemSlotDisplay> TYPE;
        
        public ItemSlotDisplay(final Item item) {
            this(item.builtInRegistryHolder());
        }
        
        @Override
        public Type<ItemSlotDisplay> type() {
            return ItemSlotDisplay.TYPE;
        }
        
        @Override
        public <T> Stream<T> resolve(final ContextMap context, final DisplayContentsFactory<T> output) {
            Stream<T> stream;
            if (output instanceof final DisplayContentsFactory.ForStacks forStacks2) {
                final DisplayContentsFactory.ForStacks<T> forStacks = forStacks2;
                stream = Stream.of(forStacks.forStack(this.item));
            }
            else {
                stream = Stream.empty();
            }
            return stream;
        }
        
        @Override
        public boolean isEnabled(final FeatureFlagSet enabledFeatures) {
            return this.item.value().isEnabled(enabledFeatures);
        }
        
        static {
            MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(Item.CODEC.fieldOf("item").forGetter(ItemSlotDisplay::item)).apply(instance, ItemSlotDisplay::new));
            STREAM_CODEC = StreamCodec.composite((StreamCodec<? super RegistryFriendlyByteBuf, Holder<Item>>)Item.STREAM_CODEC, ItemSlotDisplay::item, ItemSlotDisplay::new);
            TYPE = new Type<ItemSlotDisplay>(ItemSlotDisplay.MAP_CODEC, ItemSlotDisplay.STREAM_CODEC);
        }
    }
    
    public static class ItemStackContentsFactory implements DisplayContentsFactory.ForStacks<ItemStack>
    {
        public static final ItemStackContentsFactory INSTANCE;
        
        @Override
        public ItemStack forStack(final ItemStack stack) {
            return stack;
        }
        
        static {
            INSTANCE = new ItemStackContentsFactory();
        }
    }
    
    record ItemStackSlotDisplay(ItemStack stack) implements SlotDisplay {
        public static final MapCodec<ItemStackSlotDisplay> MAP_CODEC;
        public static final StreamCodec<RegistryFriendlyByteBuf, ItemStackSlotDisplay> STREAM_CODEC;
        public static final Type<ItemStackSlotDisplay> TYPE;
        
        @Override
        public Type<ItemStackSlotDisplay> type() {
            return ItemStackSlotDisplay.TYPE;
        }
        
        @Override
        public <T> Stream<T> resolve(final ContextMap context, final DisplayContentsFactory<T> output) {
            Stream<T> stream;
            if (output instanceof final DisplayContentsFactory.ForStacks forStacks2) {
                final DisplayContentsFactory.ForStacks<T> forStacks = forStacks2;
                stream = Stream.of(forStacks.forStack(this.stack));
            }
            else {
                stream = Stream.empty();
            }
            return stream;
        }
        
        @Override
        public boolean equals(final Object other) {
            if (this != other) {
                if (other instanceof final ItemStackSlotDisplay itemStackSlotDisplay) {
                    if (ItemStack.matches(this.stack, itemStackSlotDisplay.stack)) {
                        return true;
                    }
                }
                return false;
            }
            return true;
        }
        
        @Override
        public boolean isEnabled(final FeatureFlagSet enabledFeatures) {
            return this.stack.getItem().isEnabled(enabledFeatures);
        }
        
        static {
            MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(ItemStack.STRICT_CODEC.fieldOf("item").forGetter(ItemStackSlotDisplay::stack)).apply(instance, ItemStackSlotDisplay::new));
            STREAM_CODEC = StreamCodec.composite((StreamCodec<? super RegistryFriendlyByteBuf, ItemStack>)ItemStack.STREAM_CODEC, ItemStackSlotDisplay::stack, ItemStackSlotDisplay::new);
            TYPE = new Type<ItemStackSlotDisplay>(ItemStackSlotDisplay.MAP_CODEC, ItemStackSlotDisplay.STREAM_CODEC);
        }
    }
    
    record SmithingTrimDemoSlotDisplay(SlotDisplay base, SlotDisplay material, Holder<TrimPattern> pattern) implements SlotDisplay {
        public static final MapCodec<SmithingTrimDemoSlotDisplay> MAP_CODEC;
        public static final StreamCodec<RegistryFriendlyByteBuf, SmithingTrimDemoSlotDisplay> STREAM_CODEC;
        public static final Type<SmithingTrimDemoSlotDisplay> TYPE;
        
        @Override
        public Type<SmithingTrimDemoSlotDisplay> type() {
            return SmithingTrimDemoSlotDisplay.TYPE;
        }
        
        @Override
        public <T> Stream<T> resolve(final ContextMap context, final DisplayContentsFactory<T> output) {
            if (output instanceof final DisplayContentsFactory.ForStacks forStacks2) {
                final DisplayContentsFactory.ForStacks<T> forStacks = forStacks2;
                final HolderLookup.Provider provider = context.getOptional(SlotDisplayContext.REGISTRIES);
                if (provider != null) {
                    final RandomSource randomSource = RandomSource.create(System.identityHashCode(this));
                    final List<ItemStack> list = this.base.resolveForStacks(context);
                    if (list.isEmpty()) {
                        return Stream.empty();
                    }
                    final List<ItemStack> list2 = this.material.resolveForStacks(context);
                    if (list2.isEmpty()) {
                        return Stream.empty();
                    }
                    final Stream<Object> limit = Stream.generate(() -> {
                        final ItemStack itemStack = Util.getRandom((List<ItemStack>)list, randomSource);
                        final ItemStack itemStack2 = Util.getRandom((List<ItemStack>)list1, randomSource);
                        return SmithingTrimRecipe.applyTrim(provider, itemStack, itemStack2, this.pattern);
                    }).limit(256L).filter(stack -> !stack.isEmpty()).limit(16L);
                    final DisplayContentsFactory.ForStacks<T> obj = forStacks;
                    Objects.requireNonNull(obj);
                    return (Stream<T>)limit.map((Function<? super Object, ?>)obj::forStack);
                }
            }
            return Stream.empty();
        }
        
        static {
            MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(SlotDisplay.CODEC.fieldOf("base").forGetter(SmithingTrimDemoSlotDisplay::base), SlotDisplay.CODEC.fieldOf("material").forGetter(SmithingTrimDemoSlotDisplay::material), TrimPattern.CODEC.fieldOf("pattern").forGetter(SmithingTrimDemoSlotDisplay::pattern)).apply(instance, SmithingTrimDemoSlotDisplay::new));
            STREAM_CODEC = StreamCodec.composite((StreamCodec<? super RegistryFriendlyByteBuf, SlotDisplay>)SlotDisplay.STREAM_CODEC, SmithingTrimDemoSlotDisplay::base, (StreamCodec<? super RegistryFriendlyByteBuf, SlotDisplay>)SlotDisplay.STREAM_CODEC, SmithingTrimDemoSlotDisplay::material, (StreamCodec<? super RegistryFriendlyByteBuf, Holder<TrimPattern>>)TrimPattern.STREAM_CODEC, SmithingTrimDemoSlotDisplay::pattern, SmithingTrimDemoSlotDisplay::new);
            TYPE = new Type<SmithingTrimDemoSlotDisplay>(SmithingTrimDemoSlotDisplay.MAP_CODEC, SmithingTrimDemoSlotDisplay.STREAM_CODEC);
        }
    }
    
    record TagSlotDisplay(TagKey<Item> tag) implements SlotDisplay {
        public static final MapCodec<TagSlotDisplay> MAP_CODEC;
        public static final StreamCodec<RegistryFriendlyByteBuf, TagSlotDisplay> STREAM_CODEC;
        public static final Type<TagSlotDisplay> TYPE;
        
        @Override
        public Type<TagSlotDisplay> type() {
            return TagSlotDisplay.TYPE;
        }
        
        @Override
        public <T> Stream<T> resolve(final ContextMap context, final DisplayContentsFactory<T> output) {
            if (output instanceof final DisplayContentsFactory.ForStacks forStacks2) {
                final DisplayContentsFactory.ForStacks<T> forStacks = forStacks2;
                final HolderLookup.Provider provider = context.getOptional(SlotDisplayContext.REGISTRIES);
                if (provider != null) {
                    return provider.lookupOrThrow((ResourceKey<? extends Registry<?>>)Registries.ITEM).get(this.tag).map(named -> {
                        named.stream();
                        Objects.requireNonNull(forStacks);
                        final Stream stream;
                        return stream.map(forStacks::forStack);
                    }).stream().flatMap(stream -> stream);
                }
            }
            return Stream.empty();
        }
        
        static {
            MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(TagKey.codec((ResourceKey<? extends Registry<Object>>)Registries.ITEM).fieldOf("tag").forGetter(TagSlotDisplay::tag)).apply(instance, TagSlotDisplay::new));
            STREAM_CODEC = StreamCodec.composite((StreamCodec<? super RegistryFriendlyByteBuf, TagKey<Object>>)TagKey.streamCodec((ResourceKey<? extends Registry<Object>>)Registries.ITEM), TagSlotDisplay::tag, TagSlotDisplay::new);
            TYPE = new Type<TagSlotDisplay>(TagSlotDisplay.MAP_CODEC, TagSlotDisplay.STREAM_CODEC);
        }
    }
    
    record Type<T extends SlotDisplay>(MapCodec<T> codec, StreamCodec<RegistryFriendlyByteBuf, T> streamCodec) {}
    
    record WithRemainder(SlotDisplay input, SlotDisplay remainder) implements SlotDisplay {
        public static final MapCodec<WithRemainder> MAP_CODEC;
        public static final StreamCodec<RegistryFriendlyByteBuf, WithRemainder> STREAM_CODEC;
        public static final Type<WithRemainder> TYPE;
        
        @Override
        public Type<WithRemainder> type() {
            return WithRemainder.TYPE;
        }
        
        @Override
        public <T> Stream<T> resolve(final ContextMap context, final DisplayContentsFactory<T> output) {
            if (output instanceof final DisplayContentsFactory.ForRemainders forRemainders2) {
                final DisplayContentsFactory.ForRemainders<T> forRemainders = forRemainders2;
                final List<T> list = this.remainder.resolve(context, output).toList();
                return this.input.resolve(context, output).map(object -> forRemainders.addRemainder(object, list));
            }
            return this.input.resolve(context, output);
        }
        
        @Override
        public boolean isEnabled(final FeatureFlagSet enabledFeatures) {
            return this.input.isEnabled(enabledFeatures) && this.remainder.isEnabled(enabledFeatures);
        }
        
        static {
            MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(SlotDisplay.CODEC.fieldOf("input").forGetter(WithRemainder::input), SlotDisplay.CODEC.fieldOf("remainder").forGetter(WithRemainder::remainder)).apply(instance, WithRemainder::new));
            STREAM_CODEC = StreamCodec.composite((StreamCodec<? super RegistryFriendlyByteBuf, SlotDisplay>)SlotDisplay.STREAM_CODEC, WithRemainder::input, (StreamCodec<? super RegistryFriendlyByteBuf, SlotDisplay>)SlotDisplay.STREAM_CODEC, WithRemainder::remainder, WithRemainder::new);
            TYPE = new Type<WithRemainder>(WithRemainder.MAP_CODEC, WithRemainder.STREAM_CODEC);
        }
    }
}
