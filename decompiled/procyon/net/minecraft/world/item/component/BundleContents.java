// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item.component;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import java.util.Collection;
import java.util.ArrayList;
import net.minecraft.network.codec.ByteBufCodecs;
import com.google.common.collect.Lists;
import java.util.function.Function;
import java.util.stream.Stream;
import com.universeprojects.config.UniverseConfig;
import net.minecraft.world.level.block.entity.BeehiveBlockEntity;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import java.util.Iterator;
import com.mojang.serialization.DataResult;
import net.minecraft.world.item.ItemStack;
import java.util.List;
import org.apache.commons.lang3.math.Fraction;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import com.mojang.serialization.Codec;
import net.minecraft.world.inventory.tooltip.TooltipComponent;

public final class BundleContents implements TooltipComponent
{
    public static final BundleContents EMPTY;
    public static final Codec<BundleContents> CODEC;
    public static final StreamCodec<RegistryFriendlyByteBuf, BundleContents> STREAM_CODEC;
    private static final Fraction BUNDLE_IN_BUNDLE_WEIGHT;
    private static final int NO_STACK_INDEX = -1;
    public static final int NO_SELECTED_ITEM_INDEX = -1;
    final List<ItemStack> items;
    final Fraction weight;
    final int selectedItem;
    
    BundleContents(final List<ItemStack> items, final Fraction weight, final int selectedItem) {
        this.items = items;
        this.weight = weight;
        this.selectedItem = selectedItem;
    }
    
    private static DataResult<BundleContents> checkAndCreate(final List<ItemStack> items) {
        try {
            final Fraction fraction = computeContentWeight(items);
            return DataResult.success(new BundleContents(items, fraction, -1));
        }
        catch (final ArithmeticException var2) {
            return DataResult.error(() -> "Excessive total bundle weight");
        }
    }
    
    public BundleContents(final List<ItemStack> items) {
        this(items, computeContentWeight(items), -1);
    }
    
    private static Fraction computeContentWeight(final List<ItemStack> content) {
        Fraction fraction = Fraction.ZERO;
        for (final ItemStack itemStack : content) {
            fraction = fraction.add(getWeight(itemStack).multiplyBy(Fraction.getFraction(itemStack.getCount(), 1)));
        }
        return fraction;
    }
    
    static Fraction getWeight(final ItemStack stack) {
        final BundleContents bundleContents = stack.get((DataComponentType<? extends BundleContents>)DataComponents.BUNDLE_CONTENTS);
        if (bundleContents != null) {
            return BundleContents.BUNDLE_IN_BUNDLE_WEIGHT.add(bundleContents.weight());
        }
        final List<BeehiveBlockEntity.Occupant> list = stack.getOrDefault(DataComponents.BEES, Bees.EMPTY).bees();
        return list.isEmpty() ? Fraction.getFraction(1, stack.getMaxStackSize()) : Fraction.ONE;
    }
    
    public static boolean canItemBeInBundle(final ItemStack stack) {
        return !stack.isEmpty() && stack.getItem().canFitInsideContainerItems() && (!UniverseConfig.LEYMOOO_BUNDLE_PATCH || !stack.has(DataComponents.BUNDLE_CONTENTS));
    }
    
    public int getMaxAmountToAdd(final ItemStack stack) {
        return UniverseConfig.LEYMOOO_BUNDLE_PATCH ? Mutable.getMaxAmountToAdd(stack, this.items) : Mutable.getMaxAmountToAdd(stack, this.weight);
    }
    
    public int getNumberOfItemsToShow() {
        final int size = this.size();
        final int i = (size > 12) ? 11 : 12;
        final int i2 = size % 4;
        final int i3 = (i2 == 0) ? 0 : (4 - i2);
        return Math.min(size, i - i3);
    }
    
    public ItemStack getItemUnsafe(final int index) {
        return this.items.get(index);
    }
    
    public Stream<ItemStack> itemCopyStream() {
        return this.items.stream().map((Function<? super Object, ? extends ItemStack>)ItemStack::copy);
    }
    
    public Iterable<ItemStack> items() {
        return this.items;
    }
    
    public Iterable<ItemStack> itemsCopy() {
        return (Iterable<ItemStack>)Lists.transform(this.items, (com.google.common.base.Function<? super ItemStack, ?>)ItemStack::copy);
    }
    
    public int size() {
        return this.items.size();
    }
    
    public Fraction weight() {
        return this.weight;
    }
    
    public boolean isEmpty() {
        return this.items.isEmpty();
    }
    
    public int getSelectedItem() {
        return this.selectedItem;
    }
    
    public boolean hasSelectedItem() {
        return this.selectedItem != -1;
    }
    
    @Override
    public boolean equals(final Object other) {
        if (this != other) {
            if (other instanceof final BundleContents bundleContents) {
                if (this.weight.equals(bundleContents.weight) && ItemStack.listMatches(this.items, bundleContents.items)) {
                    return true;
                }
            }
            return false;
        }
        return true;
    }
    
    @Override
    public int hashCode() {
        return ItemStack.hashStackList(this.items);
    }
    
    @Override
    public String toString() {
        return "BundleContents" + String.valueOf(this.items);
    }
    
