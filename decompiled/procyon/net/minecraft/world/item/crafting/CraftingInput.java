// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item.crafting;

import java.util.ArrayList;
import java.util.Iterator;
import net.minecraft.world.entity.player.StackedItemContents;
import net.minecraft.world.item.ItemStack;
import java.util.List;

public class CraftingInput implements RecipeInput
{
    public static final CraftingInput EMPTY;
    private final int width;
    private final int height;
    private final List<ItemStack> items;
    private final StackedItemContents stackedContents;
    private final int ingredientCount;
    
    private CraftingInput(final int width, final int height, final List<ItemStack> items) {
        this.stackedContents = new StackedItemContents();
        this.width = width;
        this.height = height;
        this.items = items;
        int i = 0;
        for (final ItemStack itemStack : items) {
            if (!itemStack.isEmpty()) {
                ++i;
                this.stackedContents.accountStack(itemStack, 1);
            }
        }
        this.ingredientCount = i;
    }
    
    public static CraftingInput of(final int width, final int height, final List<ItemStack> items) {
        return ofPositioned(width, height, items).input();
    }
    
    public static Positioned ofPositioned(final int width, final int height, final List<ItemStack> items) {
        if (width == 0 || height == 0) {
            return Positioned.EMPTY;
        }
        int i = width - 1;
        int i2 = 0;
        int i3 = height - 1;
        int i4 = 0;
        for (int i5 = 0; i5 < height; ++i5) {
            boolean flag = true;
            for (int i6 = 0; i6 < width; ++i6) {
                final ItemStack itemStack = items.get(i6 + i5 * width);
                if (!itemStack.isEmpty()) {
                    i = Math.min(i, i6);
                    i2 = Math.max(i2, i6);
                    flag = false;
                }
            }
            if (!flag) {
                i3 = Math.min(i3, i5);
                i4 = Math.max(i4, i5);
            }
        }
        int i5 = i2 - i + 1;
        final int i7 = i4 - i3 + 1;
        if (i5 <= 0 || i7 <= 0) {
            return Positioned.EMPTY;
        }
        if (i5 == width && i7 == height) {
            return new Positioned(new CraftingInput(width, height, items), i, i3);
        }
        final List<ItemStack> list = new ArrayList<ItemStack>(i5 * i7);
        for (int i8 = 0; i8 < i7; ++i8) {
            for (int i9 = 0; i9 < i5; ++i9) {
                final int i10 = i9 + i + (i8 + i3) * width;
                list.add(items.get(i10));
            }
        }
        return new Positioned(new CraftingInput(i5, i7, list), i, i3);
    }
    
    @Override
    public ItemStack getItem(final int index) {
        return this.items.get(index);
    }
    
    public ItemStack getItem(final int row, final int column) {
        return this.items.get(row + column * this.width);
    }
    
    @Override
    public int size() {
        return this.items.size();
    }
    
    @Override
    public boolean isEmpty() {
        return this.ingredientCount == 0;
    }
    
    public StackedItemContents stackedContents() {
        return this.stackedContents;
    }
    
    public List<ItemStack> items() {
        return this.items;
    }
    
    public int ingredientCount() {
        return this.ingredientCount;
    }
    
    public int width() {
        return this.width;
    }
    
    public int height() {
        return this.height;
    }
    
    @Override
    public boolean equals(final Object other) {
        if (other != this) {
            if (other instanceof final CraftingInput craftingInput) {
                if (this.width == craftingInput.width && this.height == craftingInput.height && this.ingredientCount == craftingInput.ingredientCount && ItemStack.listMatches(this.items, craftingInput.items)) {
                    return true;
                }
            }
            return false;
        }
        return true;
    }
    
    @Override
    public int hashCode() {
        int i = ItemStack.hashStackList(this.items);
        i = 31 * i + this.width;
        return 31 * i + this.height;
    }
    
    static {
        EMPTY = new CraftingInput(0, 0, List.of());
    }
    
    record Positioned(CraftingInput input, int left, int top) {
        public static final Positioned EMPTY;
        
        static {
            EMPTY = new Positioned(CraftingInput.EMPTY, 0, 0);
        }
    }
}
