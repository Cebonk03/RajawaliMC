// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item.crafting;

import net.minecraft.resources.ResourceKey;

public interface RecipeAccess
{
    RecipePropertySet propertySet(final ResourceKey<RecipePropertySet> p0);
    
    SelectableRecipe.SingleInputSet<StonecutterRecipe> stonecutterRecipes();
}
