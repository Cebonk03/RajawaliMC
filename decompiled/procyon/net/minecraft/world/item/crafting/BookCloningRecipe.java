// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item.crafting;

import net.minecraft.core.NonNullList;
import net.minecraft.world.item.component.WrittenBookContent;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.ItemStack;
import net.minecraft.tags.ItemTags;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.level.Level;

public class BookCloningRecipe extends CustomRecipe
{
    public BookCloningRecipe(final CraftingBookCategory category) {
        super(category);
    }
    
    @Override
    public boolean matches(final CraftingInput input, final Level level) {
        if (input.ingredientCount() < 2) {
            return false;
        }
        boolean flag = false;
        boolean flag2 = false;
        for (int i = 0; i < input.size(); ++i) {
            final ItemStack item = input.getItem(i);
            if (!item.isEmpty()) {
                if (item.has(DataComponents.WRITTEN_BOOK_CONTENT)) {
                    if (flag2) {
                        return false;
                    }
                    flag2 = true;
                }
                else {
                    if (!item.is(ItemTags.BOOK_CLONING_TARGET)) {
                        return false;
                    }
                    flag = true;
                }
            }
        }
        return flag2 && flag;
    }
    
    @Override
    public ItemStack assemble(final CraftingInput input, final HolderLookup.Provider registries) {
        int i = 0;
        ItemStack itemStack = ItemStack.EMPTY;
        for (int i2 = 0; i2 < input.size(); ++i2) {
            final ItemStack item = input.getItem(i2);
            if (!item.isEmpty()) {
                if (item.has(DataComponents.WRITTEN_BOOK_CONTENT)) {
                    if (!itemStack.isEmpty()) {
                        return ItemStack.EMPTY;
                    }
                    itemStack = item;
                }
                else {
                    if (!item.is(ItemTags.BOOK_CLONING_TARGET)) {
                        return ItemStack.EMPTY;
                    }
                    ++i;
                }
            }
        }
        final WrittenBookContent writtenBookContent = itemStack.get((DataComponentType<? extends WrittenBookContent>)DataComponents.WRITTEN_BOOK_CONTENT);
        if (itemStack.isEmpty() || i < 1 || writtenBookContent == null) {
            return ItemStack.EMPTY;
        }
        final WrittenBookContent writtenBookContent2 = writtenBookContent.tryCraftCopy();
        if (writtenBookContent2 == null) {
            return ItemStack.EMPTY;
        }
        final ItemStack itemStack2 = itemStack.copyWithCount(i);
        itemStack2.set(DataComponents.WRITTEN_BOOK_CONTENT, writtenBookContent2);
        return itemStack2;
    }
    
    @Override
    public NonNullList<ItemStack> getRemainingItems(final CraftingInput input) {
        final NonNullList<ItemStack> list = NonNullList.withSize(input.size(), ItemStack.EMPTY);
        for (int i = 0; i < list.size(); ++i) {
            final ItemStack item = input.getItem(i);
            final ItemStack craftingRemainder = item.getItem().getCraftingRemainder();
            if (!craftingRemainder.isEmpty()) {
                list.set(i, craftingRemainder);
            }
            else if (item.has(DataComponents.WRITTEN_BOOK_CONTENT)) {
                list.set(i, item.copyWithCount(1));
                break;
            }
        }
        return list;
    }
    
    @Override
    public RecipeSerializer<BookCloningRecipe> getSerializer() {
        return RecipeSerializer.BOOK_CLONING;
    }
}
