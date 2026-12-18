package net.minecraft.world.item.crafting;

// $VF: synthetic class
final class RecipeSerializer$$Lambda implements CustomRecipe.Serializer.Factory {
   private RecipeSerializer$$Lambda() {
   }

   @Override
   public CraftingRecipe create(CraftingBookCategory var1) {
      return new DecoratedPotRecipe(var1);
   }
}
