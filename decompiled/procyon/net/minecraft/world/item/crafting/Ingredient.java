// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item.crafting;

import java.lang.invoke.CallSite;
import java.lang.reflect.UndeclaredThrowableException;
import java.lang.invoke.MethodHandle;
import java.lang.runtime.SwitchBootstraps;
import java.lang.invoke.MethodType;
import java.lang.invoke.MethodHandles;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.resources.HolderSetCodec;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.crafting.display.SlotDisplay;
import java.util.Arrays;
import net.minecraft.core.Holder;
import java.util.stream.Stream;
import java.util.function.Supplier;
import java.util.Objects;
import net.minecraft.world.item.Items;
import java.util.Collections;
import java.util.Collection;
import net.minecraft.world.item.ItemStackLinkedSet;
import net.minecraft.world.level.ItemLike;
import java.util.function.Function;
import java.util.List;
import javax.annotation.Nullable;
import java.util.Set;
import net.minecraft.world.item.Item;
import net.minecraft.core.HolderSet;
import com.mojang.serialization.Codec;
import java.util.Optional;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import java.util.function.Predicate;
import io.papermc.paper.inventory.recipe.ItemOrExact;
import net.minecraft.world.entity.player.StackedContents;

public final class Ingredient implements StackedContents.IngredientInfo<ItemOrExact>, Predicate<ItemStack>
{
    public static final StreamCodec<RegistryFriendlyByteBuf, Ingredient> CONTENTS_STREAM_CODEC;
    public static final StreamCodec<RegistryFriendlyByteBuf, Optional<Ingredient>> OPTIONAL_CONTENTS_STREAM_CODEC;
    public static final Codec<HolderSet<Item>> NON_AIR_HOLDER_SET_CODEC;
    public static final Codec<Ingredient> CODEC;
    private final HolderSet<Item> values;
    @Nullable
    private Set<ItemStack> itemStacks;
    
    public boolean isExact() {
        return this.itemStacks != null;
    }
    
    @Nullable
    public Set<ItemStack> itemStacks() {
        return this.itemStacks;
    }
    
    public static Ingredient ofStacks(final List<ItemStack> stacks) {
        final Ingredient recipe = of(stacks.stream().map((Function<? super Object, ? extends ItemLike>)ItemStack::getItem));
        (recipe.itemStacks = ItemStackLinkedSet.createTypeAndComponentsSet()).addAll(stacks);
        recipe.itemStacks = Collections.unmodifiableSet((Set<? extends ItemStack>)recipe.itemStacks);
        return recipe;
    }
    
    private Ingredient(final HolderSet<Item> values) {
        values.unwrap().ifRight(list -> {
            if (list.isEmpty()) {
                throw new UnsupportedOperationException("Ingredients can't be empty");
            }
            else if (list.contains(Items.AIR.builtInRegistryHolder())) {
                throw new UnsupportedOperationException("Ingredient can't contain air");
            }
            else {
                return;
            }
        });
        this.values = values;
    }
    
    public static boolean testOptionalIngredient(final Optional<Ingredient> ingredient, final ItemStack stack) {
        final Optional<Object> map = ingredient.map(ingredient1 -> ingredient1.test(stack));
        Objects.requireNonNull(stack);
        return (boolean)map.orElseGet(stack::isEmpty);
    }
    
    @Deprecated
    public Stream<Holder<Item>> items() {
        return this.values.stream();
    }
    
    public HolderSet<Item> itemsHolder() {
        return this.values;
    }
    
    public boolean isEmpty() {
        return this.values.size() == 0;
    }
    
    @Override
    public boolean test(final ItemStack stack) {
        if (this.isExact()) {
            return this.itemStacks.contains(stack);
        }
        return stack.is(this.values);
    }
    
    @Override
    public boolean acceptsItem(final ItemOrExact itemOrExact) {
        Objects.requireNonNull(itemOrExact);
        while (true) {
            switch (/* invokedynamic(!) */ProcyonInvokeDynamicHelper_19.invoke(itemOrExact, false)) {
                default: {
                    throw new MatchException(null, null);
                }
                case 0: {
                    final ItemOrExact.Item item2 = (ItemOrExact.Item)itemOrExact;
                    try {
                        final Holder<Item> item = item2.item();
                        return !this.isExact() && this.values.contains(item);
                        final ItemStack exact = ((ItemOrExact.Exact)itemOrExact).stack();
                        b = (this.isExact() && this.itemStacks.contains(exact));
                        return b;
                    }
                    catch (final Throwable cause) {
                        throw new MatchException(cause.toString(), cause);
                    }
                    break;
                }
                case 1: {
                    continue;
                }
            }
            break;
        }
    }
    
    @Override
    public boolean equals(final Object other) {
        if (other instanceof final Ingredient ingredient) {
            if (Objects.equals(this.values, ingredient.values) && Objects.equals(this.itemStacks, ingredient.itemStacks)) {
                return true;
            }
        }
        return false;
    }
    