    static {
        EMPTY = new BundleContents(List.of());
        CODEC = ItemStack.CODEC.listOf().flatXmap((Function<? super List<ItemStack>, ? extends DataResult<? extends BundleContents>>)BundleContents::checkAndCreate, bundleContents -> DataResult.success(bundleContents.items));
        STREAM_CODEC = ItemStack.STREAM_CODEC.apply(ByteBufCodecs.list()).apply(ByteBufCodecs::increaseDepth).map((Function<? super Object, ? extends BundleContents>)BundleContents::new, contents -> contents.items);
        BUNDLE_IN_BUNDLE_WEIGHT = Fraction.getFraction(1, 16);
    }
    
    public static class Mutable
    {
        private final List<ItemStack> items;
        private Fraction weight;
        private int selectedItem;
        private static final int MAX_BUNDLE_SIZE = 4;
        
        public Mutable(final BundleContents contents) {
            this.items = new ArrayList<ItemStack>(contents.items);
            this.weight = contents.weight;
            this.selectedItem = contents.selectedItem;
        }
        
        public Mutable clearItems() {
            this.items.clear();
            this.weight = Fraction.ZERO;
            this.selectedItem = -1;
            return this;
        }
        
        private int findStackIndex(final ItemStack stack) {
            return findStackIndex(stack, this.items);
        }
        
        private static int findStackIndex(final ItemStack stack, final List<ItemStack> items) {
            if (!stack.isStackable()) {
                return -1;
            }
            for (int i = 0; i < items.size(); ++i) {
                final ItemStack inBundle = items.get(i);
                if ((!UniverseConfig.LEYMOOO_BUNDLE_PATCH || inBundle.getCount() < inBundle.getMaxStackSize()) && ItemStack.isSameItemSameComponents(inBundle, stack)) {
                    return i;
                }
            }
            return -1;
        }
        
        public int getMaxAmountToAdd(final ItemStack stack) {
            return UniverseConfig.LEYMOOO_BUNDLE_PATCH ? getMaxAmountToAdd(stack, this.items) : getMaxAmountToAdd(stack, this.weight);
        }
        
        static int getMaxAmountToAdd(final ItemStack stack, final Fraction weight) {
            final Fraction fraction = Fraction.ONE.subtract(weight);
            return Math.max(fraction.divideBy(BundleContents.getWeight(stack)).intValue(), 0);
        }
        
        static int getMaxAmountToAdd(final ItemStack stack, final List<ItemStack> items) {
            final int index = findStackIndex(stack, items);
            if (index != -1) {
                final ItemStack inBundle = items.get(index);
                return Math.min(stack.getCount(), inBundle.getMaxStackSize() - inBundle.getCount());
            }
            if (items.size() >= 4) {
                return 0;
            }
            return stack.getCount();
        }
        
        public int tryInsert(final ItemStack stack) {
            if (!BundleContents.canItemBeInBundle(stack)) {
                return 0;
            }
            final int min = UniverseConfig.LEYMOOO_BUNDLE_PATCH ? this.getMaxAmountToAdd(stack) : Math.min(stack.getCount(), this.getMaxAmountToAdd(stack));
            if (min == 0) {
                return 0;
            }
            this.weight = this.weight.add(BundleContents.getWeight(stack).multiplyBy(Fraction.getFraction(min, 1)));
            final int i = this.findStackIndex(stack);
            if (i != -1) {
                final ItemStack itemStack = this.items.remove(i);
                final ItemStack itemStack2 = itemStack.copyWithCount(itemStack.getCount() + min);
                stack.shrink(min);
                this.items.add(0, itemStack2);
            }
            else {
                this.items.add(0, stack.split(min));
            }
            return min;
        }
        
        public int tryTransfer(final Slot slot, final Player player) {
            final ItemStack item = slot.getItem();
            final int maxAmountToAdd = this.getMaxAmountToAdd(item);
            return BundleContents.canItemBeInBundle(item) ? this.tryInsert(slot.safeTake(item.getCount(), maxAmountToAdd, player)) : 0;
        }
        
        public void toggleSelectedItem(final int selectedItem) {
            this.selectedItem = ((this.selectedItem != selectedItem && !this.indexIsOutsideAllowedBounds(selectedItem)) ? selectedItem : -1);
        }
        
        private boolean indexIsOutsideAllowedBounds(final int index) {
            return index < 0 || index >= this.items.size();
        }
        
        public ItemStack removeOne() {
            if (this.items.isEmpty()) {
                return null;
            }
            final int i = this.indexIsOutsideAllowedBounds(this.selectedItem) ? 0 : this.selectedItem;
            final ItemStack itemStack = this.items.remove(i).copy();
            this.weight = this.weight.subtract(BundleContents.getWeight(itemStack).multiplyBy(Fraction.getFraction(itemStack.getCount(), 1)));
            this.toggleSelectedItem(-1);
            return itemStack;
        }
        
        public Fraction weight() {
            return this.weight;
        }
        
        public BundleContents toImmutable() {
            return new BundleContents(List.copyOf((Collection<? extends ItemStack>)this.items), this.weight, this.selectedItem);
        }
    }
}
