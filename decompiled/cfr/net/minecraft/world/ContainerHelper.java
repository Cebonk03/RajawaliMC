/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world;

import java.util.List;
import java.util.function.Predicate;
import net.minecraft.core.NonNullList;
import net.minecraft.world.Container;
import net.minecraft.world.ItemStackWithSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

public class ContainerHelper {
    public static final String TAG_ITEMS = "Items";
    private static transient /* synthetic */ String qSsIYdfNaO = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static ItemStack removeItem(List<ItemStack> stacks, int index, int amount) {
        return index >= 0 && index < stacks.size() && !stacks.get(index).isEmpty() && amount > 0 ? stacks.get(index).split(amount) : ItemStack.EMPTY;
    }

    public static ItemStack takeItem(List<ItemStack> stacks, int index) {
        return index >= 0 && index < stacks.size() ? stacks.set(index, ItemStack.EMPTY) : ItemStack.EMPTY;
    }

    public static void saveAllItems(ValueOutput output, NonNullList<ItemStack> items) {
        ContainerHelper.saveAllItems(output, items, true);
    }

    public static void saveAllItems(ValueOutput output, NonNullList<ItemStack> items, boolean allowEmpty) {
        ValueOutput.TypedOutputList<ItemStackWithSlot> typedOutputList = output.list(TAG_ITEMS, ItemStackWithSlot.CODEC);
        for (int i = 0; i < items.size(); ++i) {
            ItemStack itemStack = items.get(i);
            if (itemStack.isEmpty()) continue;
            typedOutputList.add(new ItemStackWithSlot(i, itemStack));
        }
        if (typedOutputList.isEmpty() && !allowEmpty) {
            output.discard(TAG_ITEMS);
        }
    }

    public static void loadAllItems(ValueInput input, NonNullList<ItemStack> items) {
        for (ItemStackWithSlot itemStackWithSlot : input.listOrEmpty(TAG_ITEMS, ItemStackWithSlot.CODEC)) {
            if (!itemStackWithSlot.isValidInContainer(items.size())) continue;
            items.set(itemStackWithSlot.slot(), itemStackWithSlot.stack());
        }
    }

    public static int clearOrCountMatchingItems(Container container, Predicate<ItemStack> itemPredicate, int maxItems, boolean simulate) {
        int i = 0;
        for (int i1 = 0; i1 < container.getContainerSize(); ++i1) {
            ItemStack item = container.getItem(i1);
            int i2 = ContainerHelper.clearOrCountMatchingItems(item, itemPredicate, maxItems - i, simulate);
            if (i2 > 0 && !simulate && item.isEmpty()) {
                container.setItem(i1, ItemStack.EMPTY);
            }
            i += i2;
        }
        return i;
    }

    public static int clearOrCountMatchingItems(ItemStack stack, Predicate<ItemStack> itemPredicate, int maxItems, boolean simulate) {
        if (stack.isEmpty() || !itemPredicate.test(stack)) {
            return 0;
        }
        if (simulate) {
            return stack.getCount();
        }
        int i = maxItems < 0 ? stack.getCount() : Math.min(maxItems, stack.getCount());
        stack.shrink(i);
        return i;
    }
}

