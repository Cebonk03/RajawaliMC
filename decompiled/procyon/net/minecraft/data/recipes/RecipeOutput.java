// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.data.recipes;

import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.resources.ResourceKey;

public interface RecipeOutput
{
    void accept(final ResourceKey<Recipe<?>> p0, final Recipe<?> p1, final AdvancementHolder p2);
    
    Advancement.Builder advancement();
    
    void includeRootAdvancement();
}
