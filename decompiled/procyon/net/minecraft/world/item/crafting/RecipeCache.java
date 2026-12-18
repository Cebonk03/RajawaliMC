// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item.crafting;

import net.minecraft.world.item.ItemStack;
import net.minecraft.core.NonNullList;
import com.universeprojects.util.collection.lists.InternalBackedNonNullList;
import net.minecraft.world.level.Level;
import java.util.Arrays;
import java.util.Optional;
import net.minecraft.server.level.ServerLevel;
import java.lang.ref.WeakReference;

public class RecipeCache
{
    private final Entry[] entries;
    private WeakReference<RecipeManager> cachedRecipeManager;
    
    public RecipeCache(final int size) {
        this.cachedRecipeManager = new WeakReference<RecipeManager>(null);
        this.entries = new Entry[size];
    }
    
    public Optional<RecipeHolder<CraftingRecipe>> get(final ServerLevel level, final CraftingInput craftingInput) {
        if (craftingInput.isEmpty()) {
            return Optional.empty();
        }
        this.validateRecipeManager(level);
        for (int i = 0; i < this.entries.length; ++i) {
            final Entry entry = this.entries[i];
            if (entry != null && entry.matches(craftingInput)) {
                this.moveEntryToFront(i);
                return Optional.ofNullable(entry.value());
            }
        }
        return this.compute(craftingInput, level);
    }
    
    private void validateRecipeManager(final ServerLevel level) {
        final RecipeManager recipeManager = level.recipeAccess();
        if (recipeManager != this.cachedRecipeManager.get()) {
            this.cachedRecipeManager = new WeakReference<RecipeManager>(recipeManager);
            Arrays.fill(this.entries, null);
        }
    }
    
    private Optional<RecipeHolder<CraftingRecipe>> compute(final CraftingInput craftingInput, final ServerLevel level) {
        final Optional<RecipeHolder<CraftingRecipe>> recipeFor = level.recipeAccess().getRecipeFor(RecipeType.CRAFTING, craftingInput, level);
        this.insert(craftingInput, recipeFor.orElse(null));
        return recipeFor;
    }
    
    private void moveEntryToFront(final int index) {
        if (index > 0) {
            final Entry entry = this.entries[index];
            System.arraycopy(this.entries, 0, this.entries, 1, index);
            this.entries[0] = entry;
        }
    }
    
    private void insert(final CraftingInput input, final RecipeHolder<CraftingRecipe> recipe) {
        final NonNullList<ItemStack> list = new InternalBackedNonNullList(input.size());
        for (int i = 0; i < input.size(); ++i) {
            list.set(i, input.getItem(i).copyWithCount(1));
        }
        System.arraycopy(this.entries, 0, this.entries, 1, this.entries.length - 1);
        this.entries[0] = new Entry(list, input.width(), input.height(), recipe);
    }
    
    record Entry(NonNullList<ItemStack> key, int width, int height, RecipeHolder<CraftingRecipe> value) {
        public boolean matches(final CraftingInput input) {
            if (this.width == input.width() && this.height == input.height()) {
                for (int i = 0; i < this.key.size(); ++i) {
                    if (!ItemStack.isSameItemSameComponents(this.key.get(i), input.getItem(i))) {
                        return false;
                    }
                }
                return true;
            }
            return false;
        }
    }
}
