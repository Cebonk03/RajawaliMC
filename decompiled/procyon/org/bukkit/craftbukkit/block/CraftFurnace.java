// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.block;

import net.minecraft.world.level.block.state.StateHolder;
import it.unimi.dsi.fastutil.objects.Reference2IntMap;
import org.bukkit.inventory.Inventory;
import java.util.Optional;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.server.MinecraftServer;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import org.bukkit.NamespacedKey;
import com.google.common.base.Preconditions;
import org.bukkit.inventory.Recipe;
import org.bukkit.Bukkit;
import org.bukkit.craftbukkit.util.CraftNamespacedKey;
import net.minecraft.resources.ResourceKey;
import com.google.common.collect.ImmutableMap;
import org.bukkit.inventory.CookingRecipe;
import java.util.Map;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.AbstractFurnaceBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.bukkit.craftbukkit.inventory.CraftInventoryFurnace;
import org.bukkit.inventory.FurnaceInventory;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.Furnace;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;

public abstract class CraftFurnace<T extends AbstractFurnaceBlockEntity> extends CraftContainer<T> implements Furnace
{
    public CraftFurnace(final World world, final T blockEntity) {
        super(world, blockEntity);
    }
    
    protected CraftFurnace(final CraftFurnace<T> state, final Location location) {
        super(state, location);
    }
    
    @Override
    public FurnaceInventory getSnapshotInventory() {
        return new CraftInventoryFurnace(this.getSnapshot());
    }
    
    @Override
    public FurnaceInventory getInventory() {
        if (!this.isPlaced()) {
            return this.getSnapshotInventory();
        }
        return new CraftInventoryFurnace(this.getBlockEntity());
    }
    
    @Override
    public short getBurnTime() {
        return (short)this.getSnapshot().litTimeRemaining;
    }
    
    @Override
    public void setBurnTime(final short burnTime) {
        this.getSnapshot().litTimeRemaining = burnTime;
        super.data = ((StateHolder<O, net.minecraft.world.level.block.state.BlockState>)super.data).trySetValue((Property<Comparable>)AbstractFurnaceBlock.LIT, burnTime > 0);
    }
    
    @Override
    public short getCookTime() {
        return (short)this.getSnapshot().cookingTimer;
    }
    
    @Override
    public void setCookTime(final short cookTime) {
        this.getSnapshot().cookingTimer = cookTime;
    }
    
    @Override
    public int getCookTimeTotal() {
        return this.getSnapshot().cookingTotalTime;
    }
    
    @Override
    public void setCookTimeTotal(final int cookTimeTotal) {
        this.getSnapshot().cookingTotalTime = cookTimeTotal;
    }
    
    @Override
    public Map<CookingRecipe<?>, Integer> getRecipesUsed() {
        final ImmutableMap.Builder<CookingRecipe<?>, Integer> recipesUsed = ImmutableMap.builder();
        this.getSnapshot().recipesUsed.reference2IntEntrySet().fastForEach(entrySet -> {
            final Recipe recipe = Bukkit.getRecipe(CraftNamespacedKey.fromMinecraft(((ResourceKey)entrySet.getKey()).identifier()));
            if (recipe instanceof CookingRecipe) {
                final CookingRecipe<?> cookingRecipe = (CookingRecipe<?>)recipe;
                recipesUsed.put(cookingRecipe, entrySet.getValue());
            }
            return;
        });
        return recipesUsed.build();
    }
    
    @Override
    public abstract CraftFurnace<T> copy();
    
    @Override
    public abstract CraftFurnace<T> copy(final Location p0);
    
    @Override
    public double getCookSpeedMultiplier() {
        return this.getSnapshot().cookSpeedMultiplier;
    }
    
    @Override
    public void setCookSpeedMultiplier(final double multiplier) {
        Preconditions.checkArgument(multiplier >= 0.0, (Object)"Furnace speed multiplier cannot be negative");
        Preconditions.checkArgument(multiplier <= 200.0, (Object)"Furnace speed multiplier cannot more than 200");
        final T snapshot = this.getSnapshot();
        snapshot.cookSpeedMultiplier = multiplier;
        snapshot.cookingTotalTime = AbstractFurnaceBlockEntity.getTotalCookTime(this.isPlaced() ? super.world.getHandle() : null, snapshot, snapshot.recipeType, snapshot.cookSpeedMultiplier);
    }
    
    @Override
    public int getRecipeUsedCount(final NamespacedKey furnaceRecipe) {
        return this.getSnapshot().recipesUsed.getInt(CraftNamespacedKey.toResourceKey((ResourceKey<? extends Registry<Object>>)Registries.RECIPE, furnaceRecipe));
    }
    
    @Override
    public boolean hasRecipeUsedCount(final NamespacedKey furnaceRecipe) {
        return this.getSnapshot().recipesUsed.containsKey(CraftNamespacedKey.toResourceKey((ResourceKey<? extends Registry<Object>>)Registries.RECIPE, furnaceRecipe));
    }
    
    @Override
    public void setRecipeUsedCount(final CookingRecipe<?> furnaceRecipe, final int count) {
        final ResourceKey<net.minecraft.world.item.crafting.Recipe<?>> location = CraftNamespacedKey.toResourceKey((ResourceKey<? extends Registry<net.minecraft.world.item.crafting.Recipe<?>>>)Registries.RECIPE, furnaceRecipe.getKey());
        final Optional<RecipeHolder<?>> nmsRecipe = (this.isPlaced() ? super.world.getHandle().recipeAccess() : MinecraftServer.getServer().getRecipeManager()).byKey(location);
        Preconditions.checkArgument(nmsRecipe.isPresent() && nmsRecipe.get().value() instanceof AbstractCookingRecipe, String.valueOf(furnaceRecipe.getKey()) + " is not recognized as a valid and registered furnace recipe");
        if (count > 0) {
            this.getSnapshot().recipesUsed.put(location, count);
        }
        else {
            this.getSnapshot().recipesUsed.removeInt(location);
        }
    }
    
    @Override
    public void setRecipesUsed(final Map<CookingRecipe<?>, Integer> recipesUsed) {
        this.getSnapshot().recipesUsed.clear();
        recipesUsed.forEach((recipe, integer) -> {
            if (integer != null) {
                this.setRecipeUsedCount(recipe, integer);
            }
        });
    }
}
