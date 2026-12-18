package org.bukkit.craftbukkit.block;

import com.google.common.base.Preconditions;
import com.google.common.collect.ImmutableMap;
import java.util.Map;
import java.util.Optional;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.block.AbstractFurnaceBlock;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.World;
import org.bukkit.block.Furnace;
import org.bukkit.craftbukkit.inventory.CraftInventoryFurnace;
import org.bukkit.craftbukkit.util.CraftNamespacedKey;
import org.bukkit.inventory.CookingRecipe;
import org.bukkit.inventory.FurnaceInventory;

public abstract class CraftFurnace<T extends AbstractFurnaceBlockEntity> extends CraftContainer<T> implements Furnace {
   public CraftFurnace(World world, T blockEntity) {
      super(world, blockEntity);
   }

   protected CraftFurnace(CraftFurnace<T> state, Location location) {
      super(state, location);
   }

   @Override
   public FurnaceInventory getSnapshotInventory() {
      return new CraftInventoryFurnace(this.getSnapshot());
   }

   @Override
   public FurnaceInventory getInventory() {
      return !this.isPlaced() ? this.getSnapshotInventory() : new CraftInventoryFurnace(this.getBlockEntity());
   }

   @Override
   public short getBurnTime() {
      return (short)this.getSnapshot().litTimeRemaining;
   }

   @Override
   public void setBurnTime(short burnTime) {
      this.getSnapshot().litTimeRemaining = burnTime;
      super.data = super.data.trySetValue(AbstractFurnaceBlock.LIT, burnTime > 0);
   }

   @Override
   public short getCookTime() {
      return (short)this.getSnapshot().cookingTimer;
   }

   @Override
   public void setCookTime(short cookTime) {
      this.getSnapshot().cookingTimer = cookTime;
   }

   @Override
   public int getCookTimeTotal() {
      return this.getSnapshot().cookingTotalTime;
   }

   @Override
   public void setCookTimeTotal(int cookTimeTotal) {
      this.getSnapshot().cookingTotalTime = cookTimeTotal;
   }

   @Override
   public Map<CookingRecipe<?>, Integer> getRecipesUsed() {
      ImmutableMap.Builder<CookingRecipe<?>, Integer> recipesUsed = ImmutableMap.builder();
      this.getSnapshot().recipesUsed.reference2IntEntrySet().fastForEach(entrySet -> {
         if (Bukkit.getRecipe(CraftNamespacedKey.fromMinecraft(entrySet.getKey().identifier())) instanceof CookingRecipe<?> cookingRecipe) {
            recipesUsed.put(cookingRecipe, entrySet.getValue());
         }
      });
      return recipesUsed.build();
   }

   public abstract CraftFurnace<T> copy();

   public abstract CraftFurnace<T> copy(Location var1);

   @Override
   public double getCookSpeedMultiplier() {
      return this.getSnapshot().cookSpeedMultiplier;
   }

   @Override
   public void setCookSpeedMultiplier(double multiplier) {
      Preconditions.checkArgument(multiplier >= 0.0, "Furnace speed multiplier cannot be negative");
      Preconditions.checkArgument(multiplier <= 200.0, "Furnace speed multiplier cannot more than 200");
      T snapshot = this.getSnapshot();
      snapshot.cookSpeedMultiplier = multiplier;
      snapshot.cookingTotalTime = AbstractFurnaceBlockEntity.getTotalCookTime(
         this.isPlaced() ? super.world.getHandle() : null, snapshot, snapshot.recipeType, snapshot.cookSpeedMultiplier
      );
   }

   @Override
   public int getRecipeUsedCount(NamespacedKey furnaceRecipe) {
      return this.getSnapshot().recipesUsed.getInt(CraftNamespacedKey.toResourceKey(Registries.RECIPE, furnaceRecipe));
   }

   @Override
   public boolean hasRecipeUsedCount(NamespacedKey furnaceRecipe) {
      return this.getSnapshot().recipesUsed.containsKey(CraftNamespacedKey.toResourceKey(Registries.RECIPE, furnaceRecipe));
   }

   @Override
   public void setRecipeUsedCount(CookingRecipe<?> furnaceRecipe, int count) {
      ResourceKey<Recipe<?>> location = CraftNamespacedKey.toResourceKey(Registries.RECIPE, furnaceRecipe.getKey());
      Optional<RecipeHolder<?>> nmsRecipe = (this.isPlaced() ? super.world.getHandle().recipeAccess() : MinecraftServer.getServer().getRecipeManager())
         .byKey(location);
      Preconditions.checkArgument(
         nmsRecipe.isPresent() && nmsRecipe.get().value() instanceof AbstractCookingRecipe,
         furnaceRecipe.getKey() + " is not recognized as a valid and registered furnace recipe"
      );
      if (count > 0) {
         this.getSnapshot().recipesUsed.put(location, count);
      } else {
         this.getSnapshot().recipesUsed.removeInt(location);
      }
   }

   @Override
   public void setRecipesUsed(Map<CookingRecipe<?>, Integer> recipesUsed) {
      this.getSnapshot().recipesUsed.clear();
      recipesUsed.forEach((recipe, integer) -> {
         if (integer != null) {
            this.setRecipeUsedCount((CookingRecipe<?>)recipe, integer);
         }
      });
   }
}
