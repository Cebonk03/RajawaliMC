/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.item.crafting;

import com.universeprojects.util.collection.lists.InternalBackedNonNullList;
import java.lang.ref.WeakReference;
import java.util.Arrays;
import java.util.Optional;
import net.minecraft.core.NonNullList;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import org.jspecify.annotations.Nullable;

public class RecipeCache {
    private final @Nullable Entry[] entries;
    private WeakReference<@Nullable RecipeManager> cachedRecipeManager = new WeakReference<Object>(null);
    private static transient /* synthetic */ String sKHyBDfUTf = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public RecipeCache(int size) {
        this.entries = new Entry[size];
    }

    public Optional<RecipeHolder<CraftingRecipe>> get(ServerLevel level, CraftingInput craftingInput) {
        if (craftingInput.isEmpty()) {
            return Optional.empty();
        }
        this.validateRecipeManager(level);
        for (int i = 0; i < this.entries.length; ++i) {
            Entry entry = this.entries[i];
            if (entry == null || !entry.matches(craftingInput)) continue;
            this.moveEntryToFront(i);
            return Optional.ofNullable(entry.value());
        }
        return this.compute(craftingInput, level);
    }

    private void validateRecipeManager(ServerLevel level) {
        RecipeManager recipeManager = level.recipeAccess();
        if (recipeManager != this.cachedRecipeManager.get()) {
            this.cachedRecipeManager = new WeakReference<RecipeManager>(recipeManager);
            Arrays.fill(this.entries, null);
        }
    }

    private Optional<RecipeHolder<CraftingRecipe>> compute(CraftingInput craftingInput, ServerLevel level) {
        Optional<RecipeHolder<CraftingRecipe>> recipeFor = level.recipeAccess().getRecipeFor(RecipeType.CRAFTING, craftingInput, level);
        this.insert(craftingInput, recipeFor.orElse(null));
        return recipeFor;
    }

    private void moveEntryToFront(int index) {
        if (index > 0) {
            Entry entry = this.entries[index];
            System.arraycopy(this.entries, 0, this.entries, 1, index);
            this.entries[0] = entry;
        }
    }

    private void insert(CraftingInput input, @Nullable RecipeHolder<CraftingRecipe> recipe) {
        InternalBackedNonNullList list = new InternalBackedNonNullList(input.size());
        for (int i = 0; i < input.size(); ++i) {
            ((NonNullList)list).set(i, input.getItem(i).copyWithCount(1));
        }
        System.arraycopy(this.entries, 0, this.entries, 1, this.entries.length - 1);
        this.entries[0] = new Entry(list, input.width(), input.height(), recipe);
    }

    record Entry(NonNullList<ItemStack> key, int width, int height, @Nullable RecipeHolder<CraftingRecipe> value) {
        private static transient /* synthetic */ String XzTdQMwmlY = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        public boolean matches(CraftingInput input) {
            if (this.width == input.width() && this.height == input.height()) {
                for (int i = 0; i < this.key.size(); ++i) {
                    if (ItemStack.isSameItemSameComponents(this.key.get(i), input.getItem(i))) continue;
                    return false;
                }
                return true;
            }
            return false;
        }
    }
}

