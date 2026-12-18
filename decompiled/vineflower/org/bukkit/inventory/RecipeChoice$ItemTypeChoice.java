package org.bukkit.inventory;

import io.papermc.paper.registry.set.RegistryKeySet;

public sealed interface RecipeChoice$ItemTypeChoice extends RecipeChoice permits ItemTypeRecipeChoiceImpl {
   RegistryKeySet<ItemType> itemTypes();
}