    public static Ingredient of(final ItemLike item) {
        return new Ingredient((HolderSet<Item>)HolderSet.direct(item.asItem().builtInRegistryHolder()));
    }
    
    public static Ingredient of(final ItemLike... items) {
        return of(Arrays.stream(items));
    }
    
    public static Ingredient of(final Stream<? extends ItemLike> items) {
        return new Ingredient((HolderSet<Item>)HolderSet.direct((List<? extends Holder<Object>>)items.map(item -> item.asItem().builtInRegistryHolder()).toList()));
    }
    
    public static Ingredient of(final HolderSet<Item> items) {
        return new Ingredient(items);
    }
    
    public SlotDisplay display() {
        if (this.isExact()) {
            return new SlotDisplay.Composite(this.itemStacks().stream().map((Function<? super Object, ? extends SlotDisplay>)SlotDisplay.ItemStackSlotDisplay::new).toList());
        }
        return this.values.unwrap().map((Function<? super TagKey<Item>, ? extends SlotDisplay>)SlotDisplay.TagSlotDisplay::new, list -> new SlotDisplay.Composite(list.stream().map(Ingredient::displayForSingleItem).toList()));
    }
    
    public static SlotDisplay optionalIngredientToDisplay(final Optional<Ingredient> ingredient) {
        return ingredient.map((Function<? super Ingredient, ? extends SlotDisplay.Empty>)Ingredient::display).orElse(SlotDisplay.Empty.INSTANCE);
    }
    
    private static SlotDisplay displayForSingleItem(final Holder<Item> item) {
        final SlotDisplay slotDisplay = new SlotDisplay.ItemSlotDisplay(item);
        final ItemStack craftingRemainder = item.value().getCraftingRemainder();
        if (!craftingRemainder.isEmpty()) {
            final SlotDisplay slotDisplay2 = new SlotDisplay.ItemStackSlotDisplay(craftingRemainder);
            return new SlotDisplay.WithRemainder(slotDisplay, slotDisplay2);
        }
        return slotDisplay;
    }
    
    static {
        CONTENTS_STREAM_CODEC = ByteBufCodecs.holderSet((ResourceKey<? extends Registry<Object>>)Registries.ITEM).map((Function<? super HolderSet<Object>, ? extends Ingredient>)Ingredient::new, ingredient -> ingredient.values);
        OPTIONAL_CONTENTS_STREAM_CODEC = ByteBufCodecs.holderSet((ResourceKey<? extends Registry<Object>>)Registries.ITEM).map(items -> {
            Object o;
            if (items.size() == 0) {
                o = Optional.empty();
            }
            else {
                o = Optional.of(new Ingredient(items));
            }
            return o;
        }, optional -> optional.map(ingredient -> ingredient.values).orElse(HolderSet.direct((Holder<Object>[])new Holder[0])));
        NON_AIR_HOLDER_SET_CODEC = HolderSetCodec.create(Registries.ITEM, Item.CODEC, false);
        CODEC = ExtraCodecs.nonEmptyHolderSet(Ingredient.NON_AIR_HOLDER_SET_CODEC).xmap((Function<? super HolderSet<Item>, ? extends Ingredient>)Ingredient::new, ingredient -> ingredient.values);
    }
    
    // This helper class was generated by Procyon to approximate the behavior of an
    // 'invokedynamic' instruction that it doesn't know how to interpret.
    private static final class ProcyonInvokeDynamicHelper_19
    {
        private static final MethodHandles.Lookup LOOKUP = MethodHandles.lookup();
        private static MethodHandle handle;
        private static volatile int fence;
        
        private static MethodHandle handle() {
            final MethodHandle handle = ProcyonInvokeDynamicHelper_19.handle;
            if (handle != null)
                return handle;
            return ProcyonInvokeDynamicHelper_19.ensureHandle();
        }
        
        private static MethodHandle ensureHandle() {
            ProcyonInvokeDynamicHelper_19.fence = 0;
            MethodHandle handle = ProcyonInvokeDynamicHelper_19.handle;
            if (handle == null) {
                MethodHandles.Lookup lookup = ProcyonInvokeDynamicHelper_19.LOOKUP;
                try {
                    handle = ((CallSite)SwitchBootstraps.typeSwitch(lookup, "typeSwitch", MethodType.methodType(int.class, Object.class, int.class), ItemOrExact.Item.class, ItemOrExact.Exact.class)).dynamicInvoker();
                }
                catch (Throwable t) {
                    throw new UndeclaredThrowableException(t);
                }
                ProcyonInvokeDynamicHelper_19.fence = 1;
                ProcyonInvokeDynamicHelper_19.handle = handle;
                ProcyonInvokeDynamicHelper_19.fence = 0;
            }
            return handle;
        }
        
        private static int invoke(Object p0, int p1) {
            try {
                return ProcyonInvokeDynamicHelper_19.handle().invokeExact(p0, p1);
            }
            catch (Throwable t) {
                throw new UndeclaredThrowableException(t);
            }
        }
    }
}
