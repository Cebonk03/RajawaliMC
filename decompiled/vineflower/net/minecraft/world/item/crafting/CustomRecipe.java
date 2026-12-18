package net.minecraft.world.item.crafting;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import org.bukkit.NamespacedKey;
import org.bukkit.craftbukkit.inventory.CraftComplexRecipe;
import org.bukkit.craftbukkit.inventory.CraftItemStack;
import org.bukkit.craftbukkit.inventory.CraftRecipe;

public abstract class CustomRecipe implements CraftingRecipe {
   private final CraftingBookCategory category;

   public CustomRecipe(CraftingBookCategory category) {
      this.category = category;
   }

   @Override
   public boolean isSpecial() {
      return true;
   }

   @Override
   public CraftingBookCategory category() {
      return this.category;
   }

   @Override
   public PlacementInfo placementInfo() {
      return PlacementInfo.NOT_PLACEABLE;
   }

   @Override
   public abstract RecipeSerializer<? extends CustomRecipe> getSerializer();

   @Override
   public org.bukkit.inventory.Recipe toBukkitRecipe(NamespacedKey id) {
      CraftItemStack result = CraftItemStack.asCraftMirror(ItemStack.EMPTY);
      CraftComplexRecipe recipe = new CraftComplexRecipe(id, result, this);
      recipe.setGroup(this.group());
      recipe.setCategory(CraftRecipe.getCategory(this.category()));
      return recipe;
   }

   public static class Serializer<T extends CraftingRecipe> implements RecipeSerializer<T> {
      private final MapCodec<T> codec;
      private final StreamCodec<RegistryFriendlyByteBuf, T> streamCodec;

      public Serializer(CustomRecipe.Serializer.Factory<T> factory) {
         this.codec = RecordCodecBuilder.mapCodec(
            instance -> instance.group(CraftingBookCategory.CODEC.fieldOf("category").orElse(CraftingBookCategory.MISC).forGetter(CraftingRecipe::category))
               .apply(instance, factory::create)
         );
         this.streamCodec = StreamCodec.composite(CraftingBookCategory.STREAM_CODEC, CraftingRecipe::category, factory::create);
      }

      @Override
      public MapCodec<T> codec() {
         return this.codec;
      }

      @Override
      public StreamCodec<RegistryFriendlyByteBuf, T> streamCodec() {
         return this.streamCodec;
      }

      @FunctionalInterface
      public interface Factory<T extends CraftingRecipe> {
         T create(CraftingBookCategory var1);
      }
   }
}
