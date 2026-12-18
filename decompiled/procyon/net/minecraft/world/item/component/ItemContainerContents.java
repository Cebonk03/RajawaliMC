// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item.component;

import java.util.function.BiFunction;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.network.chat.Component;
import java.util.function.Consumer;
import net.minecraft.world.item.Item;
import com.google.common.collect.Iterables;
import java.util.function.Function;
import java.util.stream.Stream;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.OptionalInt;
import com.universeprojects.util.collection.lists.InternalBackedNonNullList;
import java.util.List;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.NonNullList;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import com.mojang.serialization.Codec;

public final class ItemContainerContents implements TooltipProvider
{
    private static final int NO_SLOT = -1;
    public static final int MAX_SIZE = 256;
    public static final ItemContainerContents EMPTY;
    public static final Codec<ItemContainerContents> CODEC;
    public static final StreamCodec<RegistryFriendlyByteBuf, ItemContainerContents> STREAM_CODEC;
    public final NonNullList<ItemStack> items;
    private final int hashCode;
    
    private ItemContainerContents(final NonNullList<ItemStack> items) {
        if (items.size() > 256) {
            throw new IllegalArgumentException("Got " + items.size() + " items, but maximum is 256");
        }
        this.items = items;
        this.hashCode = ItemStack.hashStackList(items);
    }
    
    private ItemContainerContents(final int size) {
        this(new InternalBackedNonNullList(size));
    }
    
    private ItemContainerContents(final List<ItemStack> size) {
        this(size.size());
        for (int i = 0; i < size.size(); ++i) {
            this.items.set(i, size.get(i));
        }
    }
    
    private static ItemContainerContents fromSlots(final List<Slot> slots) {
        final OptionalInt optionalInt = slots.stream().mapToInt(Slot::index).max();
        if (optionalInt.isEmpty()) {
            return ItemContainerContents.EMPTY;
        }
        final ItemContainerContents itemContainerContents = new ItemContainerContents(optionalInt.getAsInt() + 1);
        for (final Slot slot : slots) {
            itemContainerContents.items.set(slot.index(), slot.item());
        }
        return itemContainerContents;
    }
    
    public static ItemContainerContents fromItems(final List<ItemStack> items) {
        final int i = findLastNonEmptySlot(items);
        if (i == -1) {
            return ItemContainerContents.EMPTY;
        }
        final ItemContainerContents itemContainerContents = new ItemContainerContents(i + 1);
        for (int i2 = 0; i2 <= i; ++i2) {
            itemContainerContents.items.set(i2, items.get(i2).copy());
        }
        return itemContainerContents;
    }
    
    private static int findLastNonEmptySlot(final List<ItemStack> items) {
        for (int i = items.size() - 1; i >= 0; --i) {
            if (!items.get(i).isEmpty()) {
                return i;
            }
        }
        return -1;
    }
    
    private List<Slot> asSlots() {
        final List<Slot> list = new ArrayList<Slot>();
        for (int i = 0; i < this.items.size(); ++i) {
            final ItemStack itemStack = this.items.get(i);
            if (!itemStack.isEmpty()) {
                list.add(new Slot(i, itemStack));
            }
        }
        return list;
    }
    
    public void copyInto(final NonNullList<ItemStack> list) {
        for (int i = 0; i < list.size(); ++i) {
            final ItemStack itemStack = (i < this.items.size()) ? this.items.get(i) : ItemStack.EMPTY;
            list.set(i, itemStack.copy());
        }
    }
    
    public ItemStack copyOne() {
        return this.items.isEmpty() ? ItemStack.EMPTY : this.items.get(0).copy();
    }
    
    public Stream<ItemStack> stream() {
        return this.items.stream().map((Function<? super Object, ? extends ItemStack>)ItemStack::copy);
    }
    
    public Stream<ItemStack> nonEmptyStream() {
        return this.items.stream().filter(stack -> !stack.isEmpty()).map((Function<? super Object, ? extends ItemStack>)ItemStack::copy);
    }
    
    public Iterable<ItemStack> nonEmptyItems() {
        return Iterables.filter(this.items, stack -> !stack.isEmpty());
    }
    
    public Iterable<ItemStack> nonEmptyItemsCopy() {
        return Iterables.transform(this.nonEmptyItems(), (com.google.common.base.Function<? super ItemStack, ? extends ItemStack>)ItemStack::copy);
    }
    
    @Override
    public boolean equals(final Object other) {
        if (this != other) {
            if (other instanceof final ItemContainerContents itemContainerContents) {
                if (ItemStack.listMatches(this.items, itemContainerContents.items)) {
                    return true;
                }
            }
            return false;
        }
        return true;
    }
    
    @Override
    public int hashCode() {
        return this.hashCode;
    }
    
    @Override
    public void addToTooltip(final Item.TooltipContext context, final Consumer<Component> tooltipAdder, final TooltipFlag flag, final DataComponentGetter componentGetter) {
        int i = 0;
        int i2 = 0;
        for (final ItemStack itemStack : this.nonEmptyItems()) {
            ++i2;
            if (i <= 4) {
                ++i;
                tooltipAdder.accept(Component.translatable("item.container.item_count", itemStack.getHoverName(), itemStack.getCount()));
            }
        }
        if (i2 - i > 0) {
            tooltipAdder.accept(Component.translatable("item.container.more_items", i2 - i).withStyle(ChatFormatting.ITALIC));
        }
    }
    
    static {
        EMPTY = new ItemContainerContents(NonNullList.create());
        CODEC = Slot.CODEC.sizeLimitedListOf(256).xmap((Function<? super List<Slot>, ? extends ItemContainerContents>)ItemContainerContents::fromSlots, (Function<? super ItemContainerContents, ? extends List<Slot>>)ItemContainerContents::asSlots);
        STREAM_CODEC = ItemStack.OPTIONAL_STREAM_CODEC.apply(ByteBufCodecs.list(256)).apply(ByteBufCodecs::increaseDepth).map((Function<? super Object, ? extends ItemContainerContents>)ItemContainerContents::new, contents -> contents.items);
    }
    
    record Slot(int index, ItemStack item) {
        public static final Codec<Slot> CODEC;
        
        static {
            CODEC = RecordCodecBuilder.create(instance -> instance.group(Codec.intRange(0, 255).fieldOf("slot").forGetter(Slot::index), ItemStack.CODEC.fieldOf("item").forGetter(Slot::item)).apply(instance, Slot::new));
        }
    }
}
