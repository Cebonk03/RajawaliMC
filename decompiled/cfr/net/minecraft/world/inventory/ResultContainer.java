/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.inventory;

import com.universeprojects.util.collection.lists.SingleItemStackNonNullList;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.core.NonNullList;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.RecipeCraftingHolder;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import org.bukkit.Location;
import org.bukkit.craftbukkit.entity.CraftHumanEntity;
import org.bukkit.entity.HumanEntity;
import org.bukkit.inventory.InventoryHolder;
import org.jspecify.annotations.Nullable;

public class ResultContainer
implements Container,
RecipeCraftingHolder {
    private final NonNullList<ItemStack> itemStacks = new SingleItemStackNonNullList();
    private @Nullable RecipeHolder<?> recipeUsed;
    private int maxStack = 99;
    private @Nullable Supplier<? extends InventoryHolder> holderCreator;
    private @Nullable InventoryHolder holder;
    private static transient /* synthetic */ String KjgzuEJWsa = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @Override
    public boolean stillValid() {
        return true;
    }

    @Override
    public List<ItemStack> getContents() {
        return this.itemStacks;
    }

    @Override
    public @Nullable InventoryHolder getOwner() {
        if (this.holder == null && this.holderCreator != null) {
            this.holder = this.holderCreator.get();
        }
        return this.holder;
    }

    @Override
    public void onOpen(CraftHumanEntity player) {
    }

    @Override
    public void onClose(CraftHumanEntity player) {
    }

    @Override
    public List<HumanEntity> getViewers() {
        return new ArrayList<HumanEntity>();
    }

    @Override
    public int getMaxStackSize() {
        return this.maxStack;
    }

    @Override
    public void setMaxStackSize(int size) {
        this.maxStack = size;
    }

    @Override
    public @Nullable Location getLocation() {
        return null;
    }

    public ResultContainer(Supplier<? extends InventoryHolder> holderCreator) {
        this.holderCreator = holderCreator;
    }

    public ResultContainer() {
    }

    @Override
    public int getContainerSize() {
        return 1;
    }

    @Override
    public boolean isEmpty() {
        for (ItemStack itemStack : this.itemStacks) {
            if (itemStack.isEmpty()) continue;
            return false;
        }
        return true;
    }

    @Override
    public ItemStack getItem(int index) {
        return this.itemStacks.get(0);
    }

    @Override
    public ItemStack removeItem(int index, int count) {
        return ContainerHelper.takeItem(this.itemStacks, 0);
    }

    @Override
    public ItemStack removeItemNoUpdate(int index) {
        return ContainerHelper.takeItem(this.itemStacks, 0);
    }

    @Override
    public void setItem(int index, ItemStack stack) {
        this.itemStacks.set(0, stack);
    }

    @Override
    public void setChanged() {
    }

    @Override
    public boolean stillValid(Player player) {
        return true;
    }

    @Override
    public void clearContent() {
        this.itemStacks.clear();
    }

    @Override
    public void setRecipeUsed(@Nullable RecipeHolder<?> recipe) {
        this.recipeUsed = recipe;
    }

    @Override
    public @Nullable RecipeHolder<?> getRecipeUsed() {
        return this.recipeUsed;
    }
}

