// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world;

import java.util.function.Predicate;
import java.util.Iterator;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.core.NonNullList;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.item.ItemStack;
import java.util.List;

public class ContainerHelper
{
    public static final String TAG_ITEMS = "Items";
    
    public static ItemStack removeItem(final List<ItemStack> stacks, final int index, final int amount) {
        return (index >= 0 && index < stacks.size() && !stacks.get(index).isEmpty() && amount > 0) ? stacks.get(index).split(amount) : ItemStack.EMPTY;
    }
    
    public static ItemStack takeItem(final List<ItemStack> stacks, final int index) {
        return (index >= 0 && index < stacks.size()) ? stacks.set(index, ItemStack.EMPTY) : ItemStack.EMPTY;
    }
    
    public static void saveAllItems(final ValueOutput output, final NonNullList<ItemStack> items) {
        saveAllItems(output, items, true);
    }
    
    public static void saveAllItems(final ValueOutput output, final NonNullList<ItemStack> items, final boolean allowEmpty) {
        final ValueOutput.TypedOutputList<ItemStackWithSlot> typedOutputList = output.list("Items", ItemStackWithSlot.CODEC);
        for (int i = 0; i < items.size(); ++i) {
            final ItemStack itemStack = items.get(i);
            if (!itemStack.isEmpty()) {
                typedOutputList.add(new ItemStackWithSlot(i, itemStack));
            }
        }
        if (typedOutputList.isEmpty() && !allowEmpty) {
            output.discard("Items");
        }
    }
    
    public static void loadAllItems(final ValueInput input, final NonNullList<ItemStack> items) {
        for (final ItemStackWithSlot itemStackWithSlot : input.listOrEmpty("Items", ItemStackWithSlot.CODEC)) {
            if (itemStackWithSlot.isValidInContainer(items.size())) {
                items.set(itemStackWithSlot.slot(), itemStackWithSlot.stack());
            }
        }
    }
    
    public static int clearOrCountMatchingItems(final Container container, final Predicate<ItemStack> itemPredicate, final int maxItems, final boolean simulate) {
        int i = 0;
        for (int i2 = 0; i2 < container.getContainerSize(); ++i2) {
            final ItemStack item = container.getItem(i2);
            final int i3 = clearOrCountMatchingItems(item, itemPredicate, maxItems - i, simulate);
            if (i3 > 0 && !simulate && item.isEmpty()) {
                container.setItem(i2, ItemStack.EMPTY);
            }
            i += i3;
        }
        return i;
    }
    
    public static int clearOrCountMatchingItems(final ItemStack stack, final Predicate<ItemStack> itemPredicate, final int maxItems, final boolean simulate) {
        if (stack.isEmpty() || !itemPredicate.test(stack)) {
            return 0;
        }
        if (simulate) {
            return stack.getCount();
        }
        final int i = (maxItems < 0) ? stack.getCount() : Math.min(maxItems, stack.getCount());
        stack.shrink(i);
        return i;
    }
}
